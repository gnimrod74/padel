package se.consid.paddla.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF0B6E4F)
private val Lime = Color(0xFFC6F432)
private val Background = Color(0xFFF4F7F2)

private val LightColors = lightColorScheme(
    primary = Green,
    secondary = Lime,
    background = Background,
    surface = Color.White
)

@Composable
fun PaddlaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
