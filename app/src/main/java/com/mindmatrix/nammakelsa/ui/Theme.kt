package com.mindmatrix.nammakelsa.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Primary = Color(0xFF0F766E)
val PrimaryDark = Color(0xFF115E59)
val Secondary = Color(0xFFF59E0B)
val Background = Color(0xFFFAF8F2)
val Surface = Color(0xFFFFFFFF)
val Success = Color(0xFF16A34A)
val Danger = Color(0xFFDC2626)
val Muted = Color(0xFF64748B)

private val Scheme: ColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    secondary = Secondary,
    onSecondary = Color(0xFF251605),
    background = Background,
    surface = Surface,
    onSurface = Color(0xFF1F2937),
    error = Danger
)

@Composable
fun NammaKelsaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
