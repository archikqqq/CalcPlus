package io.github.calcplus.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.calcplus.domain.MathEvaluator
import io.github.calcplus.model.CalcMode
import io.github.calcplus.ui.CalcUiState
import io.github.calcplus.ui.CalcViewModel
import io.github.calcplus.ui.components.CalcButtonRole
import io.github.calcplus.ui.components.ExpressiveCalcButton

private val operatorKeys = setOf("( )","%","÷","×","−","+")
private val basic = listOf("AC","( )","%","÷","7","8","9","×","4","5","6","−","1","2","3","+","0",",","⌫","=").chunked(4)
private val functions = listOf("sin","cos","tan","DEG","asin","acos","atan","n!","ln","log","√","xʸ","π","e","(",")").chunked(4)
private val memory = listOf(listOf("MC","MR","M+","M−","Ans"))

@Composable
fun CalculatorScreen(state: CalcUiState, vm: CalcViewModel, wide: Boolean) {
    val scientific = state.currentMode == CalcMode.SCIENTIFIC
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val compact = scientific || wide || maxHeight < 610.dp
        val gap = if (compact) 6.dp else 9.dp
        val edge = if (maxWidth < 380.dp) 11.dp else 16.dp
        val height = maxHeight.coerceAtLeast(when {
            wide -> 268.dp
            scientific -> 618.dp
            else -> 400.dp
        })
        val pad: @Composable (Modifier) -> Unit = { modifier ->
            KeyGrid(basic, state, vm, compact, modifier, gap.value.toInt())
        }
        val extra: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier) {
                KeyGrid(memory, state, vm, true, Modifier.weight(1f), 2)
                KeyGrid(functions, state, vm, true, Modifier.weight(4f), 4)
            }
        }
        Box(Modifier.verticalScroll(rememberScrollState())) {
            if (wide) {
                Row(Modifier.fillMaxWidth().height(height).padding(horizontal = edge, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    val half = Modifier.weight(1f).fillMaxHeight()
                    if (scientific) extra(half) else Display(state, vm, true, half)
                    pad(half)
                }
            } else {
                Column(Modifier.fillMaxWidth().height(height)) {
                    Display(state, vm, compact, Modifier.weight(1f).fillMaxWidth())
                    if (scientific) extra(Modifier.padding(horizontal = edge).height((height * .32f).coerceIn(252.dp, 310.dp)))
                    val padHeight = if (scientific) (height * .39f).coerceIn(264.dp, 365.dp)
                        else (height * .62f).coerceIn(264.dp, (screenWidth * 1.28f).coerceAtLeast(264.dp))
                    Spacer(Modifier.height(if (compact) 8.dp else 18.dp))
                    pad(Modifier.padding(horizontal = edge).height(padHeight))
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun KeyGrid(rows: List<List<String>>, state: CalcUiState, vm: CalcViewModel, compact: Boolean,
                    modifier: Modifier, gap: Int) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap.dp)) {
        rows.forEach { row ->
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
                row.forEach { key ->
                    val label = if (key == "DEG" && !state.isDegrees) "RAD" else key
                    val role = when {
                        rows === memory -> CalcButtonRole.MEMORY
                        key == "DEG" -> CalcButtonRole.UNIT
                        rows === functions -> CalcButtonRole.FUNCTION
                        key == "AC" -> CalcButtonRole.CLEAR
                        key == "=" -> CalcButtonRole.EQUALS
                        key in operatorKeys -> CalcButtonRole.OPERATOR
                        else -> CalcButtonRole.DIGIT
                    }
                    ExpressiveCalcButton(label, role, state.hapticStrength, Modifier.weight(1f).fillMaxHeight(), compact) {
                        when (key) {
                            "MC" -> vm.memoryClear()
                            "MR" -> vm.memoryRecall()
                            "M+" -> vm.memoryAdd()
                            "M−" -> vm.memorySubtract()
                            "DEG" -> vm.toggleDegRad()
                            "AC" -> vm.clearAll()
                            "⌫" -> vm.deleteLast()
                            "( )" -> vm.appendSmartBracket()
                            "=" -> vm.evaluateFinal()
                            "n!" -> vm.appendToken("!")
                            "xʸ" -> vm.appendToken("^")
                            "sin","cos","tan","asin","acos","atan","√","ln","log" -> vm.appendToken("$key(")
                            else -> vm.appendToken(key)
                        }
                    }
                }
            }
        }
    }
}

