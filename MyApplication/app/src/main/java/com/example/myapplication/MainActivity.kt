package com.example.myapplication

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Carpenter
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.myapplication.data.models.ConstruccionBasica
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.data.repository.FichaRepository
import com.example.myapplication.device.rememberCameraAction
import com.example.myapplication.ui.components.FilterSheet
import com.example.myapplication.ui.components.HerramientaSheet
import com.example.myapplication.ui.components.LoginDialog
import com.example.myapplication.ui.components.Motion
import com.example.myapplication.ui.components.NormativaSheet
import com.example.myapplication.ui.screens.AssistantScreen
import com.example.myapplication.ui.screens.CatalogScreen
import com.example.myapplication.ui.screens.CompareScreen
import com.example.myapplication.ui.screens.MuebleDetailScreen
import com.example.myapplication.ui.screens.ConstruccionesBasicasScreen
import com.example.myapplication.ui.screens.DetailScreen
import com.example.myapplication.ui.screens.FavoritesScreen
import com.example.myapplication.ui.screens.HomeScreen
import com.example.myapplication.ui.screens.NormativaScreen
import com.example.myapplication.ui.theme.DisenaMaderaTheme
import com.example.myapplication.ui.viewmodel.AuthFormViewModel
import com.example.myapplication.ui.viewmodel.AuthMode
import com.example.myapplication.ui.viewmodel.DisenaMaderaViewModel
import com.example.myapplication.ui.viewmodel.Tabs
import com.example.myapplication.ui.viewmodel.TipoFiltro
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: DisenaMaderaViewModel by viewModels()
    private val authFormViewModel: AuthFormViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DisenaMaderaTheme {
                MainAppScreen(viewModel = viewModel, authFormViewModel = authFormViewModel)
            }
        }
    }
}

