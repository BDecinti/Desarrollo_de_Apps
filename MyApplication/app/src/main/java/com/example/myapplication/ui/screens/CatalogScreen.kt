package com.example.myapplication.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.CategoriaItem
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.data.repository.FichaRepository.TODAS
import com.example.myapplication.data.repository.FichaRepository.TODOS
import com.example.myapplication.ui.components.CategoryGroupHeader
import com.example.myapplication.ui.components.EmptyState
import com.example.myapplication.ui.components.FichaCard
import com.example.myapplication.ui.components.Motion
import com.example.myapplication.ui.components.categoryStyle
import com.example.myapplication.ui.components.contarSoluciones
import com.example.myapplication.ui.components.readableAccent
import kotlinx.coroutines.delay

/**
 * Catálogo de soluciones constructivas. La búsqueda y las categorías quedan fijas arriba mientras se
 * recorre la lista, de modo que filtrar nunca obliga a volver al inicio.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CatalogScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchCommit: () -> Unit,
    categorias: List<CategoriaItem>,
    selectedCategoria: String?,
    onCategoriaToggle: (String) -> Unit,
    selectedSistema: String,
    selectedMaterial: String,
    selectedAplicacion: String,
    activeFiltersCount: Int,
    onSistemaRemove: () -> Unit,
    onMaterialRemove: () -> Unit,
    onAplicacionRemove: () -> Unit,
    onOpenFilterDialog: () -> Unit,
    fichas: List<FichaTecnica>,
    totalFichas: Int,
    compareIds: List<String>,
    onCompareToggle: (String) -> Unit,
    onFichaClick: (FichaTecnica) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onResetFilters: () -> Unit,
    onOpenAssistant: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    searchFocusPending: Boolean = false,
    onSearchFocusConsumed: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    // Viniendo desde la búsqueda de Inicio: se enfoca el campo cuando termina la transición
    LaunchedEffect(searchFocusPending) {
        if (searchFocusPending) {
            delay(Motion.TAB_DURATION.toLong())
            listState.scrollToItem(0)
            runCatching { focusRequester.requestFocus() }
            keyboard?.show()
            onSearchFocusConsumed()
        }
    }

    // La cabecera fija proyecta sombra solo cuando hay contenido pasando por debajo
    val isScrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val headerElevation by animateDpAsState(if (isScrolled) 3.dp else 0.dp, label = "StickyElevation")

    val grupos = remember(fichas, categorias) { agruparPorCategoria(fichas, categorias) }

    val avanzados = buildList {
        if (selectedSistema != TODOS) add("Sistema: $selectedSistema" to onSistemaRemove)
        if (selectedMaterial != TODOS) add("Material: $selectedMaterial" to onMaterialRemove)
        if (selectedAplicacion != TODAS) add("Uso: $selectedAplicacion" to onAplicacionRemove)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Box(Modifier.padding(horizontal = 16.dp)) {
                ScreenHeader(
                    title = "Catálogo",
                    subtitle = "${fichas.size} de $totalFichas soluciones constructivas"
                ) {
                    FilledTonalIconButton(onClick = onOpenAssistant, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Abrir asistente de recomendación")
                    }
                }
            }
        }

        // --- Búsqueda + categorías: fijas al hacer scroll ---
        stickyHeader(key = "search") {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shadowElevation = headerElevation,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("CLT, F-60, entrepiso…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                onSearchCommit()
                                focusManager.clearFocus()
                            }),
                            modifier = Modifier.weight(1f).focusRequester(focusRequester),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                        BadgedBox(badge = {
                            val count = avanzados.size
                            if (count > 0) Badge { Text("$count") }
                        }) {
                            FilledTonalIconButton(onClick = onOpenFilterDialog, modifier = Modifier.size(56.dp)) {
                                Icon(Icons.Default.Tune, contentDescription = "Filtros avanzados")
                            }
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "chip-todas") {
                            FilterChip(
                                selected = selectedCategoria == null,
                                onClick = { selectedCategoria?.let(onCategoriaToggle) },
                                label = { Text("Todas · $totalFichas") },
                                leadingIcon = {
                                    Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                shape = RoundedCornerShape(50)
                            )
                        }
                        items(categorias, key = { it.id }) { cat ->
                            val style = categoryStyle(cat.nombre)
                            FilterChip(
                                selected = selectedCategoria == cat.nombre,
                                onClick = { onCategoriaToggle(cat.nombre) },
                                label = { Text("${cat.nombre} · ${cat.cantidadFichas}") },
                                leadingIcon = {
                                    Icon(style.icon, contentDescription = null, tint = readableAccent(style.color), modifier = Modifier.size(18.dp))
                                },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }
                }
            }
        }

        // --- Filtros avanzados activos ---
        if (avanzados.isNotEmpty()) {
            item(key = "active-filters") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(avanzados) { (label, onRemove) ->
                        InputChip(
                            selected = true,
                            onClick = onRemove,
                            label = { Text(label) },
                            trailingIcon = { Icon(Icons.Default.Clear, contentDescription = "Quitar filtro", modifier = Modifier.size(16.dp)) }
                        )
                    }
                    item { TextButton(onClick = onResetFilters) { Text("Limpiar todo") } }
                }
            }
        }

        if (fichas.size > 1) {
            // La línea siempre está presente (solo cambia su texto) para que la lista no salte al comparar
            item(key = "tip") {
                Text(
                    if (compareIds.isEmpty()) "Consejo: usa el ícono ⇄ de cada tarjeta para comparar hasta 3 soluciones."
                    else "${compareIds.size} de 3 fichas elegidas para comparar.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // --- Resultados ---
        if (fichas.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    icon = Icons.Default.SearchOff,
                    title = "No encontramos soluciones",
                    message = "Prueba con otra palabra o quita algún filtro."
                ) {
                    OutlinedButton(onClick = onResetFilters) { Text("Limpiar filtros") }
                    Button(onClick = onOpenAssistant) { Text("Usar asistente") }
                }
            }
        } else {
            // Las soluciones se muestran por bloques de categoría para que la lista se lea de un vistazo
            grupos.forEachIndexed { index, (cat, lista) ->
                item(key = "group-${cat.id}") {
                    val style = categoryStyle(cat.nombre)
                    CategoryGroupHeader(
                        icon = style.icon,
                        title = cat.nombre,
                        subtitle = cat.descripcion.ifBlank { null },
                        countLabel = contarSoluciones(lista.size),
                        accent = style.color,
                        modifier = Modifier
                            .animateItem()
                            .padding(start = 16.dp, end = 16.dp, top = if (index == 0) 0.dp else 12.dp)
                    )
                }
                items(lista, key = { it.id }) { ficha ->
                    FichaCard(
                        ficha = ficha,
                        onClick = { onFichaClick(ficha) },
                        onFavoriteToggle = { onFavoriteToggle(ficha.id) },
                        isInCompare = ficha.id in compareIds,
                        onCompareToggle = { onCompareToggle(ficha.id) },
                        modifier = Modifier.animateItem().padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

/** Agrupa las fichas por categoría respetando el orden del catálogo; lo que no calce va a "Otras". */
private fun agruparPorCategoria(
    fichas: List<FichaTecnica>,
    categorias: List<CategoriaItem>
): List<Pair<CategoriaItem, List<FichaTecnica>>> {
    val conocidas = categorias.map { it.nombre }.toSet()
    val grupos = categorias.mapNotNull { cat ->
        fichas.filter { it.categoria == cat.nombre }.takeIf { it.isNotEmpty() }?.let { cat to it }
    }
    val otras = fichas.filter { it.categoria !in conocidas }
    return if (otras.isEmpty()) grupos
    else grupos + (CategoriaItem("otras", "Otras", "", otras.size) to otras)
}
