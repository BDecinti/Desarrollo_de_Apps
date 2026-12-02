package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Encabezado de un grupo (categoría) dentro de una lista: ícono de color, nombre, descripción corta
 * y un contador. Se usa en Catálogo, Muebles y Normativa para que las listas largas se lean por bloques.
 */
@Composable
fun CategoryGroupHeader(
    icon: ImageVector,
    title: String,
    countLabel: String,
    accent: Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val readable = readableAccent(accent)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(color = accent.copy(alpha = 0.16f), shape = RoundedCornerShape(12.dp)) {
            Icon(icon, contentDescription = null, tint = readable, modifier = Modifier.padding(9.dp).size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Surface(color = accent.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
            Text(
                countLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = readable),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                maxLines = 1
            )
        }
    }
}

/** "1 solución" / "5 soluciones". */
fun contarSoluciones(n: Int): String = if (n == 1) "1 solución" else "$n soluciones"
