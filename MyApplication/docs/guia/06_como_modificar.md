# 06 · Cómo modificar el proyecto (recetas)

> `B/` = `app/src/main/java/com/example/myapplication/`
> Después de cada receta: **▶ Run** para ver el resultado, y `./gradlew test` para verificar que no rompiste nada.

---

## Receta 1 — Cambiar un texto

La mayoría de los textos están **directo en el código Kotlin** (solo `app_name` está en `strings.xml`).

| Quiero cambiar… | Dónde |
|---|---|
| Nombre de la app (debajo del ícono) | `res/values/strings.xml:2` → `<string name="app_name">Diseña Madera</string>` |
| Etiquetas de las pestañas | `B/MainActivity.kt:126-132` (`BottomTab("Inicio", Icons.Default.Home)`) |
| Título "Muebles y proyectos" | `ConstruccionesBasicasScreen.kt` (`ScreenHeader(title = ...)`, ~`:115`) |
| Mensaje de bienvenida "Hola, …" | `DisenaMaderaViewModel.kt:374` |
| Mensaje "Usuario o contraseña incorrectos" | `DisenaMaderaViewModel.kt:341` |
| Mensajes de validación | `B/domain/validation/FormValidators.kt` (ej. `:21`) |

**Tip:** `Ctrl+Shift+F` (buscar en todo el proyecto) con el texto que ves en pantalla te lleva al archivo exacto.

---

## Receta 2 — Cambiar un color

1. **Colores de la paleta:** `B/ui/theme/Color.kt`. Ej.: `val TimberBrownPrimary = Color(0xFF6B4226)` (`:8`). Cambia el valor hexadecimal `0xFFRRGGBB` (los dos primeros `FF` = opacidad total).
2. **Qué color usa cada rol:** `B/ui/theme/Theme.kt` → `LightColorScheme` (`:45`) y `DarkColorScheme` (`:17`). Ej.: `primary = TimberBrownPrimary` (`:46`).
3. **Color por categoría de ficha:** `B/ui/components/CategoryStyle.kt:21-27` (ej. `"Estructuras" -> CategoryStyle(Color(0xFF8D5524), ...)`).
4. **Colores de fuego/térmico/acústico:** `CategoryStyle.kt:40-44` (`PerformanceColors`).
5. **Color del corazón:** `FavoriteButton.kt:28` (`FavoriteRed`).

Para probar el modo oscuro: en el emulador, *Settings > Display > Dark theme*. La app sigue el tema del sistema (`Theme.kt:83`).
Si quieres colores dinámicos de Android 12+ pon `dynamicColor = true` (`Theme.kt:84`).

---

## Receta 3 — Cambiar el ícono de la app

Android Studio: clic derecho en `res` > **New > Image Asset** → elige *Launcher Icons (Adaptive and Legacy)*. Reemplaza los archivos de `res/mipmap-*` y `res/drawable/ic_launcher_*.xml`.

---

## Receta 4 — Agregar una ficha técnica nueva

1. Abre `B/data/repository/FichaRepository.kt`, lista `fichasMuestra` (`:55`).
2. Copia una ficha existente (ej. `ft_001`, `:56-76`) y cámbiale `id` (único, ej. `"ft_017"`), `codigo`, textos, etc.
3. Reglas importantes:
   - `categoria` debe ser una de las 5 de `categoriasBase` (`:14-20`): Estructuras, Cerramientos, Entrepisos, Techumbres, Revestimientos.
   - `resistenciaFuego` debe incluir un texto tipo `"F-60"`; `aislacionTermica` `"U = 0.30 ..."`; `aislacionAcustica` `"STC 50 dB"` (el `DesempenoParser` los lee con regex, `Desempeno.kt:19-21`).
   - `normativaIds`, `herramientaIds`, `relacionadasIds` deben apuntar a ids **existentes** (`norm_1…norm_8`, `herr_1…herr_3`, otras fichas).
4. Los filtros y los conteos se actualizan solos (se calculan desde los datos, `:24-38`).
5. Corre `./gradlew test`: `FichaRepositoryTest` revisa ids únicos y relaciones válidas.

---

## Receta 5 — Agregar una pantalla nueva (como pestaña)

Ejemplo: pestaña "Acerca de".

1. **Crear la pantalla:** nuevo archivo `B/ui/screens/AcercaScreen.kt`:
   ```kotlin
   package com.example.myapplication.ui.screens

   import androidx.compose.material3.Text
   import androidx.compose.runtime.Composable

   @Composable
   fun AcercaScreen() {
       Text("Diseña Madera · MVP académico")
   }
   ```
2. **Constante de pestaña:** en `DisenaMaderaViewModel.kt:30-36` agrega `const val ACERCA = 5` dentro de `object Tabs`.
3. **Botón en la barra inferior:** en `MainActivity.kt:126-132` agrega `BottomTab("Acerca", Icons.Default.Info)` **al final** (el orden de la lista debe coincidir con los números de `Tabs`).
4. **Mostrarla:** en `MainActivity.kt` dentro del `when (tabIndex)` (`:314`) agrega **antes del `else`**:
   ```kotlin
   Tabs.ACERCA -> AcercaScreen()
   ```
   ⚠️ **Cuidado:** hoy el `else` (`:374`) es la pantalla de **Favoritos**; si no agregas tu rama antes, tu pestaña mostraría Favoritos.
