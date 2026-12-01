# 00 · Visión general de "Diseña Madera"

> **Convención de rutas:** en toda la guía, `B/` significa
> `app/src/main/java/com/example/myapplication/`. Ejemplo: `B/MainActivity.kt` =
> `app/src/main/java/com/example/myapplication/MainActivity.kt`.
> Los números `:123` son líneas reales del código al momento de escribir la guía (si editas el archivo, se pueden correr).

## 1. ¿Qué hace la app?

Es una app Android (MVP académico, ramo DSY1105 de Duoc UC) basada en el caso *Diseña Madera · CIM UC* (así lo dice `../README.md`).
Sirve para **buscar, filtrar, comparar y consultar soluciones constructivas en madera** (muros, entrepisos, techumbres…), con sus fichas técnicas, normativa chilena y herramientas de cálculo **simuladas**.

**Importante para la defensa:** todos los datos son **de prueba y están escritos en el código** (no hay internet, API ni base de datos). Están en `B/data/repository/FichaRepository.kt`:

| Dato | Dónde | Cantidad |
|---|---|---|
| Fichas técnicas (`fichasMuestra`) | `FichaRepository.kt:55` | 16 (`ft_001`…`ft_016`) |
| Normativas (`normativas`) | `FichaRepository.kt:378` | 8 (`norm_1`…`norm_8`) |
| Herramientas de cálculo (`herramientas`) | `FichaRepository.kt:445` | 3 (`herr_1`…`herr_3`) |
| Construcciones básicas / muebles | `FichaRepository.kt:466` | `construccionesBasicas` |
| Usuarios demo | `FichaRepository.kt:679` | 3 (`usr_001`…`usr_003`) |

## 2. ¿Para quién es?

Según el README: profesionales y estudiantes de construcción en madera. Además hay perfiles demo
(ej. `carpintero` / "Carpintero Mueblista & Diseñador de Interiores", `FichaRepository.kt:681-686`).

## 3. Pantallas principales

La app tiene **una sola Activity** (`MainActivity`) y 5 pestañas en la barra inferior (definidas en `B/MainActivity.kt:126-132`):

| Pestaña | Composable | Archivo | Qué muestra |
|---|---|---|---|
| Inicio | `HomeScreen` | `B/ui/screens/HomeScreen.kt:65` | Encabezado con login/avatar, buscador, botón al asistente, historial, sugerencias personalizadas, categorías, fichas destacadas |
| Catálogo | `CatalogScreen` | `B/ui/screens/CatalogScreen.kt:52` | Buscador, chips de categoría, filtros avanzados, lista de fichas |
| Muebles | `ConstruccionesBasicasScreen` | `B/ui/screens/ConstruccionesBasicasScreen.kt:52` | Muebles/estructuras simples + recomendación de maderas según clima (usa ubicación) |
| Normativa | `NormativaScreen` | `B/ui/screens/NormativaScreen.kt:29` | Lista de normas y herramientas (selector Normativa / Herramientas) |
| Favoritos | `FavoritesScreen` | `B/ui/screens/FavoritesScreen.kt:24` | Fichas guardadas con el corazón |

Además hay **capas que se abren encima** (no son pestañas), todas controladas desde `MainActivity.kt`:

| Capa | Composable | Se abre con |
|---|---|---|
| Detalle de ficha | `DetailScreen` (`DetailScreen.kt:58`) | `viewModel.openFicha(id)` |
| Comparador (2–3 fichas) | `CompareScreen` (`CompareScreen.kt:36`) | `viewModel.setCompareOpen(true)` |
| Asistente de recomendación | `AssistantScreen` (`AssistantScreen.kt:31`) | `viewModel.setAssistantOpen(true)` |
| Hoja de filtros | `FilterSheet` (`FilterDialog.kt:22`) | `viewModel.setFilterDialogOpen(true)` |
| Hojas de normativa/herramienta | `NormativaSheet` / `HerramientaSheet` (`RelatedSheets.kt:31`, `:83`) | `openNormativa(id)` / `openHerramienta(id)` |
| Login / Registro | `LoginDialog` (`LoginDialog.kt:71`) | `setLoginDialogOpen(true)` |

