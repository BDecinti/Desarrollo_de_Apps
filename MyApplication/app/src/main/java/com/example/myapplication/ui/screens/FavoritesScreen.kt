package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.ui.components.EmptyState
import com.example.myapplication.ui.components.FichaCard

/**
 * Fichas guardadas por el usuario (persistidas localmente).
 * No depende de la búsqueda ni de los filtros del catálogo.
 */
@Composable
fun FavoritesScreen(
    favoriteFichas: List<FichaTecnica>,
    compareIds: List<String>,
    onCompareToggle: (String) -> Unit,
    onFichaClick: (FichaTecnica) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onExploreClick: () -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            ScreenHeader(
                title = "Favoritos",
                subtitle = if (favoriteFichas.isEmpty()) "Guarda fichas para tenerlas a mano"
                else "${favoriteFichas.size} soluciones guardadas en este dispositivo"
            )
        }

        if (favoriteFichas.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    icon = Icons.Default.FavoriteBorder,
                    title = "Aún no tienes fichas guardadas",
                    message = "Toca el corazón de cualquier ficha para guardarla aquí."
                ) {
                    Button(onClick = onExploreClick) { Text("Explorar catálogo") }
                }
            }
        } else {
            items(favoriteFichas, key = { it.id }) { ficha ->
                FichaCard(
                    ficha = ficha,
                    onClick = { onFichaClick(ficha) },
                    onFavoriteToggle = { onFavoriteToggle(ficha.id) },
                    isInCompare = ficha.id in compareIds,
                    onCompareToggle = { onCompareToggle(ficha.id) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}
