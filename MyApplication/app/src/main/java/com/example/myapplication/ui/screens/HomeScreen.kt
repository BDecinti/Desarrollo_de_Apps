package com.example.myapplication.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Forest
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.models.CategoriaItem
import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.data.models.SugerenciaPersonalizada
import com.example.myapplication.data.models.Usuario
import com.example.myapplication.data.repository.FichaRepository
import com.example.myapplication.ui.components.FichaCard
import com.example.myapplication.ui.components.ProfileAvatar
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.components.readableAccent
import com.example.myapplication.ui.components.categoryStyle

/**
 * Pantalla Principal (Inicio).
 * Organizada en bloques visuales claros para facilitar el descubrimiento intuitivo de contenidos.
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
    onSearchClick: () -> Unit = onNavigateToCatalog,
    scrollState: ScrollState = rememberScrollState()
) {
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showAccountMenu by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    // El encabezado es siempre un fondo madera oscuro con texto claro, en tema claro y oscuro:
    // en claro usa el primario; en oscuro el contenedor primario (el primario oscuro es un ámbar claro).
    val isDark = colors.background.luminance() < 0.5f
    val headerBase = if (isDark) colors.primaryContainer else colors.primary
    val headerAccent = if (isDark) colors.tertiaryContainer else colors.tertiary
    val onHeader = if (isDark) colors.onPrimaryContainer else colors.onPrimary
    // Degradado sutil: del color base hacia un toque de verde
    val headerBrush = remember(headerBase, headerAccent) {
        Brush.linearGradient(listOf(headerBase, lerp(headerBase, headerAccent, 0.35f)))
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
        // --- 1. BANNER ENCABEZADO (HERO HEADER) ---
        Surface(
            color = Color.Transparent,
            contentColor = onHeader,
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBrush)
                    // El encabezado se dibuja detrás de la barra de estado, pero su contenido queda por debajo
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                // Fila de Marca y Estado de Usuario
                // Fila de marca: el título toma el espacio libre y nunca se envuelve; la sesión usa
                // controles de tamaño fijo, así nada depende del largo del nombre de usuario.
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
                            Icon(
                                imageVector = Icons.Default.Forest,
                                contentDescription = null,
                                tint = onHeader,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Diseña Madera",
                            style = MaterialTheme.typography.titleLarge,
                            color = onHeader,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "CIM UC",
                            style = MaterialTheme.typography.labelMedium,
                            color = onHeader.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (usuarioActual != null) {
                        // Avatar (48 dp de área táctil) que abre el menú de la cuenta
                        Box {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(onClickLabel = "Abrir menú de la cuenta") { showAccountMenu = true }
                                    .semantics { contentDescription = "Cuenta de ${usuarioActual.username}" }
                            ) {
                                ProfileAvatar(
                                    initials = usuarioActual.avatarIniciales,
                                    photo = profilePhoto,
                                    size = 36.dp,
                                    modifier = Modifier.border(2.dp, onHeader.copy(alpha = 0.6f), CircleShape)
                                )
                            }
                            DropdownMenu(expanded = showAccountMenu, onDismissRequest = { showAccountMenu = false }) {
                                Text(
                                    text = usuarioActual.nombreCompleto,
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
                                        showAccountMenu = false
                                        onLoginClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Cerrar sesión") },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                                    onClick = {
                                        showAccountMenu = false
                                        showLogoutConfirm = true
                                    }
                                )
                            }
                        }
                    } else {
                        // Mismo tamaño que el avatar: el título nunca queda recortado por el botón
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

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Explora soluciones constructivas y guías técnicas en madera certificadas para Chile",
                    style = MaterialTheme.typography.bodyMedium,
                    color = onHeader.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Búsqueda rápida: abre el catálogo con el campo ya enfocado (una sola búsqueda en la app)
                Surface(
                    onClick = onSearchClick,
                    shape = RoundedCornerShape(16.dp),
                    // Claro: campo blanco sobre madera. Oscuro: superficie elevada coherente con el fondo oscuro
                    color = if (isDark) colors.surfaceContainerHighest else colors.surface,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Buscar soluciones en el catálogo" }
                ) {
                    Row(
                        modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null)
                        Text(
                            text = searchQuery.ifBlank { "Busca CLT, entrepiso, F-60…" },
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (searchQuery.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- ASISTENTE DE RECOMENDACIÓN ---
        AssistantCta(onClick = onOpenAssistant)

        // --- HISTORIAL REAL: fichas vistas y búsquedas recientes ---
        if (recentFichas.isNotEmpty() || searchHistory.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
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

        Spacer(modifier = Modifier.height(24.dp))

        // --- 2. SECCIÓN DE PERSONALIZACIÓN Y PERFIL ---
        if (usuarioActual != null) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                // Título de Sección
                Text(
                    text = "Tu perfil y recomendaciones",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header de Usuario
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Recurso nativo (cámara): al tocar el avatar se puede actualizar la foto de perfil
                            ProfileAvatar(
                                initials = usuarioActual.avatarIniciales,
                                photo = profilePhoto,
                                size = 56.dp,
                                onCameraClick = onTakePhoto
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = usuarioActual.nombreCompleto,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = usuarioActual.perfilOcupacion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            // "Cambiar usuario" vive ahora en el menú del avatar del encabezado
                        }

                        HorizontalDivider()

                        // Tarjetas de Sugerencias
                        usuarioActual.sugerenciasPersonalizadas.forEach { sug ->
                            SugerenciaCard(
                                sugerencia = sug,
                                onActionClick = {
                                    if (sug.tipo.contains("Mueble")) {
                                        onNavigateToConstrucciones()
                                    } else {
                                        onNavigateToCatalog()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // Invitación a Iniciar Sesión
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sugerencias Personalizadas",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Inicia sesión o crea una cuenta para recibir recomendaciones según tu profesión.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onLoginClick,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ingresar")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 3. CATEGORÍAS PRINCIPALES ---
        Column {
            SectionHeader(
                icon = Icons.Default.Category,
                title = "Categorías",
                subtitle = "Explora por tipo de solución",
                actionLabel = "Ver todas",
                onAction = onNavigateToCatalog,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(FichaRepository.categorias) { cat ->
                    CategoriaCard(
                        categoria = cat,
                        onClick = { onCategoriaClick(cat.nombre) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 4. SOLUCIONES DESTACADAS ---
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(
                icon = Icons.Default.Star,
                title = "Destacadas",
                subtitle = "Recomendadas por el CIM UC",
                accent = readableAccent(Color(0xFFE67E00)),
                actionLabel = "Ver catálogo",
                onAction = onNavigateToCatalog
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                featuredFichas.take(4).forEach { ficha ->
                    FichaCard(
                        ficha = ficha,
                        onClick = { onFichaClick(ficha) },
                        onFavoriteToggle = { onFavoriteToggle(ficha.id) }
                    )
                }
            }
        }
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
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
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
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Text(
                text = sugerencia.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onActionClick) {
                    Text("Ver recomendación")
                }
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Surface(color = style.color, shape = RoundedCornerShape(12.dp)) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(8.dp).size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
