# 01 · Android Studio: qué es y cómo se usa

> ⚠️ **No estoy seguro** de los nombres exactos de menús en TU versión de Android Studio (cambian un poco entre versiones). Aquí van los más comunes; si no lo encuentras, usa **Search Everywhere** (presiona `Shift` dos veces y escribe el nombre).
> No sé qué versión de Android Studio tienes instalada: no se puede ver en el código. Lo que sí está en el proyecto: usa AGP 8.7.3 (`gradle/libs.versions.toml:2`) y Gradle 8.10.2 (`gradle/wrapper/gradle-wrapper.properties:4`).

## 1. Android Studio = el IDE

Un **IDE** (entorno de desarrollo integrado) es el programa donde escribes, compilas, ejecutas y depuras código.
Android Studio está basado en IntelliJ IDEA (de JetBrains) y trae todo lo necesario para Android:

- Editor de código Kotlin con autocompletado.
- Integración con **Gradle** (el sistema que compila).
- **Emulador** de celulares virtuales.
- **Logcat** (consola de mensajes de la app).
- Gestores de SDK y de dispositivos.

**Qué abres:** la carpeta `MyApplication/` (la que contiene `settings.gradle.kts`). No abras `app/` ni la carpeta de más arriba (`Desarrollo_de_Apps/`), porque Gradle no reconocería el proyecto.

## 2. Los componentes que tienes que conocer

| Herramienta | Para qué sirve | Dónde la abro |
|---|---|---|
| **Project view** (panel izquierdo) | Ver carpetas y archivos. Cambia la vista a **Android** (carpetas lógicas) o **Project** (carpetas reales) en el desplegable de arriba del panel. | Pestaña lateral izquierda **Project** (o `Alt+1`) |
| **Emulador** | Un celular virtual que corre en tu PC. | Se crea en Device Manager; se lanza con ▶ |
| **Device Manager** | Crear/borrar/iniciar dispositivos virtuales (AVD) y ver celulares USB conectados. | `View > Tool Windows > Device Manager` (ícono de celular en la barra lateral derecha) |
| **SDK Manager** | Descargar plataformas Android (ej. API 35), herramientas (platform-tools), imágenes de sistema del emulador. | `Tools > SDK Manager` (también `File > Settings > Languages & Frameworks > Android SDK`) |
| **Gradle Sync** | Lee los `build.gradle.kts` y descarga dependencias. Hay que hacerlo cuando cambias archivos Gradle. | Ícono del **elefante con flecha** en la barra superior, o `File > Sync Project with Gradle Files` |
| **Run ▶** | Compila e instala la app en el dispositivo seleccionado. | Botón verde ▶ arriba (o `Shift+F10`) |
| **Logcat** | Muestra los mensajes (`Log.d`, errores, *crash*) del dispositivo mientras la app corre. | `View > Tool Windows > Logcat` (pestaña abajo) |
| **Build** (panel) | Muestra el resultado de la compilación y los errores de Gradle. | Pestaña **Build** abajo (`View > Tool Windows > Build`) |
| **Terminal** | Línea de comandos dentro del IDE (para `gradlew`). | Pestaña **Terminal** abajo (`Alt+F12`) |
| **Preview de Compose** | Ver un Composable sin ejecutar la app. | Botón **Split/Design** arriba a la derecha del editor. ⚠️ Este proyecto no define funciones `@Preview` que yo haya visto, así que quizá no se vea nada. |

## 3. Paso a paso de cada uno

### 3.1 Gradle Sync
1. Abres el proyecto o cambias algo en `build.gradle.kts` / `libs.versions.toml`.
2. Aparece una barra amarilla "Gradle files have changed… **Sync Now**". Haz clic.
3. Mira el panel **Build** hasta que diga *Sync successful*.

Si falla: lee el primer error rojo (ver `03_build_y_compilacion.md`, sección errores comunes).

### 3.2 SDK Manager
1. `Tools > SDK Manager`.
2. Pestaña **SDK Platforms**: marca **Android 15 (API 35)**, porque el proyecto usa `compileSdk = 35` (`app/build.gradle.kts:9`).
3. Pestaña **SDK Tools**: asegúrate de tener *Android SDK Build-Tools*, *Platform-Tools* y *Emulator*.
4. **Apply**. La ruta donde se instala el SDK queda guardada en `local.properties` (`sdk.dir=...`); ese archivo es de tu PC y no se sube a Git (`.gitignore:3`).

### 3.3 Device Manager y emulador
1. `View > Tool Windows > Device Manager`.
2. **Create Device** → elige un teléfono (ej. Pixel) → elige una imagen del sistema (API 24 o superior, porque `minSdk = 24`, `app/build.gradle.kts:13`; recomendable API 34/35) → **Finish**.
3. Pulsa ▶ junto al dispositivo para iniciarlo.
4. En la barra superior selecciona ese dispositivo en el desplegable y pulsa ▶ **Run**.

**Para probar los recursos nativos en el emulador:**
- *Ubicación:* en la barra lateral del emulador (`⋯` Extended controls > **Location**) puedes poner coordenadas. Ejemplo: latitud `-41.47`, longitud `-72.94` (Puerto Montt) debería dar zona "Húmedo y Exterior" (regla en `B/domain/climate/ClimateZone.kt:35-39`).
- *Cámara:* el emulador trae una cámara virtual; el `TakePicture` de `B/device/CameraAction.kt:35` abre la app de cámara del sistema.

### 3.4 Logcat
1. Con la app corriendo, abre Logcat.
2. Filtra por tu app: escribe `package:mine` en la caja de búsqueda.
3. Filtra por nivel: **Error** para ver *crashes* (`FATAL EXCEPTION` + línea de tu código).
4. Para tus propios mensajes usa `Log.d("TAG", "mensaje")` (`android.util.Log`). ⚠️ Revisé el proyecto y no hay llamadas a `Log.` hoy; tendrías que agregarlas.

### 3.5 Ejecutar en un celular real
(Resumen; el detalle está en `06_como_modificar.md`): activar *Opciones de desarrollador* y *Depuración USB* en el celular, conectar por cable, aceptar el diálogo, elegir el celular en el desplegable y ▶.

### 3.6 Ejecutar los tests
- Clic derecho en `app/src/test/java/...` > **Run Tests**, o en terminal: `./gradlew test`.
- Hay tests unitarios en `app/src/test/...` (ver listado en `02_estructura_archivos.md`). No existe carpeta `androidTest` (tests instrumentados), aunque las dependencias están declaradas en `app/build.gradle.kts:61-64`.

## 4. Atajos útiles

| Atajo | Qué hace |
|---|---|
| `Shift` `Shift` | Buscar cualquier cosa (archivos, acciones, ajustes) |
| `Ctrl+N` | Ir a una clase por nombre |
| `Ctrl+Shift+N` | Ir a un archivo |
| `Ctrl+B` (o Ctrl+clic) | Ir a la definición |
| `Alt+F7` | Ver dónde se usa una función |
| `Shift+F10` | Run |
| `Ctrl+Alt+L` | Formatear código |
| `Ctrl+/` | Comentar línea |

## 5. Qué significa "limpiar" y "reconstruir"
- `Build > Clean Project`: borra la carpeta `build/`.
- `Build > Rebuild Project`: limpia y compila de cero.
- `File > Invalidate Caches… > Invalidate and Restart`: cuando el IDE se comporta raro (rojos falsos).

👉 Siguiente: `02_estructura_archivos.md`.
