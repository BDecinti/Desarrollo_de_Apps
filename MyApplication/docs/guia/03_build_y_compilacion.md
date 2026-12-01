# 03 · Build y compilación

## 1. La idea en una frase

**Gradle** lee tus archivos `build.gradle.kts`, descarga las librerías, compila el Kotlin, empaqueta recursos y genera un **APK** instalable.

## 2. Pasos que hace Gradle (en orden)

1. **Inicialización:** lee `settings.gradle.kts` → descubre el módulo `:app` (`settings.gradle.kts:26`).
2. **Configuración:** lee `build.gradle.kts` (raíz) y `app/build.gradle.kts`; resuelve versiones con `gradle/libs.versions.toml`.
3. **Resolución de dependencias:** descarga desde `google()` y `mavenCentral()` (`settings.gradle.kts:19-22`).
4. **Compilación:** Kotlin → *bytecode* (`.class`); el plugin de Compose transforma los `@Composable`.
5. **Recursos:** procesa `res/` y `AndroidManifest.xml`.
6. **Dex:** convierte a formato Android (`.dex`).
7. **Empaquetado y firma:** crea el APK (en debug lo firma con una clave de depuración automática).

## 3. `app/build.gradle.kts` línea por línea

```kotlin
plugins {                                   // :1
    alias(libs.plugins.android.application) // :2  convierte el módulo en una app Android (AGP 8.7.3)
    alias(libs.plugins.kotlin.android)      // :3  permite compilar Kotlin para Android
    alias(libs.plugins.kotlin.compose)      // :4  compilador de Jetpack Compose (versión = Kotlin 2.0.21)
}
```

```kotlin
android {
    namespace = "com.example.myapplication"   // :8  paquete del código (R, BuildConfig)
    compileSdk = 35                           // :9  API contra la que se COMPILA (Android 15)

    defaultConfig {
        applicationId = "com.example.myapplication" // :12 identificador ÚNICO de la app en el celular/Play Store
        minSdk = 24                           // :13 versión mínima de Android soportada (Android 7.0)
        targetSdk = 35                        // :14 versión para la que está pensada/probada
        versionCode = 1                       // :15 número entero interno; sube en cada publicación
        versionName = "1.0"                   // :16 versión visible al usuario
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" // :18 ejecutor de tests instrumentados
    }
```

**compileSdk vs minSdk vs targetSdk** (pregunta típica):

| Campo | Significa | En tu proyecto |
|---|---|---|
| `compileSdk` | Qué API de Android "ve" el compilador (qué funciones puedes llamar). No cambia dónde corre. | 35 |
| `minSdk` | Android más antiguo donde se puede instalar. | 24 |
| `targetSdk` | Android para el que declaras que la app está probada; Android aplica comportamientos nuevos según esto. | 35 |

```kotlin
    buildTypes {
        release {                                   // :22
            isMinifyEnabled = false                 // :23 NO reduce/ofusca el código con R8
            proguardFiles(                          // :24-27
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
```
- Solo hay bloque `release`; **debug** usa los valores por defecto de AGP.
- ⚠️ **Posible problema:** `proguard-rules.pro` se referencia (`:26`) pero **el archivo no existe** en `app/` (lo comprobé con `ls`). Mientras `isMinifyEnabled = false` no estoy seguro de si Gradle lo ignora o lo advierte; si un día activas minify, créalo (vacío sirve).

```kotlin
    compileOptions { sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11 }  // :30-33 Java 11
    kotlinOptions {
        jvmTarget = "11"                          // :35 bytecode compatible con Java 11
        freeCompilerArgs += listOf(               // :36-39 "opt-in": aceptar APIs experimentales sin marcar cada archivo
            "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api"
        )
    }
    buildFeatures { compose = true }              // :41-43 activa Compose
    testOptions { unitTests.isReturnDefaultValues = true } // :44-46
```
- `isReturnDefaultValues = true` hace que las clases de Android usadas en tests JVM devuelvan valores por defecto (0/null) en vez de lanzar "not mocked". Es la razón probable por la que `DisenaMaderaViewModelTest` puede crear `Application()` sin emulador (`DisenaMaderaViewModelTest.kt:19`). ⚠️ Es una inferencia mía.

### Dependencias (`:49-67`)

| Línea | Dependencia | Para qué se usa |
|---|---|---|
| `:50` | `platform(compose-bom)` | **BOM**: fija versiones coherentes de todas las librerías Compose (por eso las demás no llevan versión). |
| `:51` | `activity-compose` | `setContent`, `BackHandler`, `rememberLauncherForActivityResult`, `enableEdgeToEdge`. |
| `:52` | `material3` | Componentes Material 3 (Scaffold, NavigationBar, ModalBottomSheet…). |
| `:53` | `material-icons-extended` | Íconos (`Icons.Default.Carpenter`, `Gavel`…). |
| `:54-56` | `ui`, `ui-graphics`, `ui-tooling-preview` | Núcleo de Compose, gráficos, anotación `@Preview`. |
| `:57` | `core-ktx` | Extensiones Kotlin de Android (`ContextCompat`, `FileProvider`, `LocationManagerCompat`). |
| `:58` | `lifecycle-runtime-ktx` | Ciclo de vida con corrutinas. |
| `:59` | `lifecycle-viewmodel-compose` | `ViewModel` con Compose. |
| `:60` | `testImplementation(junit)` | Tests unitarios (carpeta `test/`). |
| `:61-64` | `androidTestImplementation(...)` | Tests instrumentados (⚠️ no hay carpeta `androidTest`, hoy no se usan). |
| `:65-66` | `debugImplementation(ui-test-manifest, ui-tooling)` | Herramientas solo para build debug. |

