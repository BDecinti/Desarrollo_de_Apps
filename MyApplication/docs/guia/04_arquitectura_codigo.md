# 04 · Arquitectura del código

> `B/` = `app/src/main/java/com/example/myapplication/`

## 1. Resumen en 6 líneas

- **Patrón:** MVVM (Model – View – ViewModel).
- **View:** Jetpack Compose (`ui/screens`, `ui/components`), sin XML de layouts.
- **ViewModel:** `DisenaMaderaViewModel` (estado general) y `AuthFormViewModel` (formulario de acceso).
- **Model/Datos:** `data/` (modelos, repositorios, almacenamiento local) + `domain/` (reglas puras).
- **Estado:** un único `DisenaMaderaUiState` (data class inmutable) expuesto como `StateFlow`.
- **No hay:** Navigation Compose, inyección de dependencias (Hilt/Koin), Room, Retrofit ni red. (Lo verifiqué en `app/build.gradle.kts:49-67`: no existen esas dependencias.)

## 2. Capas y flechas permitidas

```
 ui/screens, ui/components  ──▶  ui/viewmodel  ──▶  data/repository ──▶ data/local
        (qué se ve)              (estado + acciones)   (de dónde salen)   (SharedPreferences, archivos)
                                        │
                                        └──────────▶  domain/  (reglas puras: búsqueda, recomendador, validación, hash)
 device/  ← acceso a cámara/ubicación (lo llaman pantallas y MainActivity)
```

Regla clave que puedes defender: **`domain/` no depende de la UI** (ej. `FormValidators` dice en su comentario `FormValidators.kt:3-7` que son "funciones puras, sin dependencias de Android"), por eso se prueban con JUnit sin emulador.

## 3. MVVM explicado con TU código

### 3.1 El estado (Model de la pantalla)
`B/ui/viewmodel/DisenaMaderaViewModel.kt:41-73`:
```kotlin
data class DisenaMaderaUiState(
    val searchQuery: String = "",
    val selectedCategoria: String? = null,
    val favoriteIds: Set<String> = emptySet(),
    val detailStack: List<String> = emptyList(),
    val currentTab: Int = Tabs.INICIO,
    ...
)
```
Una `data class` inmutable: para cambiarla se hace `copy(...)`. Tiene propiedades calculadas: `selectedFichaId` (`:74`, último de `detailStack`) y `activeFiltersCount` (`:76`).

### 3.2 El ViewModel (guarda y modifica el estado)
```kotlin
private val _uiState = MutableStateFlow(DisenaMaderaUiState())      // :105 (privado, mutable)
val uiState: StateFlow<DisenaMaderaUiState> = _uiState.asStateFlow() // :106 (público, solo lectura)

fun onSearchQueryChanged(query: String) {                            // :154
    _uiState.update { it.copy(searchQuery = query) }
}
```
Patrón: **estado privado mutable + público de solo lectura**. La UI nunca cambia el estado directamente; llama funciones.

### 3.3 Estado derivado (listas filtradas)
```kotlin
val filteredFichas: StateFlow<List<FichaTecnica>> = _uiState                 // :135
    .map { state -> conFavorito(filtrar(FichaRepository.fichasMuestra, state), state.favoriteIds) }
    .stateIn(sharingScope ?: viewModelScope, SharingStarted.Eagerly, FichaRepository.fichasMuestra)
```
Cada vez que cambia `uiState`, se recalcula la lista filtrada. `filtrar` (`:139-146`) usa `BuscadorFichas.coincide` + 4 filtros. `allFichas` (`:130`) es lo mismo sin filtros (para favoritos, destacados, recientes).

### 3.4 La View lee el estado
`B/MainActivity.kt:140-143`:
```kotlin
val uiState by viewModel.uiState.collectAsState()
val filteredFichas by viewModel.filteredFichas.collectAsState()
```
`collectAsState()` convierte el `StateFlow` en estado de Compose: **cuando cambia, la pantalla se redibuja sola** (recomposición).

### 3.5 La View avisa eventos
`MainActivity.kt:317`:
```kotlin
onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
```
Flujo de datos: **evento sube (callback) → ViewModel cambia estado → estado baja → UI se redibuja**. Esto se llama *flujo de datos unidireccional* (UDF) y *state hoisting* (el estado vive arriba, las pantallas hijas solo reciben valores y lambdas).

## 4. Navegación (sin librería)

No hay `NavHost`. La navegación es **por estado**, todo en `MainActivity.kt`:

