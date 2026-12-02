package com.example.myapplication.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Carpenter
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.models.CategoriaItem
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.data.models.SugerenciaPersonalizada
import com.example.myapplication.data.models.Usuario
import com.example.myapplication.data.repository.FichaRepository
import com.example.myapplication.ui.components.FavoriteButton
import com.example.myapplication.ui.components.PerformanceRow
import com.example.myapplication.ui.components.ProfileAvatar
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.components.categoryStyle
import com.example.myapplication.ui.components.readableAccent
import java.util.Calendar

/** Cuánto sube la barra de búsqueda sobre el borde inferior del encabezado. */
private val SearchOverlap = 28.dp

/**
 * Pantalla Principal (Inicio).
 *
 * Jerarquía pensada para uso con una mano:
 * 1. Encabezado con saludo personal y búsqueda flotante (la acción principal, al alcance del pulgar).
 * 2. Accesos rápidos a las 4 secciones de la app.
 * 3. Asistente de recomendación, historial y categorías.
 * 4. Soluciones destacadas en carrusel, contenido personalizado y un dato de madera del día.
 */
@Composable
fun HomeScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNavigateToCatalog: () -> Unit,
    onCategoriaClick: (String) -> Unit,
    featuredFichas: List<FichaTecnica>,
    onFichaClick: (FichaTecnica) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    usuarioActual: Usuario?,
    profilePhoto: Bitmap?,
    onTakePhoto: () -> Unit,
    onLoginClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onNavigateToConstrucciones: () -> Unit,
    searchHistory: List<String>,
    recentFichas: List<FichaTecnica>,
    onSearchCommit: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenAssistant: () -> Unit,
    onNavigateToNormativa: () -> Unit = {},
    onNavigateToFavorites: () -> Unit = {},
    onSearchClick: () -> Unit = onNavigateToCatalog,
    scrollState: ScrollState = rememberScrollState()
) {
    var showLogoutConfirm by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    // El encabezado es siempre un fondo madera oscuro con texto claro, en tema claro y oscuro:
    // en claro usa el primario; en oscuro el contenedor primario (el primario oscuro es un ámbar claro).
    val isDark = colors.background.luminance() < 0.5f
    val headerBase = if (isDark) colors.primaryContainer else colors.primary
    val headerAccent = if (isDark) colors.tertiaryContainer else colors.tertiary
    val onHeader = if (isDark) colors.onPrimaryContainer else colors.onPrimary
    val headerBrush = remember(headerBase, headerAccent) {
        Brush.linearGradient(listOf(headerBase, lerp(headerBase, headerAccent, 0.4f)))
    }

    val primerNombre = usuarioActual?.nombreCompleto?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() }
    val saludo = remember(primerNombre) {
        val base = saludoSegunHora()
        if (primerNombre != null) "$base, $primerNombre" else "$base, bienvenido"
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Quieres cerrar la sesión de ${usuarioActual?.username.orEmpty()}?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    onLogoutClick()
                }) { Text("Cerrar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancelar") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 32.dp)
    ) {
        // ---------- 1. ENCABEZADO ----------
        Surface(
            color = Color.Transparent,
            contentColor = onHeader,
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBrush)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = SearchOverlap + 24.dp)
            ) {
                // Marca + cuenta
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = onHeader.copy(alpha = 0.18f),
                        shape = CircleShape,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Forest, contentDescription = null, tint = onHeader, modifier = Modifier.size(22.dp))
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Diseña Madera",
                            style = MaterialTheme.typography.titleMedium,
                            color = onHeader,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "CIM UC",
                            style = MaterialTheme.typography.labelMedium,
                            color = onHeader.copy(alpha = 0.8f),
                            maxLines = 1
                        )
                    }
                    AccountButton(
                        usuario = usuarioActual,
                        profilePhoto = profilePhoto,
                        onHeader = onHeader,
                        onLoginClick = onLoginClick,
                        onLogoutRequest = { showLogoutConfirm = true }
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Saludo y propuesta de valor
                Text(
                    text = saludo,
                    style = MaterialTheme.typography.labelLarge,
                    color = onHeader.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "¿Qué construimos hoy?",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = onHeader
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Soluciones constructivas y guías técnicas en madera para Chile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = onHeader.copy(alpha = 0.9f)
                )

                Spacer(Modifier.height(16.dp))

                // Cifras del catálogo: dan confianza de un vistazo
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatPill("${FichaRepository.fichasMuestra.size} soluciones", onHeader)
                    StatPill("${FichaRepository.normativas.size} normas", onHeader)
                    StatPill("${FichaRepository.herramientas.size} herramientas", onHeader)
                }
            }
        }

        // ---------- Búsqueda flotante: mitad sobre el encabezado, mitad sobre el contenido ----------
        Surface(
            onClick = onSearchClick,
            shape = RoundedCornerShape(18.dp),
            color = if (isDark) colors.surfaceContainerHighest else colors.surface,
            contentColor = colors.onSurfaceVariant,
            shadowElevation = 6.dp,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val pull = SearchOverlap.roundToPx()
                    // Reporta menos altura y la dibuja más arriba: el contenido siguiente no deja hueco.
                    layout(placeable.width, placeable.height - pull) { placeable.placeRelative(0, -pull) }
                }
                .fillMaxWidth()
                .semantics { contentDescription = "Buscar soluciones en el catálogo" }
        ) {
            Row(
                modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = colors.primary)
                Text(
                    text = searchQuery.ifBlank { "Busca CLT, entrepiso, F-60…" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (searchQuery.isBlank()) colors.onSurfaceVariant else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // ---------- 2. ACCESOS RÁPIDOS ----------
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickAction(Icons.Default.GridView, "Catálogo", colors.primary, onNavigateToCatalog, Modifier.weight(1f))
            QuickAction(Icons.Default.Carpenter, "Muebles", readableAccent(Color(0xFF6D7F3A)), onNavigateToConstrucciones, Modifier.weight(1f))
            QuickAction(Icons.Default.Gavel, "Normativa", readableAccent(Color(0xFF3E7C87)), onNavigateToNormativa, Modifier.weight(1f))
            QuickAction(Icons.Default.Favorite, "Favoritos", readableAccent(Color(0xFFC62828)), onNavigateToFavorites, Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))

        // ---------- 3. ASISTENTE ----------
        AssistantCta(onClick = onOpenAssistant)

        // ---------- Historial real ----------
        if (recentFichas.isNotEmpty() || searchHistory.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    icon = Icons.Default.History,
                    title = "Continúa donde quedaste",
                    subtitle = "Tus búsquedas y fichas vistas recientemente",
                    actionLabel = "Borrar",
                    onAction = onClearHistory
                )
                Spacer(Modifier.height(8.dp))
                if (searchHistory.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(searchHistory) { query ->
                            SuggestionChip(
                                onClick = {
                                    onSearchQueryChange(query)
                                    onNavigateToCatalog()
                                },
                                icon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(query) },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                if (recentFichas.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(recentFichas, key = { it.id }) { ficha ->
                            RecentFichaChip(ficha = ficha, onClick = { onFichaClick(ficha) })
                        }
                    }
                }
            }
        }

        // ---------- 4. CATEGORÍAS ----------
        Spacer(Modifier.height(28.dp))
        SectionHeader(
            icon = Icons.Default.Category,
            title = "Explora por categoría",
            subtitle = "Encuentra el tipo de solución que necesitas",
            actionLabel = "Ver todas",
            onAction = onNavigateToCatalog,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(FichaRepository.categorias) { cat ->
                CategoriaCard(categoria = cat, onClick = { onCategoriaClick(cat.nombre) })
            }
        }

        // ---------- 5. DESTACADAS (carrusel) ----------
        if (featuredFichas.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            SectionHeader(
                icon = Icons.Default.Star,
                title = "Soluciones destacadas",
                subtitle = "Recomendadas por el CIM UC",
                accent = readableAccent(Color(0xFFE67E00)),
                actionLabel = "Ver catálogo",
                onAction = onNavigateToCatalog,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredFichas.take(6), key = { it.id }) { ficha ->
                    FeaturedCard(
                        ficha = ficha,
                        onClick = { onFichaClick(ficha) },
                        onFavoriteToggle = { onFavoriteToggle(ficha.id) }
                    )
                }
            }
        }

        // ---------- 6. PERSONALIZACIÓN ----------
        Spacer(Modifier.height(28.dp))
        if (usuarioActual != null) {
            Column {
                SectionHeader(
                    icon = Icons.Default.Person,
                    title = "Para ti",
                    subtitle = "Recomendaciones según tu perfil",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(8.dp))

                // Recurso nativo (cámara): al tocar el avatar se puede actualizar la foto de perfil
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileAvatar(
                        initials = usuarioActual.avatarIniciales,
                        photo = profilePhoto,
                        size = 52.dp,
                        onCameraClick = onTakePhoto
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            usuarioActual.nombreCompleto,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            usuarioActual.perfilOcupacion,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(usuarioActual.sugerenciasPersonalizadas, key = { it.id }) { sug ->
                        Box(Modifier.width(300.dp)) {
                            SugerenciaCard(
                                sugerencia = sug,
                                onActionClick = {
                                    if (sug.tipo.contains("Mueble")) onNavigateToConstrucciones() else onNavigateToCatalog()
                                }
                            )
                        }
                    }
                }
            }
        } else {
            LoginInvite(onLoginClick = onLoginClick)
        }

        // ---------- 7. DATO DE MADERA ----------
        Spacer(Modifier.height(28.dp))
        WoodTipCard()
    }
}