5. **Scroll al tocar la pestaña activa:** `scrollTabToTop` (`:253-263`) también termina en `else`; para tu pantalla simple no hace falta cambiarlo.
6. Importa (`Alt+Enter`) lo que falte.

**Pantalla que se abre encima (como Detalle):** agrega un booleano al `DisenaMaderaUiState` (ej. `isAcercaOpen`), una función `setAcercaOpen` en el ViewModel y un `AnimatedVisibility` en `MainActivity.kt` siguiendo el patrón del asistente (`:529-541`).

---

## Receta 6 — Agregar una acción/estado nuevo con MVVM

Ejemplo: contador de "veces que abrí la app" (solo para entender el patrón).
1. **Estado:** agrega `val aperturas: Int = 0` al `DisenaMaderaUiState` (`:41`).
2. **Acción:** en el ViewModel:
   ```kotlin
   fun registrarApertura() { _uiState.update { it.copy(aperturas = it.aperturas + 1) } }
   ```
3. **UI:** lee `uiState.aperturas` en `MainActivity` y pásalo como parámetro a tu pantalla; el botón llama `viewModel.registrarApertura()`.
4. **Test:** agrega un `@Test` en `DisenaMaderaViewModelTest.kt` (mira `:34-38` como modelo).
5. **Persistir:** agrega get/save en `PreferencesManager.kt` y llámalos desde el ViewModel (patrón de `saveFavoriteIds`, `ViewModel.kt:239`).

---

## Receta 7 — Agregar una dependencia (librería)

1. Busca la librería (ej. Coil para imágenes) y copia su `group`, `name`, `version`.
2. En `gradle/libs.versions.toml`:
   - `[versions]` → `coil = "2.7.0"`
   - `[libraries]` → `coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }`
3. En `app/build.gradle.kts`, dentro de `dependencies { }` (`:49`):
   ```kotlin
   implementation(libs.coil.compose)
   ```
4. **Sync Now** (barra amarilla). Si es una librería de red, agrega `<uses-permission android:name="android.permission.INTERNET" />` al manifest (hoy **no** está).
5. ⚠️ Las versiones de ejemplo son ilustrativas; revisa la versión vigente.

---

## Receta 8 — Agregar un permiso

1. Declara en `AndroidManifest.xml` (junto a `:6-8`).
2. Si es "peligroso" (cámara, ubicación…), pídelo en tiempo de ejecución con `rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission())`. Modelo completo: `B/device/CameraAction.kt:53-55`.
3. Maneja el rechazo con `PermissionDeniedDialog` (`B/device/PermissionDeniedDialog.kt:20`).

---

## Receta 9 — Correr en el emulador

1. `View > Tool Windows > Device Manager` → **Create Device** → Pixel + imagen API 34/35 → Finish.
2. ▶ junto al dispositivo para encenderlo.
3. Elígelo en el desplegable de la barra superior (junto al botón ▶).
4. Pulsa **▶ Run 'app'** (`Shift+F10`). La primera vez tarda (descarga Gradle y dependencias).
5. Ubicación simulada: `⋯ > Location` en el emulador.

## Receta 10 — Correr en tu celular

1. En el celular: *Ajustes > Información del teléfono* → toca 7 veces **Número de compilación** (activa *Opciones de desarrollador*).
2. *Opciones de desarrollador* → activa **Depuración USB**.
3. Conecta por cable USB; acepta "¿Permitir depuración USB?" en el celular.
4. En Android Studio, el celular aparece en el desplegable de dispositivos. Elígelo y ▶.
5. Si no aparece: usa otro cable (de datos), instala el driver USB del fabricante (Windows), o prueba **Wi‑Fi debugging** (`Device Manager > Pair devices using Wi‑Fi`).
6. Tu celular debe tener **Android 7.0 (API 24) o superior** (`minSdk = 24`).

## Receta 11 — Generar el APK para entregar

`./gradlew assembleDebug` → archivo en `app/build/outputs/apk/debug/app-debug.apk`. Cópialo al celular e instálalo (permite "instalar apps desconocidas"). O en Android Studio: `Build > Build Bundle(s) / APK(s) > Build APK(s)`.

## Receta 12 — Ejecutar los tests

- Terminal: `./gradlew test` (en PowerShell: `.\gradlew test`).
- IDE: clic derecho en la carpeta `app/src/test` > *Run Tests*.
- Informe HTML: `app/build/reports/tests/testDebugUnitTest/index.html`.

## Receta 13 — Cambiar la zona climática por defecto / reglas de clima

`B/domain/climate/ClimateZone.kt:35-39`: ajusta los límites de latitud (`-32.0`, `-38.5`). Luego actualiza `ClimateZoneTest.kt` (`app/src/test/.../domain/`).

## Receta 14 — Depurar un crash

1. Ejecuta y reproduce el error.
2. Abre **Logcat**, filtro `package:mine level:error`.
3. Busca `FATAL EXCEPTION` y la primera línea que mencione `com.example.myapplication` (archivo y número de línea).
4. Pon un *breakpoint* (clic en el margen izquierdo del editor) y ejecuta con 🐞 **Debug** (`Shift+F9`).

👉 Siguiente: `07_preguntas_defensa.md`.
