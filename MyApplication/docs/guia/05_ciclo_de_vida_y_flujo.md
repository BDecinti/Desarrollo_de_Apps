# 05 · Ciclo de vida y flujo: del ícono a la primera pantalla

> `B/` = `app/src/main/java/com/example/myapplication/`

## 1. Resumen rápido

```
Tocas el ícono
 → Android crea el proceso de la app
 → (no hay clase Application propia: se usa la de Android por defecto)
 → Android lee el Manifest, busca la Activity con MAIN + LAUNCHER → MainActivity
 → MainActivity.onCreate()
      → enableEdgeToEdge()
      → setContent { DisenaMaderaTheme { MainAppScreen(...) } }
           → se crean los 2 ViewModel (al primer uso)
           → DisenaMaderaViewModel.init carga favoritos, sesión, historial desde SharedPreferences
           → Compose dibuja MainAppScreen → pestaña INICIO → HomeScreen
```

## 2. Paso a paso con líneas reales

### Paso 1 — El sistema decide qué abrir
`AndroidManifest.xml:35-39`:
```xml
<intent-filter>
    <action android:name="android.intent.action.MAIN" />
    <category android:name="android.intent.category.LAUNCHER" />
</intent-filter>
```
`MAIN` + `LAUNCHER` = "esta Activity es la que se abre al tocar el ícono". El ícono y el nombre salen de `android:icon="@mipmap/ic_launcher"` y `android:label="@string/app_name"` (`:23-24`).

### Paso 2 — Application
**No hay clase `Application` propia.** En `AndroidManifest.xml:18-27` la etiqueta `<application>` no tiene `android:name`, así que Android usa la clase base `android.app.Application`. Consecuencia: no hay código tuyo que corra "antes" de la Activity (ni inicialización de librerías, ni DI).

### Paso 3 — Ventana inicial y tema
Mientras Android prepara la Activity muestra la ventana con el tema `Theme.MyApplication` (`res/values/themes.xml:4`, padre `android:Theme.Material.Light.NoActionBar`). ⚠️ No encontré un tema de *splash screen* específico; no sé exactamente qué ve el usuario en el primer instante en tu versión de Android (depende del sistema).

### Paso 4 — `MainActivity.onCreate`
`B/MainActivity.kt:108-122`:
```kotlin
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
```
- `ComponentActivity`: Activity moderna que soporta Compose, ViewModel y `BackHandler`.
- `by viewModels()`: delegado **perezoso**; el ViewModel se crea la primera vez que se usa (dentro de `setContent`) y **sobrevive a rotaciones**.
- `enableEdgeToEdge()` (`:115`): la app dibuja detrás de la barra de estado y la de navegación (por eso hay `statusBarsPadding` y `navigationBarsPadding` en `MainActivity.kt`).
- `setContent { ... }` (`:116`): aquí empieza **Compose**. No hay `setContentView(R.layout...)` porque no hay layouts XML.
- `DisenaMaderaTheme` (`B/ui/theme/Theme.kt:82`): aplica colores, formas y tipografía; elige claro/oscuro según el sistema.

> ¿Cómo crea Android el `DisenaMaderaViewModel` si su constructor pide `Application`? Hereda de `AndroidViewModel` y declara `@JvmOverloads constructor(application: Application, sharingScope: CoroutineScope? = null)` (`DisenaMaderaViewModel.kt:85-89`). `@JvmOverloads` genera también un constructor que solo recibe `Application`, el que la fábrica por defecto sabe usar. ⚠️ Es mi interpretación del mecanismo; el código solo confirma que ambos ViewModel extienden `AndroidViewModel`.

### Paso 5 — Se construye el ViewModel
`DisenaMaderaViewModel.kt:96-122`:
1. Crea (`runCatching`) `PreferencesManager`, `AuthRepository`, `ProfilePhotoStorage` (`:96-103`).
2. `_uiState` arranca con valores por defecto (`:105`): pestaña `INICIO`, sin filtros.
3. Bloque `init` (`:108-124`): lee de `SharedPreferences` los **favoritos** (si no hay, usa `ft_001` y `ft_003`, `:110`), el **usuario guardado** (`:111-112`), la **zona climática**, el **historial** y las **fichas recientes**, y los mete en `uiState` con `copy`. Si hay usuario, lanza la carga de su foto en `Dispatchers.IO` (`:123`, `:382-390`).
4. `allFichas` y `filteredFichas` (`:130-137`) se calculan y quedan listos (`SharingStarted.Eagerly`: empiezan de inmediato).

### Paso 6 — Compose dibuja `MainAppScreen`
`MainActivity.kt:136-…`:
1. `collectAsState()` de los estados (`:140-143`).
2. Crea estados de scroll (`:149-153`) y el `SnackbarHostState` (`:145`).
3. Registra `LaunchedEffect`s (efectos secundarios): bienvenida de 4,5 s (`:158`), snackbars (`:165`), reset del formulario (`:174`).
4. Registra los `BackHandler` (`:225-233`).
5. Dibuja un `Scaffold` con `NavigationBar` (`:269-299`) y, dentro, `AnimatedContent` por pestaña (`:308`). Como `currentTab` vale `Tabs.INICIO = 0`, el `when` (`:314`) elige `HomeScreen(...)` (`:315`).
6. Encima, capas condicionales (bienvenida, detalle, comparador, asistente, snackbar) que solo se ven si su estado lo pide.

**Resultado:** ves la pantalla de Inicio.

## 3. Ciclo de vida de la Activity (qué pasa al rotar o minimizar)

