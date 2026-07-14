package ui

import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BackgroundDark = Color(0xFF1A1A1E)
val SurfaceDark = Color(0xFF232328)
val AccentPurple = Color(0xFF8B5CF6)
val TextPrimary = Color(0xFFEDEDED)
val TextSecondary = Color(0xFF9A9AA2)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = darkColors(
            background = BackgroundDark,
            surface = SurfaceDark,
            primary = AccentPurple,
            onBackground = TextPrimary,
            onSurface = TextPrimary
        ),
        content = content
    )
}