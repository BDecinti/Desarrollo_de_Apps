# Diseña Madera Móvil

Aplicación móvil Android desarrollada como MVP académico para la asignatura **Desarrollo de Aplicaciones Móviles (DSY1105)** de Duoc UC, a partir del caso de *Diseña Madera · CIM UC*.

Permite a profesionales y estudiantes buscar, filtrar y consultar soluciones constructivas en madera, revisar sus fichas técnicas y descubrir normativa, documentos y herramientas relacionadas.

## Integrantes

| Nombre | Rol |
|--------|-----|
| Bruno D. | Desarrollo |
| Alessandro Nava | Desarrollo |

> Pendiente: completar el apellido de Bruno y la distribución de tareas definitiva.

## Funcionalidades implementadas

- **Inicio**: buscador, acceso al asistente, historial ("Continúa donde quedaste"), categorías y fichas destacadas.
- **Catálogo**: 16 fichas de prueba con búsqueda tolerante (sin importar tildes ni mayúsculas, todas las palabras), categorías rápidas y filtros por sistema constructivo, material y aplicación. Las opciones de filtro y los conteos se calculan desde los datos.
- **Detalle de ficha**: desempeño (fuego, térmico, acústico), datos técnicos y **navegación transversal**: normativa asociada, herramientas de cálculo y soluciones relacionadas. Los atributos (sistema, material, aplicación) filtran el catálogo al tocarlos. El botón atrás vuelve a la ficha anterior.
- **Comparador**: selecciona 2 o 3 fichas y compáralas lado a lado; se destaca el mejor valor de cada indicador.
- **Asistente de recomendación (simulado)**: el usuario indica qué necesita resolver, su prioridad (fuego, térmico, acústico o montaje rápido) y una exigencia mínima de fuego; la app sugiere las 3 fichas más pertinentes y explica por qué (`domain/recommendation/FichaRecommender`).
- **Normativa y herramientas**: 8 normas de prueba (NCh/OGUC) y 3 herramientas de cálculo simuladas (transmitancia U, predimensionado de vigas MLE, carbonización por fuego). Cada una muestra las fichas que la usan.
- **Historial real**: búsquedas confirmadas y fichas vistas se guardan localmente (`SharedPreferences`).
- **Construcciones básicas (Muebles)**: sección con soluciones de muebles y construcciones simples en madera.
- **Normativa**: consulta de normativa y recursos relacionados.
- **Favoritos**: marcar/desmarcar fichas, con persistencia local mediante `SharedPreferences`.
- **Sesión de usuario**: inicio de sesión, registro y cierre de sesión (con confirmación), sesión persistente y sugerencias personalizadas según el perfil. Las cuentas creadas en la app se guardan localmente con la contraseña **hasheada con sal**.
- **Formularios validados** (inicio de sesión y registro) con retroalimentación visual por campo: ícono de error/éxito, mensaje bajo el campo, indicador de fortaleza de contraseña y animación de "sacudida" al enviar con errores.
- **Foto de perfil con la cámara** (recurso nativo 1): se solicita el permiso en tiempo de ejecución y la foto se guarda en el almacenamiento interno de la app.
- **Zona climática con la ubicación** (recurso nativo 2): en *Muebles* se detecta la zona de Chile del usuario (una sola lectura de ubicación) y se filtran las maderas recomendadas según su clima.
- **Clima actual desde una API externa (Retrofit + Open-Meteo)**: con las coordenadas detectadas se consulta temperatura, humedad, lluvia y viento, y la app muestra un consejo para trabajar la madera según esas condiciones. Si no hay internet, la app sigue funcionando con la zona climática local.
- Además se usan **Intent de compartir** y **feedback háptico** en el detalle de ficha.
- **Animaciones**: transiciones direccionales entre pestañas, entrada/salida deslizante del detalle, corazón de favorito con rebote, reordenamiento animado de listas, mensajes de error con expansión/fundido y banner de bienvenida temporal (4,5 s).
- Arquitectura **MVVM** (ViewModel + `StateFlow`), UI con **Jetpack Compose** y Material 3.
- Pruebas unitarias (62) del ViewModel, de la capa de red con servidor simulado (MockWebServer), de la integridad de los datos de prueba y de la lógica de dominio (validaciones, hash de contraseñas, zonas climáticas, búsqueda, recomendador y cálculos simulados).

## Arquitectura y estructura del proyecto

```
app/src/main/java/com/example/myapplication/
├── data/
│   ├── local/        PreferencesManager, UserStorage, ProfilePhotoStorage   (persistencia local)
│   ├── remote/       WeatherApi (Retrofit), WeatherRepository               (API externa Open-Meteo)
│   ├── models/       FichaModels                                           (modelos de datos)
│   └── repository/   FichaRepository, AuthRepository                       (acceso a datos)
├── domain/           Lógica pura, sin dependencias de Android y con tests
│   ├── validation/   FormValidators, ValidationResult
│   ├── security/     PasswordHasher
│   ├── climate/      ClimateZone
│   ├── weather/      ConsejoMaderaPolicy (consejo según el clima)
│   ├── ficha/        DesempenoParser, BuscadorFichas
│   ├── recommendation/ FichaRecommender (asistente simulado)
│   └── tools/        CalculosSimulados (herramientas de cálculo)
├── device/           Acceso a recursos nativos: CameraAction, LocationAction, PermissionDeniedDialog
└── ui/
    ├── viewmodel/    DisenaMaderaViewModel, AuthFormViewModel              (estado y lógica de UI)
    ├── components/   Componentes reutilizables (ValidatedTextField, FavoriteButton, ProfileAvatar...)
    ├── screens/      Pantallas
    └── theme/        Color, Typography, Theme
```

