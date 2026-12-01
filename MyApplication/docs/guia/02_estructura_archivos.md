# 02 · Estructura de archivos

> `B/` = `app/src/main/java/com/example/myapplication/`

## 1. Árbol de carpetas (solo lo importante; sin `build/`, `.gradle/`, `.idea/`, `.kotlin/`)

```
Desarrollo_de_Apps/                  ← repositorio Git (raíz del repo)
├── README.md                        ← descripción del proyecto para el equipo/profesor
├── capturas_hito2/                  ← imágenes de entrega
├── Videoequipo3.mp4                 ← video de entrega
└── MyApplication/                   ← RAÍZ DEL PROYECTO ANDROID (esto abres en Android Studio)
    ├── settings.gradle.kts          ← qué módulos tiene el proyecto
    ├── build.gradle.kts             ← build del proyecto (nivel superior)
    ├── gradle.properties            ← opciones globales de Gradle
    ├── local.properties             ← ruta de TU Android SDK (no se sube a Git)
    ├── gradlew / gradlew.bat        ← "wrapper": ejecuta Gradle sin instalarlo
    ├── gradle/
    │   ├── libs.versions.toml       ← catálogo de versiones de librerías/plugins
    │   ├── gradle-daemon-jvm.properties
    │   └── wrapper/gradle-wrapper.properties ← versión de Gradle (8.10.2)
    ├── docs/guia/                   ← ESTA guía
    └── app/                         ← el módulo "app" (la aplicación)
        ├── build.gradle.kts         ← build del módulo (SDK, dependencias)
        └── src/
            ├── main/
            │   ├── AndroidManifest.xml
            │   ├── java/com/example/myapplication/   ← (B/) todo el código Kotlin
            │   │   ├── MainActivity.kt
            │   │   ├── data/        (local/, models/, repository/)
            │   │   ├── device/      (cámara, ubicación, diálogo de permiso)
            │   │   ├── domain/      (climate/, ficha/, recommendation/, security/, tools/, validation/)
            │   │   └── ui/          (components/, screens/, theme/, viewmodel/)
            │   ├── keepRules/rules.keep
            │   └── res/             ← recursos (íconos, textos, colores, xml)
            └── test/java/com/example/myapplication/  ← tests unitarios
```

> ⚠️ `docs/guia/` la puse dentro de `MyApplication/` (raíz del proyecto Android) para que la veas en Android Studio. Si la quieres en la raíz del repositorio Git (junto al README), muévela un nivel arriba.

## 2. Archivos de configuración (los que más preguntan)

| Archivo | Para qué sirve | Dato de TU proyecto |
|---|---|---|
| `settings.gradle.kts` | Define repositorios (Google, Maven Central), el nombre del proyecto y qué módulos incluye. | `rootProject.name = "My Application"` (`:25`), `include(":app")` (`:26`). `FAIL_ON_PROJECT_REPOS` (`:18`) prohíbe declarar repositorios dentro de módulos. |
| `build.gradle.kts` (raíz) | Declara plugins disponibles para todo el proyecto con `apply false` (no los aplica aquí, solo los "registra"). | 3 plugins: `android.application`, `kotlin.android`, `kotlin.compose` (`:2-6`). |
| `app/build.gradle.kts` | Configura el módulo app: `compileSdk`, `minSdk`, dependencias, Compose. | Ver `03_build_y_compilacion.md`. |
| `gradle/libs.versions.toml` | **Catálogo de versiones**: un solo lugar con las versiones. Se usa como `libs.xxx` en los build. | `kotlin = "2.0.21"`, `agp = "8.7.3"`, `composeBom = "2024.12.01"`. |
| `gradle.properties` | Opciones de Gradle. | `org.gradle.jvmargs=-Xmx2048m` (memoria, `:9`), `configuration-cache=true` (`:17`), `android.useAndroidX=true` (`:21`), `android.enableJetifier=true` (`:22`). |
| `local.properties` | Ruta del SDK de tu PC (`sdk.dir=`). Se genera solo; **no se versiona** (`.gitignore:3` y `:15`). | Si no existe o está mal → error "SDK location not found". |
| `gradle/wrapper/gradle-wrapper.properties` | Qué versión de Gradle descarga `gradlew`. | `gradle-8.10.2-bin.zip` (`:4`). |
| `gradle/gradle-daemon-jvm.properties` | Indica qué JDK usa el *daemon* de Gradle. | `toolchainVersion=21` (`:12`). Junto con el plugin `foojay-resolver` (`settings.gradle.kts:15`) Gradle puede descargar ese JDK solo. |
| `.gitignore` | Archivos que Git ignora. | Ignora `/build`, `.gradle`, `local.properties`, etc. |
| `app/src/main/keepRules/rules.keep` | Reglas R8 (minificador) del proyecto. | Hoy solo tiene comentarios (plantilla). |

