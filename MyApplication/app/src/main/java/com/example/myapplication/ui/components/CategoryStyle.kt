package com.example.myapplication.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Foundation
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.automirrored.filled.ViewQuilt
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector

/** Color de acento e ícono por categoría: ayuda a reconocer el tipo de solución de un vistazo. */
data class CategoryStyle(val color: Color, val icon: ImageVector)

fun categoryStyle(categoria: String): CategoryStyle = when (categoria) {
    "Estructuras" -> CategoryStyle(Color(0xFF8D5524), Icons.Default.Foundation)
    "Cerramientos" -> CategoryStyle(Color(0xFF6D7F3A), Icons.AutoMirrored.Filled.ViewQuilt)
    "Entrepisos" -> CategoryStyle(Color(0xFF3E7C87), Icons.Default.Layers)
    "Techumbres" -> CategoryStyle(Color(0xFFB0532F), Icons.Default.Roofing)
    "Revestimientos" -> CategoryStyle(Color(0xFF7A5C99), Icons.Default.Wallpaper)
    else -> CategoryStyle(Color(0xFF6D5D55), Icons.Default.Category)
}

/**
 * Los acentos de categoría y desempeño son tonos medios: sobre fondos oscuros se aclaran
 * para mantener el contraste del texto y los íconos.
 */
@Composable
@ReadOnlyComposable
fun readableAccent(color: Color): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) lerp(color, Color.White, 0.4f) else color

/** Colores semánticos de desempeño, compartidos por tarjetas, detalle y comparador. */
object PerformanceColors {
    val fuego = Color(0xFFC62828)
    val termico = Color(0xFF2E7D32)
    val acustico = Color(0xFF1565C0)
}