## 4. Flujo típico del usuario

1. Abre la app → **Inicio**.
2. Toca el buscador → se abre **Catálogo** con el teclado listo (`openCatalogSearch()`, `DisenaMaderaViewModel.kt:321`).
3. Escribe o filtra (categoría, sistema, material, aplicación) → la lista se recalcula sola.
4. Toca una ficha → **Detalle** (con normativa, herramientas y fichas relacionadas).
5. Desde el detalle: marca favorito ❤, agrega al comparador, comparte (Intent `ACTION_SEND`, `DetailScreen.kt:108-116`), o toca una normativa/herramienta (hoja inferior).
6. Con 2–3 fichas en el comparador, aparece la barra flotante "Comparar" (`MainActivity.kt:637` `CompareBar`) → **Comparador**.
7. Opcional: iniciar sesión / registrarse, sacar foto de perfil (cámara), detectar zona climática (ubicación) en **Muebles**.

## 5. Diagrama: cómo se conectan las partes

```mermaid
flowchart TD
    A[Android abre MainActivity<br/>AndroidManifest.xml] --> B[MainActivity.onCreate<br/>MainActivity.kt:113]
    B --> C[DisenaMaderaViewModel<br/>estado de la app]
    B --> D[AuthFormViewModel<br/>estado del formulario login]
    B --> E[MainAppScreen @Composable<br/>MainActivity.kt:136]
    E -->|lee uiState| C
    E --> F[HomeScreen / CatalogScreen /<br/>ConstruccionesBasicasScreen /<br/>NormativaScreen / FavoritesScreen]
    E --> G[DetailScreen / CompareScreen /<br/>AssistantScreen / Sheets / LoginDialog]
    F -->|callbacks onClick| C
    G -->|callbacks onClick| C
    C --> H[FichaRepository<br/>datos de prueba en memoria]
    C --> I[AuthRepository]
    C --> J[PreferencesManager<br/>SharedPreferences]
    I --> K[UserStorage<br/>SharedPreferences + JSON]
    I --> L[PasswordHasher<br/>SHA-256 + sal]
    C --> M[ProfilePhotoStorage<br/>archivo JPG interno]
    C --> N[domain: BuscadorFichas, ClimateZone,<br/>FichaRecommender, CalculosSimulados]
    F -.cámara/ubicación.-> O[device/CameraAction,<br/>LocationAction]
```

Versión en texto (si tu visor no renderiza mermaid):

```
Usuario toca pantalla
      │  (evento: onClick)
      ▼
Pantalla (Composable)  ──llama──▶  ViewModel (cambia el estado)
      ▲                                   │
      │                                   ▼
      └──── se redibuja sola ◀── uiState (StateFlow)
                                          │
                       ┌──────────────────┼───────────────────┐
                       ▼                  ▼                   ▼
                FichaRepository   PreferencesManager     AuthRepository
                (datos en código) (SharedPreferences)    (usuarios)
```

## 6. Tecnologías (verificado en `app/build.gradle.kts` y `gradle/libs.versions.toml`)

- **Kotlin 2.0.21** (`libs.versions.toml:9`), **Jetpack Compose** (BOM 2024.12.01, `:10`) y **Material 3**.
- **MVVM** con `ViewModel` + `StateFlow`.
- **Sin** Retrofit, Room, Hilt/Koin ni librería de Navigation (ver `04_arquitectura_codigo.md`).
- Persistencia local: `SharedPreferences` + archivo JPG en almacenamiento interno.
- Recursos nativos: cámara, ubicación, Intent de compartir, vibración (háptico).

👉 Siguiente: `01_android_studio.md`.