private val numbers = Regex("""\d+(?:[.,]\d*)?""")
private val operators = Regex("""(?<=[\dπe)!%])([+×÷−])""")
private fun displayText(s: String): String = operators.replace(numbers.replace(s.replace('.', ',').replace('-', '−')) {
    val n = it.value
    n.substringBefore(',').reversed().chunked(3).joinToString(" ").reversed() +
        if (',' in n) "," + n.substringAfter(',') else ""
}, " $1 ")

@Composable
fun Display(state: CalcUiState, vm: CalcViewModel, compact: Boolean, modifier: Modifier, inline: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val previous = state.previousExpression
    val raw = state.livePreview.ifBlank { state.expression.ifBlank { "0" } }
    val result = remember(raw, state.isError) { if (state.isError) raw else displayText(raw) }
    val line = remember(previous, state.expression, state.livePreview) {
        when {
            previous.isNotEmpty() -> displayText(previous) + " ="
            state.livePreview.isNotEmpty() -> displayText(state.expression)
            else -> ""
        }
    }
    val animation = remember { Animatable(1f) }
    var tick by remember { mutableIntStateOf(state.resultAnimationTick) }
    LaunchedEffect(state.resultAnimationTick) {
        if (tick != state.resultAnimationTick) {
            tick = state.resultAnimationTick
            animation.snapTo(.75f)
            animation.animateTo(1f, spring(.8f, 550f))
        }
    }
    val radius = if (inline) 0.dp else if (compact) 28.dp else 42.dp
    val scroll = rememberScrollState()
    Box(modifier.clip(RoundedCornerShape(bottomStart = radius, bottomEnd = radius))
        .background(colors.surfaceContainer)
        .pointerInput(vm, scroll.maxValue) {
            var drag = 0f
            detectHorizontalDragGestures(onDragStart = { drag = 0f }, onDragEnd = {
                if (scroll.maxValue == 0 && kotlin.math.abs(drag) > 54.dp.toPx()) vm.deleteLast()
            }) { _, delta -> drag += delta }
        }
        .combinedClickable(onClick = {}, onLongClickLabel = "Скопировать результат", onLongClick = {
            if (!state.isError) context.getSystemService(ClipboardManager::class.java)
                ?.setPrimaryClip(ClipData.newPlainText("CalcPlus", raw.replace('.', ',')))
        })
        .padding(horizontal = if (inline) 8.dp else 24.dp, vertical = if (inline) 0.dp else if (compact) 6.dp else 24.dp),
        contentAlignment = if (inline) Alignment.CenterEnd else Alignment.BottomEnd
    ) {
        if (state.memoryValue != 0.0 && !inline) {
            Text("M " + displayText(MathEvaluator.formatResult(state.memoryValue)), Modifier.align(Alignment.TopStart).fillMaxWidth(.32f),
                color = colors.primary, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            if (line.isNotEmpty() && !inline) {
                DisplayLine(line, if (compact) 23 else 34, colors.onSurfaceVariant, rememberScrollState(),
                    Modifier.fillMaxWidth(if (state.memoryValue != 0.0 && compact) .65f else 1f))
            }
            DisplayLine(result, when {
                state.isError -> 19
                inline -> 29
                compact -> 46
                else -> 84
            }, if (state.isError) colors.error else colors.onSurface, scroll,
                Modifier.fillMaxWidth().graphicsLayer {
                    scaleX = animation.value
                    scaleY = animation.value
                })
        }
    }
}

@Composable
private fun DisplayLine(text: String, size: Int, color: androidx.compose.ui.graphics.Color,
                        scroll: ScrollState, modifier: Modifier) {
    val min = if (size >= 46) 30.sp else 17.sp
    val style = MaterialTheme.typography.displayMedium.copy(fontSize = size.sp, lineHeight = (size * 1.1f).sp,
        color = color, textAlign = TextAlign.End, letterSpacing = (-.03f * size).sp,
        fontWeight = if (size >= 40) FontWeight.Medium else FontWeight.Normal)
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val width = remember(text, style, density, measurer) {
        with(density) { measurer.measure(text, style.copy(fontSize = min), softWrap = false).size.width.toDp() }
    }
    LaunchedEffect(text, scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }
    BoxWithConstraints(modifier) {
      val length = maxOf(maxWidth, width)
      Box(Modifier.horizontalScroll(scroll)) {
        BasicText(text, Modifier.width(length), style = style, maxLines = 1,
            softWrap = false, autoSize = TextAutoSize.StepBased(min, size.sp, 1.sp))
      }
    }
}