// ============================ Componentes del Inicio ============================

/** Avatar con menú de cuenta (sesión iniciada) o botón de ingreso. */
@Composable
private fun AccountButton(
    usuario: Usuario?,
    profilePhoto: Bitmap?,
    onHeader: Color,
    onLoginClick: () -> Unit,
    onLogoutRequest: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    if (usuario != null) {
        Box {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClickLabel = "Abrir menú de la cuenta") { showMenu = true }
                    .semantics { contentDescription = "Cuenta de ${usuario.username}" }
            ) {
                ProfileAvatar(
                    initials = usuario.avatarIniciales,
                    photo = profilePhoto,
                    size = 36.dp,
                    modifier = Modifier.border(2.dp, onHeader.copy(alpha = 0.6f), CircleShape)
                )
            }
            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                Text(
                    text = usuario.nombreCompleto,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).widthIn(max = 240.dp)
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Cambiar usuario") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onLoginClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Cerrar sesión") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onLogoutRequest()
                    }
                )
            }
        }
    } else {
        FilledTonalIconButton(
            onClick = onLoginClick,
            modifier = Modifier.size(48.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = onHeader.copy(alpha = 0.18f),
                contentColor = onHeader
            )
        ) {
            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = "Ingresar o crear cuenta")
        }
    }
}

