package io.github.calcplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.calcplus.data.GeminiClient
import io.github.calcplus.data.PreferencesRepository
import io.github.calcplus.model.CalcMode
import io.github.calcplus.ui.CalcUiState
import io.github.calcplus.ui.CalcViewModel
import io.github.calcplus.ui.screens.*
import io.github.calcplus.ui.theme.CalcPlusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val factory = remember { CalcViewModel.Factory(PreferencesRepository(applicationContext), GeminiClient()) }
            val vm: CalcViewModel = viewModel(factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            CalcPlusTheme(state.themeMode, state.useDynamicColor, state.palette) {
                CalcPlusMainContent(state, vm)
            }
        }
    }
}

private val CalcMode.icon get() = when (this) {
    CalcMode.BASIC -> Icons.Outlined.Calculate
    CalcMode.SCIENTIFIC -> Icons.Outlined.Functions
    CalcMode.FRACTIONS -> Icons.Outlined.Percent
    CalcMode.CONVERTER -> Icons.Outlined.SwapHoriz
    CalcMode.AI -> Icons.Outlined.AutoAwesome
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalcPlusMainContent(state: CalcUiState, vm: CalcViewModel) {
    var selecting by remember { mutableStateOf(false) }
    val mode = state.currentMode
    val calculator = mode == CalcMode.BASIC || mode == CalcMode.SCIENTIFIC
    val colors = MaterialTheme.colorScheme
    val bar = if (calculator) colors.surfaceContainer else colors.surface
    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.navigationBarsPadding().imePadding()) {
          val wide = maxWidth > maxHeight && maxWidth >= 540.dp
          Column {
            Row(
                Modifier.fillMaxWidth().background(bar).statusBarsPadding().displayCutoutPadding()
                    .padding(horizontal = 12.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { selecting = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurface)) {
                    Icon(mode.icon, null)
                    Spacer(Modifier.width(8.dp))
                    Text(mode.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Icon(Icons.Outlined.KeyboardArrowDown, null)
                }
                if (wide && mode == CalcMode.SCIENTIFIC)
                    Display(state, vm, true, Modifier.weight(1f).height(48.dp), inline = true)
                else Spacer(Modifier.weight(1f))
                if (calculator) {
                    IconButton(onClick = { vm.appendToken("Ans") }) {
                        Icon(Icons.Outlined.History, "Вставить прошлый ответ")
                    }
                }
                IconButton(onClick = { vm.toggleSettings(true) }) {
                    Icon(Icons.Outlined.Settings, "Настройки")
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))) {
                when (mode) {
                    CalcMode.BASIC, CalcMode.SCIENTIFIC -> CalculatorScreen(state, vm, wide)
                    CalcMode.FRACTIONS -> FractionsScreen(state, vm)
                    CalcMode.CONVERTER -> ConverterScreen(state, vm)
                    CalcMode.AI -> AiSolverScreen(state, vm)
                }
            }
        }
      }
    }
    if (selecting) {
        ModalBottomSheet(onDismissRequest = { selecting = false }, containerColor = colors.surface) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Режим", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 16.dp))
                CalcMode.entries.forEach { item ->
                    val selected = mode == item
                    TextButton(
                        onClick = { vm.selectMode(item); selecting = false },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = if (selected) colors.secondaryContainer else Color.Transparent,
                            contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface)
                    ) {
                        Icon(item.icon, null)
                        Spacer(Modifier.width(16.dp))
                        Text(item.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        if (selected) Icon(Icons.Outlined.Check, "Выбран")
                    }
                }
            }
        }
    }
    if (state.isSettingsOpen) SettingsBottomSheet(state, vm) { vm.toggleSettings(false) }
}