| Mecanismo | Dónde | Cómo funciona |
|---|---|---|
| Pestañas | `Tabs` (`ViewModel.kt:30-36`), `bottomTabs` (`MainActivity.kt:126`), `AnimatedContent(targetState = uiState.currentTab)` (`:308`) | `selectTab(i)` cambia `currentTab`; el `when(tabIndex)` (`:314`) elige la pantalla. |
| Detalle | `detailStack: List<String>` (`ViewModel.kt:49`) + `AnimatedVisibility(visible = selectedFicha != null)` (`MainActivity.kt:470`) | `openFicha(id)` (`ViewModel.kt:245`) apila; `closeFicha()` (`:262`) desapila. Una **pila** permite ficha → relacionada → relacionada y volver atrás. |
| Comparador / Asistente | booleans `isCompareOpen`, `isAssistantOpen` + `AnimatedVisibility` (`MainActivity.kt:509`, `:529`) | Capas a pantalla completa. |
| Hojas (normativa, herramienta, filtros) | `selectedNormativaId`, `selectedHerramientaId`, `isFilterDialogOpen` | `ModalBottomSheet` si el id/booleano está activo (`MainActivity.kt:562-596`). |
| Botón "atrás" | 4 `BackHandler` (`MainActivity.kt:225-233`) | Cierra primero la capa de más arriba (asistente → comparador → detalle → vuelve a Inicio). |
| Conservar scroll/estado por pestaña | `rememberSaveableStateHolder` (`:155`) y `SaveableStateProvider` (`:313`) + `ScrollState` hoisted (`:149-153`) | No se pierde la posición al cambiar de pestaña. |

## 5. Persistencia y acceso a datos

| Qué | Clase | Cómo |
|---|---|---|
| Datos de fichas/normas/etc. | `FichaRepository` (`object`) | Listas **en memoria**, escritas en el código. Listas derivadas con `by lazy` (`:24-38`) para filtros. |
| Favoritos, usuario logueado, zona, historial | `PreferencesManager` | `SharedPreferences` "disena_madera_prefs" (`:9`). Listas guardadas como un String con separador `\u001F` (`:21`). |
| Usuarios registrados | `UserStorage` | `SharedPreferences` "disena_madera_users" con un arreglo **JSON** (`:27-61`). |
| Contraseñas | `PasswordHasher` | `"sal:hash"` con SHA-256 + sal aleatoria de 16 bytes (`:12-13`, `:23-27`). Comparación en tiempo constante `MessageDigest.isEqual` (`:20`). |
| Foto de perfil | `ProfilePhotoStorage` | JPG en `filesDir/profile_photos/<usuario>.jpg`, 512 px (`:16`, `:88`). |

⚠️ Los usuarios **demo** (`usuariosDemo`, `FichaRepository.kt:679`) tienen la contraseña en texto plano en el código (ej. `"maderas123"`, `:683`). Es aceptable para una demo, pero es un punto que el profesor puede notar.

**Inyección de dependencias:** no hay framework. El ViewModel crea sus dependencias a mano con `runCatching { ... }.getOrNull()` (`ViewModel.kt:96-103`); por eso son opcionales (`PreferencesManager?`) y se usa `prefsManager?.…`. El constructor admite un `sharingScope` opcional "para tests JVM" (`:85-89`): es la única inyección, y está pensada para los tests.

**Hilos:** la foto se carga/guarda en `Dispatchers.IO` dentro de `viewModelScope.launch` (`:384`, `:395`).

## 6. Archivo por archivo

### 6.1 Entrada
| Archivo | Qué contiene | Quién lo llama |
|---|---|---|
| `MainActivity.kt` | `MainActivity` (`:108`), `BottomTab`/`bottomTabs` (`:124-132`), `MainAppScreen` (`:136`), `CompareBar` (`:637`) | Android (por el `intent-filter` del manifest) |

### 6.2 `data/`
| Archivo | Clases / funciones | Quién lo llama |
|---|---|---|
| `models/FichaModels.kt` | `FichaTecnica`, `CategoriaItem`, `NormativaItem`, `HerramientaCalculo`, `RecomendacionMadera`, `ConstruccionBasica`, `SugerenciaPersonalizada`, `Usuario` | Todos |
| `repository/FichaRepository.kt` | `object`: `categorias`, `sistemasConstructivos`, `materiales`, `aplicaciones`, `TODOS/TODAS`, `fichaById`, `normativaById`, `herramientaById`, `fichasConNormativa`, `fichasConHerramienta`, listas de datos | ViewModel, `MainActivity`, `NormativaScreen`, `ConstruccionesBasicasScreen`, `AuthRepository` |
| `repository/AuthRepository.kt` | `findUser`, `isUsernameTaken`, `authenticate`, `register`, `StoredUser.toUsuario()` | `DisenaMaderaViewModel`, `AuthFormViewModel` |
| `local/PreferencesManager.kt` | get/save de favoritos, usuario, zona, historial, `clearAll` | `DisenaMaderaViewModel` |
| `local/UserStorage.kt` | `StoredUser`, `getAll`, `find`, `save` | `AuthRepository` |
| `local/ProfilePhotoStorage.kt` | `load`, `saveFromCapture`, `rotateIfNeeded` | `DisenaMaderaViewModel` |

