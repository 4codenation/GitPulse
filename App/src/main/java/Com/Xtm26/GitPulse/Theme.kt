package Com.Xtm26.GitPulse

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Accent = Color(0xFFC6613F)
private val Ink = Color(0xFF141413)
private val Cream = Color(0xFFFAF9F5)

@Composable
fun AppTheme(Content: @Composable () -> Unit) {
    val Colors = if (isSystemInDarkTheme()) darkColorScheme(primary = Color(0xFFD97757), onPrimary = Color.White, background = Color(0xFF262624), onBackground = Cream, surface = Color(0xFF30302E), onSurface = Cream, secondaryContainer = Color(0xFF4A3A33), onSecondaryContainer = Cream) else lightColorScheme(primary = Accent, onPrimary = Color.White, background = Cream, onBackground = Ink, surface = Color.White, onSurface = Ink, secondaryContainer = Color(0xFFF1DDD3), onSecondaryContainer = Ink)
    MaterialTheme(colorScheme = Colors, content = Content)
}
