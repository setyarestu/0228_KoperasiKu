package com.example.a0228_koperasiku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B5E20),
    secondary = Color(0xFF4CAF50),
    background = Color(0xFFF6F8F6),
    surface = Color.White,
    error = Color(0xFFC62828)
)

@Composable
fun KoperasiKuTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
