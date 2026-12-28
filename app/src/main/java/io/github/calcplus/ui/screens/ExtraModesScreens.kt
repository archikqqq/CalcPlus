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
internal fun Form(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 600.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }
}

@Composable
internal fun Panel(answer: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(29.dp))
        .background(if (answer) c.surfaceContainer else c.surfaceContainerHigh).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
}

@Composable
internal fun Heading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontSize = 19.sp)
}

@Composable
private fun ResultText(text: String) {
    Text(text, style = MaterialTheme.typography.displayMedium, fontSize = 38.sp,
        lineHeight = 44.sp, color = MaterialTheme.colorScheme.primary)
}

@Composable
internal fun ErrorText(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error)
}

@Composable
internal fun fieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    unfocusedIndicatorColor = Color.Transparent
)

@Composable
private fun NumberField(value: String, name: String, modifier: Modifier = Modifier,
                        size: Int = 21, update: (String) -> Unit) {
    TextField(value, { if (it.length <= 128) update(it) }, modifier.semantics { contentDescription = name },
        placeholder = { Text("0") }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.titleLarge.copy(fontSize = size.sp, textAlign = TextAlign.Center),
        colors = fieldColors(), shape = RoundedCornerShape(16.dp),
        label = if (size > 26) { { Text(name) } } else null)
}

@Composable
fun FractionsScreen(s: CalcUiState, vm: CalcViewModel) {
    val result = remember(s.frac1Whole, s.frac1Num, s.frac1Den, s.frac2Whole, s.frac2Num, s.frac2Den, s.fracOp) {
        vm.computeFractionResult(s)
    }
    val decimal = remember(s.decimalToFractionInput) { FractionNumber.fromDecimal(s.decimalToFractionInput) }
    Form {
        Panel {
            Heading("Смешанные числа")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Mixed(s.frac1Whole, s.frac1Num, s.frac1Den, Modifier.weight(1f),
                    { vm.updateFractionFields(f1W = it) }, { vm.updateFractionFields(f1N = it) }, { vm.updateFractionFields(f1D = it) })
                Text(s.fracOp, fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
                Mixed(s.frac2Whole, s.frac2Num, s.frac2Den, Modifier.weight(1f),
                    { vm.updateFractionFields(f2W = it) }, { vm.updateFractionFields(f2N = it) }, { vm.updateFractionFields(f2D = it) })
            }
            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape).padding(4.dp)) {
                listOf("+","−","×","÷").forEach { op ->
                    val selected = s.fracOp == op
                    val c = MaterialTheme.colorScheme
                    TextButton(onClick = { vm.updateFractionFields(op = op) }, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColors(containerColor = if (selected) c.primary else Color.Transparent,
                            contentColor = if (selected) c.onPrimary else c.onSurface)) {
                        Text(op, fontSize = 23.sp)
                    }
                }
            }
        }
        Panel(answer = true) {
            Heading("Результат")
            result.fold({ f ->
                ResultText(f.toImproperString())
                Text("Смешанная  " + f.toMixedString())
                Text("Десятичная  " + f.toDecimalString().replace('.', ','))
            }, { ErrorText(if (it is NumberFormatException) "Проверьте числа" else it.message ?: "Проверьте дроби") })
        }
        Panel {
            Heading("Из десятичной в обыкновенную")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(s.decimalToFractionInput, "Десятичное число", Modifier.weight(1f)) { vm.updateFractionFields(decInput = it) }
                Text("→", fontSize = 24.sp)
                Box(Modifier.weight(1f)) {
                    decimal.fold({ Text(it.toImproperString(), fontSize = 24.sp, color = MaterialTheme.colorScheme.primary) },
                        { ErrorText("Введите число") })
                }
            }
        }
    }
}

@Composable
private fun Mixed(whole: String, num: String, den: String, modifier: Modifier,
                  onWhole: (String) -> Unit, onNum: (String) -> Unit, onDen: (String) -> Unit) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        NumberField(whole, "Целая часть", Modifier.weight(1f), update = onWhole)
        Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            NumberField(num, "Числитель", Modifier.fillMaxWidth(), update = onNum)
            HorizontalDivider(color = MaterialTheme.colorScheme.primary, thickness = 2.dp)
            NumberField(den, "Знаменатель", Modifier.fillMaxWidth(), update = onDen)
        }
    }
}

@Composable
private fun <T> Picker(title: String, value: T, items: List<T>, label: (T) -> String, onChange: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Box {
            TextButton(onClick = { expanded = true }) {
                Text(label(value), fontSize = 18.sp)
                Icon(Icons.Outlined.KeyboardArrowDown, null)
            }
            DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                items.forEach { item ->
                    DropdownMenuItem(text = { Text(label(item)) }, onClick = {
                        expanded = false
                        onChange(item)
                    })
                }
            }
        }
    }
}

@Composable
fun ConverterScreen(s: CalcUiState, vm: CalcViewModel) {
    val cat = s.converterCategory
    val from = s.converterFromUnit
    val to = s.converterToUnit
    val units = remember(cat) { UnitConverter.getUnits(cat) }
    val value = remember(cat, from, to, s.converterInput) { UnitConverter.convert(s.converterInput, cat, from, to).replace('.', ',') }
    val unitLabel: (UnitItem) -> String = { it.name + " (" + it.shortName + ")" }
    Form {
        Picker("Категория", cat, ConverterCategory.entries, { it.title }, vm::selectConverterCategory)
        Panel {
            Picker("Из", from, units, unitLabel) { vm.setConverterUnits(it, to) }
            NumberField(s.converterInput, "Значение (" + from.shortName + ")", Modifier.fillMaxWidth(), 32, vm::setConverterInput)
        }
        FilledIconButton(onClick = vm::swapConverterUnits, modifier = Modifier.align(Alignment.CenterHorizontally).size(52.dp)) {
            Icon(Icons.Outlined.SwapVert, "Поменять единицы местами")
        }
        Panel(answer = true) {
            Picker("В", to, units, unitLabel) { vm.setConverterUnits(from, it) }
            if (value.isBlank() || value == "Ошибка") ErrorText("Введите корректное число")
            else ResultText(value + " " + to.shortName)
        }
        val rate = remember(cat, from, to) { UnitConverter.convert("1", cat, from, to).replace('.', ',') }
        Text("1 ${from.shortName} = $rate ${to.shortName}", Modifier.align(Alignment.CenterHorizontally))
    }
}
