# 07 · 25 preguntas probables de la defensa (con respuestas modelo)

> `B/` = `app/src/main/java/com/example/myapplication/`
> Las respuestas están escritas para decirlas en voz alta (30–60 s). Abre el archivo citado mientras las practicas.

---

### 1. ¿Qué hace tu aplicación y para quién es?
Es "Diseña Madera", un MVP del caso *Diseña Madera · CIM UC*. Permite a profesionales y estudiantes buscar, filtrar, comparar y consultar fichas técnicas de soluciones constructivas en madera, ver normativa chilena y probar herramientas de cálculo simuladas. Los datos son de prueba y están en `FichaRepository.kt` (16 fichas, 8 normas, 3 herramientas).

### 2. ¿Qué patrón de arquitectura usaste y por qué?
**MVVM**. La vista (Compose, `ui/screens`) solo dibuja y avisa eventos; el `DisenaMaderaViewModel` guarda el estado (`DisenaMaderaUiState`) y las reglas de interacción; los datos están en `data/` y la lógica pura en `domain/`. Lo elegimos porque separa responsabilidades, el estado sobrevive a rotaciones y la lógica se puede probar sin emulador (ver `DisenaMaderaViewModelTest.kt`).

### 3. ¿Cómo maneja tu app el estado?
Con un único `data class DisenaMaderaUiState` inmutable (`DisenaMaderaViewModel.kt:41`) dentro de un `MutableStateFlow` privado (`:105`) expuesto como `StateFlow` de solo lectura (`:106`). Para cambiarlo se usa `_uiState.update { it.copy(...) }`. La UI lo observa con `collectAsState()` (`MainActivity.kt:140`) y se recompone sola.

### 4. ¿Qué es `StateFlow` y en qué se diferencia de `LiveData`?
`StateFlow` es un flujo de Kotlin que siempre tiene un valor actual y emite cuando cambia. Lo usamos porque se integra con corrutinas y con `collectAsState()` de Compose. `LiveData` es la alternativa más antigua de Android, atada al ciclo de vida; aquí no usamos `LiveData`.

### 5. ¿Qué es la recomposición y cómo la usas?
Compose vuelve a ejecutar solo los `@Composable` que leen un estado que cambió. Ejemplo: al hacer `toggleFavorite`, cambia `favoriteIds`, y se redibujan el corazón y la insignia de la barra (`MainActivity.kt:281`). Para guardar valores entre recomposiciones uso `remember` (`:145`) y `rememberSaveable` si debe sobrevivir a rotación (`NormativaScreen.kt:34`).

### 6. ¿Qué es *state hoisting*? ¿Dónde lo aplicaste?
Subir el estado al nivel que lo necesita y pasar a los hijos solo valores y lambdas. `HomeScreen` no tiene el estado de búsqueda: recibe `searchQuery` y `onSearchQueryChange` (`MainActivity.kt:316-317`). También elevé los `ScrollState` a `MainAppScreen` (`:149-153`) para no perder el scroll al cambiar de pestaña.

### 7. ¿Usaste Navigation Compose? ¿Cómo navegas?
No. La navegación es por estado: `currentTab` decide la pestaña con un `when` dentro de `AnimatedContent` (`MainActivity.kt:308-314`); el detalle usa una **pila** `detailStack` (`ViewModel.kt:49`) para ir de ficha en ficha y volver; comparador y asistente son capas con `AnimatedVisibility`. Cuatro `BackHandler` (`:225-233`) cierran las capas en orden. Es más simple para este MVP; con más pantallas sería mejor usar Navigation Compose. ⚠️ (Esa recomendación es opinión, no algo que esté en el código.)

### 8. ¿Cómo persistes los datos?
Con `SharedPreferences`: favoritos, usuario logueado, zona climática e historial en `PreferencesManager.kt`; usuarios registrados como JSON en `UserStorage.kt`; la foto de perfil como JPG en `filesDir` (`ProfilePhotoStorage.kt:16`). No usamos Room ni SQLite porque los datos de fichas son estáticos en el código.

### 9. ¿Usaste API o base de datos? ¿Por qué no?
No hay red ni base de datos. Es un MVP académico con datos de prueba en `FichaRepository` (`object` con listas). Esa capa de repositorio permitiría cambiar la fuente a una API sin tocar la UI. (Ni siquiera está declarado el permiso INTERNET en el manifest.)

