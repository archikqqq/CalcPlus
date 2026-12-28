package io.github.calcplus.ui

import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.github.calcplus.data.GeminiClient
import io.github.calcplus.data.PreferencesRepository
import io.github.calcplus.domain.ConverterCategory
import io.github.calcplus.domain.FractionNumber
import io.github.calcplus.domain.MathEvaluator
import io.github.calcplus.domain.UnitConverter
import io.github.calcplus.domain.UnitItem
import io.github.calcplus.model.CalcMode
import io.github.calcplus.model.HapticStrength
import io.github.calcplus.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalcUiState(
    val currentMode: CalcMode = CalcMode.BASIC,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val palette: Int = 0,
    val settingsError: String? = null,
    val hapticStrength: HapticStrength = HapticStrength.MEDIUM,
    val isSettingsOpen: Boolean = false,

    // Обычный и Инженерный калькулятор
    val expression: String = "",
    val previousExpression: String = "",
    val livePreview: String = "",
    val isError: Boolean = false,
    val isDegrees: Boolean = true,
    val memoryValue: Double = 0.0,
    val ansValue: String = "0",
    val resultAnimationTick: Int = 0,

    // Дроби
    val frac1Whole: String = "",
    val frac1Num: String = "1",
    val frac1Den: String = "2",
    val frac2Whole: String = "",
    val frac2Num: String = "1",
    val frac2Den: String = "3",
    val fracOp: String = "+",
    val decimalToFractionInput: String = "0.75",

    // Конвертер
    val converterCategory: ConverterCategory = ConverterCategory.LENGTH,
    val converterFromUnit: UnitItem = UnitConverter.getUnits(ConverterCategory.LENGTH)[0],
    val converterToUnit: UnitItem = UnitConverter.getUnits(ConverterCategory.LENGTH)[1],
    val converterInput: String = "1",

    // ИИ-режим
    val apiKey: String = "",
    val geminiModelId: String = "",
    val aiPrompt: String = "",
    val aiResponse: String = "",
    val isAiLoading: Boolean = false,
    val aiError: String? = null
)

class CalcViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val geminiClient: GeminiClient,
    savedState: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalcUiState())
    val uiState: StateFlow<CalcUiState> = _uiState.asStateFlow()

    init {
        savedState.get<Bundle>("calculation")?.let { saved ->
            _uiState.value = recalcPreview(CalcUiState(
                currentMode = CalcMode.entries.firstOrNull { it.name == saved.getString("mode") } ?: CalcMode.BASIC,
                expression = saved.getString("input").orEmpty(),
                previousExpression = saved.getString("last").orEmpty(),
                ansValue = saved.getString("ans", "0"),
                isDegrees = saved.getBoolean("degrees", true),
                memoryValue = saved.getDouble("memory")
            ))
        }
        savedState.setSavedStateProvider("calculation") {
            val state = uiState.value
            bundleOf(
                "mode" to state.currentMode.name, "input" to state.expression,
                "last" to state.previousExpression, "ans" to state.ansValue,
                "degrees" to state.isDegrees, "memory" to state.memoryValue
            )
        }
        viewModelScope.launch {
            preferencesRepository.settingsFlow.collect { stored ->
                _uiState.update {
                    it.copy(
                        themeMode = stored.themeMode,
                        useDynamicColor = stored.useDynamicColor,
                        palette = stored.palette,
                        hapticStrength = stored.hapticStrength,
                        apiKey = stored.decryptedApiKey,
                        geminiModelId = stored.geminiModelId
                    )
                }
            }
        }
    }

    fun selectMode(mode: CalcMode) {
        _uiState.update { it.copy(currentMode = mode) }
    }

    fun toggleSettings(open: Boolean) {
        _uiState.update { it.copy(isSettingsOpen = open) }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(themeMode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDynamicColor(enabled) }
    }

    fun setPalette(index: Int) {
        viewModelScope.launch { preferencesRepository.setPalette(index) }
    }

    fun setHapticStrength(strength: HapticStrength) {
        viewModelScope.launch { preferencesRepository.setHapticStrength(strength) }
    }

    fun saveAiSettings(apiKey: String, modelId: String) {
        viewModelScope.launch {
            try {
                preferencesRepository.saveAiCredentials(apiKey, modelId)
                _uiState.update { it.copy(isSettingsOpen = false, settingsError = null) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(settingsError = "Не удалось сохранить настройки. Повторите попытку.") }
            }
        }
    }

    fun appendToken(token: String) {
        _uiState.update { state ->
            val base = if (state.previousExpression.isNotEmpty() && token !in operators) "" else state.expression
            val newExpr = when {
                token == "," && base.takeLastWhile { it.isDigit() || it == ',' || it == '.' }.any { it == ',' || it == '.' } -> return@update state
                token == "," && base.lastOrNull()?.isDigit() != true -> base + "0,"
                token in replaceable && base.isEmpty() -> return@update state
                token in replaceable && base.lastOrNull() in binary -> base.dropLast(1) + token
                else -> base + token
            }
            if (newExpr.length > 256) return@update state
            recalcPreview(state.copy(expression = newExpr, previousExpression = "", isError = false))
        }
    }

    fun appendSmartBracket() {
        val expr = uiState.value.expression
        val last = expr.lastOrNull()
        val close = expr.count { it == '(' } > expr.count { it == ')' } &&
            (last?.isDigit() == true || last in listOf(')', 'π', 'e', '!', '%') || expr.endsWith("Ans"))
        appendToken(if (close) ")" else "(")
    }

    fun deleteLast() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val dropCount = when {
                state.expression.endsWith("Ans") -> 3
                state.expression.endsWith("asin(") || state.expression.endsWith("acos(") ||
                        state.expression.endsWith("atan(") -> 5
                state.expression.endsWith("sin(") || state.expression.endsWith("cos(") ||
                        state.expression.endsWith("tan(") || state.expression.endsWith("log(") -> 4
                state.expression.endsWith("ln(") -> 3
                state.expression.endsWith("√(") -> 2
                else -> 1
            }
            val newExpr = state.expression.dropLast(dropCount.coerceAtMost(state.expression.length))
            recalcPreview(state.copy(expression = newExpr, previousExpression = "", isError = false))
        }
    }

    fun clearAll() {
        _uiState.update {
            it.copy(
                expression = "",
                previousExpression = "",
                livePreview = "",
                isError = false
            )
        }
    }

    fun evaluateFinal() {
        _uiState.update { state ->
            if (state.expression.isBlank() || state.previousExpression.isNotEmpty()) return@update state
            val res = MathEvaluator.evaluate(state.expression, state.isDegrees, state.ansValue)
            res.fold(
                onSuccess = { value ->
                    if (value.isBlank()) state
                    else state.copy(
                        previousExpression = state.expression,
                        expression = value,
                        livePreview = "",
                        ansValue = value,
                        isError = false,
                        resultAnimationTick = state.resultAnimationTick + 1
                    )
                },
                onFailure = {
                    state.copy(livePreview = when (it) {
                        is NumberFormatException -> "Проверьте число"
                        else -> it.message ?: "Проверьте выражение"
                    }, isError = true)
                }
            )
        }
    }

    fun toggleDegRad() {
        _uiState.update { state ->
            recalcPreview(state.copy(isDegrees = !state.isDegrees, isError = false))
        }
    }

    private val binary = setOf<Char?>('+', '−', '×', '÷', '^')
    private val replaceable = setOf("+", "×", "÷", "^")
    private val operators = replaceable + setOf("−", "%", "!")

    fun memoryAdd() {
        val currentVal = getCurrentNumericValue() ?: return
        _uiState.update { it.copy(memoryValue = (it.memoryValue + currentVal).takeIf(Double::isFinite) ?: it.memoryValue) }
    }

    fun memorySubtract() {
        val currentVal = getCurrentNumericValue() ?: return
        _uiState.update { it.copy(memoryValue = (it.memoryValue - currentVal).takeIf(Double::isFinite) ?: it.memoryValue) }
    }

    fun memoryRecall() {
        val mem = _uiState.value.memoryValue
        val formatted = MathEvaluator.formatResult(mem)
        appendToken(if (mem < 0) "($formatted)" else formatted)
    }

    fun memoryClear() {
        _uiState.update { it.copy(memoryValue = 0.0) }
    }

    private fun getCurrentNumericValue(): Double? {
        val state = _uiState.value
        if (state.isError) return null
        val source = state.livePreview.ifBlank { state.expression }
        source.replace(',', '.').toDoubleOrNull()?.takeIf(Double::isFinite)?.let { return it }
        return MathEvaluator.evaluate(source, state.isDegrees, state.ansValue)
            .getOrNull()
            ?.toDoubleOrNull()
    }

    private fun recalcPreview(state: CalcUiState): CalcUiState {
        if (state.expression.isBlank()) return state.copy(livePreview = "", isError = false)
        if (state.expression.all { it.isDigit() || it == ',' || it == '.' }) return state.copy(livePreview = "")
        val preview = MathEvaluator.evaluate(state.expression, state.isDegrees, state.ansValue)
            .getOrDefault("")
        return state.copy(livePreview = if (preview == state.expression) "" else preview)
    }

    fun updateFractionFields(
        f1W: String = _uiState.value.frac1Whole,
        f1N: String = _uiState.value.frac1Num,
        f1D: String = _uiState.value.frac1Den,
        f2W: String = _uiState.value.frac2Whole,
        f2N: String = _uiState.value.frac2Num,
        f2D: String = _uiState.value.frac2Den,
        op: String = _uiState.value.fracOp,
        decInput: String = _uiState.value.decimalToFractionInput
    ) {
        _uiState.update {
            it.copy(
                frac1Whole = f1W,
                frac1Num = f1N,
                frac1Den = f1D,
                frac2Whole = f2W,
                frac2Num = f2N,
                frac2Den = f2D,
                fracOp = op,
                decimalToFractionInput = decInput
            )
        }
    }

    fun computeFractionResult(s: CalcUiState): Result<FractionNumber> {
        return runCatching {
            val f1 = FractionNumber.fromMixed(s.frac1Whole, s.frac1Num, s.frac1Den).getOrThrow()
            val f2 = FractionNumber.fromMixed(s.frac2Whole, s.frac2Num, s.frac2Den).getOrThrow()
            when (s.fracOp) {
                "+" -> f1 + f2
                "−" -> f1 - f2
                "×" -> f1 * f2
                "÷" -> f1 / f2
                else -> f1 + f2
            }
        }
    }

    fun selectConverterCategory(category: ConverterCategory) {
        val units = UnitConverter.getUnits(category)
        _uiState.update {
            it.copy(
                converterCategory = category,
                converterFromUnit = units[0],
                converterToUnit = units.getOrElse(1) { units[0] }
            )
        }
    }

    fun setConverterUnits(from: UnitItem, to: UnitItem) {
        _uiState.update { it.copy(converterFromUnit = from, converterToUnit = to) }
    }

    fun swapConverterUnits() {
        _uiState.update {
            it.copy(
                converterFromUnit = it.converterToUnit,
                converterToUnit = it.converterFromUnit
            )
        }
    }

    fun setConverterInput(value: String) {
        _uiState.update { it.copy(converterInput = value) }
    }

    fun updateAiPrompt(text: String) {
        _uiState.update { it.copy(aiPrompt = text, aiError = null, aiResponse = "") }
    }

    fun solveWithAi() {
        val state = _uiState.value
        if (state.isAiLoading) return
        _uiState.update { it.copy(isAiLoading = true, aiError = null, aiResponse = "") }

        viewModelScope.launch {
            val result = geminiClient.solveMathProblem(
                apiKey = state.apiKey,
                modelId = state.geminiModelId,
                problemText = state.aiPrompt
            )
            result.fold(
                onSuccess = { answer ->
                    _uiState.update { it.copy(isAiLoading = false, aiResponse = answer, aiError = null) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAiLoading = false, aiError = err.message ?: "Неизвестная ошибка") }
                }
            )
        }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val geminiClient: GeminiClient
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            return CalcViewModel(preferencesRepository, geminiClient, extras.createSavedStateHandle()) as T
        }
    }
}