## 3. AndroidManifest.xml (`app/src/main/AndroidManifest.xml`)

Es la "cédula de identidad" de la app para Android. Líneas reales:

- `:6-8` — **Permisos**: `CAMERA`, `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`.
- `:11-16` — `uses-feature ... required="false"`: la app se instala aunque el equipo no tenga cámara o GPS.
- `:18-27` — `<application>`: ícono (`@mipmap/ic_launcher`), nombre (`@string/app_name`), tema (`@style/Theme.MyApplication`). `allowBackup="true"` (`:19`). `enableOnBackInvokedCallback="true"` (`:21`) activa el **gesto "atrás" predictivo**.
  - ⚠️ No hay atributo `android:name` en `<application>`: **no existe clase `Application` propia**.
- `:29-40` — `<activity android:name=".MainActivity">`: la única pantalla "de sistema". `exported="true"` porque tiene el `intent-filter` MAIN/LAUNCHER (`:35-39`), que la hace el punto de entrada del ícono. `windowSoftInputMode="adjustResize"` (`:34`) hace que el contenido se ajuste cuando sale el teclado.
- `:43-51` — `<provider FileProvider>`: permite pasar a la cámara una URI segura (`content://...`) en vez de una ruta de archivo. Usa `@xml/file_paths` (`:50`).

## 4. Carpeta `res/` (recursos)

| Archivo | Contenido real |
|---|---|
| `values/strings.xml` | Solo `app_name = "Diseña Madera"`. El resto de los textos están **escritos directo en Kotlin** (no se usan recursos de string). |
| `values/colors.xml` | Solo `black` y `white`. Los colores reales están en `B/ui/theme/Color.kt`. |
| `values/themes.xml` | `Theme.MyApplication` con padre `android:Theme.Material.Light.NoActionBar`. Es el tema "de sistema" (ventana inicial); el tema visual real es `DisenaMaderaTheme` en Compose. |
| `xml/file_paths.xml` | Declara `cache-path name="camera" path="camera/"`: la única carpeta que el FileProvider comparte (la foto temporal). |
| `xml/backup_rules.xml`, `xml/data_extraction_rules.xml` | Reglas de respaldo en la nube (plantilla). ⚠️ No las leí en detalle. |
| `drawable/ic_launcher_*.xml` | Fondo y primer plano del ícono adaptativo. |
| `mipmap-anydpi-v26/` y `mipmap-*dpi/*.webp` | Íconos de lanzador (adaptativo en API 26+, webp para el resto). |

**No hay carpeta `res/layout/`**: toda la interfaz está hecha con **Jetpack Compose** (código Kotlin), no con XML.

## 5. Código Kotlin: qué hace cada archivo

### Raíz
| Archivo | Qué es |
|---|---|
| `B/MainActivity.kt` | Única Activity + `MainAppScreen` (arma barra inferior, pestañas y capas) + `CompareBar`. 662 líneas. |