### 10. ¿Cómo guardas las contraseñas?
No en texto plano para los usuarios registrados: `PasswordHasher` hace `SHA-256(sal + contraseña)` con sal aleatoria de 16 bytes y guarda `"sal:hash"` (`PasswordHasher.kt:12-13`, `:23-27`). Para verificar recalcula y compara con `MessageDigest.isEqual` (`:20`). **Limitación honesta:** los 3 usuarios demo tienen la contraseña en texto en el código (`FichaRepository.kt:683`) y SHA‑256 simple no es lo ideal para contraseñas reales (se recomendaría bcrypt/PBKDF2/Argon2). ⚠️ Esto último es conocimiento general, no del código.

### 11. ¿Cómo validas los formularios?
Reglas centralizadas y puras en `FormValidators` (ej. usuario 4–20 caracteres y regex `^[A-Za-z0-9_.]+$`, contraseña mínimo 6 con letra y número, `FormValidators.kt:10-15`, `:40-46`). `AuthFormViewModel` las ejecuta (`collectErrors`, `:117`) y la UI solo muestra: el error aparece cuando el campo fue "tocado" o se intentó enviar (`AuthFormState.errorFor`, `:48`). Si el envío es inválido sube `shakeCount` y el formulario se sacude (`Animations.kt:68`).

### 12. ¿Qué recursos nativos del dispositivo usas?
Cuatro: **cámara** (foto de perfil, `CameraAction.kt`), **ubicación** (zona climática, `LocationAction.kt`), **Intent de compartir** `ACTION_SEND` (`DetailScreen.kt:108-116`) y **feedback háptico** (`LocalHapticFeedback`, `DetailScreen.kt:110`, `FavoriteButton.kt`).

### 13. ¿Cómo manejas los permisos en tiempo de ejecución?
Los declaro en el manifest (`:6-8`) y los pido con `rememberLauncherForActivityResult(RequestPermission())` (`CameraAction.kt:53`). Antes verifico si ya están concedidos con `ContextCompat.checkSelfPermission` (`:70`). Si el usuario rechaza, muestro `PermissionDeniedDialog` que explica el motivo y abre los ajustes de la app (`PermissionDeniedDialog.kt:32-39`).

### 14. ¿Qué es `FileProvider` y por qué lo usas con la cámara?
Android no permite compartir rutas `file://` con otras apps. `FileProvider` genera una URI `content://` segura. Está declarado en el manifest (`:43-51`) con `file_paths.xml`, que solo expone la subcarpeta `camera/` del caché (`file_paths.xml:4-6`). La cámara escribe ahí y `ProfilePhotoStorage` la procesa y la borra (`:66`).

### 15. ¿Qué cuidados tuviste con la ubicación (privacidad y batería)?
Pido **una sola lectura** con `getCurrentLocation`, sin seguimiento continuo (`LocationAction.kt:20-21`, `:47`). Verifico que la ubicación del dispositivo esté activa (`:25`) y manejo rechazo del permiso. Aceptamos permiso aproximado o preciso (`:93`: `result.values.any { it }`). Con la latitud calculo la zona (`ClimateZone.kt:35-39`); fuera de Chile informamos y no guardamos zona (`ViewModel.kt:409`).

### 16. ¿Por qué marcaste `camera` y `location` como `required="false"`?
Para que la app pueda instalarse en dispositivos sin cámara o GPS (`AndroidManifest.xml:11-16`). Además, en tiempo de ejecución compruebo `FEATURE_CAMERA_ANY` antes de abrir la cámara (`CameraAction.kt:67`).

### 17. Explica `compileSdk`, `minSdk` y `targetSdk` de tu proyecto.
`compileSdk = 35`: API contra la que compilo. `minSdk = 24`: Android 7.0 es lo mínimo para instalar. `targetSdk = 35`: versión para la que la app está pensada (`app/build.gradle.kts:9, 13, 14`).

### 18. ¿Qué es Gradle y qué hace el catálogo `libs.versions.toml`?
Gradle es el sistema de construcción: descarga dependencias, compila y empaqueta. El catálogo centraliza versiones (`agp`, `kotlin`, `composeBom`…) para usarlas como `libs.xxx`; cambiar una versión se hace en un solo archivo. El **BOM de Compose** (`app/build.gradle.kts:50`) fija versiones compatibles de todas las librerías Compose.

### 19. ¿Diferencia entre APK y AAB? ¿Y entre debug y release?
APK: instalable directo. AAB: formato para Google Play, que genera APKs por dispositivo. Debug: para desarrollar, firmado con clave de depuración. Release: para publicar, con firma propia; en mi `build.gradle` el release tiene `isMinifyEnabled = false` (`:23`) y no hay `signingConfigs`, ⚠️ por lo que aún no está listo para publicar.

