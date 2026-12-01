package com.example.myapplication.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.data.models.HerramientaCalculo
import com.example.myapplication.data.models.NormativaItem
import com.example.myapplication.ui.components.FavoriteButton
import com.example.myapplication.ui.components.PerformanceColors
import com.example.myapplication.ui.components.categoryStyle
import com.example.myapplication.ui.components.readableAccent
import com.example.myapplication.ui.components.resumenAcustico
import com.example.myapplication.ui.components.resumenFuego
import com.example.myapplication.ui.components.resumenTermico
import com.example.myapplication.ui.viewmodel.TipoFiltro

/**
 * Detalle de una ficha técnica.
 * Además de los antecedentes técnicos, permite navegar de forma transversal hacia
 * normativa, herramientas y soluciones relacionadas, y filtrar el catálogo desde sus atributos.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    ficha: FichaTecnica,
    normativas: List<NormativaItem>,
    herramientas: List<HerramientaCalculo>,
    relacionadas: List<FichaTecnica>,
    isInCompare: Boolean,
    canGoBackToFicha: Boolean,
    onBackClick: () -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onCompareToggle: (String) -> Unit,
    onNormativaClick: (String) -> Unit,
    onHerramientaClick: (String) -> Unit,
    onRelatedClick: (String) -> Unit,
    onQuickFilter: (TipoFiltro, String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val style = categoryStyle(ficha.categoria)
    var showDocument by remember { mutableStateOf(false) }

    if (showDocument) {
        DocumentoSimuladoDialog(ficha = ficha, onDismiss = { showDocument = false })
    }

    // La barra superior grande colapsa al hacer scroll y deja el título en una sola línea
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val collapsed = scrollBehavior.state.collapsedFraction > 0.5f

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = ficha.titulo,
                        maxLines = if (collapsed) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (canGoBackToFicha) "Volver a la ficha anterior" else "Volver"
                        )
                    }
                },
                actions = {
                    // Recurso nativo: Intent de compartir (ACTION_SEND)
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, textoCompartir(ficha, normativas))
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Compartir ficha ${ficha.codigo}"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir ficha")
                    }

                    // FavoriteButton ya entrega el háptico suave al marcar/desmarcar
                    FavoriteButton(
                        isFavorite = ficha.esFavorito,
                        onClick = { onFavoriteToggle(ficha.id) },
                        inactiveTint = Color.White
                    )
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = style.color,
                    scrolledContainerColor = style.color,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // --- 1. FRANJA DE CATEGORÍA: continúa el color de la barra superior ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(style.color, style.color.copy(alpha = 0.85f))),
                        RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
                    .padding(start = 16.dp, end = 16.dp, bottom = 20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(style.icon, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${ficha.categoria.uppercase()} · ${ficha.codigo}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    // Chips que filtran el catálogo por ese atributo
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeaderFilterChip(ficha.sistemaConstructivo) { onQuickFilter(TipoFiltro.SISTEMA, ficha.sistemaConstructivo) }
                        HeaderFilterChip(ficha.material) { onQuickFilter(TipoFiltro.MATERIAL, ficha.material) }
                        HeaderFilterChip(ficha.aplicacion) { onQuickFilter(TipoFiltro.APLICACION, ficha.aplicacion) }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Toca un atributo para ver todas las fichas que lo comparten",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // --- 2. DESEMPEÑO ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile("Fuego", resumenFuego(ficha.resistenciaFuego), Icons.Default.LocalFireDepartment, PerformanceColors.fuego, Modifier.weight(1f))
                    MetricTile("Térmico", resumenTermico(ficha.aislacionTermica), Icons.Default.Thermostat, PerformanceColors.termico, Modifier.weight(1f))
                    MetricTile("Acústico", resumenAcustico(ficha.aislacionAcustica), Icons.AutoMirrored.Filled.VolumeUp, PerformanceColors.acustico, Modifier.weight(1f))
                }

                // --- 3. DESCRIPCIÓN Y DATOS TÉCNICOS ---
                SectionCard(title = "Descripción", icon = Icons.Default.Info) {
                    Text(ficha.descripcion, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(Modifier.height(8.dp))
                    DataRow("Aplicación", ficha.aplicacion)
                    DataRow("Resistencia al fuego", ficha.resistenciaFuego)
                    DataRow("Aislación térmica", ficha.aislacionTermica)
                    DataRow("Aislación acústica", ficha.aislacionAcustica)
                }

                SectionCard(title = "Dimensiones y escuadría", icon = Icons.Default.SquareFoot) {
                    Text(ficha.dimensionesEstandard, style = MaterialTheme.typography.bodyMedium)
                }

                // --- 4. NORMATIVA RELACIONADA (navegable) ---
                SectionCard(title = "Normativa asociada", icon = Icons.Default.Gavel) {
                    if (normativas.isEmpty()) {
                        Text("Sin normativa asociada en la muestra.", style = MaterialTheme.typography.bodySmall)
                    }
                    normativas.forEach { norma ->
                        LinkRow(
                            title = norma.codigo,
                            subtitle = norma.titulo,
                            onClick = { onNormativaClick(norma.id) }
                        )
                    }
                }

                // --- 5. HERRAMIENTAS RELACIONADAS ---
                if (herramientas.isNotEmpty()) {
                    SectionCard(title = "Herramientas de cálculo", icon = Icons.Default.Build) {
                        herramientas.forEach { herr ->
                            LinkRow(
                                title = herr.nombre,
                                subtitle = herr.tipo + " · simulación",
                                onClick = { onHerramientaClick(herr.id) }
                            )
                        }
                    }
                }

                // --- 6. SOLUCIONES RELACIONADAS ---
                if (relacionadas.isNotEmpty()) {
                    Text("Soluciones relacionadas", style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(relacionadas, key = { it.id }) { rel ->
                            RelatedFichaCard(rel, onClick = { onRelatedClick(rel.id) })
                        }
                    }
                }

                // --- 7. ACCIONES ---
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCompareToggle(ficha.id)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(
                            if (isInCompare) Icons.Default.Check else Icons.AutoMirrored.Filled.CompareArrows,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isInCompare) "En comparador" else "Comparar")
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showDocument = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ver ficha PDF")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

private fun textoCompartir(ficha: FichaTecnica, normativas: List<NormativaItem>): String =
    "Ficha técnica Diseña Madera\n" +
        "${ficha.codigo} · ${ficha.titulo}\n" +
        "Sistema: ${ficha.sistemaConstructivo} | Material: ${ficha.material}\n" +
        "Fuego: ${ficha.resistenciaFuego}\n" +
        "Térmico: ${ficha.aislacionTermica}\n" +
        "Acústico: ${ficha.aislacionAcustica}\n" +
        (if (normativas.isNotEmpty()) "Normativa: ${normativas.joinToString { it.codigo }}\n" else "") +
        "\nConsultado desde la app Diseña Madera (MVP académico, datos de prueba)."

@Composable
private fun HeaderFilterChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.18f),
        contentColor = Color.White
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun MetricTile(label: String, value: String, icon: ImageVector, baseColor: Color, modifier: Modifier) {
    val color = readableAccent(baseColor)
    Surface(
        color = color.copy(alpha = 0.10f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium.copy(color = color, fontWeight = FontWeight.Bold), maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionCard(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 0.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun DataRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(130.dp)
        )
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), modifier = Modifier.weight(1f))
    }
}

@Composable
private fun LinkRow(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = "Abrir", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RelatedFichaCard(ficha: FichaTecnica, onClick: () -> Unit) {
    val base = categoryStyle(ficha.categoria)
    val style = base.copy(color = readableAccent(base.color))
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.width(200.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(style.icon, contentDescription = null, tint = style.color, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(ficha.codigo, style = MaterialTheme.typography.labelMedium.copy(color = style.color, fontWeight = FontWeight.Bold))
            }
            Spacer(Modifier.height(6.dp))
            Text(ficha.titulo, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Text(
                "${resumenFuego(ficha.resistenciaFuego)} · ${resumenTermico(ficha.aislacionTermica)} · ${resumenAcustico(ficha.aislacionAcustica)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Vista previa simulada del PDF de la ficha (el MVP no descarga documentos reales). */
@Composable
private fun DocumentoSimuladoDialog(ficha: FichaTecnica, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Description, contentDescription = null) },
        title = { Text(ficha.documentoPdfNombre, style = MaterialTheme.typography.titleSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("FICHA TÉCNICA · ${ficha.codigo}", style = MaterialTheme.typography.labelMedium)
                        Text(ficha.titulo, style = MaterialTheme.typography.titleSmall)
                        Text("Sistema: ${ficha.sistemaConstructivo}", style = MaterialTheme.typography.bodySmall)
                        Text("Material: ${ficha.material}", style = MaterialTheme.typography.bodySmall)
                        Text("Dimensiones: ${ficha.dimensionesEstandard}", style = MaterialTheme.typography.bodySmall)
                        Text("Normas: ${ficha.normativaRelacionada.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text(
                    "Documento de prueba: en el MVP la descarga real se representa con esta vista previa.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}