/** Píldora translúcida del encabezado con una cifra del catálogo. */
@Composable
private fun StatPill(text: String, onHeader: Color) {
    Surface(color = onHeader.copy(alpha = 0.16f), contentColor = onHeader, shape = RoundedCornerShape(50)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            maxLines = 1
        )
    }
}

/** Acceso rápido: ícono en círculo de color + etiqueta corta. Área táctil holgada (≥ 88 dp de alto). */
@Composable
private fun QuickAction(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(color = accent.copy(alpha = 0.14f), shape = CircleShape) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.padding(11.dp).size(24.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

/** Tarjeta de carrusel: banda de color por categoría, título, material y desempeño clave. */
@Composable
private fun FeaturedCard(
    ficha: FichaTecnica,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    val style = categoryStyle(ficha.categoria)
    Card(
        onClick = onClick,
        modifier = Modifier.width(280.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(style.color, lerp(style.color, Color.Black, 0.28f))))
                .padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(style.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    ficha.categoria,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1
                )
                Text(
                    ficha.codigo,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1
                )
            }
            FavoriteButton(
                isFavorite = ficha.esFavorito,
                onClick = onFavoriteToggle,
                buttonSize = 44.dp,
                inactiveTint = Color.White
            )
        }
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = ficha.titulo,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${ficha.material} · ${ficha.aplicacion}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            PerformanceRow(ficha)
        }
    }
}

