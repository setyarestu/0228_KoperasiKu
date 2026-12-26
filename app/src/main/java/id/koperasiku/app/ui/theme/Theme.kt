package id.koperasiku.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryGreen = Color(0xFF1B5E20)
val SecondaryGreen = Color(0xFF4CAF50)
val SurfaceBg = Color(0xFFF6F8F6)
val ErrorRed = Color(0xFFC62828)

private val LightColors = lightColorScheme(
    primary = PrimaryGreen,
    secondary = SecondaryGreen,
    background = SurfaceBg,
    surface = Color.White,
    error = ErrorRed
)

@Composable
fun KoperasiKuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
