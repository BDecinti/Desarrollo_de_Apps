# 99 · Glosario

Cada término en una línea, con un ejemplo de tu proyecto cuando existe. (`B/` = `app/src/main/java/com/example/myapplication/`)

## Android
- **Activity:** pantalla/entrada de una app Android; aquí solo `MainActivity` (`B/MainActivity.kt:108`).
- **Application:** clase que representa la app completa; este proyecto no define una propia.
- **AndroidManifest.xml:** archivo que declara permisos, Activity principal y proveedores.
- **Intent:** mensaje para pedirle una acción al sistema u otra app (ej. compartir: `Intent.ACTION_SEND`, `DetailScreen.kt:112`).
- **intent-filter:** declara qué intents atiende una Activity (MAIN + LAUNCHER = ícono de la app).
- **Permiso en tiempo de ejecución:** permiso "peligroso" que se pide al usuario mientras usa la app (cámara, ubicación).
- **FileProvider:** entrega URIs `content://` seguras en lugar de rutas de archivo (`AndroidManifest.xml:43`).
- **SharedPreferences:** almacenamiento clave‑valor pequeño y local (`PreferencesManager.kt`).
- **Almacenamiento interno (`filesDir`):** carpeta privada de la app (foto de perfil).
- **Edge-to-edge:** la app dibuja detrás de las barras del sistema (`enableEdgeToEdge()`, `MainActivity.kt:115`).
- **Háptico (haptic feedback):** vibración corta como respuesta a un toque.
- **Snackbar:** mensaje breve inferior, a veces con acción ("Deshacer").
- **ModalBottomSheet:** hoja que sube desde abajo (`RelatedSheets.kt`, `FilterDialog.kt`).
- **dp / sp:** unidades de tamaño (dp = elementos, sp = texto).
- **Logcat:** consola de mensajes de la app en Android Studio.
- **Emulador / AVD:** celular virtual (Android Virtual Device).
- **APK:** archivo instalable de Android.
- **AAB:** paquete para subir a Google Play.
- **ADB:** herramienta de línea de comandos para hablar con dispositivos (la usa el IDE por debajo).
- **minSdk / targetSdk / compileSdk:** versión mínima soportada / versión objetivo / versión con la que se compila (24 / 35 / 35).
- **applicationId:** identificador único de la app (`com.example.myapplication`).
- **R8 / ProGuard:** herramientas que reducen y ofuscan código en release (desactivado: `isMinifyEnabled = false`).

## Gradle / build
- **Gradle:** sistema que compila y empaqueta el proyecto.
- **Gradle Wrapper (`gradlew`):** script que usa la versión de Gradle del proyecto (8.10.2).
- **Gradle Sync:** el IDE relee los archivos Gradle y descarga dependencias.
- **AGP (Android Gradle Plugin):** plugin que enseña a Gradle a construir apps Android (8.7.3).
- **Módulo:** unidad de build; aquí solo `:app`.
- **Dependencia (`implementation`):** librería externa que usa tu código.
- **BOM:** lista de versiones compatibles de una familia de librerías (Compose).
- **Version Catalog (`libs.versions.toml`):** archivo central de versiones.
- **Plugin:** extensión de Gradle (`android.application`, `kotlin.android`, `kotlin.compose`).
- **Build type (debug/release):** modo de compilación.
- **Daemon:** proceso de Gradle que queda en memoria para acelerar builds.
- **Configuration cache:** reutiliza la configuración del build si no cambió (`gradle.properties:17`).
- **Toolchain:** JDK exacto que usa el build (versión 21 en `gradle-daemon-jvm.properties`).
- **Jetifier:** convierte librerías antiguas a AndroidX (`android.enableJetifier=true`).