| Evento | Qué ocurre en tu app |
|---|---|
| Minimizar / volver | La Activity pasa por `onStop` / `onStart`. No sobrescribes esos métodos (solo `onCreate`). El estado sigue en el ViewModel. |
| **Rotar la pantalla** | La Activity se **destruye y se recrea**: se vuelve a llamar `onCreate`. El **ViewModel se conserva** (mismo `uiState`), por eso favoritos/filtros no se pierden. El estado puramente visual usa `rememberSaveable` (ej. `ConstruccionesBasicasScreen.kt:58-61`, `NormativaScreen.kt:34`, `CameraAction.kt:32`). |
| Cerrar la app y reabrir | Se pierde todo el `uiState` en memoria, **salvo lo guardado en `SharedPreferences`**: favoritos, usuario logueado, zona climática, historial y fichas recientes. Filtros, pestaña, comparador **no** se guardan. |
| Cerrar sesión | `logout()` (`ViewModel.kt:419`) borra `key_logged_username`. |

## 4. Ciclo de vida de Compose (conceptos que usas)

| Concepto | Dónde lo usas | Para qué |
|---|---|---|
| **Composición / recomposición** | Todo | Compose ejecuta tus `@Composable`; si cambia un estado leído, vuelve a ejecutar solo lo afectado. |
| `remember` | `val snackbarHostState = remember { SnackbarHostState() }` (`MainActivity.kt:145`) | Guardar un valor entre recomposiciones. |
| `rememberSaveable` | `NormativaScreen.kt:34` | Igual, pero sobrevive a rotación. |
| `collectAsState()` | `MainActivity.kt:140` | Convertir `StateFlow` → estado de Compose. |
| `LaunchedEffect(key)` | `MainActivity.kt:158` | Ejecutar una corrutina cuando cambia `key`. Ej.: esperar 4,5 s y ocultar el banner. |
| `SideEffect` | `MainActivity.kt:221`, `:245` | Código que corre tras cada recomposición exitosa (ej. cambiar el color de los íconos de la barra de estado). |
| `rememberLauncherForActivityResult` | `CameraAction.kt:35`, `:53`; `LocationAction.kt:90` | Pedir permisos / abrir la cámara y recibir el resultado. |

## 5. Flujos concretos (para explicar en la defensa)

### 5.1 "Buscar una ficha"
1. Tocas el buscador de Inicio → `onSearchClick = { viewModel.openCatalogSearch() }` (`MainActivity.kt:334`).
2. `openCatalogSearch()` (`ViewModel.kt:321`) cambia `currentTab = CATALOGO` y `searchFocusPending = true`.
3. `CatalogScreen` ve `searchFocusPending`, pide foco (`FocusRequester.requestFocus`, `CatalogScreen.kt:81-88`) y llama `onSearchFocusConsumed` → `consumeSearchFocus()`.
4. Escribes → `onSearchQueryChanged` → cambia `searchQuery` → se recalcula `filteredFichas` (`ViewModel.kt:135`) → la lista se actualiza.
5. Enter (`ImeAction.Search`) → `commitSearch()` guarda la búsqueda en el historial (máx. 8, `MAX_HISTORY`).

### 5.2 "Marcar favorito"
1. Toca el corazón → `onFavoriteToggle(id)` (`MainActivity.kt:191`).
2. `viewModel.toggleFavorite(id)` (`ViewModel.kt:235`) → actualiza `favoriteIds` y llama `prefsManager?.saveFavoriteIds(...)` → persistido.
3. Si lo estaba quitando, aparece un Snackbar con **Deshacer** (`showUndo`, `MainActivity.kt:179-198`).
4. La insignia de la pestaña Favoritos muestra el conteo (`MainActivity.kt:281-283`).

### 5.3 "Iniciar sesión"
1. Botón en Inicio → `setLoginDialogOpen(true)` → se muestra `LoginDialog` (`MainActivity.kt:599`).
2. Al enviar: `authFormViewModel.submit()` valida con `FormValidators` (`AuthFormViewModel.kt:100`); si hay errores, `shakeCount++` dispara `Modifier.shake` (`Animations.kt:68`).
3. Si es válido → `viewModel.login(...)` (`ViewModel.kt:335`) → `AuthRepository.authenticate` → compara con usuarios demo o con el hash guardado (`PasswordHasher.verify`).
4. `startSession` (`:366`) guarda el usuario, cierra el diálogo y muestra "Hola, Nombre" 4,5 s.

### 5.4 "Foto de perfil"
1. Toca el avatar (con sesión) → `onTakePhoto` → la función devuelta por `rememberCameraAction`.
2. Verifica cámara (`hasSystemFeature`, `CameraAction.kt:67`) → verifica permiso (`:70`) → si falta, lo pide (`:72`).
3. Concedido → crea URI con `FileProvider` (`:45`) → `TakePicture` (`:47`).
4. Resultado → `onPhotoCaptured(File)` → `viewModel.onProfilePhotoCaptured` → `ProfilePhotoStorage.saveFromCapture` en `Dispatchers.IO` → actualiza `profilePhoto` en el estado.

### 5.5 "Detectar zona climática"
Pestaña **Muebles** → `ClimateZoneCard` → `rememberLocationAction` (`ClimateZoneCard.kt:63`): permiso → ¿GPS activo? (`LocationAction.kt:75`) → **una** lectura (`LocationManagerCompat.getCurrentLocation`, `:47`) → `ClimateZone.fromCoordinates` → se guarda (`onLocationDetected`, `ViewModel.kt:408`) y se filtran las maderas por clima.

👉 Siguiente: `06_como_modificar.md`.
