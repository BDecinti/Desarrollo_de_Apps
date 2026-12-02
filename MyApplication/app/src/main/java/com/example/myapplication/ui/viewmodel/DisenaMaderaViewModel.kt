package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.PreferencesManager
import com.example.myapplication.data.local.ProfilePhotoStorage
import com.example.myapplication.data.models.ClimaActual
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.data.remote.WeatherRepository
import com.example.myapplication.data.models.Usuario
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.FichaRepository
import com.example.myapplication.data.repository.FichaRepository.TODAS
import com.example.myapplication.data.repository.FichaRepository.TODOS
import com.example.myapplication.domain.climate.ClimateZone
import com.example.myapplication.domain.ficha.BuscadorFichas
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/** Pestañas de la barra inferior. */
object Tabs {
    const val INICIO = 0
    const val CATALOGO = 1
    const val MUEBLES = 2
    const val NORMATIVA = 3
    const val FAVORITOS = 4
}

/** Estado de la consulta a la API externa de clima (Open-Meteo). */
sealed interface WeatherState {
    data object Idle : WeatherState
    data object Loading : WeatherState
    data class Success(val clima: ClimaActual) : WeatherState
    data class Error(val mensaje: String) : WeatherState
}

/** Claves de navegación de las pantallas con recuadros de categoría (Catálogo, Muebles, Normativa). */
object HubKeys {
    /** En Muebles: "ver todos los proyectos" sin elegir un tipo concreto. */
    const val MUEBLES_TODOS = "__todos__"
}

/** Filtros rápidos que se pueden aplicar desde los chips de una ficha. */
enum class TipoFiltro { CATEGORIA, SISTEMA, MATERIAL, APLICACION }

data class DisenaMaderaUiState(
    val searchQuery: String = "",
    val selectedCategoria: String? = null,
    val selectedSistema: String = TODOS,
    val selectedMaterial: String = TODOS,
    val selectedAplicacion: String = TODAS,
    val favoriteIds: Set<String> = emptySet(),
    /** Pila de fichas abiertas: permite navegar ficha -> ficha relacionada y volver atrás. */
    val detailStack: List<String> = emptyList(),
    val currentTab: Int = Tabs.INICIO,
    val isFilterDialogOpen: Boolean = false,
    val usuarioActual: Usuario? = null,
    val isLoginDialogOpen: Boolean = false,
    val loginErrorMessage: String? = null,
    val welcomeMessage: String? = null,
    val profilePhoto: Bitmap? = null,
    val climateZone: ClimateZone? = null,
    val weather: WeatherState = WeatherState.Idle,
    // Navegación transversal a normativa y herramientas
    val selectedNormativaId: String? = null,
    val selectedHerramientaId: String? = null,
    // Comparador de alternativas
    val compareIds: List<String> = emptyList(),
    val isCompareOpen: Boolean = false,
    // Asistente de recomendación
    val isAssistantOpen: Boolean = false,
    // Historial real
    val searchHistory: List<String> = emptyList(),
    val recentFichaIds: List<String> = emptyList(),
    /** Mensaje corto para mostrar en un Snackbar (por ejemplo, límite del comparador). */
    val snackbarMessage: String? = null,
    /** Al buscar desde Inicio, el catálogo debe abrirse con el campo de búsqueda enfocado. */
    val searchFocusPending: Boolean = false,
    // Pantallas intermedias de categorías: null = se muestran los recuadros; valor = lista de esa categoría
    val catalogShowAll: Boolean = false,
    val mueblesCategoria: String? = null,
    val normativaTema: String? = null,
    /** Mueble o proyecto abierto en su pantalla de detalle (null = ninguno). */
    val selectedMuebleId: String? = null
) {
    /** El catálogo muestra los recuadros de categoría mientras no haya categoría, búsqueda ni filtros. */
    val catalogInHub: Boolean
        get() = !catalogShowAll && searchQuery.isBlank() && activeFiltersCount == 0

    /** True si la pestaña actual está dentro de una lista (y "Atrás" debe volver a los recuadros). */
    val isInCategoryList: Boolean
        get() = when (currentTab) {
            Tabs.CATALOGO -> !catalogInHub
            Tabs.MUEBLES -> mueblesCategoria != null
            Tabs.NORMATIVA -> normativaTema != null
            else -> false
        }

    val selectedFichaId: String? get() = detailStack.lastOrNull()

    val activeFiltersCount: Int
        get() = listOf(
            selectedCategoria != null,
            selectedSistema != TODOS,
            selectedMaterial != TODOS,
            selectedAplicacion != TODAS
        ).count { it }
}

