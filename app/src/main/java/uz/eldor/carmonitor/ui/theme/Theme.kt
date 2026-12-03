package uz.eldor.carmonitor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppColors {
    val Black = Color(0xFF0B0B0C)
    val DarkGray = Color(0xFF1A1B1E)
    val MidGray = Color(0xFF2A2C30)
    val White = Color(0xFFFFFFFF)
    val Green = Color(0xFF2ECC71)
    val Warning = Color(0xFFF1C40F)
    val Error = Color(0xFFE74C3C)
}

private val DarkScheme = darkColorScheme(
    primary = AppColors.Green,
    onPrimary = AppColors.Black,
    secondary = AppColors.Warning,
    tertiary = AppColors.Warning,
    error = AppColors.Error,
    background = AppColors.Black,
    onBackground = AppColors.White,
    surface = AppColors.DarkGray,
    onSurface = AppColors.White,
    surfaceVariant = AppColors.MidGray,
    onSurfaceVariant = Color(0xFFB8BBC2),
)

/** Dark mode — asosiy dizayn. */
@Composable
fun CarMonitorTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, content = content)
}
