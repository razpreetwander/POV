package world.xsupreme.pov.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PovDarkScheme = darkColorScheme(
    primary = PovColors.Indigo,
    secondary = PovColors.Blue,
    tertiary = PovColors.Hot,
    background = PovColors.Bg,
    surface = PovColors.Bg2,
    onPrimary = PovColors.Ink,
    onSecondary = PovColors.Ink,
    onBackground = PovColors.Ink,
    onSurface = PovColors.Ink
)

@Composable
fun PovTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PovDarkScheme,
        typography = PovTypography,
        content = content
    )
}
