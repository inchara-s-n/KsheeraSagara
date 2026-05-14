package com.ksheerasagara.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Primary = Color(0xFF2E7D32)
val Accent = Color(0xFFFFA726)
val Profit = Color(0xFF4CAF50)
val Loss = Color(0xFFF44336)
val Info = Color(0xFF2196F3)

private val Colors = lightColorScheme(
    primary = Primary,
    secondary = Accent,
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    error = Loss
)

@Composable
fun KsheeraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