### 6.3 `domain/`
| Archivo | Contenido | Quién lo llama |
|---|---|---|
| `ficha/Desempeno.kt` | `Desempeno`, `DesempenoParser` (regex `F-(\d+)`, `U = x`, `STC n`), `BuscadorFichas` (`normalizar`, `coincide`) | ViewModel (`filtrar`), `FichaRecommender`, pantallas de comparación |
| `recommendation/FichaRecommender.kt` | `UsoObjetivo`, `Prioridad`, `CriteriosRecomendacion`, `Recomendacion`, `FichaRecommender.recomendar/evaluar` | `AssistantScreen` |
| `tools/CalculosSimulados.kt` | `transmitanciaMuro`, `zonasQueCumplen`, `alturaVigaMle`, `profundidadCarbonizada`, `seccionResidual` | `RelatedSheets.kt` (`HerramientaSheet`) |
| `climate/ClimateZone.kt` | enum + `fromCoordinates`, `fromLabel` | ViewModel, `ClimateZoneCard` |
| `security/PasswordHasher.kt` | `hash`, `verify` | `AuthRepository` |
| `validation/FormValidators.kt` | `loginUsername`, `registerUsername`, `registerPassword`, `confirmPassword`, `fullName`, `optionalText`, `passwordStrength`… | `AuthFormViewModel` |
| `validation/ValidationResult.kt` | `ValidationResult`, `Valid`, `invalid(msg)` | `FormValidators` |

### 6.4 `device/`
| Archivo | Contenido | Quién lo llama |
|---|---|---|
| `CameraAction.kt` | `rememberCameraAction(onPhotoCaptured, onError): () -> Unit` | `MainAppScreen` (`MainActivity.kt:207`) → pasa `takeProfilePhoto` a `HomeScreen` |
| `LocationAction.kt` | `LocationFetcher.isLocationEnabled/getCurrent`, `rememberLocationAction` | `ClimateZoneCard` (`:63`) |
| `PermissionDeniedDialog.kt` | Diálogo con botón "Abrir ajustes" (`Settings.ACTION_APPLICATION_DETAILS_SETTINGS`) | `CameraAction`, `LocationAction` |

### 6.5 `ui/viewmodel/`
| Archivo | Contenido |
|---|---|
| `DisenaMaderaViewModel.kt` | `Tabs`, `TipoFiltro`, `DisenaMaderaUiState`, `DisenaMaderaViewModel` con acciones: búsqueda (`onSearchQueryChanged`, `commitSearch`), filtros (`onCategoriaSelected`, `applyCategoria`, `applyQuickFilter`, `resetFilters`), `toggleFavorite`, detalle (`openFicha`, `closeFicha`), comparador (`toggleCompare`, `clearCompare`, `restoreCompare`, `MAX_COMPARE = 3`), sesión (`login`, `registerAndLogin`, `logout`), cámara (`onProfilePhotoCaptured`), ubicación (`onLocationDetected`) |
| `AuthFormViewModel.kt` | `AuthMode`, `AuthField`, `AuthFormState`, VM: `onFieldChange`, `onFieldBlur`, `setMode`, `submit` (devuelve Boolean), `reset`; valida con `FormValidators` |

### 6.6 `ui/screens/`
| Archivo | Composable principal | Detalles |
|---|---|---|
| `HomeScreen.kt` | `HomeScreen` (`:65`), `SugerenciaCard` (`:498`), `CategoriaCard` (`:577`), `AssistantCta` (`:614`), `RecentFichaChip` (`:655`) | Encabezado "madera", login/avatar/cámara, historial, sugerencias del usuario, categorías, destacados |
| `CatalogScreen.kt` | `CatalogScreen` (`:52`) | `LazyColumn` (`:104`), búsqueda con `ImeAction.Search` (`:151`), `animateItem()` (`:250`) |
| `DetailScreen.kt` | `DetailScreen` (`:58`) + privados `MetricTile`, `SectionCard`, `DataRow`, `LinkRow`, `RelatedFichaCard`, `DocumentoSimuladoDialog`, `textoCompartir` | Compartir (`:108-116`), háptico (`:110`, `:254`, `:271`) |
| `CompareScreen.kt` | `CompareScreen` (`:36`), `CompareLabel`, `CompareCell` | Tabla lado a lado; resalta el mejor valor (`isBest`) |
| `AssistantScreen.kt` | `AssistantScreen` (`:31`), `StepTitle` | 3 preguntas → `FichaRecommender.recomendar` |
| `ConstruccionesBasicasScreen.kt` | `ConstruccionesBasicasScreen` (`:52`), `ConstruccionCard` (`:259`), `RecomendacionMaderaCard` (`:415`) | Filtros con `rememberSaveable` (`:58-61`), `ClimateZoneCard` (`:121`) |
| `NormativaScreen.kt` | `NormativaScreen` (`:29`), `ResourceCard`, `ScreenHeader` (`:126`, reutilizado por otras pantallas) | `SingleChoiceSegmentedButtonRow` Normativa/Herramientas |
| `FavoritesScreen.kt` | `FavoritesScreen` (`:24`) | Muestra `EmptyState` si no hay favoritos |