### 20. ¿Cómo funciona la búsqueda?
`BuscadorFichas.coincide` (`Desempeno.kt:49-60`) normaliza a minúsculas y sin tildes, divide la consulta en palabras y exige que **todas** aparezcan en el texto concatenado de la ficha (título, código, descripción, categoría, sistema, material, aplicación, fuego, acústica y normativa). El ViewModel combina esto con los 4 filtros en `filtrar` (`ViewModel.kt:139-146`) y expone `filteredFichas` con `stateIn`.

### 21. ¿Cómo funciona el asistente de recomendación? ¿Usa IA?
No usa IA: es un recomendador **simulado por reglas** (`FichaRecommender.kt:39-43`). Filtra por uso y exigencia mínima de fuego; puntúa desde 40 y suma según la prioridad (fuego: minutos/2; térmico: `(1-U)*60`; acústico: `STC-30`; rapidez: +30 si es CLT/MLE/SIP); +5 si es destacada; devuelve las 3 mejores con los motivos para que sea explicable. Los números salen de los textos de la ficha con regex (`DesempenoParser`).

### 22. ¿Cómo comparas fichas y cuál es el límite?
`toggleCompare` (`ViewModel.kt:282`) permite hasta `MAX_COMPARE = 3` (`:92`); si intentas una cuarta muestra un Snackbar. El comparador solo se abre con 2 o más (`setCompareOpen`, `:303`). `CompareScreen` muestra columnas lado a lado y resalta el mejor valor. Además "Vaciar" tiene **Deshacer** (`restoreCompare`, `:298`).

### 23. ¿Qué pruebas automáticas tienes y qué cubren?
Tests unitarios JUnit4 en `app/src/test/...`: ViewModel (estado inicial, filtros, favoritos, pila de detalle, comparador, historial), integridad de datos (`FichaRepositoryTest`: ids únicos y relaciones válidas), y dominio (validadores, hash, clima, búsqueda, recomendador, cálculos). Se ejecutan con `./gradlew test`. ⚠️ No hay tests instrumentados ni de UI (no existe carpeta `androidTest`).

### 24. ¿Cómo pruebas el ViewModel si usa `Application` y `SharedPreferences`?
El constructor acepta un `sharingScope` opcional para tests (`ViewModel.kt:85-89`; el test usa `CoroutineScope(Dispatchers.Unconfined)`, `DisenaMaderaViewModelTest.kt:19`). Las dependencias se crean con `runCatching` y son opcionales (`:96-103`), y `unitTests.isReturnDefaultValues = true` (`build.gradle.kts:45`) evita que las clases de Android lancen error en JVM. ⚠️ Esto último es mi interpretación de por qué funciona.

### 25. ¿Qué mejorarías o qué limitaciones tiene tu app?
Honestas y verificables: (1) datos estáticos en código, sin backend; (2) usuarios demo con contraseña en texto plano y SHA‑256 simple; (3) textos en Kotlin y no en `strings.xml` (dificulta traducir); (4) sin Navigation Compose ni inyección de dependencias (Hilt); (5) sin tests de UI; (6) zona climática solo por latitud, aproximada (`ClimateZone.kt:29-30`); (7) `FichaRepository.kt` y `MainActivity.kt` son archivos muy grandes (786 y 662 líneas); (8) falta `proguard-rules.pro` referenciado en el build y configuración de firma para release.

---

## Bonus: preguntas cortas que suelen caer

- **¿Qué es una Activity?** Una pantalla/entrada de la app registrada en el manifest. Aquí solo hay una: `MainActivity`.
- **¿Qué es un Composable?** Una función con `@Composable` que describe UI.
- **¿Qué es `Modifier`?** Cadena de decoraciones (tamaño, padding, clic). Ej.: `Modifier.shake(...)` es uno propio (`Animations.kt:68`).
- **¿Qué es `LazyColumn`?** Lista que solo compone los ítems visibles (`CatalogScreen.kt:104`).
- **¿Para qué la `key` en `items(fichas, key = { it.id })`?** Identificar cada ítem para animar reordenamientos (`animateItem()`, `CatalogScreen.kt:243-250`).
- **¿Qué es `viewModelScope`?** Alcance de corrutinas que se cancela cuando el ViewModel muere (`ViewModel.kt:384`).
- **¿Por qué `Dispatchers.IO` para la foto?** Porque leer/escribir archivos y decodificar imágenes no debe bloquear el hilo principal (`:384`, `:395`).
- **¿Qué es `AndroidViewModel`?** ViewModel que recibe `Application` (contexto de aplicación seguro, no filtra Activities).

👉 Siguiente: `08_plan_de_estudio.md`.