### `data/` — datos
| Archivo | Qué es |
|---|---|
| `data/models/FichaModels.kt` | Clases de datos: `FichaTecnica`, `CategoriaItem`, `NormativaItem`, `HerramientaCalculo`, `RecomendacionMadera`, `ConstruccionBasica`, `SugerenciaPersonalizada`, `Usuario`. |
| `data/repository/FichaRepository.kt` | `object` con TODOS los datos de prueba y funciones de consulta (`fichaById`, `fichasConNormativa`…). 786 líneas. |
| `data/repository/AuthRepository.kt` | Login/registro: combina usuarios demo + usuarios guardados. |
| `data/local/PreferencesManager.kt` | Guarda favoritos, usuario logueado, zona climática, historial en `SharedPreferences`. |
| `data/local/UserStorage.kt` | Guarda usuarios registrados como JSON en `SharedPreferences`. |
| `data/local/ProfilePhotoStorage.kt` | Guarda la foto de perfil (JPG 512 px) en `filesDir/profile_photos`. |

### `domain/` — lógica pura (sin Android UI; la mayoría tiene tests)
| Archivo | Qué es |
|---|---|
| `domain/ficha/Desempeno.kt` | `DesempenoParser` (saca números de textos como "F-30", "U = 0.35", "STC 48") y `BuscadorFichas` (búsqueda sin tildes/mayúsculas). |
| `domain/recommendation/FichaRecommender.kt` | Asistente simulado: puntúa fichas según uso/prioridad/fuego. |
| `domain/tools/CalculosSimulados.kt` | Fórmulas de las 3 herramientas de cálculo. |
| `domain/climate/ClimateZone.kt` | Enum de zonas (Cálido y Seco / Templado / Húmedo) + latitud → zona. |
| `domain/security/PasswordHasher.kt` | Hash SHA-256 con sal. |
| `domain/validation/FormValidators.kt`, `ValidationResult.kt` | Reglas de validación de formularios. |

### `device/` — recursos nativos
| Archivo | Qué es |
|---|---|
| `device/CameraAction.kt` | `rememberCameraAction`: permiso + abrir cámara. |
| `device/LocationAction.kt` | `LocationFetcher` + `rememberLocationAction`: permiso + una lectura de ubicación. |
| `device/PermissionDeniedDialog.kt` | Diálogo "abrir ajustes" si rechazan permiso. |

### `ui/viewmodel/`
| Archivo | Qué es |
|---|---|
| `DisenaMaderaViewModel.kt` | ViewModel principal + `DisenaMaderaUiState` + `Tabs` + `TipoFiltro`. |
| `AuthFormViewModel.kt` | ViewModel del formulario de login/registro (`AuthFormState`). |

### `ui/screens/` (pantallas) y `ui/components/` (piezas reutilizables)
Ver tabla completa archivo por archivo en `04_arquitectura_codigo.md`.

### `ui/theme/`
`Color.kt` (paleta), `Theme.kt` (`DisenaMaderaTheme`: claro/oscuro/formas), `Type.kt` (tipografías).

## 6. Tests (`app/src/test/java/com/example/myapplication/`)

| Archivo | Prueba |
|---|---|
| `DisenaMaderaViewModelTest.kt` | Estado inicial, búsqueda, filtros, favoritos, pila de detalle, comparador (máx. 3), historial, deshacer. |
| `FichaRepositoryTest.kt` | IDs únicos; relaciones válidas; filtros con resultados; conteo de categorías. |
| `domain/CalculosSimuladosTest.kt` | Fórmulas de cálculo. |
| `domain/ClimateZoneTest.kt` | Latitud → zona. |
| `domain/DesempenoYBusquedaTest.kt` | Parser y buscador. |
| `domain/FichaRecommenderTest.kt` | Recomendador. |
| `domain/FormValidatorsTest.kt` | Validaciones. |
| `domain/PasswordHasherTest.kt` | Hash de contraseñas. |

## 7. Carpetas que genera Gradle (no se editan)
- `build/` y `app/build/`: resultados de compilar (el APK sale de aquí).
- `.gradle/`: caché de Gradle del proyecto.
- `.idea/`, `.kotlin/`: metadatos del IDE / compilador.

👉 Siguiente: `03_build_y_compilacion.md`.
