package com.example.myapplication.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.ConstruccionBasica
import com.example.myapplication.data.models.RecomendacionMadera
import com.example.myapplication.data.repository.FichaRepository
import com.example.myapplication.domain.climate.ClimateZone
import com.example.myapplication.ui.components.CategoryGroupHeader
import com.example.myapplication.ui.components.ClimateZoneCard
import com.example.myapplication.ui.components.EmptyState
import com.example.myapplication.ui.components.muebleStyle
import com.example.myapplication.ui.components.readableAccent
import com.example.myapplication.ui.viewmodel.WeatherState

private const val TODAS = "Todas"
private const val TODOS = "Todos"

/**
 * Pantalla de Guía de Muebles y Construcciones Básicas.
 * Los proyectos se muestran agrupados por tipo de mueble y se pueden afinar por clima y utilidad de la madera.
 */
@Composable
fun ConstruccionesBasicasScreen(
    climateZone: ClimateZone?,
    weather: WeatherState,
    onLocationDetected: (latitude: Double, longitude: Double) -> Boolean,
    scrollState: ScrollState = rememberScrollState()
) {
    // rememberSaveable: los filtros se conservan al cambiar de pestaña y volver
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(TODAS) }
    var selectedClimaFilter by rememberSaveable { mutableStateOf(TODOS) }
    var selectedUtilidadFilter by rememberSaveable { mutableStateOf(TODAS) }
    var showWoodFilters by rememberSaveable { mutableStateOf(false) }

    val todos = FichaRepository.construccionesBasicas
    // Las categorías salen de los datos: nunca hay un filtro sin resultados
    val categories = remember(todos) { todos.map { it.categoria }.distinct() }
    val climas = remember { listOf(TODOS, "Cálido y Seco", "Húmedo y Exterior", "Interior y Templado") }
    val utilidades = remember { listOf(TODAS, "Estética y Elegancia", "Funcional y Económico", "Alta Resistencia") }

    val filtered = remember(searchQuery, selectedCategory, selectedClimaFilter, selectedUtilidadFilter) {
        todos.filter { item ->
            val matchesCategory = selectedCategory == TODAS || item.categoria.equals(selectedCategory, ignoreCase = true)

            val matchesQuery = if (searchQuery.isBlank()) true else {
                val q = searchQuery.trim().lowercase()
                item.titulo.lowercase().contains(q) ||
                    item.descripcion.lowercase().contains(q) ||
                    item.categoria.lowercase().contains(q) ||
                    item.recomendacionesMadera.any { rec ->
                        rec.nombreMadera.lowercase().contains(q) ||
                            rec.porqueRecomendada.lowercase().contains(q)
                    }
            }

            val hasMatchingWood = item.recomendacionesMadera.any { rec ->
                val matchesClima = selectedClimaFilter == TODOS ||
                    rec.categoriaClima.equals(selectedClimaFilter, ignoreCase = true)
                val matchesUtilidad = selectedUtilidadFilter == TODAS ||
                    rec.categoriaUtilidad.equals(selectedUtilidadFilter, ignoreCase = true)
                matchesClima && matchesUtilidad
            }

            matchesCategory && matchesQuery && hasMatchingWood
        }
    }
    val grupos = remember(filtered) { filtered.groupBy { it.categoria } }

    val activeWoodFilters = listOf(selectedClimaFilter != TODOS, selectedUtilidadFilter != TODAS).count { it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(
            title = "Muebles y proyectos",
            subtitle = "Elige la madera adecuada para cómodas, mesas, closets y pérgolas según el clima y el uso."
        )

        // Zona climática (recurso nativo: ubicación) + clima actual (API externa)
        ClimateZoneCard(
            zone = climateZone,
            weather = weather,
            activeClimateFilter = selectedClimaFilter,
            onLocationDetected = onLocationDetected,
            onApplyZoneFilter = { selectedClimaFilter = it.label }
        )

        // Búsqueda
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Mueble, madera o clima…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        // Tipo de mueble
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 0.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == TODAS,
                    onClick = { selectedCategory = TODAS },
                    label = { Text("Todos · ${todos.size}") },
                    leadingIcon = { Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(50)
                )
            }
            items(categories) { cat ->
                val style = muebleStyle(cat)
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text("$cat · ${todos.count { it.categoria == cat }}") },
                    leadingIcon = {
                        Icon(style.icon, contentDescription = null, tint = readableAccent(style.color), modifier = Modifier.size(18.dp))
                    },
                    shape = RoundedCornerShape(50)
                )
            }
        }

        // Afinar por madera (plegable: ahorra espacio y muestra un resumen de lo activo)
        WoodFiltersCard(
            expanded = showWoodFilters,
            onToggle = { showWoodFilters = !showWoodFilters },
            activeCount = activeWoodFilters,
            summary = when {
                activeWoodFilters == 0 -> "Clima y utilidad de la madera"
                else -> listOfNotNull(
                    selectedClimaFilter.takeIf { it != TODOS },
                    selectedUtilidadFilter.takeIf { it != TODAS }
                ).joinToString(" · ")
            },
            climas = climas,
            utilidades = utilidades,
            selectedClima = selectedClimaFilter,
            selectedUtilidad = selectedUtilidadFilter,
            onClimaSelected = { selectedClimaFilter = it },
            onUtilidadSelected = { selectedUtilidadFilter = it }
        )

        // Resultados agrupados por tipo de mueble
        if (filtered.isEmpty()) {
            EmptyState(
                icon = Icons.Default.SearchOff,
                title = "Sin proyectos para esos filtros",
                message = "Prueba con otra búsqueda o vuelve a mostrar todas las opciones."
            ) {
                OutlinedButton(onClick = {
                    searchQuery = ""
                    selectedCategory = TODAS
                    selectedClimaFilter = TODOS
                    selectedUtilidadFilter = TODAS
                }) { Text("Limpiar filtros") }
            }
        } else {
            grupos.forEach { (categoria, lista) ->
                val style = muebleStyle(categoria)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CategoryGroupHeader(
                        icon = style.icon,
                        title = categoria,
                        countLabel = if (lista.size == 1) "1 proyecto" else "${lista.size} proyectos",
                        accent = style.color
                    )
                    lista.forEach { item ->
                        ConstruccionCard(
                            construccion = item,
                            selectedClimaFilter = selectedClimaFilter,
                            selectedUtilidadFilter = selectedUtilidadFilter
                        )
                    }
                }
            }
        }
    }
}

