package com.example.myapplication

import android.app.Application
import com.example.myapplication.ui.viewmodel.DisenaMaderaViewModel
import com.example.myapplication.ui.viewmodel.Tabs
import com.example.myapplication.ui.viewmodel.TipoFiltro
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class DisenaMaderaViewModelTest {

    private lateinit var viewModel: DisenaMaderaViewModel

    @Before
    fun setUp() {
        viewModel = DisenaMaderaViewModel(Application(), CoroutineScope(Dispatchers.Unconfined))
    }

    @Test
    fun `initial uiState contains default values`() {
        val state = viewModel.uiState.value
        assertEquals("", state.searchQuery)
        assertNull(state.selectedCategoria)
        assertEquals("Todos", state.selectedSistema)
        assertEquals("Todos", state.selectedMaterial)
        assertEquals("Todas", state.selectedAplicacion)
        assertEquals(0, state.currentTab)
    }

    @Test
    fun `onSearchQueryChanged updates searchQuery state`() {
        viewModel.onSearchQueryChanged("CLT")
        assertEquals("CLT", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun `onCategoriaSelected toggles selection`() {
        viewModel.onCategoriaSelected("Estructuras")
        assertEquals("Estructuras", viewModel.uiState.value.selectedCategoria)

        // Select same category again to deselect
        viewModel.onCategoriaSelected("Estructuras")
        assertNull(viewModel.uiState.value.selectedCategoria)
    }

    @Test
    fun `resetFilters restores initial state`() {
        viewModel.onSearchQueryChanged("Test")
        viewModel.onCategoriaSelected("Cerramientos")
        viewModel.onSistemaSelected("Marco Plataforma")

        viewModel.resetFilters()

        val state = viewModel.uiState.value
        assertEquals("", state.searchQuery)
        assertNull(state.selectedCategoria)
        assertEquals("Todos", state.selectedSistema)
    }

    @Test
    fun `toggleFavorite adds and removes favorite ID`() {
        val testId = "ft_004"
        val initialFavs = viewModel.uiState.value.favoriteIds
        val isInitiallyFav = initialFavs.contains(testId)

        viewModel.toggleFavorite(testId)
        assertEquals(!isInitiallyFav, viewModel.uiState.value.favoriteIds.contains(testId))

        viewModel.toggleFavorite(testId)
        assertEquals(isInitiallyFav, viewModel.uiState.value.favoriteIds.contains(testId))
    }

    @Test
    fun `applyCategoria desde inicio no deselecciona y abre el catalogo`() {
        viewModel.applyCategoria("Estructuras")
        viewModel.applyCategoria("Estructuras")
        val state = viewModel.uiState.value
        assertEquals("Estructuras", state.selectedCategoria)
        assertEquals(Tabs.CATALOGO, state.currentTab)
    }

    @Test
    fun `pila de detalle permite volver a la ficha anterior`() {
        viewModel.openFicha("ft_001")
        viewModel.openFicha("ft_002")
        assertEquals("ft_002", viewModel.uiState.value.selectedFichaId)
        viewModel.closeFicha()
        assertEquals("ft_001", viewModel.uiState.value.selectedFichaId)
        viewModel.closeFicha()
        assertNull(viewModel.uiState.value.selectedFichaId)
    }

    @Test
    fun `abrir fichas guarda el historial de vistas recientes`() {
        viewModel.openFicha("ft_003")
        viewModel.openFicha("ft_004")
        viewModel.openFicha("ft_003")
        assertEquals(listOf("ft_003", "ft_004"), viewModel.uiState.value.recentFichaIds.take(2))
    }

    @Test
    fun `commitSearch guarda busquedas sin duplicados`() {
        viewModel.onSearchQueryChanged("CLT")
        viewModel.commitSearch()
        viewModel.onSearchQueryChanged("clt")
        viewModel.commitSearch()
        assertEquals(1, viewModel.uiState.value.searchHistory.count { it.equals("clt", ignoreCase = true) })
    }

    @Test
    fun `comparador acepta como maximo tres fichas`() {
        listOf("ft_001", "ft_002", "ft_003", "ft_004").forEach { viewModel.toggleCompare(it) }
        val state = viewModel.uiState.value
        assertEquals(DisenaMaderaViewModel.MAX_COMPARE, state.compareIds.size)
        assertNotNull(state.snackbarMessage)
    }

    @Test
    fun `buscar desde inicio abre el catalogo y pide enfocar el campo una sola vez`() {
        viewModel.openCatalogSearch()
        assertEquals(Tabs.CATALOGO, viewModel.uiState.value.currentTab)
        assertTrue(viewModel.uiState.value.searchFocusPending)
        viewModel.consumeSearchFocus()
        assertFalse(viewModel.uiState.value.searchFocusPending)
    }

    @Test
    fun `deshacer vaciar comparador restaura la seleccion`() {
        listOf("ft_001", "ft_002").forEach { viewModel.toggleCompare(it) }
        val previous = viewModel.uiState.value.compareIds
        viewModel.clearCompare()
        assertTrue(viewModel.uiState.value.compareIds.isEmpty())
        viewModel.restoreCompare(previous)
        assertEquals(previous, viewModel.uiState.value.compareIds)
    }

    @Test
    fun `filtro rapido desde la ficha limpia otros filtros y cierra el detalle`() {
        viewModel.onSearchQueryChanged("muro")
        viewModel.openFicha("ft_001")
        viewModel.applyQuickFilter(TipoFiltro.SISTEMA, "Marco Plataforma")
        val state = viewModel.uiState.value
        assertEquals("", state.searchQuery)
        assertEquals("Marco Plataforma", state.selectedSistema)
        assertNull(state.selectedFichaId)
        assertEquals(Tabs.CATALOGO, state.currentTab)
    }
}
