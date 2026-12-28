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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(s: CalcUiState, vm: CalcViewModel, dismiss: () -> Unit) {
    var key by remember(s.apiKey) { mutableStateOf(s.apiKey) }
    var model by remember(s.geminiModelId) { mutableStateOf(s.geminiModelId) }
    val uri = LocalUriHandler.current
    val c = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = dismiss, containerColor = c.surface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Настройки", style = MaterialTheme.typography.titleLarge)
            Heading("Тема")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.AMOLED, ThemeMode.SYSTEM).forEach { theme ->
                    FilterChip(selected = s.themeMode == theme, onClick = { vm.setThemeMode(theme) },
                        label = { Text(theme.title) }, shape = RoundedCornerShape(16.dp))
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Цвета Monet", Modifier.weight(1f))
                Switch(s.useDynamicColor, vm::setDynamicColor)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                palettes.forEachIndexed { index, p ->
                    val selected = !s.useDynamicColor && s.palette == index
                    IconButton(onClick = { vm.setPalette(index) }) {
                        Box(Modifier.size(44.dp).border(2.dp, if (selected) c.primary else Color.Transparent, CircleShape)
                            .padding(4.dp).clip(CircleShape).background(p.tint)
                            .semantics { contentDescription = p.name + if (selected) ", выбрано" else "" },
                            contentAlignment = Alignment.Center) {
                            Box(Modifier.fillMaxWidth().fillMaxHeight(.5f).align(Alignment.TopCenter).background(p.base))
                            if (selected) Icon(Icons.Outlined.Check, null, tint = Color.White)
                        }
                    }
                }
            }
            Heading("Виброотклик")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HapticStrength.entries.forEach { strength ->
                    FilterChip(s.hapticStrength == strength, { vm.setHapticStrength(strength) }, { Text(strength.title) })
                }
            }
            Heading("Gemini")
            OutlinedTextField(model, { model = it }, Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("ID модели") }, placeholder = { Text("Например, gemini-2.5-flash-lite") })
            OutlinedTextField(key, { key = it }, Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(), label = { Text("API-ключ") })
            TextButton(onClick = { runCatching { uri.openUri("https://aistudio.google.com/apikey") } }) {
                Text("Получить ключ в Google AI Studio")
            }
            s.settingsError?.let { ErrorText(it) }
            Button(onClick = { vm.saveAiSettings(key, model) }, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                Text("Готово")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