## Kotlin
- **`data class`:** clase para guardar datos; trae `copy()`, `equals`, `toString` (ej. `FichaTecnica`).
- **`copy()`:** crea una copia cambiando solo algunos campos.
- **`object`:** clase con una única instancia (ej. `FichaRepository`, `PasswordHasher`).
- **`companion object`:** miembros "estáticos" de una clase (ej. `MAX_COMPARE`).
- **`enum class`:** conjunto fijo de valores (ej. `ClimateZone`, `Prioridad`).
- **Nullable (`String?`):** valor que puede ser `null`; `?.` llamada segura; `?:` valor por defecto.
- **Lambda:** función anónima (`{ it.id }`); callbacks como `onClick = { ... }`.
- **`by lazy`:** valor que se calcula la primera vez que se usa (`FichaRepository.kt:24`).
- **`by viewModels()`:** delegado que obtiene el ViewModel de la Activity.
- **Corrutina:** forma ligera de hacer trabajo asíncrono sin bloquear el hilo principal.
- **`Dispatchers.IO`:** hilo para trabajo de disco/red.
- **`runCatching`:** ejecuta un bloque y captura excepciones como resultado (`ViewModel.kt:96`).
- **`@JvmOverloads`:** genera sobrecargas de constructor para Java/Android (`ViewModel.kt:85`).
- **Regex:** patrón para buscar texto (`F-(\d+)` en `Desempeno.kt:19`).
- **Opt-in:** aceptar APIs experimentales (`app/build.gradle.kts:36-39`).

## Compose
- **Jetpack Compose:** UI declarativa en Kotlin, sin XML.
- **`@Composable`:** función que describe UI.
- **Composición / recomposición:** ejecutar / re-ejecutar composables cuando cambia el estado.
- **`remember`:** guarda un valor entre recomposiciones.
- **`rememberSaveable`:** igual, pero sobrevive a rotación.
- **`collectAsState()`:** convierte `StateFlow` en estado de Compose.
- **State hoisting:** subir el estado al padre y pasar valores + lambdas a los hijos.
- **`Modifier`:** cadena de ajustes de un composable (tamaño, padding, clic).
- **`LaunchedEffect`:** corre una corrutina cuando cambia una clave.
- **`SideEffect`:** código que corre tras cada recomposición exitosa.
- **`LazyColumn`:** lista que solo dibuja lo visible.
- **`Scaffold`:** estructura base de pantalla (barra inferior, contenido).
- **`AnimatedVisibility` / `AnimatedContent`:** animan aparición y cambio de contenido (`MainActivity.kt:308`, `:470`).
- **`BackHandler`:** intercepta el botón/gesto "atrás".
- **Material 3:** sistema de diseño de Google; `MaterialTheme` entrega colores, tipografías y formas.
- **ColorScheme:** conjunto de colores con roles (primary, surface…) (`Theme.kt:17`, `:45`).

## Arquitectura
- **MVVM:** Model–View–ViewModel; separa datos, UI y estado.
- **ViewModel:** guarda el estado de la UI y sobrevive a rotaciones.
- **`AndroidViewModel`:** ViewModel que recibe `Application`.
- **UiState:** una clase con todo lo que la pantalla necesita mostrar (`DisenaMaderaUiState`).
- **StateFlow:** flujo observable con valor actual.
- **UDF (flujo unidireccional):** eventos suben, estado baja.
- **Repositorio:** capa que entrega datos sin que la UI sepa de dónde vienen (`FichaRepository`).
- **Capa de dominio:** reglas de negocio puras, sin Android (`domain/`).
- **Inyección de dependencias:** pasar las dependencias desde afuera (aquí no hay framework; el ViewModel las crea a mano).
- **Hash con sal:** transformación de una contraseña con un texto aleatorio (sal) para no guardarla en claro (`PasswordHasher`).
- **SHA-256:** función hash criptográfica.
- **Test unitario:** prueba automática de una pieza de código aislada (JUnit, carpeta `test/`).
- **MVP (en este proyecto):** *Minimum Viable Product*, versión mínima funcional (no confundir con el patrón MVP).

## Dominio del caso (construcción en madera)
- **Ficha técnica:** documento/registro que describe una solución constructiva (`FichaTecnica`).
- **Marco plataforma, CLT, MLE, SIP:** sistemas constructivos en madera (marco de pies derechos, madera contralaminada, madera laminada encolada, paneles estructurales aislados).
- **F-30 / F-60:** resistencia al fuego en minutos.
- **Transmitancia térmica U (W/m²K):** cuánto calor pasa por un elemento; menor es mejor aislante.
- **STC (dB):** índice de aislación acústica; mayor es mejor.
- **NCh / OGUC:** normas chilenas / Ordenanza General de Urbanismo y Construcciones.
- **Carbonización:** capa de madera que se quema en un incendio; se usa para calcular la sección residual (`CalculosSimulados.kt:34-40`).
