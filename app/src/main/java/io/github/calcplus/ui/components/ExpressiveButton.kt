package io.github.calcplus.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.calcplus.model.HapticStrength

enum class CalcButtonRole { DIGIT, OPERATOR, CLEAR, EQUALS, FUNCTION, MEMORY, UNIT }

@Composable
fun ExpressiveCalcButton(
    label: String,
    role: CalcButtonRole,
    strength: HapticStrength,
    modifier: Modifier,
    compact: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    LaunchedEffect(pressed) {
        if (pressed) HapticHelper.perform(context, haptic, when (role) {
            CalcButtonRole.EQUALS -> CalcHapticType.EQUALS
            CalcButtonRole.DIGIT -> CalcHapticType.DIGIT
            else -> CalcHapticType.OPERATOR
        }, strength)
    }
    val progress by animateFloatAsState(if (pressed) 1f else 0f, spring(.74f, 600f), label = "press")
    val c = MaterialTheme.colorScheme
    val (bg, fg) = when (role) {
        CalcButtonRole.DIGIT -> c.surfaceContainerHigh to c.onSurface
        CalcButtonRole.CLEAR -> c.tertiaryContainer to c.onTertiaryContainer
        CalcButtonRole.OPERATOR, CalcButtonRole.UNIT -> c.secondaryContainer to c.onSecondaryContainer
        CalcButtonRole.EQUALS -> c.primary to c.onPrimary
        CalcButtonRole.FUNCTION -> c.surfaceContainer to c.onSurface
        CalcButtonRole.MEMORY -> Color.Transparent to c.primary
    }
    val radius = when (role) {
        CalcButtonRole.DIGIT -> 52f
        CalcButtonRole.FUNCTION, CalcButtonRole.UNIT -> 17f
        else -> 30f
    }
    val size = when {
        role == CalcButtonRole.MEMORY || role == CalcButtonRole.UNIT -> 17
        role == CalcButtonRole.FUNCTION -> 21
        compact -> 28
        label in listOf("AC","( )","%") -> 31
        role == CalcButtonRole.DIGIT -> 36
        else -> 42
    }.sp
    val description = when (label) {
        "AC" -> "Очистить всё"
        "⌫" -> "Удалить символ"
        "( )" -> "Скобки"
        "÷" -> "Разделить"
        "×" -> "Умножить"
        "DEG" -> "Градусы. Переключить на радианы"
        "RAD" -> "Радианы. Переключить на градусы"
        else -> label
    }
    Box(modifier.graphicsLayer {
        scaleX = 1f - .08f * progress
        scaleY = scaleX
    }.clip(RoundedCornerShape((radius + (19f - radius) * progress).dp))
        .background(if (pressed) c.primary else bg)
        .semantics { contentDescription = description }
        .clickable(interactionSource = interactions, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val color = if (pressed) c.onPrimary else fg
        if (label == "⌫") Icon(Icons.AutoMirrored.Outlined.Backspace, null, Modifier.size(30.dp), tint = color)
        else Text(label, color = color, maxLines = 1, fontSize = size, lineHeight = size,
            fontWeight = FontWeight.Medium, style = MaterialTheme.typography.titleLarge)
    }
}
