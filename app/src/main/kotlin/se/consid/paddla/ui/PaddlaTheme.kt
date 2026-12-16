package se.consid.paddla.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF0B6E4F)
private val Lime = Color(0xFFC6F432)
private val Background = Color(0xFFF4F7F2)
private val Text = Color(0xFF17231D)
private val Muted = Color(0xFF66756C)
private val Line = Color(0xFFDDE5DF)
private val Tint = Color(0xFFEEF3EF)
private val Danger = Color(0xFFB3261E)

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    secondary = Lime,
    background = Background,
    onBackground = Text,
    surface = Color.White,
    onSurface = Text,
    surfaceVariant = Tint,
    onSurfaceVariant = Muted,
    outline = Line,
    outlineVariant = Line,
    error = Danger
)

@Composable
fun PaddlaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
