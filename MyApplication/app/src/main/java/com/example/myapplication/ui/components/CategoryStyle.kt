package com.example.myapplication.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Foundation
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.automirrored.filled.ViewQuilt
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Deck
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Carpenter
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Vibration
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

/** Estilo por categoría de normativa o herramienta (estructural, sísmico, térmico, fuego, acústico, durabilidad). */
fun normativaStyle(categoria: String): CategoryStyle = when {
    categoria.contains("Sísmico", ignoreCase = true) -> CategoryStyle(Color(0xFF7A5C99), Icons.Default.Vibration)
    categoria.contains("Estructural", ignoreCase = true) -> CategoryStyle(Color(0xFF8D5524), Icons.Default.Architecture)
    categoria.contains("Térmico", ignoreCase = true) -> CategoryStyle(Color(0xFF2E7D32), Icons.Default.Thermostat)
    categoria.contains("Incendio", ignoreCase = true) || categoria.contains("Fuego", ignoreCase = true) ->
        CategoryStyle(Color(0xFFC62828), Icons.Default.LocalFireDepartment)
    categoria.contains("Acústico", ignoreCase = true) -> CategoryStyle(Color(0xFF1565C0), Icons.Default.GraphicEq)
    categoria.contains("Durabilidad", ignoreCase = true) -> CategoryStyle(Color(0xFF3E7C87), Icons.Default.Shield)
    else -> CategoryStyle(Color(0xFF6D5D55), Icons.Default.Category)
}

/** Estilo por categoría de mueble o proyecto. */
fun muebleStyle(categoria: String): CategoryStyle = when {
    categoria.contains("Almacenamiento", ignoreCase = true) -> CategoryStyle(Color(0xFF8D5524), Icons.Default.Inventory2)
    categoria.contains("Interior", ignoreCase = true) -> CategoryStyle(Color(0xFF3E7C87), Icons.Default.Chair)
    categoria.contains("Exterior", ignoreCase = true) -> CategoryStyle(Color(0xFF3B6E3F), Icons.Default.Deck)
    else -> CategoryStyle(Color(0xFF6D5D55), Icons.Default.Carpenter)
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