/** Invitación a iniciar sesión (usuario sin sesión). */
@Composable
private fun LoginInvite(onLoginClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(24.dp))
                Text("Recomendaciones para ti", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                "Crea una cuenta gratis para recibir sugerencias según tu profesión, guardar tu foto de perfil y mantener tus favoritos.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(onClick = onLoginClick, shape = RoundedCornerShape(12.dp)) {
                Text("Ingresar o crear cuenta")
            }
        }
    }
}

/** Un dato útil sobre madera que cambia cada día del año. */
@Composable
private fun WoodTipCard() {
    val tip = remember { WoodTips[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % WoodTips.size] }
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(24.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "Dato de madera del día",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    tip,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

private val WoodTips = listOf(
    "La madera gruesa resiste bien el fuego: se carboniza por fuera y esa capa protege el núcleo.",
    "Sella siempre los cantos recién cortados de la madera tratada antes de instalarla.",
    "Deja aclimatar la madera en obra unos días antes de instalarla para evitar deformaciones.",
    "Evita el contacto directo de la madera exterior con el suelo: la humedad acorta su vida útil.",
    "Una buena ventilación bajo el piso de madera previene la humedad y los hongos.",
    "El aceite penetra y deja respirar la madera; el barniz forma una capa. Elige según el uso.",
    "La madera es un material renovable que almacena carbono mientras se mantiene en uso."
)

private fun saludoSegunHora(): String {
    val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hora < 6 -> "Buenas noches"
        hora < 12 -> "Buenos días"
        hora < 20 -> "Buenas tardes"
        else -> "Buenas noches"
    }
}

/**
 * Tarjeta para mostrar una sugerencia personalizada.
 */
@Composable
fun SugerenciaCard(
    sugerencia: SugerenciaPersonalizada,
    onActionClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = { },
                    label = { Text(sugerencia.badgeTexto, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(24.dp)
                )
                Text(
                    text = sugerencia.tipo,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Text(
                text = sugerencia.titulo,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sugerencia.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = sugerencia.motivo,
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onActionClick) { Text("Ver recomendación") }
            }
        }
    }
}

/**
 * Tarjeta para representar cada categoría en el carrusel horizontal.
 */
@Composable
fun CategoriaCard(
    categoria: CategoriaItem,
    onClick: () -> Unit
) {
    val style = categoryStyle(categoria.nombre)
    Card(
        onClick = onClick,
        modifier = Modifier.widthIn(min = 140.dp, max = 200.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = style.color.copy(alpha = 0.10f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Surface(color = style.color, shape = RoundedCornerShape(12.dp)) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(8.dp).size(22.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(text = categoria.nombre, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${categoria.cantidadFichas} soluciones",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Invitación al asistente de recomendación. */
@Composable
private fun AssistantCta(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = MaterialTheme.colorScheme.tertiary, shape = CircleShape) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.padding(10.dp).size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "¿No sabes qué solución usar?",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    "Responde 2 preguntas y te recomendamos fichas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
        }
    }
}

/** Acceso rápido a una ficha vista recientemente. */
@Composable
private fun RecentFichaChip(ficha: FichaTecnica, onClick: () -> Unit) {
    val base = categoryStyle(ficha.categoria)
    val style = base.copy(color = readableAccent(base.color))
    OutlinedCard(onClick = onClick, shape = RoundedCornerShape(14.dp), modifier = Modifier.width(180.dp)) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(style.icon, contentDescription = null, tint = style.color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(ficha.codigo, style = MaterialTheme.typography.labelMedium.copy(color = style.color, fontWeight = FontWeight.Bold))
                Text(ficha.titulo, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
