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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.repository.FichaRepository
import com.example.myapplication.ui.components.CategoryGroupHeader
import com.example.myapplication.ui.components.CategoryStyle
import com.example.myapplication.ui.components.normativaStyle
import com.example.myapplication.ui.components.readableAccent

/**
 * Normativa (NCh, OGUC) y herramientas de cálculo, agrupadas por tema.
 * Cada elemento abre su detalle con las fichas del catálogo relacionadas.
 */
@Composable
fun NormativaScreen(
    onNormativaClick: (String) -> Unit,
    onHerramientaClick: (String) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    var selectedSection by rememberSaveable { mutableIntStateOf(0) } // 0: Normativas, 1: Herramientas

    val normasPorTema = remember { FichaRepository.normativas.groupBy { it.categoria } }
    val herramientasPorTipo = remember { FichaRepository.herramientas.groupBy { it.tipo } }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = "Normativa y herramientas",
                subtitle = "Consulta las normas que aplican a cada solución y prueba herramientas de cálculo simuladas."
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) }
                ) { Text("Normativa · ${FichaRepository.normativas.size}") }
                SegmentedButton(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = { Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(18.dp)) }
                ) { Text("Herramientas · ${FichaRepository.herramientas.size}") }
            }
        }

        if (selectedSection == 0) {
            normasPorTema.entries.forEachIndexed { index, (tema, normas) ->
                val style = normativaStyle(tema)
                item(key = "norm-group-$tema") {
                    CategoryGroupHeader(
                        icon = style.icon,
                        title = tema,
                        countLabel = if (normas.size == 1) "1 norma" else "${normas.size} normas",
                        accent = style.color,
                        modifier = Modifier.padding(top = if (index == 0) 4.dp else 12.dp)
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
            }
        } else {
            herramientasPorTipo.entries.forEachIndexed { index, (tipo, herramientas) ->
                val style = normativaStyle(tipo)
                item(key = "tool-group-$tipo") {
                    CategoryGroupHeader(
                        icon = style.icon,
                        title = tipo,
                        countLabel = if (herramientas.size == 1) "1 herramienta" else "${herramientas.size} herramientas",
                        accent = style.color,
                        modifier = Modifier.padding(top = if (index == 0) 4.dp else 12.dp)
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
