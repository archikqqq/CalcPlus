package io.github.calcplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.calcplus.domain.*
import io.github.calcplus.model.HapticStrength
import io.github.calcplus.model.ThemeMode
import io.github.calcplus.ui.CalcUiState
import io.github.calcplus.ui.CalcViewModel
import io.github.calcplus.ui.theme.palettes

@Composable
fun AiSolverScreen(s: CalcUiState, vm: CalcViewModel) {
    val ready = s.apiKey.isNotBlank() && s.geminiModelId.isNotBlank()
    Form {
        Panel {
            Heading("Условие задачи")
            TextField(s.aiPrompt, vm::updateAiPrompt, Modifier.fillMaxWidth(), enabled = !s.isAiLoading,
                minLines = 4, maxLines = 8, placeholder = { Text("Напишите задачу") },
                colors = fieldColors(), shape = RoundedCornerShape(16.dp))
            Button(onClick = { if (ready) vm.solveWithAi() else vm.toggleSettings(true) },
                enabled = !s.isAiLoading && (!ready || s.aiPrompt.isNotBlank()), modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                Text(if (!ready) "Настроить ключ и модель" else if (s.isAiLoading) "Решаю…" else "Решить задачу")
            }
            if (s.isAiLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        s.aiError?.let { ErrorText(it) }
        if (s.aiResponse.isNotBlank()) Panel(answer = true) {
            Heading("Решение")
            androidx.compose.foundation.text.selection.SelectionContainer { Text(s.aiResponse) }
        }
        Heading("Примеры")
        listOf("Найдите 15% от 2 400", "Решите уравнение 2x + 6 = 18").forEach {
            FilledTonalButton(onClick = { vm.updateAiPrompt(it) }, enabled = !s.isAiLoading,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(it) }
        }
        Text("При решении условие отправляется в Google Gemini. Проверяйте ответы модели.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = { vm.toggleSettings(true) }) { Text("Настройки Gemini") }
    }
}