Las reglas de validación viven en `domain/validation/FormValidators` y el estado de los formularios en `AuthFormViewModel`; los composables solo muestran el estado y notifican eventos (no contienen reglas de negocio).

## Recursos nativos y permisos

| Recurso | Permiso | Dónde se usa |
|---------|---------|--------------|
| Cámara | `CAMERA` (en tiempo de ejecución) + `FileProvider` | Inicio → avatar del perfil → foto de perfil |
| Ubicación | `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` (en tiempo de ejecución) | Muebles → tarjeta de zona climática |
| Internet (API externa) | `INTERNET` (permiso normal, sin diálogo) | Muebles → clima actual de la zona |
| Compartir | — (Intent del sistema) | Detalle de ficha |
| Vibración háptica | — | Detalle de ficha |

Si el usuario rechaza un permiso, la app explica para qué se usa y ofrece abrir los ajustes. Las funciones siguen disponibles sin cámara ni GPS (`uses-feature required="false"`).

### Usuarios de demostración

Se pueden usar también las cuentas creadas desde la pantalla *Crear cuenta*.


| Usuario | Contraseña |
|---------|------------|
| carpintero | maderas123 |
| arquitecto | diseno2026 |
| builder | patio2026 |

## API externa (Retrofit)

Se consume **Open-Meteo** (`https://api.open-meteo.com/`), una API pública sin clave.

| Elemento | Detalle |
|----------|---------|
| Endpoint | `GET v1/forecast?latitude=..&longitude=..&current=temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m` |
| Cliente | `data/remote/WeatherApi.kt` (Retrofit + Gson) |
| Repositorio | `data/remote/WeatherRepository.kt`: convierte el DTO en `ClimaActual` y traduce los fallos (sin red, HTTP, JSON inválido) a `Result` |
| Estado en la UI | `WeatherState` (Idle / Loading / Success / Error) en `DisenaMaderaViewModel` |
| Lógica de negocio | `domain/weather/ConsejoMaderaPolicy`: humedad ≥ 75 % o lluvia = precaución; ≤ 30 % = riesgo de grietas |

La llamada nunca bloquea la interfaz (corrutina en `viewModelScope`) y un fallo de red no rompe la pantalla.

## APK firmado (release)

1. La clave está en `app/keystore/disena-madera.jks` (alias `disena_madera`).
2. Las contraseñas **no se versionan**: se guardan en `app/keystore.properties` (copiar `keystore.properties.example` y completar).
3. `app/build.gradle.kts` define `signingConfigs.release`, que lee ese archivo, y `buildTypes.release` lo usa.
4. Generar el APK:
   ```bash
   cd MyApplication
   ./gradlew assembleRelease      # en Windows: gradlew.bat assembleRelease
   ```
5. Resultado: `app/build/outputs/apk/release/app-release.apk`.
6. Verificar la firma: `apksigner verify --verbose --print-certs app-release.apk` (en `Android/Sdk/build-tools/<versión>/`).

Para crear una clave nueva: `keytool -genkeypair -v -keystore app/keystore/disena-madera.jks -alias disena_madera -keyalg RSA -keysize 2048 -validity 10000`.

> Esta clave es solo académica; para publicar en Google Play habría que generar una propia y mantenerla privada.

## Planificación y trabajo en equipo

- Tablero Trello: _pegar aquí el enlace del tablero_
- Repositorio GitHub: _pegar aquí el enlace del repositorio_

## Tecnologías

Kotlin, Jetpack Compose, Material 3, Coroutines/StateFlow, Android ViewModel, **Retrofit + Gson**, SharedPreferences, FileProvider, LocationManager. Tests con JUnit, MockWebServer y kotlinx-coroutines-test. `minSdk 24`, `targetSdk 35`.

## Pasos para ejecutar

### Requisitos
- Android Studio (versión reciente) con Android SDK 35 instalado.
- JDK 17 o superior (incluido con Android Studio).
- Un emulador Android (API 24+) o un dispositivo físico con depuración USB activada.

### Ejecución
1. Clonar el repositorio:
   ```bash
   git clone <URL-del-repositorio>
   ```
2. Abrir Android Studio y seleccionar **File > Open**, eligiendo la carpeta `MyApplication`.
3. Esperar a que Gradle sincronice las dependencias (**Sync Project with Gradle Files**).
4. Seleccionar un emulador o dispositivo conectado.
5. Presionar **Run ▶** (o `Shift + F10`).

### Desde la terminal
```bash
cd MyApplication
./gradlew assembleDebug      # compilar (en Windows: gradlew.bat assembleDebug)
./gradlew installDebug       # instalar en dispositivo/emulador conectado
```

### Ejecutar pruebas unitarias
```bash
cd MyApplication
./gradlew test
```