### 6.7 `ui/components/`
| Archivo | Componente | Usado por |
|---|---|---|
| `FichaCard.kt` | `FichaCard` | Catálogo, Favoritos, Inicio |
| `FavoriteButton.kt` | Corazón con animación de rebote (`spring`) y háptico | `FichaCard`, `DetailScreen` |
| `PerformanceBadge.kt` | `PerformanceBadge`, `PerformanceRow`, `resumenFuego/Termico/Acustico/Corto` | `FichaCard`, `AssistantScreen`, `DetailScreen`, `CompareScreen` |
| `CategoryStyle.kt` | `categoryStyle(categoria)` (color + ícono), `readableAccent`, `PerformanceColors` | Casi todas las pantallas |
| `FilterDialog.kt` | `FilterSheet` (hoja de filtros) | `MainActivity.kt:581` |
| `RelatedSheets.kt` | `NormativaSheet`, `HerramientaSheet` (+ `CalculadoraU`, `PredimensionadorViga`, `VerificadorCarbonatacion`), `FichaLinkRow` | `MainActivity.kt:563`, `:571` |
| `LoginDialog.kt` | `LoginDialog` (formulario login/registro con `.shake`) | `MainActivity.kt:600` |
| `ValidatedTextField.kt` | Campo con error/éxito | `LoginDialog` |
| `ProfileAvatar.kt` | Avatar con iniciales/foto y botón cámara | `HomeScreen` (`:191`, `:354`) |
| `ClimateZoneCard.kt` | Tarjeta de zona + botón "detectar ubicación" | `ConstruccionesBasicasScreen` |
| `EmptyState.kt` | Estado vacío con ícono | Catálogo, Muebles, Favoritos |
| `SectionHeader.kt` | Título de sección | `HomeScreen` |
| `Animations.kt` | `object Motion` (duraciones/curvas/transiciones) y `Modifier.shake(trigger)` | `MainActivity`, `LoginDialog` |

### 6.8 `ui/theme/`
- `Color.kt`: paleta (ej. `TimberBrownPrimary = 0xFF6B4226`, `Color.kt:8`).
- `Theme.kt`: `DarkColorScheme` (`:17`), `LightColorScheme` (`:45`), `AppShapes` (`:73`), `DisenaMaderaTheme` (`:82`). `dynamicColor = false` por defecto (`:84`) → no usa colores del fondo de pantalla. Sigue el modo claro/oscuro del sistema (`isSystemInDarkTheme()`, `:83`).
- `Type.kt`: `Typography` (`:10`).

## 7. Detalle de las funciones más preguntables

### Búsqueda tolerante (`domain/ficha/Desempeno.kt:43-60`)
`normalizar` pasa a minúsculas y quita tildes (`Normalizer.Form.NFD` + regex `\p{M}+`). `coincide` parte la consulta en palabras y exige que **todas** estén en el texto de la ficha (`palabras.all { texto.contains(it) }`). Por eso "muro exterior" encuentra "Muro Exterior".

### Recomendador (`FichaRecommender.kt:47-93`)
1. Filtra por uso (`aplicaA`) y por fuego mínimo.
2. Puntaje base 40 (`:66`); suma según prioridad: fuego `minutos/2`, térmico `(1 - U) * 60`, acústico `STC - 30`, rapidez +30 si es CLT/MLE/SIP.
3. +5 si es destacada (`:90`). Ordena y devuelve las 3 mejores. Cada resultado trae `motivos` para explicar.

### Zona climática (`ClimateZone.kt:33-40`)
Dentro de Chile (lat -56…-17, lon -76…-66) y por latitud: `> -32` Cálido y Seco; `> -38.5` Templado; si no, Húmedo. ⚠️ El propio código dice que es una aproximación, no una zonificación oficial (`:29-30`).

### Cálculo U (`CalculosSimulados.kt:20-23`)
`U = 1 / (R_superficies + R_OSB + R_yeso + R_aislación)`, con `R_aislación = espesor(m) / 0.040`.

### Foto de perfil (`ProfilePhotoStorage.kt:32-68`)
Lee tamaño → submuestrea (`inSampleSize`) → corrige rotación EXIF → recorta cuadrado → escala a 512 → guarda JPG calidad 90 → borra el temporal.

👉 Siguiente: `05_ciclo_de_vida_y_flujo.md`.