`implementation` = la librería está disponible en tu módulo; `testImplementation` = solo para tests; `debugImplementation` = solo en variante debug.

## 4. Versiones (`gradle/libs.versions.toml`)

Tres secciones:
- `[versions]` (`:1-10`): números. Ej. `agp = "8.7.3"`, `kotlin = "2.0.21"`, `composeBom = "2024.12.01"`.
- `[libraries]` (`:12-28`): cada librería con `group`, `name` y `version.ref`. Ej. `androidx-core-ktx` → se usa como `libs.androidx.core.ktx` (los guiones pasan a puntos).
- `[plugins]` (`:30-33`): plugins por `id`.

Para cambiar una versión, tocas **solo** este archivo.

## 5. Variantes y artefactos

| Concepto | Explicación |
|---|---|
| **Debug** | Para desarrollar: depurable, firmado con clave automática. Es lo que corre ▶. |
| **Release** | Para publicar: debe firmarse con TU keystore. ⚠️ El proyecto no tiene `signingConfigs` definido, así que un release no saldría firmado listo para publicar. |
| **APK** | Archivo instalable directo en un celular (`.apk`). |
| **AAB** (Android App Bundle) | Formato que se sube a Google Play; Google genera APKs optimizados por dispositivo. No se instala directo. |

## 6. Tareas Gradle útiles

Desde la carpeta `MyApplication/` (en Windows PowerShell usa `.\gradlew`, en Git Bash `./gradlew`):

| Comando | Qué hace |
|---|---|
| `./gradlew assembleDebug` | Compila el **APK debug** → sale en `app/build/outputs/apk/debug/` |
| `./gradlew assembleRelease` | APK release (sin firmar en este proyecto) |
| `./gradlew bundleRelease` | Genera el **AAB** release |
| `./gradlew installDebug` | Compila e **instala** en el dispositivo/emulador conectado |
| `./gradlew test` | Ejecuta los tests unitarios |
| `./gradlew clean` | Borra `build/` |
| `./gradlew tasks` | Lista todas las tareas |
| `./gradlew --stop` | Detiene los daemons de Gradle |
| `./gradlew assembleDebug --stacktrace` | Muestra el error con más detalle |

`gradlew` es el *wrapper*: descarga la versión de Gradle indicada en `gradle-wrapper.properties:4` (8.10.2), así todos compilan igual.

## 7. Opciones de `gradle.properties`
- `org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8` (`:9`): hasta 2 GB de RAM para Gradle y codificación UTF-8 (importante por las tildes en el código).
- `org.gradle.configuration-cache=true` (`:17`): reutiliza la fase de configuración si nada cambió → builds más rápidos.
- `kotlin.code.style=official` (`:19`).
- `android.useAndroidX=true` (`:21`): usa librerías AndroidX (obligatorio hoy).
- `android.enableJetifier=true` (`:22`): convierte librerías antiguas a AndroidX. ⚠️ Probablemente ya no es necesario aquí (todas las dependencias son AndroidX), pero no lo probé.

## 8. Errores comunes y cómo resolverlos

| Síntoma | Causa típica | Solución |
|---|---|---|
| `SDK location not found` | Falta `local.properties` o `sdk.dir` mal | Abrir con Android Studio (lo regenera) o crear `sdk.dir=C\:\\Users\\TU_USUARIO\\AppData\\Local\\Android\\Sdk` |
| `Failed to find target with hash string 'android-35'` | Falta instalar la plataforma | SDK Manager → instalar **Android 15 (API 35)** |
| `Could not resolve com.android...` / `Could not GET ...` | Sin internet o proxy | Revisar conexión; **Sync** de nuevo |
| `Unsupported class file major version` / error de JDK | JDK distinto al que espera Gradle | `File > Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK` → elegir JDK 17/21. El proyecto pide toolchain 21 (`gradle-daemon-jvm.properties:12`) y puede bajarlo solo con foojay (`settings.gradle.kts:15`), requiere internet. |
| `Compose Compiler requires Kotlin version…` | Plugin Compose y Kotlin desalineados | Ambos usan la misma versión `kotlin` en el `.toml` (`:32-33`); no cambies una sola |
| `Unresolved reference: xyz` | Falta `import` o dependencia | `Alt+Enter` sobre el rojo → *Import*; o agrega la dependencia |
| `Duplicate class ...` | Dos librerías traen la misma clase | Quitar una dependencia duplicada |
| `OutOfMemoryError: Java heap space` | Poca memoria | Subir `-Xmx` en `gradle.properties:9` (ej. `-Xmx4096m`) |
| Error raro tras cambiar versiones | Caché corrupta | `./gradlew clean` → `File > Invalidate Caches` |
| `Execution failed for task ':app:compileDebugKotlin'` | Error de código | Baja en el panel **Build** hasta la línea `e: file:///...MiArchivo.kt:NN` (e = error) |
| `INSTALL_FAILED_...` al instalar | Emulador sin espacio / firma distinta | Desinstalar la app del dispositivo y reintentar |
| `Configuration cache problems` | Plugin incompatible | Probar `--no-configuration-cache` o poner `org.gradle.configuration-cache=false` |
| Tests: `Method ... not mocked` | Clase de Android en test JVM | Ya mitigado con `isReturnDefaultValues = true` (`app/build.gradle.kts:45`) |

**Truco:** el error real casi siempre está en la **primera** línea que dice `What went wrong:` del panel Build.

👉 Siguiente: `04_arquitectura_codigo.md`.
