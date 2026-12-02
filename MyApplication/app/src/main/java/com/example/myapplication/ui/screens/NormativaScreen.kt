package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.repository.FichaRepository
import com.example.myapplication.ui.components.CategoryStyle
import com.example.myapplication.ui.components.HubBackHeader
import com.example.myapplication.ui.components.HubTile
import com.example.myapplication.ui.components.HubTileRow
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.components.normativaStyle
import com.example.myapplication.ui.components.readableAccent

private const val PREFIJO_NORMA = "n:"
private const val PREFIJO_HERRAMIENTA = "h:"

/**
 * Normativa (NCh, OGUC) y herramientas de cálculo.
 * Primero se muestran recuadros por tema; al elegir uno se listan sus normas o herramientas,
 * y cada elemento abre su detalle con las fichas del catálogo relacionadas.
 *
 * [temaSeleccionado] es null en la pantalla de recuadros; si no, lleva el prefijo "n:" (norma) o "h:" (herramienta).
 */
@Composable
fun NormativaScreen(
    onNormativaClick: (String) -> Unit,
    onHerramientaClick: (String) -> Unit,
    temaSeleccionado: String?,
    onTemaSeleccionado: (String?) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val normasPorTema = remember { FichaRepository.normativas.groupBy { it.categoria } }
    val herramientasPorTipo = remember { FichaRepository.herramientas.groupBy { it.tipo } }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (temaSeleccionado == null) {
            // ---------- Pantalla de recuadros ----------
            item {
                ScreenHeader(
                    title = "Normativa y herramientas",
                    subtitle = "Elige un tema para ver las normas que aplican a cada solución y las herramientas de cálculo."
                )
            }

            item {
                SectionHeader(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = "Normas por tema",
                    subtitle = "${FichaRepository.normativas.size} normas en ${normasPorTema.size} temas"
                )
            }
            val tilesNormas = normasPorTema.map { (tema, normas) ->
                val style = normativaStyle(tema)
                HubTile(
                    key = PREFIJO_NORMA + tema,
                    icon = style.icon,
                    title = tema,
                    subtitle = normas.joinToString(" · ") { it.codigo },
                    countLabel = if (normas.size == 1) "1 norma" else "${normas.size} normas",
                    accent = style.color,
                    onClick = { onTemaSeleccionado(PREFIJO_NORMA + tema) }
                )
            }
            tilesNormas.chunked(2).forEach { fila ->
                item(key = "hub-${fila.first().key}") { HubTileRow(fila) }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                    icon = Icons.Default.Build,
                    title = "Herramientas de cálculo",
                    subtitle = "${FichaRepository.herramientas.size} herramientas simuladas"
                )
            }
            val tilesHerramientas = herramientasPorTipo.map { (tipo, herramientas) ->
                val style = normativaStyle(tipo)
                HubTile(
                    key = PREFIJO_HERRAMIENTA + tipo,
                    icon = style.icon,
                    title = tipo,
                    subtitle = herramientas.joinToString(" · ") { it.nombre },
                    countLabel = if (herramientas.size == 1) "1 herramienta" else "${herramientas.size} herramientas",
                    accent = style.color,
                    onClick = { onTemaSeleccionado(PREFIJO_HERRAMIENTA + tipo) }
                )
            }
            tilesHerramientas.chunked(2).forEach { fila ->
                item(key = "hub-${fila.first().key}") { HubTileRow(fila) }
            }
        } else {
            // ---------- Lista del tema elegido ----------
            val esNorma = temaSeleccionado.startsWith(PREFIJO_NORMA)
            val nombre = temaSeleccionado.removePrefix(PREFIJO_NORMA).removePrefix(PREFIJO_HERRAMIENTA)
            val style = normativaStyle(nombre)

            if (esNorma) {
                val normas = normasPorTema[nombre].orEmpty()
                item {
                    HubBackHeader(
                        title = nombre,
                        subtitle = if (normas.size == 1) "1 norma" else "${normas.size} normas",
                        onBack = { onTemaSeleccionado(null) },
                        modifier = Modifier.offset(x = (-8).dp)
                    )
                }
                items(normas, key = { it.id }) { norm ->
                    ResourceCard(
                        style = style,
                        title = norm.codigo,
                        subtitle = norm.titulo,
                        footer = "${FichaRepository.fichasConNormativa(norm.id).size} soluciones la aplican",
                        onClick = { onNormativaClick(norm.id) }
                    )
                }
            } else {
                val herramientas = herramientasPorTipo[nombre].orEmpty()
                item {
                    HubBackHeader(
                        title = nombre,
                        subtitle = if (herramientas.size == 1) "1 herramienta" else "${herramientas.size} herramientas",
                        onBack = { onTemaSeleccionado(null) },
                        modifier = Modifier.offset(x = (-8).dp)
                    )
                }
                items(herramientas, key = { it.id }) { herr ->
                    ResourceCard(
                        style = style,
                        title = herr.nombre,
                        subtitle = herr.descripcion,
                        footer = "Simulación interactiva · ${FichaRepository.fichasConHerramienta(herr.id).size} fichas relacionadas",
                        onClick = { onHerramientaClick(herr.id) }
                    )
                }
            }
        }
    }
}

/** Tarjeta de norma o herramienta: ícono del tema, título, descripción y un dato de uso en una píldora. */
@Composable
private fun ResourceCard(
    style: CategoryStyle,
    title: String,
    subtitle: String,
    footer: String,
    onClick: () -> Unit
) {
    val accent = readableAccent(style.color)
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = style.color.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
                Icon(style.icon, contentDescription = null, tint = accent, modifier = Modifier.padding(11.dp).size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(color = style.color.copy(alpha = 0.10f), shape = RoundedCornerShape(50)) {
                    Text(
                        footer,
                        style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Medium),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Encabezado común de las pestañas secundarias (Catálogo, Muebles, Normativa, Favoritos). */
@Composable
fun ScreenHeader(title: String, subtitle: String, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing?.invoke()
    }
}
