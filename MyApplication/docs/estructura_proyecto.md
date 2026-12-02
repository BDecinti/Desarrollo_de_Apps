# 🪵 Diseña Madera Móvil — Estructura del proyecto

> Guía visual para entender la app desde varios ángulos. Los diagramas usan Mermaid
> (se ven en GitHub y en la vista previa de Markdown de Android Studio).

**Índice:** [0. Qué hace cada sección](#0-para-qué-sirve-cada-sección) · [1. Mapa general](#1-mapa-general) · [2. Carpetas](#2-estructura-de-carpetas) · [3. Capas](#3-arquitectura-por-capas-mvvm) · [4. Flujo de pantallas](#4-flujo-de-la-app) · [5. Datos](#5-dónde-se-guardan-los-datos) · [6. Recursos nativos y red](#6-recursos-nativos-y-api-externa) · [7. Tests](#7-pruebas-unitarias) · [8. Build y APK](#8-build-y-apk-firmado) · [9. Dependencias](#9-dependencias)

---

## 0. Para qué sirve cada sección

**Diseña Madera Móvil** es una guía de bolsillo para quien trabaja con madera en construcción en Chile
(arquitectos, constructores, estudiantes y aficionados). Reúne en un solo lugar **qué se puede construir
con madera**, **qué reglas hay que cumplir** y **cómo hacer muebles y proyectos simples**.

```mermaid
flowchart LR
    A[🏠 Inicio<br/>punto de partida] --> B[📚 Catálogo<br/>construir con madera]
    A --> C[🪑 Muebles<br/>proyectos y maderas]
    A --> D[⚖️ Normativa<br/>reglas y cálculos]
    A --> E[❤️ Favoritos<br/>lo que guardaste]
    B -. cita .-> D
    D -. aplica a .-> B
```

| Sección | Para qué sirve | Responde a la pregunta… |
|---------|----------------|--------------------------|
| 🏠 **Inicio** | Entrada a todo: búsqueda, accesos rápidos, historial, destacadas y recomendaciones según tu perfil | "¿Por dónde empiezo?" |
| 📚 **Catálogo** | Soluciones constructivas en madera, con sus datos técnicos | "¿Qué muro, piso o techo uso y cómo se comporta?" |
| 🪑 **Muebles** | Proyectos de muebles y construcciones simples, con consejos y la madera ideal según el clima | "¿Cómo lo armo y con qué madera?" |
| ⚖️ **Normativa** | Normas chilenas que regulan la construcción en madera y herramientas de cálculo | "¿Qué exige la ley y cómo lo verifico?" |
| ❤️ **Favoritos** | Tus soluciones guardadas para volver rápido | "¿Cuál era esa ficha que me gustó?" |

### 📚 Catálogo: las soluciones en madera

Cada **ficha** describe un **sistema constructivo completo** (por ejemplo, un muro con sus pies derechos,
aislación y placas), no una pieza suelta. Dice de qué está hecho y **cómo se comporta**:

| Dato de la ficha | Qué significa |
|------------------|---------------|
| 🔥 **Resistencia al fuego** (F-30, F-60, F-90…) | Minutos que la solución resiste un incendio manteniendo su función |
| 🌡️ **Aislación térmica** (valor U) | Cuánto calor deja pasar: **menor U = mejor aislación** |
| 🔊 **Aislación acústica** (STC) | Cuánto ruido bloquea: **mayor STC = más silencio** |
| 📏 **Dimensiones estándar** y **material** | Escuadrías, espesores y tipo de madera |
| 📑 **Normas relacionadas** | Las reglas que esa solución debe cumplir (se enlazan con Normativa) |

Las 16 soluciones están agrupadas en 5 categorías:

| Categoría | Qué cubre | Ejemplos de la app |
|-----------|-----------|--------------------|
| 🏗️ **Estructuras** | Lo que sostiene el edificio | Panel muro CLT, viga laminada MLE, pórtico poste y viga |
| 🧱 **Cerramientos** | Muros y tabiques que dividen o cierran | Muro cortafuego, muro interior CLT, tabique 2x3" |
| 🪜 **Entrepisos** | Pisos entre un nivel y otro | Entrepiso I-Joist, losa CLT, envigado de pino |
| 🏠 **Techumbres** | Cubiertas y estructuras de techo | Cercha de pino, paneles SIP, cubierta de vigas MLE |
| 🎨 **Revestimientos** | Terminaciones de fachada | Fachada ventilada termotratada, tinglado de pino |

Desde una ficha se puede **comparar** con otras (hasta 3), **marcar como favorita**, **compartir** y saltar
a sus normas, herramientas y soluciones relacionadas. El **Asistente** recomienda fichas según lo que necesites resolver.

### 🪑 Muebles: proyectos y la madera correcta

Una guía práctica para **hacer muebles y construcciones simples**. Hay 3 tipos y 6 proyectos:

| Tipo | Proyectos |
|------|-----------|
| 📦 **Almacenamiento** | Cómodas y cajoneras · Muebles de estantería y centros de TV · Armarios y closets empotrados |
| 🛋️ **Muebles de Interior** | Mesas de comedor y escritorios · Respaldos y estructuras de cama |
| 🌳 **Muebles de Exterior** | Pérgolas y muebles para terraza |

- Cada proyecto muestra su **dificultad** (Fácil, Intermedio o Avanzado), los **consejos de armado** y las
  **maderas recomendadas**, explicando el porqué de cada una.
- Las maderas se pueden filtrar por **clima** (Cálido y Seco, Húmedo y Exterior, Interior y Templado) y por
  **utilidad** (Estética, Funcional y Económico, Alta Resistencia).
- La tarjeta **"Tu zona climática"** usa tu **ubicación** para detectar tu zona de Chile y consulta el **clima
  actual** en una API externa para darte un consejo: por ejemplo, con humedad alta o lluvia conviene no
  barnizar ni instalar madera a la intemperie.

### ⚖️ Normativa: las reglas del juego

Una norma es una **regla técnica oficial** que dice cómo diseñar o qué debe cumplir una construcción.
En Chile se llaman **NCh** (Norma Chilena) y la **OGUC** es la ordenanza general de construcción.

| Tema | Norma | Qué exige, en simple |
|------|-------|----------------------|
| 🏗️ Diseño estructural | **NCh 1198** | Cómo calcular que una estructura de madera aguante las cargas |
| 🏗️ Diseño estructural | **NCh 2148** | Requisitos de fabricación y calidad de la madera laminada (MLE) |
| 🏗️ Diseño estructural | **PR NCh 3600** | Requisitos de la madera contralaminada (CLT); es un proyecto de norma |
| 🌋 Diseño sísmico | **NCh 433** | Cómo debe resistir sismos un edificio |
| 🌡️ Acondicionamiento térmico | **OGUC Art. 4.1.10** | Cuánto debe aislar el edificio según la zona del país |
| 🔥 Seguridad contra incendios | **NCh 935/1** | Cómo se mide y clasifica la resistencia al fuego (F-15 a F-120) |
| 🔊 Aislamiento acústico | **NCh 352** | Mínimo de aislación de ruido entre viviendas |
| 🛡️ Durabilidad | **NCh 789/1** | Qué especies resisten hongos e insectos y cuándo hay que preservar |

Además hay **3 herramientas de cálculo simuladas**, cada una enlazada a las fichas donde se usa:

| Herramienta | Para qué sirve |
|-------------|----------------|
| 🌡️ **Calculadora de transmitancia térmica (U)** | Calcular el valor U de una solución compuesta |
| 🏗️ **Predimensionador de vigas MLE** | Estimar la escuadría de una viga según luz y sobrecarga |
| 🔥 **Verificador de carbonatación y fuego** | Estimar cuánta sección de madera masiva queda tras el fuego |

> ⚠️ Los datos del catálogo y las herramientas son de **muestra y simulados**: sirven para explorar y aprender,
> no para diseñar ni certificar una obra real.

### 📖 Glosario rápido

| Sigla | Significado |
|-------|-------------|
| **CLT** | Madera contralaminada: paneles de capas de madera pegadas en cruz |
| **MLE** | Madera laminada encolada: vigas hechas de tablas pegadas |
| **SIP** | Panel estructural aislado (madera + aislante) |
| **Marco plataforma** | Sistema de muros de pies derechos de madera, el más usado en vivienda |
| **F-60** | Resiste el fuego 60 minutos |
| **U** | Transmitancia térmica (W/m²K): menor es mejor aislación |
| **STC** | Índice de aislación acústica: mayor es mejor |
| **NCh / OGUC** | Norma Chilena / Ordenanza General de Urbanismo y Construcciones |

---

## 1. Mapa general

```mermaid
flowchart LR
    U([👤 Usuario]) --> UI[🎨 UI<br/>Jetpack Compose]
    UI <--> VM[🧠 ViewModel<br/>StateFlow]
    VM --> DOM[⚙️ Dominio<br/>reglas puras]
    VM --> DATA[💾 Datos]
    DATA --> LOCAL[(📱 Local<br/>SharedPreferences<br/>+ archivos)]
    DATA --> REMOTE[☁️ API Open-Meteo<br/>Retrofit]
    VM --> DEV[📷📍 Dispositivo<br/>cámara · GPS]
```

| Qué | Con qué |
|-----|---------|
| Lenguaje | Kotlin |
| Interfaz | Jetpack Compose + Material 3 |
| Patrón | MVVM (ViewModel + `StateFlow`) |
| Red | Retrofit + Gson → Open-Meteo |
| Persistencia | `SharedPreferences` + archivos internos |
| Mín / objetivo SDK | 24 / 35 |

---

## 2. Estructura de carpetas

```text
Desarrollo_de_Apps/                      ← repositorio Git
├── README.md                            ← documentación principal
├── capturas_hito2/                      ← capturas de pantalla
└── MyApplication/                       ← proyecto Android (abrir esto en Android Studio)
    ├── build.gradle.kts                 ← plugins globales
    ├── settings.gradle.kts              ← módulos del proyecto
    ├── gradle.properties                ← opciones de Gradle
    ├── gradle/libs.versions.toml        ← 📦 catálogo de versiones de librerías
    ├── docs/                            ← guías y rúbricas
    └── app/                             ← el módulo de la aplicación
        ├── build.gradle.kts             ← 🔧 dependencias + firma del APK
        ├── keystore/disena-madera.jks   ← 🔑 clave de firma
        ├── keystore.properties          ← 🔒 contraseñas (NO va a Git)
        ├── proguard-rules.pro           ← reglas de minificación
        └── src/
            ├── main/
            │   ├── AndroidManifest.xml  ← permisos, actividad, FileProvider
            │   ├── res/                 ← íconos, strings, xml (backup, file_paths)
            │   └── java/com/example/myapplication/   ← 👇 código Kotlin
            └── test/                    ← pruebas unitarias (JVM)
```

### Código fuente (`java/com/example/myapplication/`)

```text
myapplication/
├── MiApp.kt                  Application
├── MainActivity.kt           Activity única: navegación, pestañas, overlays
│
├── ui/                       🎨 Todo lo que se ve
│   ├── screens/              Home · Catalog · Detail · Compare · Assistant · Favorites
│   │                         Normativa · ConstruccionesBasicas · MuebleDetail
│   ├── components/           FichaCard · FilterDialog · LoginDialog · ClimateZoneCard
│   │                         CategoryHub (recuadros de categoría + flecha atrás)
│   │                         CategoryGroupHeader · CategoryStyle (colores e íconos)
│   │                         ProfileAvatar · ValidatedTextField · FavoriteButton …
│   ├── viewmodel/            DisenaMaderaViewModel · AuthFormViewModel
│   └── theme/                Color · Type · Theme
│
├── domain/                   ⚙️ Reglas puras (sin Android, 100 % testeables)
│   ├── validation/           FormValidators · ValidationResult
│   ├── security/             PasswordHasher (hash + sal)
│   ├── climate/              ClimateZone (latitud → zona de Chile)
│   ├── ficha/                BuscadorFichas · Desempeno
│   ├── recommendation/       FichaRecommender (asistente)
│   ├── tools/                CalculosSimulados (U, vigas, carbonización)
│   └── weather/              ConsejoMaderaPolicy (clima → consejo)
│
├── data/                     💾 De dónde vienen los datos
│   ├── models/               FichaModels (fichas, normativa, usuario, clima…)
│   ├── repository/           FichaRepository (catálogo) · AuthRepository (usuarios)
│   ├── local/                PreferencesManager · UserStorage · ProfilePhotoStorage
│   └── remote/               WeatherApi (Retrofit) · WeatherRepository
│
└── device/                   📷📍 Recursos nativos
    ├── CameraAction.kt       foto de perfil
    ├── LocationAction.kt     ubicación única
    └── PermissionDeniedDialog.kt
```

---

## 3. Arquitectura por capas (MVVM)

```mermaid
flowchart TB
    subgraph UI["🎨 ui — muestra estado y envía eventos"]
        S[Screens / Components]
    end
    subgraph VMs["🧠 ui.viewmodel — guarda el estado"]
        V1[DisenaMaderaViewModel<br/>uiState: StateFlow]
        V2[AuthFormViewModel<br/>estado de formularios]
    end
    subgraph DOM["⚙️ domain — reglas de negocio puras"]
        D1[Validadores]
        D2[Recomendador]
        D3[Buscador]
        D4[ConsejoMadera]
        D5[ClimateZone]
    end
    subgraph DATA["💾 data — acceso a datos"]
        R1[FichaRepository<br/>catálogo en memoria]
        R2[AuthRepository]
        R3[WeatherRepository]
        L[PreferencesManager<br/>UserStorage · PhotoStorage]
    end
    S -- eventos --> V1
    V1 -- uiState --> S
    S --> V2
    V1 --> D2 & D3 & D4 & D5
    V2 --> D1
    V1 --> R1 & R2 & R3 & L
```

**Regla de oro:** las flechas solo bajan. La UI no conoce los datos, y el dominio no conoce Android.
Por eso el dominio se prueba con tests simples y rápidos.

---

## 4. Flujo de la app

### 4.1 Navegación principal

```mermaid
flowchart TD
    START([▶️ Abrir app]) --> MAIN[MainActivity]
    MAIN --> BAR{{Barra inferior}}
    BAR --> T0[🏠 Inicio]
    BAR --> T1[📚 Catálogo]
    BAR --> T2[🪑 Muebles]
    BAR --> T3[⚖️ Normativa]
    BAR --> T4[❤️ Favoritos]

    T0 -- buscar --> T1
    T0 -- accesos rápidos --> BAR
    T0 -- tarjeta de ficha --> DET
    T0 -- asistente --> ASI[✨ Asistente]
    T0 -- avatar --> LOG[🔐 Login / Registro]

    T1 --> H1[🟫 Recuadros de categoría]
    H1 -- elegir categoría --> L1[📃 Lista de la categoría]
    L1 -- ficha --> DET[📄 Detalle de ficha]
    L1 -- comparar 2-3 --> CMP[🔀 Comparador]

    T2 --> CLI[📍 Zona climática + clima]
    T2 --> H2[🟫 Recuadros: tipos de mueble]
    H2 -- elegir tipo --> L2[📃 Lista de proyectos<br/>tarjetas compactas]
    L2 -- tocar tarjeta --> MD[🪑 Detalle del mueble<br/>consejos + maderas]

    T3 --> H3[🟫 Recuadros: temas de norma<br/>y herramientas]
    H3 -- elegir tema --> L3[📃 Lista de normas]
    L3 -- norma o herramienta --> SHEET[📑 Hoja relacionada]

    T4 -- ficha --> DET
    SHEET -- ficha --> DET
    DET -- ficha relacionada --> DET
    DET -- filtro por chip --> T1
    ASI -- recomendación --> DET
    CMP -- ficha --> DET
```

- **Catálogo, Muebles y Normativa** abren primero una pantalla de **recuadros por categoría**; al tocar uno se ve su lista.
- **Detalle de ficha, Detalle de mueble, Comparador y Asistente** son *overlays* sobre la barra inferior.
- El botón **Atrás** cierra primero la capa superior (mueble, asistente, comparador, ficha). Dentro de una lista de
  categoría vuelve a los recuadros, y recién desde los recuadros sale de la pestaña hacia Inicio.

```mermaid
stateDiagram-v2
    [*] --> Recuadros
    Recuadros --> Lista: tocar un recuadro
    Recuadros --> Lista: buscar o "Ver todas"
    Lista --> Recuadros: flecha ← o botón Atrás
    Lista --> Detalle: tocar una tarjeta
    Detalle --> Lista: botón Atrás
    Recuadros --> [*]: Atrás (vuelve a Inicio)
```

### 4.2 Login y registro

```mermaid
sequenceDiagram
    actor U as Usuario
    participant D as LoginDialog
    participant F as AuthFormViewModel
    participant V as FormValidators
    participant A as AuthRepository
    participant S as UserStorage
    U->>D: escribe usuario y contraseña
    D->>F: onChange(campo)
    F->>V: validar
    V-->>F: ok / mensaje de error
    F-->>D: ícono + mensaje por campo
    U->>D: Enviar
    alt datos válidos
        D->>A: authenticate / register
        A->>S: guardar (contraseña hasheada con sal)
        A-->>D: Usuario
        D-->>U: ✅ bienvenida
    else errores
        D-->>U: 🔴 animación de sacudida
    end
```

### 4.3 Clima de la zona (ubicación + API externa)

```mermaid
sequenceDiagram
    actor U as Usuario
    participant C as ClimateZoneCard
    participant L as LocationAction
    participant VM as ViewModel
    participant R as WeatherRepository
    participant API as ☁️ Open-Meteo
    U->>C: "Detectar mi zona"
    C->>L: pedir permiso de ubicación
    L-->>C: latitud y longitud
    C->>VM: onLocationDetected(lat, lon)
    VM->>VM: ClimateZone.fromCoordinates()
    VM->>R: getClima(lat, lon)
    R->>API: GET /v1/forecast
    API-->>R: JSON
    R-->>VM: Result(ClimaActual)
    VM-->>C: WeatherState (Loading → Success o Error)
    C-->>U: temperatura, humedad y consejo
```

### 4.4 Ciclo de datos en pantalla (unidireccional)

```mermaid
flowchart LR
    A[Evento de usuario<br/>ej: tocar ❤️] --> B[ViewModel<br/>actualiza uiState]
    B --> C[StateFlow emite]
    C --> D[Compose se recompone]
    D --> E[Pantalla actualizada]
    B --> F[(Guarda en<br/>SharedPreferences)]
```

---

## 5. Dónde se guardan los datos

```mermaid
flowchart TB
    subgraph MEM["🧠 En memoria (se pierde al cerrar)"]
        M1[uiState: búsqueda, filtros, pestaña, comparador,<br/>categoría abierta en cada sección, mueble abierto]
        M2[Clima actual WeatherState]
    end
    subgraph CODE["📦 Dentro del código (solo lectura)"]
        C1[16 fichas · 8 normas · 3 herramientas]
        C2[Construcciones básicas]
        C3[Usuarios demo]
    end
    subgraph PREF["💾 SharedPreferences  disena_madera_prefs"]
        P1[key_favorite_ids]
        P2[key_logged_username]
        P3[key_climate_zone]
        P4[key_search_history]
        P5[key_recent_fichas]
    end
    subgraph USERS["👥 SharedPreferences  disena_madera_users"]
        U1[key_registered_users<br/>JSON con hash + sal]
    end
    subgraph FILES["🖼️ Almacenamiento interno de la app"]
        F1[Foto de perfil 512 px]
        F2[cache/camera/ foto temporal]
    end
    subgraph NET["☁️ Internet"]
        N1[Open-Meteo: clima actual<br/>no se guarda]
    end
```

| Dato | Dónde | Persiste al cerrar |
|------|-------|:---:|
| Favoritos | `SharedPreferences` (`key_favorite_ids`) | ✅ |
| Sesión iniciada | `SharedPreferences` (`key_logged_username`) | ✅ |
| Zona climática | `SharedPreferences` (`key_climate_zone`) | ✅ |
| Historial de búsquedas / fichas vistas | `SharedPreferences` | ✅ |
| Usuarios registrados | `SharedPreferences` (JSON, contraseña **hasheada con sal**) | ✅ |
| Foto de perfil | Archivo en almacenamiento interno | ✅ |
| Catálogo, normativa, herramientas | Hardcodeado en `FichaRepository` | — (es código) |
| Usuarios demo | Hardcodeado en `FichaRepository` | — (es código) |
| Filtros, pestaña, comparador | Memoria (`uiState`) | ❌ |
| Categoría abierta (Catálogo, Muebles, Normativa) y mueble abierto | Memoria (`uiState`) | ❌ |
| Clima actual | Memoria; se consulta a la API | ❌ |

> 🔒 Los datos del usuario nunca salen del teléfono. A la API externa solo viajan **latitud y longitud**.

---

## 6. Recursos nativos y API externa

| Recurso | Permiso | Clase | Para qué |
|---------|---------|-------|----------|
| 📷 Cámara | `CAMERA` (en ejecución) | `CameraAction`, `ProfilePhotoStorage`, `FileProvider` | Foto de perfil |
| 📍 Ubicación | `ACCESS_COARSE/FINE_LOCATION` (en ejecución) | `LocationAction`, `ClimateZone` | Detectar la zona |
| 📤 Compartir | — (Intent) | `DetailScreen` | Compartir ficha |
| 📳 Háptico | — | `DetailScreen` | Feedback al tocar |
| 🌐 Internet | `INTERNET` | `WeatherApi` | Clima actual |

**API externa**

```text
GET https://api.open-meteo.com/v1/forecast
    ?latitude=-33.45&longitude=-70.66
    &current=temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m
        │
        ▼
 WeatherResponse (DTO)  ──►  ClimaActual (modelo de la app)  ──►  ConsejoMaderaPolicy
```

| Humedad / lluvia | Consejo |
|------------------|---------|
| Lluvia > 0 mm | 🔴 Evita barnizar o instalar a la intemperie |
| Humedad ≥ 75 % | 🔴 La madera se hincha, deja aclimatar |
| Humedad ≤ 30 % | 🟠 Riesgo de grietas, aplica sellador |
| Temperatura ≥ 32 °C | 🟠 Barniz seca muy rápido |
| Otro caso | 🟢 Condiciones favorables |

---

## 7. Pruebas unitarias

```text
src/test/java/com/example/myapplication/
├── DisenaMaderaViewModelTest.kt      estado, filtros, favoritos, sesión
├── WeatherViewModelTest.kt           clima con API falsa
├── FichaRepositoryTest.kt            integridad de los datos
├── data/
│   └── WeatherRepositoryTest.kt      Retrofit con MockWebServer
└── domain/
    ├── FormValidatorsTest.kt         reglas de formularios
    ├── PasswordHasherTest.kt         hash y verificación
    ├── ClimateZoneTest.kt            coordenadas → zona
    ├── DesempenoYBusquedaTest.kt     buscador tolerante
    ├── FichaRecommenderTest.kt       asistente
    ├── CalculosSimuladosTest.kt      herramientas de cálculo
    └── ConsejoMaderaPolicyTest.kt    clima → consejo
```

**62 tests · 0 fallos.** Ejecutar: `gradlew.bat testDebugUnitTest`

```mermaid
pie title Tests por área
    "Dominio (reglas)" : 34
    "ViewModel" : 16
    "Red (Retrofit)" : 7
    "Datos (repositorio)" : 5
```

---

## 8. Build y APK firmado

```mermaid
flowchart LR
    SRC[Código Kotlin<br/>+ recursos] --> G[Gradle<br/>assembleRelease]
    G --> A[APK sin firmar]
    KS[(🔑 disena-madera.jks)] --> SIGN
    KP[🔒 keystore.properties<br/>contraseñas] --> SIGN{signingConfigs<br/>release}
    A --> SIGN
    SIGN --> OUT[📦 app-release.apk<br/>firmado]
    OUT --> V[apksigner verify ✅]
```

1. Subir `versionCode` y `versionName` en `app/build.gradle.kts` (actual: **1.4**, `versionCode 5`). Android exige que el número no baje para instalar como actualización.
2. `gradlew.bat assembleRelease`
3. Resultado: `app/build/outputs/apk/release/app-release.apk`
4. Verificar: `apksigner verify --verbose --print-certs app-release.apk`
5. Los APK publicados están en la sección **Releases** del repositorio de GitHub (v1.2, v1.3 y v1.4).

---

## 9. Dependencias

| Librería | Uso |
|----------|-----|
| Compose BOM + Material 3 | Interfaz |
| Material Icons Extended | Íconos |
| Activity Compose / Lifecycle ViewModel | Pantalla y estado |
| **Retrofit 2.11 + converter-gson** | Consumo de la API |
| JUnit 4 | Tests |
| OkHttp MockWebServer | Servidor simulado en tests |
| kotlinx-coroutines-test | Tests con corrutinas |

Todas las versiones están centralizadas en `gradle/libs.versions.toml`.