/** Tarjeta plegable con los filtros de clima y utilidad de la madera. */
@Composable
private fun WoodFiltersCard(
    expanded: Boolean,
    onToggle: () -> Unit,
    activeCount: Int,
    summary: String,
    climas: List<String>,
    utilidades: List<String>,
    selectedClima: String,
    selectedUtilidad: String,
    onClimaSelected: (String) -> Unit,
    onUtilidadSelected: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = if (expanded) "Ocultar filtros de madera" else "Mostrar filtros de madera") { onToggle() }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BadgedBox(badge = { if (activeCount > 0) Badge { Text("$activeCount") } }) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(Modifier.weight(1f)) {
                    Text("Afinar por madera", style = MaterialTheme.typography.titleSmall)
                    Text(
                        summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
            }

            AnimatedVisibility(visible = expanded, enter = expandVertically(), exit = shrinkVertically()) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Por clima o exposición", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(climas) { clima ->
                            FilterChip(
                                selected = selectedClima == clima,
                                onClick = { onClimaSelected(clima) },
                                label = { Text(clima) },
                                leadingIcon = climaIcon(clima)?.let { icon ->
                                    { Icon(icon, null, modifier = Modifier.size(16.dp)) }
                                }
                            )
                        }
                    }
                    Text("Por utilidad de la madera", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(utilidades) { utilidad ->
                            FilterChip(
                                selected = selectedUtilidad == utilidad,
                                onClick = { onUtilidadSelected(utilidad) },
                                label = { Text(utilidad) },
                                leadingIcon = utilidadIcon(utilidad)?.let { icon ->
                                    { Icon(icon, null, modifier = Modifier.size(16.dp)) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun climaIcon(clima: String): ImageVector? = when (clima) {
    "Cálido y Seco" -> Icons.Default.LightMode
    "Húmedo y Exterior" -> Icons.Default.WaterDrop
    "Interior y Templado" -> Icons.Default.Home
    else -> null
}

private fun utilidadIcon(utilidad: String): ImageVector? = when (utilidad) {
    "Estética y Elegancia" -> Icons.Default.Star
    "Funcional y Económico" -> Icons.Default.Build
    "Alta Resistencia" -> Icons.Default.Thermostat
    else -> null
}

/**
 * Tarjeta individual para cada tipo de mueble o proyecto.
 */
@Composable
fun ConstruccionCard(
    construccion: ConstruccionBasica,
    selectedClimaFilter: String,
    selectedUtilidadFilter: String
) {
    var showConsejos by remember { mutableStateOf(false) }
    val style = muebleStyle(construccion.categoria)
    val accent = readableAccent(style.color)

    val filteredMaderas = remember(construccion, selectedClimaFilter, selectedUtilidadFilter) {
        construccion.recomendacionesMadera.filter { rec ->
            val matchesClima = selectedClimaFilter == TODOS ||
                rec.categoriaClima.equals(selectedClimaFilter, ignoreCase = true)
            val matchesUtilidad = selectedUtilidadFilter == TODAS ||
                rec.categoriaUtilidad.equals(selectedUtilidadFilter, ignoreCase = true)
            matchesClima && matchesUtilidad
        }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Título + dificultad
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Surface(color = style.color.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
                    Icon(style.icon, contentDescription = null, tint = accent, modifier = Modifier.padding(11.dp).size(24.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = construccion.titulo,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    DifficultyMeter(construccion.dificultadEjecucion)
                }
            }

            Text(
                text = construccion.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Desplegable de consejos de armado
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showConsejos = !showConsejos }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Consejos de armado (${construccion.consejosConstruccion.size})",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Icon(
                        imageVector = if (showConsejos) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (showConsejos) "Ocultar consejos" else "Mostrar consejos"
                    )
                }
            }

            AnimatedVisibility(visible = showConsejos, enter = expandVertically(), exit = shrinkVertically()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    construccion.consejosConstruccion.forEachIndexed { i, consejo ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                            Surface(color = style.color.copy(alpha = 0.14f), shape = CircleShape) {
                                Text(
                                    "${i + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(text = consejo, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Park, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    text = "Maderas recomendadas",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${filteredMaderas.size}",
                    style = MaterialTheme.typography.labelMedium.copy(color = accent, fontWeight = FontWeight.Bold)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredMaderas.forEach { rec -> RecomendacionMaderaCard(rec) }
            }
        }
    }
}

/** Medidor de dificultad: tres puntos (1 a 3) + etiqueta, con color semántico que funciona en modo oscuro. */
@Composable
private fun DifficultyMeter(dificultad: String) {
    val (level, base) = when (dificultad) {
        "Fácil" -> 1 to Color(0xFF2E7D32)
        "Intermedio" -> 2 to Color(0xFFE65100)
        else -> 3 to Color(0xFFC62828)
    }
    val color = readableAccent(base)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) { i ->
            Box(
                Modifier
                    .size(8.dp)
                    .background(if (i < level) color else color.copy(alpha = 0.25f), CircleShape)
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = "Dificultad $dificultad".lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold)
        )
    }
}

/**
 * Tarjeta para cada madera recomendada dentro de un mueble.
 */
@Composable
fun RecomendacionMaderaCard(rec: RecomendacionMadera) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = rec.nombreMadera,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniPill(
                    text = rec.categoriaClima,
                    icon = climaIcon(rec.categoriaClima) ?: Icons.Default.Home,
                    background = MaterialTheme.colorScheme.primaryContainer,
                    content = MaterialTheme.colorScheme.onPrimaryContainer
                )
                MiniPill(
                    text = rec.categoriaUtilidad,
                    icon = utilidadIcon(rec.categoriaUtilidad) ?: Icons.Default.Thermostat,
                    background = MaterialTheme.colorScheme.secondaryContainer,
                    content = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Text(
                text = rec.porqueRecomendada,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (rec.caracteristicasClave.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rec.caracteristicasClave.forEach { feat ->
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                feat,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Etiqueta informativa pequeña (no interactiva). */
@Composable
private fun MiniPill(text: String, icon: ImageVector, background: Color, content: Color) {
    Surface(color = background, shape = RoundedCornerShape(50)) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(13.dp))
            Text(text, style = MaterialTheme.typography.labelSmall.copy(color = content, fontWeight = FontWeight.Medium), maxLines = 1)
        }
    }
}
