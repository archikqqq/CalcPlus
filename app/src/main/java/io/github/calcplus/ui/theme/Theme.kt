package io.github.calcplus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import io.github.calcplus.model.ThemeMode

@Composable
fun CalcPlusTheme(themeMode: ThemeMode, useDynamicColor: Boolean, palette: Int, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        else -> true
    }
    val amoled = themeMode == ThemeMode.AMOLED
    val colors = remember(context, dark, amoled, useDynamicColor, palette) {
        val p = palettes.getOrElse(palette) { palettes.first() }
        val scheme = when {
            useDynamicColor -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            dark -> darkColorScheme(
                primary = p.tint, onPrimary = p.ink,
                secondaryContainer = lerp(Color(0xff191723), p.base, .47f), onSecondaryContainer = p.pale,
                surface = Color(0xff121116), surfaceContainer = lerp(Color(0xff201e27), p.base, .19f),
                surfaceContainerHigh = Color(0xff29272f), surfaceContainerLowest = Color(0xff211f29),
                onSurface = Color(0xfff6f2fd), onSurfaceVariant = Color(0xffd0c9db),
                tertiaryContainer = Color(0xff6b3828), onTertiaryContainer = Color(0xffffdbcc)
            )
            else -> lightColorScheme(
                primary = p.base, onPrimary = Color.White,
                secondaryContainer = p.tint, onSecondaryContainer = p.ink,
                surface = lerp(Color.White, p.pale, .15f), surfaceContainer = lerp(Color.White, p.pale, .73f),
                surfaceContainerHigh = lerp(Color(0xfff7f6fb), p.pale, .55f), surfaceContainerLowest = Color.White,
                onSurface = Color(0xff201d2b), onSurfaceVariant = Color(0xff625b72),
                tertiaryContainer = Color(0xffffdbcc), onTertiaryContainer = Color(0xff6b2f18)
            )
        }
        if (amoled) scheme.copy(surface = Color.Black, surfaceContainer = Color.Black,
            surfaceContainerHigh = Color(0xff1e1e21), surfaceContainerLowest = Color(0xff161518)) else scheme
    }
    MaterialTheme(
        colorScheme = colors, shapes = ExpressiveShapes,
        typography = remember(context) { buildExpressiveTypography(googleSansFlex()) },
        content = content
    )
}