class DisenaMaderaViewModel @JvmOverloads constructor(
    application: Application,
    /** Permite inyectar un scope en tests JVM; en la app se usa viewModelScope. */
    sharingScope: CoroutineScope? = null,
    /** Cliente de la API externa de clima; inyectable para probar sin red. */
    private val weatherRepository: WeatherRepository = WeatherRepository()
) : AndroidViewModel(application) {

    companion object {
        const val MAX_COMPARE = 3
        const val MAX_HISTORY = 8
    }

    private val prefsManager: PreferencesManager? =
        runCatching { PreferencesManager(application.applicationContext) }.getOrNull()

    private val authRepository: AuthRepository? =
        runCatching { AuthRepository(application.applicationContext) }.getOrNull()

    private val photoStorage: ProfilePhotoStorage? =
        runCatching { ProfilePhotoStorage(application.applicationContext) }.getOrNull()

    private val _uiState = MutableStateFlow(DisenaMaderaUiState())
    val uiState: StateFlow<DisenaMaderaUiState> = _uiState.asStateFlow()

    init {
        // Carga favoritos, sesión, historial y zona climática persistidos localmente
        val initialFavs = prefsManager?.getFavoriteIds() ?: setOf("ft_001", "ft_003")
        val savedUsername = prefsManager?.getLoggedUsername()
        val initialUser = savedUsername?.let { authRepository?.findUser(it) }

        _uiState.update {
            it.copy(
                favoriteIds = initialFavs,
                usuarioActual = initialUser,
                climateZone = ClimateZone.fromLabel(prefsManager?.getClimateZoneLabel()),
                searchHistory = prefsManager?.getSearchHistory().orEmpty(),
                recentFichaIds = prefsManager?.getRecentFichaIds().orEmpty()
            )
        }
        initialUser?.let { loadProfilePhoto(it.username) }
    }

    private fun conFavorito(fichas: List<FichaTecnica>, favs: Set<String>) =
        fichas.map { it.copy(esFavorito = it.id in favs) }

    /** Todas las fichas (sin filtros) con la marca de favorito al día. */
    val allFichas: StateFlow<List<FichaTecnica>> = _uiState
        .map { conFavorito(FichaRepository.fichasMuestra, it.favoriteIds) }
        .stateIn(sharingScope ?: viewModelScope, SharingStarted.Eagerly, FichaRepository.fichasMuestra)

    /** Fichas del catálogo, aplicando búsqueda y filtros. */
    val filteredFichas: StateFlow<List<FichaTecnica>> = _uiState
        .map { state -> conFavorito(filtrar(FichaRepository.fichasMuestra, state), state.favoriteIds) }
        .stateIn(sharingScope ?: viewModelScope, SharingStarted.Eagerly, FichaRepository.fichasMuestra)

    private fun filtrar(list: List<FichaTecnica>, state: DisenaMaderaUiState): List<FichaTecnica> =
        list.filter { ficha ->
            BuscadorFichas.coincide(ficha, state.searchQuery) &&
                (state.selectedCategoria == null || ficha.categoria.equals(state.selectedCategoria, ignoreCase = true)) &&
                (state.selectedSistema == TODOS || ficha.sistemaConstructivo.equals(state.selectedSistema, ignoreCase = true)) &&
                (state.selectedMaterial == TODOS || ficha.material.equals(state.selectedMaterial, ignoreCase = true)) &&
                (state.selectedAplicacion == TODAS || ficha.aplicacion.equals(state.selectedAplicacion, ignoreCase = true))
        }

    /** Busca una ficha por id con su estado de favorito actual. */
    fun ficha(id: String): FichaTecnica? =
        FichaRepository.fichaById(id)?.copy(esFavorito = id in _uiState.value.favoriteIds)

    // ---------- Búsqueda y filtros ----------

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    /** Guarda la búsqueda actual en el historial (al confirmar con el teclado o al abrir un resultado). */
    fun commitSearch() {
        val query = _uiState.value.searchQuery.trim()
        if (query.length < 2) return
        val updated = (listOf(query) + _uiState.value.searchHistory.filterNot { it.equals(query, ignoreCase = true) })
            .take(MAX_HISTORY)
        prefsManager?.saveSearchHistory(updated)
        _uiState.update { it.copy(searchHistory = updated) }
    }

    fun clearHistory() {
        prefsManager?.saveSearchHistory(emptyList())
        prefsManager?.saveRecentFichaIds(emptyList())
        _uiState.update { it.copy(searchHistory = emptyList(), recentFichaIds = emptyList()) }
    }

    /** Alterna la categoría (uso en el catálogo). */
    fun onCategoriaSelected(categoria: String?) {
        _uiState.update {
            it.copy(selectedCategoria = if (it.selectedCategoria == categoria) null else categoria)
        }
    }

    /** Aplica la categoría sin alternar (uso desde Inicio: siempre debe quedar seleccionada). */
    fun applyCategoria(categoria: String) {
        _uiState.update { it.copy(selectedCategoria = categoria, currentTab = Tabs.CATALOGO) }
    }

    /** Catálogo: muestra todas las soluciones agrupadas, sin elegir una categoría. */
    fun showAllCatalog() {
        _uiState.update { it.copy(catalogShowAll = true, selectedCategoria = null) }
    }

    /** Vuelve a los recuadros de categoría de la pestaña actual. */
    fun backToCategoryHub() {
        _uiState.update {
            when (it.currentTab) {
                Tabs.CATALOGO -> it.copy(
                    catalogShowAll = false,
                    searchQuery = "",
                    selectedCategoria = null,
                    selectedSistema = TODOS,
                    selectedMaterial = TODOS,
                    selectedAplicacion = TODAS
                )
                Tabs.MUEBLES -> it.copy(mueblesCategoria = null)
                Tabs.NORMATIVA -> it.copy(normativaTema = null)
                else -> it
            }
        }
    }

    fun selectMueblesCategoria(categoria: String?) {
        _uiState.update { it.copy(mueblesCategoria = categoria) }
    }

    fun openMueble(id: String?) {
        _uiState.update { it.copy(selectedMuebleId = id) }
    }

    fun selectNormativaTema(tema: String?) {
        _uiState.update { it.copy(normativaTema = tema) }
    }

    fun onSistemaSelected(sistema: String) {
        _uiState.update { it.copy(selectedSistema = sistema) }
    }

    fun onMaterialSelected(material: String) {
        _uiState.update { it.copy(selectedMaterial = material) }
    }

    fun onAplicacionSelected(aplicacion: String) {
        _uiState.update { it.copy(selectedAplicacion = aplicacion) }
    }

    /** Desde un chip de la ficha: limpia filtros, aplica uno solo y abre el catálogo. */
    fun applyQuickFilter(tipo: TipoFiltro, valor: String) {
        _uiState.update {
            val base = it.copy(
                searchQuery = "",
                selectedCategoria = null,
                selectedSistema = TODOS,
                selectedMaterial = TODOS,
                selectedAplicacion = TODAS,
                detailStack = emptyList(),
                selectedNormativaId = null,
                selectedHerramientaId = null,
                isCompareOpen = false,
                isAssistantOpen = false,
                currentTab = Tabs.CATALOGO
            )
            when (tipo) {
                TipoFiltro.CATEGORIA -> base.copy(selectedCategoria = valor)
                TipoFiltro.SISTEMA -> base.copy(selectedSistema = valor)
                TipoFiltro.MATERIAL -> base.copy(selectedMaterial = valor)
                TipoFiltro.APLICACION -> base.copy(selectedAplicacion = valor)
            }
        }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategoria = null,
                selectedSistema = TODOS,
                selectedMaterial = TODOS,
                selectedAplicacion = TODAS
            )
        }
    }

    fun toggleFavorite(fichaId: String) {
        val currentFavs = _uiState.value.favoriteIds.toMutableSet()
        if (!currentFavs.add(fichaId)) currentFavs.remove(fichaId)
        // Persistencia local en SharedPreferences
        prefsManager?.saveFavoriteIds(currentFavs)
        _uiState.update { it.copy(favoriteIds = currentFavs) }
    }

    // ---------- Navegación de detalle (con pila para fichas relacionadas) ----------

    fun openFicha(fichaId: String) {
        commitSearch()
        val recents = (listOf(fichaId) + _uiState.value.recentFichaIds.filterNot { it == fichaId }).take(MAX_HISTORY)
        prefsManager?.saveRecentFichaIds(recents)
        _uiState.update {
            it.copy(
                detailStack = it.detailStack.filterNot { id -> id == fichaId } + fichaId,
                recentFichaIds = recents,
                selectedNormativaId = null,
                selectedHerramientaId = null,
                isCompareOpen = false,
                isAssistantOpen = false
            )
        }
    }

    /** Vuelve a la ficha anterior, o cierra el detalle si era la primera. */
    fun closeFicha() {
        _uiState.update { it.copy(detailStack = it.detailStack.dropLast(1)) }
    }

    fun closeAllFichas() {
        _uiState.update { it.copy(detailStack = emptyList()) }
    }

    // ---------- Normativa y herramientas ----------

    fun openNormativa(id: String?) {
        _uiState.update { it.copy(selectedNormativaId = id, selectedHerramientaId = null) }
    }

    fun openHerramienta(id: String?) {
        _uiState.update { it.copy(selectedHerramientaId = id, selectedNormativaId = null) }
    }

    // ---------- Comparador ----------

    fun toggleCompare(fichaId: String) {
        val current = _uiState.value.compareIds
        when {
            fichaId in current -> _uiState.update { it.copy(compareIds = current - fichaId) }
            current.size >= MAX_COMPARE -> _uiState.update {
                it.copy(snackbarMessage = "Puedes comparar hasta $MAX_COMPARE fichas a la vez")
            }
            else -> _uiState.update { it.copy(compareIds = current + fichaId) }
        }
    }

    fun clearCompare() {
        _uiState.update { it.copy(compareIds = emptyList(), isCompareOpen = false) }
    }

    /** Deshace un "vaciar comparador" restaurando la selección anterior. */
    fun restoreCompare(ids: List<String>) {
        _uiState.update { it.copy(compareIds = ids.distinct().take(MAX_COMPARE)) }
    }

    fun setCompareOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isCompareOpen = isOpen && it.compareIds.size >= 2) }
    }

    // ---------- Asistente ----------

    fun setAssistantOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isAssistantOpen = isOpen) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(currentTab = tabIndex) }
    }

    /** Desde la búsqueda de Inicio: abre el catálogo con el campo de búsqueda listo para escribir. */
    fun openCatalogSearch() {
        _uiState.update { it.copy(currentTab = Tabs.CATALOGO, searchFocusPending = true) }
    }

    fun consumeSearchFocus() {
        _uiState.update { it.copy(searchFocusPending = false) }
    }

    fun setFilterDialogOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isFilterDialogOpen = isOpen) }
    }

    // ---------- Sesión ----------

    fun login(usernameInput: String, passwordInput: String): Boolean {
        val userMatch = authRepository?.authenticate(usernameInput, passwordInput)
        return if (userMatch != null) {
            startSession(userMatch)
            true
        } else {
            _uiState.update { it.copy(loginErrorMessage = "Usuario o contraseña incorrectos") }
            false
        }
    }

    fun loginAsUser(user: Usuario) {
        startSession(user)
    }

    fun registerAndLogin(
        username: String,
        pass: String,
        nombre: String,
        perfil: String,
        busquedaInteres: String
    ): Boolean {
        val newUser = authRepository?.register(username, pass, nombre, perfil, busquedaInteres)
        if (newUser == null) {
            _uiState.update { it.copy(loginErrorMessage = "No se pudo crear la cuenta: el usuario ya existe") }
            return false
        }
        startSession(newUser)
        return true
    }

    private fun startSession(user: Usuario) {
        prefsManager?.saveLoggedUsername(user.username)
        _uiState.update {
            it.copy(
                usuarioActual = user,
                profilePhoto = null,
                isLoginDialogOpen = false,
                loginErrorMessage = null,
                welcomeMessage = "Hola, ${user.nombreCompleto.substringBefore(' ')}"
            )
        }
        loadProfilePhoto(user.username)
    }

    // ---------- Recurso nativo: foto de perfil (cámara) ----------

    private fun loadProfilePhoto(username: String) {
        val storage = photoStorage ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val bitmap = storage.load(username)
            _uiState.update { state ->
                if (state.usuarioActual?.username == username) state.copy(profilePhoto = bitmap) else state
            }
        }
    }

    fun onProfilePhotoCaptured(captured: File) {
        val username = _uiState.value.usuarioActual?.username ?: return
        val storage = photoStorage ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val bitmap = storage.saveFromCapture(username, captured)
            if (bitmap != null) {
                _uiState.update { state ->
                    if (state.usuarioActual?.username == username) state.copy(profilePhoto = bitmap) else state
                }
            }
        }
    }

    // ---------- Recurso nativo: ubicación -> zona climática ----------

    /** Devuelve false si las coordenadas están fuera de Chile y no se puede determinar la zona. */
    fun onLocationDetected(latitude: Double, longitude: Double): Boolean {
        val zone = ClimateZone.fromCoordinates(latitude, longitude) ?: return false
        prefsManager?.saveClimateZoneLabel(zone.label)
        _uiState.update { it.copy(climateZone = zone) }
        cargarClima(latitude, longitude)
        return true
    }

    /** Consulta la API externa (Retrofit) y publica el resultado sin bloquear la UI. */
    fun cargarClima(latitude: Double, longitude: Double) {
        _uiState.update { it.copy(weather = WeatherState.Loading) }
        viewModelScope.launch {
            val result = weatherRepository.getClima(latitude, longitude)
            _uiState.update {
                it.copy(
                    weather = result.fold(
                        onSuccess = { clima -> WeatherState.Success(clima) },
                        onFailure = { e -> WeatherState.Error(e.message ?: "No se pudo obtener el clima") }
                    )
                )
            }
        }
    }

    fun clearWelcomeMessage() {
        _uiState.update { it.copy(welcomeMessage = null) }
    }

    fun logout() {
        prefsManager?.saveLoggedUsername(null)
        _uiState.update { it.copy(usuarioActual = null, profilePhoto = null) }
    }

    fun clearLoginError() {
        if (_uiState.value.loginErrorMessage != null) {
            _uiState.update { it.copy(loginErrorMessage = null) }
        }
    }

    fun setLoginDialogOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isLoginDialogOpen = isOpen, loginErrorMessage = null) }
    }
}