private data class BottomTab(val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab("Inicio", Icons.Default.Home),
    BottomTab("Catálogo", Icons.AutoMirrored.Filled.MenuBook),
    BottomTab("Muebles", Icons.Default.Carpenter),
    BottomTab("Normativa", Icons.Default.Gavel),
    BottomTab("Favoritos", Icons.Default.Favorite)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: DisenaMaderaViewModel,
    authFormViewModel: AuthFormViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val filteredFichas by viewModel.filteredFichas.collectAsState()
    val allFichas by viewModel.allFichas.collectAsState()
    val authFormState by authFormViewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Estado de scroll de cada pestaña: vive aquí para que no se pierda al cambiar de pestaña
    val homeScroll = rememberScrollState()
    val mueblesScroll = rememberScrollState()
    val catalogList = rememberLazyListState()
    val normativaList = rememberLazyListState()
    val favoritesList = rememberLazyListState()
    // Conserva también el resto del estado guardable de cada pestaña (filtros locales, secciones)
    val tabStateHolder = rememberSaveableStateHolder()

    // Mensaje de bienvenida temporal (4,5 segundos)
    LaunchedEffect(uiState.welcomeMessage) {
        if (uiState.welcomeMessage != null) {
            delay(4500)
            viewModel.clearWelcomeMessage()
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(it)
            viewModel.consumeSnackbar()
        }
    }

    // El formulario de acceso siempre arranca limpio al abrirse o cerrarse
    LaunchedEffect(uiState.isLoginDialogOpen) {
        authFormViewModel.reset()
    }

    /** Muestra un Snackbar con "Deshacer" para acciones que quitan algo. */
    fun showUndo(message: String, undo: () -> Unit) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Deshacer",
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) undo()
        }
    }

    val onFavoriteToggle: (String) -> Unit = { id ->
        val wasFavorite = id in viewModel.uiState.value.favoriteIds
        viewModel.toggleFavorite(id)
        if (wasFavorite) {
            val codigo = FichaRepository.fichaById(id)?.codigo ?: "Ficha"
            showUndo("$codigo quitada de favoritos") { viewModel.toggleFavorite(id) }
        }
    }

    val onClearCompare: () -> Unit = {
        val previous = viewModel.uiState.value.compareIds
        viewModel.clearCompare()
        if (previous.isNotEmpty()) showUndo("Comparador vaciado") { viewModel.restoreCompare(previous) }
    }

    // Recurso nativo: cámara para la foto de perfil
    val takeProfilePhoto = rememberCameraAction(
        onPhotoCaptured = { viewModel.onProfilePhotoCaptured(it) },
        onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    )

    // Favoritos, destacados y recientes se calculan sobre TODAS las fichas (no dependen de los filtros)
    val favoriteFichas = allFichas.filter { it.esFavorito }
    val featuredFichas = allFichas.filter { it.esDestacado }
    val recentFichas = uiState.recentFichaIds.mapNotNull { id -> allFichas.firstOrNull { it.id == id } }
    val compareFichas = uiState.compareIds.mapNotNull { id -> allFichas.firstOrNull { it.id == id } }

    val selectedFicha = uiState.selectedFichaId?.let { id -> allFichas.firstOrNull { it.id == id } }
    // Se recuerda la última ficha para poder animar la salida de la pantalla de detalle
    var lastFicha by remember { mutableStateOf<FichaTecnica?>(null) }
    SideEffect { if (selectedFicha != null) lastFicha = selectedFicha }
    val fichaToShow = selectedFicha ?: lastFicha?.let { last -> allFichas.firstOrNull { it.id == last.id } }

    // El botón "atrás" del sistema (con gesto predictivo) cierra primero las capas superiores
    val muebleAbierto = uiState.selectedMuebleId?.let { id ->
        FichaRepository.construccionesBasicas.firstOrNull { it.id == id }
    }
    // Se recuerda el último mueble para poder animar la salida de su pantalla de detalle
    var lastMueble by remember { mutableStateOf<ConstruccionBasica?>(null) }
    SideEffect { if (muebleAbierto != null) lastMueble = muebleAbierto }

    BackHandler(enabled = muebleAbierto != null) { viewModel.openMueble(null) }
    BackHandler(enabled = uiState.isAssistantOpen && muebleAbierto == null) { viewModel.setAssistantOpen(false) }
    BackHandler(enabled = uiState.isCompareOpen && !uiState.isAssistantOpen && muebleAbierto == null) {
        viewModel.setCompareOpen(false)
    }
    BackHandler(
        enabled = selectedFicha != null && !uiState.isCompareOpen && !uiState.isAssistantOpen && muebleAbierto == null
    ) {
        viewModel.closeFicha()
    }
    // Dentro de una lista de categoría, "atrás" vuelve primero a los recuadros; recién después sale de la pestaña
    val noOverlay = selectedFicha == null && !uiState.isCompareOpen && !uiState.isAssistantOpen && muebleAbierto == null
    BackHandler(enabled = noOverlay && uiState.isInCategoryList) { viewModel.backToCategoryHub() }
    BackHandler(
        enabled = noOverlay && uiState.currentTab != Tabs.INICIO && !uiState.isInCategoryList
    ) { viewModel.selectTab(Tabs.INICIO) }

    // Íconos de la barra de estado legibles según el fondo que queda detrás (claro u oscuro)
    val colors = MaterialTheme.colorScheme
    val view = LocalView.current
    val overlayOpen = uiState.isCompareOpen || uiState.isAssistantOpen || muebleAbierto != null
    val lightStatusBarIcons = when {
        overlayOpen -> colors.background.luminance() > 0.5f
        selectedFicha != null -> false // la barra del detalle usa el color (oscuro) de la categoría
        uiState.currentTab == Tabs.INICIO -> false // el encabezado de Inicio es madera oscura en ambos temas
        else -> colors.background.luminance() > 0.5f
    }
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = lightStatusBarIcons
        }
    }

    /** Tocar la pestaña activa vuelve al inicio de su contenido. */
    fun scrollTabToTop(tab: Int) {
        scope.launch {
            when (tab) {
                Tabs.INICIO -> homeScroll.animateScrollTo(0)
                Tabs.CATALOGO -> catalogList.animateScrollToItem(0)
                Tabs.MUEBLES -> mueblesScroll.animateScrollTo(0)
                Tabs.NORMATIVA -> normativaList.animateScrollToItem(0)
                else -> favoritesList.animateScrollToItem(0)
            }
        }
    }

    val compareBarVisible = uiState.compareIds.isNotEmpty() &&
        (uiState.currentTab == Tabs.CATALOGO || uiState.currentTab == Tabs.FAVORITOS)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
                    bottomTabs.forEachIndexed { index, tab ->
                        val selected = uiState.currentTab == index
                        NavigationBarItem(
                            selected = selected,
                            onClick = { if (selected) scrollTabToTop(index) else viewModel.selectTab(index) },
                            icon = {
                                BadgedBox(badge = {
                                    if (index == Tabs.FAVORITOS && uiState.favoriteIds.isNotEmpty()) {
                                        Badge { Text("${uiState.favoriteIds.size}") }
                                    }
                                }) {
                                    Icon(tab.icon, contentDescription = null)
                                }
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    // La pantalla de inicio dibuja su encabezado detrás de la barra de estado
                    .then(if (uiState.currentTab != Tabs.INICIO) Modifier.statusBarsPadding() else Modifier)
            ) {
                AnimatedContent(
                    targetState = uiState.currentTab,
                    transitionSpec = { Motion.tabTransition },
                    label = "TabTransition"
                ) { tabIndex ->
                    tabStateHolder.SaveableStateProvider(key = tabIndex) {
                        when (tabIndex) {
                            Tabs.INICIO -> HomeScreen(
                                searchQuery = uiState.searchQuery,
                                onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
                                onNavigateToCatalog = { viewModel.selectTab(Tabs.CATALOGO) },
                                onCategoriaClick = { viewModel.applyCategoria(it) },
                                featuredFichas = featuredFichas,
                                onFichaClick = { viewModel.openFicha(it.id) },
                                onFavoriteToggle = onFavoriteToggle,
                                usuarioActual = uiState.usuarioActual,
                                profilePhoto = uiState.profilePhoto,
                                onTakePhoto = takeProfilePhoto,
                                onLoginClick = { viewModel.setLoginDialogOpen(true) },
                                onLogoutClick = { viewModel.logout() },
                                onNavigateToConstrucciones = { viewModel.selectTab(Tabs.MUEBLES) },
                                searchHistory = uiState.searchHistory,
                                recentFichas = recentFichas,
                                onSearchCommit = { viewModel.commitSearch() },
                                onClearHistory = { viewModel.clearHistory() },
                                onOpenAssistant = { viewModel.setAssistantOpen(true) },
                                onNavigateToNormativa = { viewModel.selectTab(Tabs.NORMATIVA) },
                                onNavigateToFavorites = { viewModel.selectTab(Tabs.FAVORITOS) },
                                onSearchClick = { viewModel.openCatalogSearch() },
                                scrollState = homeScroll
                            )
                            Tabs.CATALOGO -> CatalogScreen(
                                searchQuery = uiState.searchQuery,
                                onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
                                onSearchCommit = { viewModel.commitSearch() },
                                categorias = FichaRepository.categorias,
                                selectedCategoria = uiState.selectedCategoria,
                                onCategoriaToggle = { viewModel.onCategoriaSelected(it) },
                                selectedSistema = uiState.selectedSistema,
                                selectedMaterial = uiState.selectedMaterial,
                                selectedAplicacion = uiState.selectedAplicacion,
                                activeFiltersCount = uiState.activeFiltersCount,
                                onSistemaRemove = { viewModel.onSistemaSelected(FichaRepository.TODOS) },
                                onMaterialRemove = { viewModel.onMaterialSelected(FichaRepository.TODOS) },
                                onAplicacionRemove = { viewModel.onAplicacionSelected(FichaRepository.TODAS) },
                                onOpenFilterDialog = { viewModel.setFilterDialogOpen(true) },
                                fichas = filteredFichas,
                                totalFichas = allFichas.size,
                                compareIds = uiState.compareIds,
                                onCompareToggle = { viewModel.toggleCompare(it) },
                                onFichaClick = { viewModel.openFicha(it.id) },
                                onFavoriteToggle = onFavoriteToggle,
                                onResetFilters = { viewModel.resetFilters() },
                                onOpenAssistant = { viewModel.setAssistantOpen(true) },
                                enHub = uiState.catalogInHub,
                                onShowAll = { viewModel.showAllCatalog() },
                                onBackToHub = { viewModel.backToCategoryHub() },
                                listState = catalogList,
                                searchFocusPending = uiState.searchFocusPending,
                                onSearchFocusConsumed = { viewModel.consumeSearchFocus() }
                            )
                            Tabs.MUEBLES -> ConstruccionesBasicasScreen(
                                climateZone = uiState.climateZone,
                                weather = uiState.weather,
                                onLocationDetected = { lat, lon -> viewModel.onLocationDetected(lat, lon) },
                                categoriaSeleccionada = uiState.mueblesCategoria,
                                onCategoriaSeleccionada = { viewModel.selectMueblesCategoria(it) },
                                onMuebleClick = { viewModel.openMueble(it) },
                                scrollState = mueblesScroll
                            )
                            Tabs.NORMATIVA -> NormativaScreen(
                                onNormativaClick = { viewModel.openNormativa(it) },
                                onHerramientaClick = { viewModel.openHerramienta(it) },
                                temaSeleccionado = uiState.normativaTema,
                                onTemaSeleccionado = { viewModel.selectNormativaTema(it) },
                                listState = normativaList
                            )
                            else -> FavoritesScreen(
                                favoriteFichas = favoriteFichas,
                                compareIds = uiState.compareIds,
                                onCompareToggle = { viewModel.toggleCompare(it) },
                                onFichaClick = { viewModel.openFicha(it.id) },
                                onFavoriteToggle = onFavoriteToggle,
                                onExploreClick = { viewModel.selectTab(Tabs.CATALOGO) },
                                listState = favoritesList
                            )
                        }
                    }
                }

                // En Inicio el contenido pasa por detrás de la barra de estado: al hacer scroll se pinta
                // una franja del color del encabezado para que los íconos del sistema sigan legibles
                if (uiState.currentTab == Tabs.INICIO) {
                    val headerColor = if (colors.background.luminance() < 0.5f) colors.primaryContainer else colors.primary
                    val scrimAlpha by animateFloatAsState(
                        targetValue = if (homeScroll.value > 0) 1f else 0f,
                        label = "StatusScrim"
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .windowInsetsTopHeight(WindowInsets.statusBars)
                            .background(headerColor.copy(alpha = scrimAlpha))
                    )
                }

                // Barra flotante del comparador
                AnimatedVisibility(
                    visible = compareBarVisible,
                    enter = Motion.sheetEnter,
                    exit = Motion.sheetExit,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    CompareBar(
                        count = uiState.compareIds.size,
                        onCompare = { viewModel.setCompareOpen(true) },
                        onClear = onClearCompare
                    )
                }
            }
        }

        // Banner de bienvenida temporal (4,5 s)
        AnimatedVisibility(
            visible = uiState.welcomeMessage != null,
            enter = fadeIn(Motion.enterSpec()) + slideInVertically(Motion.enterSpec()) { -it },
            exit = fadeOut(Motion.exitSpec()) + slideOutVertically(Motion.exitSpec()) { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp, start = 16.dp, end = 16.dp)
        ) {
            uiState.welcomeMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                            Text(
                                text = "Sugerencias personalizadas cargadas correctamente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // Pantalla de detalle: entra deslizándose desde la derecha sobre la navegación principal
        AnimatedVisibility(
            visible = selectedFicha != null,
            enter = Motion.detailEnter,
            exit = Motion.detailExit
        ) {
            // El Surface evita que los toques atraviesen la pantalla hacia la que está debajo
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                fichaToShow?.let { ficha ->
                    // Al pasar de una ficha a otra relacionada, el contenido se anima
                    AnimatedContent(
                        targetState = ficha,
                        contentKey = { it.id },
                        transitionSpec = { Motion.contentSwap },
                        label = "FichaTransition"
                    ) { f ->
                        DetailScreen(
                            ficha = f,
                            normativas = f.normativaIds.mapNotNull { FichaRepository.normativaById(it) },
                            herramientas = f.herramientaIds.mapNotNull { FichaRepository.herramientaById(it) },
                            relacionadas = f.relacionadasIds.mapNotNull { id -> allFichas.firstOrNull { it.id == id } },
                            isInCompare = f.id in uiState.compareIds,
                            canGoBackToFicha = uiState.detailStack.size > 1,
                            onBackClick = { viewModel.closeFicha() },
                            onFavoriteToggle = onFavoriteToggle,
                            onCompareToggle = { viewModel.toggleCompare(it) },
                            onNormativaClick = { viewModel.openNormativa(it) },
                            onHerramientaClick = { viewModel.openHerramienta(it) },
                            onRelatedClick = { viewModel.openFicha(it) },
                            onQuickFilter = { tipo: TipoFiltro, valor: String -> viewModel.applyQuickFilter(tipo, valor) }
                        )
                    }
                }
            }
        }

        // Comparador a pantalla completa: sube desde abajo
        AnimatedVisibility(
            visible = uiState.isCompareOpen,
            enter = Motion.sheetEnter,
            exit = Motion.sheetExit
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                CompareScreen(
                    fichas = compareFichas,
                    onBack = { viewModel.setCompareOpen(false) },
                    onRemove = {
                        viewModel.toggleCompare(it)
                        if (uiState.compareIds.size <= 2) viewModel.setCompareOpen(false)
                    },
                    onClearAll = onClearCompare,
                    onFichaClick = { viewModel.openFicha(it) }
                )
            }
        }

        // Asistente de recomendación a pantalla completa: sube desde abajo
        AnimatedVisibility(
            visible = uiState.isAssistantOpen,
            enter = Motion.sheetEnter,
            exit = Motion.sheetExit
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                AssistantScreen(
                    fichas = allFichas,
                    onClose = { viewModel.setAssistantOpen(false) },
                    onFichaClick = { viewModel.openFicha(it) }
                )
            }
        }

        // Detalle de un mueble o proyecto a pantalla completa: sube desde abajo
        AnimatedVisibility(
            visible = muebleAbierto != null,
            enter = Motion.sheetEnter,
            exit = Motion.sheetExit
        ) {
            val mueble = muebleAbierto ?: lastMueble
            if (mueble != null) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MuebleDetailScreen(
                        construccion = mueble,
                        onBack = { viewModel.openMueble(null) }
                    )
                }
            }
        }

        // Snackbar por encima de todas las capas (también visible desde el detalle) y sobre la barra inferior
        val snackbarBottom by animateDpAsState(
            targetValue = when {
                selectedFicha != null || overlayOpen -> 16.dp
                compareBarVisible -> 160.dp
                else -> 88.dp
            },
            label = "SnackbarOffset"
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = snackbarBottom)
        )
    }

    // Hojas de normativa y herramientas (navegación transversal)
    uiState.selectedNormativaId?.let { FichaRepository.normativaById(it) }?.let { norma ->
        NormativaSheet(
            normativa = norma,
            fichasRelacionadas = FichaRepository.fichasConNormativa(norma.id),
            onFichaClick = { viewModel.openFicha(it) },
            onDismiss = { viewModel.openNormativa(null) }
        )
    }
    uiState.selectedHerramientaId?.let { FichaRepository.herramientaById(it) }?.let { herr ->
        HerramientaSheet(
            herramienta = herr,
            fichasRelacionadas = FichaRepository.fichasConHerramienta(herr.id),
            onFichaClick = { viewModel.openFicha(it) },
            onDismiss = { viewModel.openHerramienta(null) }
        )
    }

    // Filtros avanzados en hoja inferior, con el conteo de resultados en vivo
    if (uiState.isFilterDialogOpen) {
        FilterSheet(
            selectedSistema = uiState.selectedSistema,
            selectedMaterial = uiState.selectedMaterial,
            selectedAplicacion = uiState.selectedAplicacion,
            resultCount = filteredFichas.size,
            onSistemaSelected = { viewModel.onSistemaSelected(it) },
            onMaterialSelected = { viewModel.onMaterialSelected(it) },
            onAplicacionSelected = { viewModel.onAplicacionSelected(it) },
            onResetFilters = {
                viewModel.onSistemaSelected(FichaRepository.TODOS)
                viewModel.onMaterialSelected(FichaRepository.TODOS)
                viewModel.onAplicacionSelected(FichaRepository.TODAS)
            },
            onDismiss = { viewModel.setFilterDialogOpen(false) }
        )
    }

    // Diálogo de inicio de sesión / registro (la validación vive en AuthFormViewModel)
    if (uiState.isLoginDialogOpen) {
        LoginDialog(
            state = authFormState,
            serverError = uiState.loginErrorMessage,
            onModeChange = {
                authFormViewModel.setMode(it)
                viewModel.clearLoginError()
            },
            onFieldChange = { field, value ->
                authFormViewModel.onFieldChange(field, value)
                viewModel.clearLoginError()
            },
            onFieldBlur = { authFormViewModel.onFieldBlur(it) },
            onTogglePasswordVisibility = { authFormViewModel.togglePasswordVisibility() },
            onSubmit = {
                if (authFormViewModel.submit()) {
                    val form = authFormViewModel.state.value
                    if (form.mode == AuthMode.LOGIN) {
                        viewModel.login(form.username, form.password)
                    } else {
                        viewModel.registerAndLogin(
                            form.username,
                            form.password,
                            form.fullName,
                            form.occupation,
                            form.interest
                        )
                    }
                }
            },
            onQuickUserSelect = { viewModel.loginAsUser(it) },
            onDismiss = { viewModel.setLoginDialogOpen(false) }
        )
    }
}

/** Barra flotante que muestra cuántas fichas hay seleccionadas para comparar. */
@Composable
private fun CompareBar(count: Int, onCompare: () -> Unit, onClear: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (count < 2) "Elige 1 más" else "$count fichas",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClear) { Icon(Icons.Default.Close, contentDescription = "Vaciar comparador") }
            Button(onClick = onCompare, enabled = count >= 2) { Text("Comparar") }
        }
    }
}
