# 08 · Plan de estudio de 5 días

> `B/` = `app/src/main/java/com/example/myapplication/`
> Tiempo sugerido: 2–3 horas por día. Regla de oro: **cada día termina ejecutando la app y explicando en voz alta lo aprendido.**

## Mapa de los 5 días

| Día | Tema | Lees | Resultado |
|---|---|---|---|
| 1 | Qué es la app y cómo se ejecuta | `00`, `01`, `02` | Puedes abrir, compilar y correr la app y nombrar cada carpeta |
| 2 | Build y Gradle | `03` | Explicas cada línea de `app/build.gradle.kts` |
| 3 | Estado y MVVM | `04` (secciones 1–5), `DisenaMaderaViewModel.kt` | Explicas cómo un clic cambia la pantalla |
| 4 | Lógica, datos y recursos nativos | `04` (sec. 6–7), `05`, `domain/`, `device/` | Explicas búsqueda, recomendador, login, cámara y ubicación |
| 5 | Modificar y defender | `06`, `07`, tests | Haces 3 cambios en vivo y respondes las 25 preguntas |

---

## Día 1 — Lo básico: ¿qué es y cómo la corro?

**Leer:** `00_vision_general.md`, `01_android_studio.md`, `02_estructura_archivos.md`.

**Ejercicios (cortos):**
1. Abre `MyApplication/` en Android Studio y espera el *Gradle Sync*.
2. Crea un emulador en Device Manager y ejecuta la app (▶).
3. Recorre las 5 pestañas y abre una ficha, el comparador y el asistente.
4. En el panel Project, cambia a vista **Android** y luego **Project**; ubica `AndroidManifest.xml`, `MainActivity.kt` y `FichaRepository.kt`.
5. Abre Logcat y filtra por `package:mine`.
6. Dibuja de memoria el diagrama de `00` (usuario → pantalla → ViewModel → repositorio).

**Checklist Día 1**
- [ ] Sé qué es un IDE, un emulador, Logcat, SDK Manager y Gradle Sync, y dónde está cada uno.
- [ ] Sé qué abro en Android Studio (`MyApplication/`, no otra carpeta).
- [ ] Sé decir qué hace la app en 3 frases.
- [ ] Sé que los datos son de prueba y dónde están (`FichaRepository.kt`).
- [ ] Sé qué hace `AndroidManifest.xml` (permisos, Activity principal, FileProvider).

---

## Día 2 — Build y Gradle

**Leer:** `03_build_y_compilacion.md`. Abre al lado `app/build.gradle.kts` y `gradle/libs.versions.toml`.

**Ejercicios:**
1. En terminal: `./gradlew assembleDebug` y encuentra el `.apk` en `app/build/outputs/apk/debug/`.
2. `./gradlew test` y abre el informe HTML.
3. Cambia `versionName = "1.0"` a `"1.1"` (`app/build.gradle.kts:16`), compila y vuelve a dejarlo.
4. Explica con tus palabras: `compileSdk`, `minSdk`, `targetSdk`, `applicationId`, `namespace`.
5. Rompe algo a propósito (ej. escribe mal un plugin en `build.gradle.kts`), lee el error del panel **Build** y arréglalo.
6. Encuentra en el `.toml` la versión de Kotlin y de Compose BOM.

**Checklist Día 2**
- [ ] Explico qué hace Gradle en 5 pasos.
- [ ] Distingo `implementation`, `testImplementation`, `debugImplementation`.
- [ ] Sé qué es el BOM de Compose y por qué las dependencias Compose no llevan versión.
- [ ] Distingo debug/release y APK/AAB.
- [ ] Sé resolver 3 errores comunes (SDK no encontrado, JDK, dependencia no resuelta).
- [ ] Sé que `local.properties` es de mi PC y no se sube a Git.

---

## Día 3 — Estado y MVVM (lo más importante)

**Leer:** `04_arquitectura_codigo.md` secciones 1–5. Luego lee **completo** `B/ui/viewmodel/DisenaMaderaViewModel.kt` (433 líneas; las funciones son cortas).

**Ejercicios:**
1. **Rastrear un clic (en papel):** el corazón de una ficha. Sigue: `FavoriteButton` → `onFavoriteToggle` (`MainActivity.kt:191`) → `toggleFavorite` (`ViewModel.kt:235`) → `_uiState.update` → `collectAsState` → recomposición. Anota archivo y línea de cada paso.
2. Haz lo mismo con "cambiar de pestaña" (`selectTab`, `ViewModel.kt:316`).
3. En `DisenaMaderaUiState` agrega un campo de prueba `val prueba: Int = 0`; compila; bórralo.
4. En el ViewModel, ¿por qué `_uiState` es privado y `uiState` público? Respóndelo escrito.
5. Mira `DisenaMaderaViewModelTest.kt` y ejecuta solo ese test. Lee 3 tests y di qué función del ViewModel prueban.
6. Explica `detailStack`: abre una ficha → una relacionada → otra relacionada → atrás.

**Checklist Día 3**
- [ ] Explico MVVM con un ejemplo real de mi código.
- [ ] Sé qué es `StateFlow`, `collectAsState`, `copy()`, `update {}`.
- [ ] Sé qué es *state hoisting* y doy un ejemplo.
- [ ] Explico cómo navego sin Navigation Compose (`currentTab`, `detailStack`, `BackHandler`).
- [ ] Sé qué se guarda al cerrar la app y qué no.

---

## Día 4 — Datos, lógica de dominio y recursos nativos

**Leer:** `04` secciones 6–7, `05_ciclo_de_vida_y_flujo.md`. Abre `domain/` y `device/`.

**Ejercicios:**
1. **Búsqueda:** en `Desempeno.kt:43-60`, predice si "ENTREPISO acustica" encuentra una ficha. Pruébalo en la app.
2. **Recomendador:** en el asistente elige *Entrepiso* + *Acústica*; abre `FichaRecommender.kt:63-93` y calcula a mano el puntaje de la primera ficha recomendada. ¿Coincide con los motivos mostrados?
3. **Cálculo U:** en Normativa > Herramientas > Calculadora U mueve el slider; compara con la fórmula de `CalculosSimulados.kt:20-23`.
4. **Login:** inicia sesión con un usuario demo (mira `FichaRepository.kt:679-` para usuario/clave). Luego registra uno nuevo y observa que se guarda con hash (`UserStorage.kt`).
5. **Validación:** en el registro, escribe contraseña `abc` y mira el mensaje; encuentra la regla en `FormValidators.kt:40-46`.
6. **Cámara:** toma una foto de perfil; sigue el flujo de `CameraAction.kt` línea por línea.
7. **Ubicación:** en el emulador fija lat `-33.45`, lon `-70.66` (Santiago) y verifica que da "Interior y Templado" (`ClimateZone.kt:35-39`). Luego prueba `-53.1, -70.9` (Punta Arenas) → "Húmedo y Exterior".
8. Ejecuta el ciclo completo de `05`: desde el ícono hasta Inicio, con las líneas de `MainActivity.kt`.

**Checklist Día 4**
- [ ] Explico cómo funciona `BuscadorFichas` y `DesempenoParser`.
- [ ] Explico cómo puntúa el recomendador y que NO usa IA.
- [ ] Explico cómo se guarda una contraseña (sal + SHA‑256) y su limitación.
- [ ] Explico el flujo de permisos de cámara y ubicación, `FileProvider` y por qué una sola lectura de ubicación.
- [ ] Explico qué pasa desde el ícono hasta `HomeScreen`, y que no hay clase `Application` propia.
- [ ] Sé que rotar la pantalla recrea la Activity pero el ViewModel sobrevive.

---

## Día 5 — Modificar y defender

**Leer:** `06_como_modificar.md`, `07_preguntas_defensa.md`.

**Ejercicios (hazlos sin mirar la receta; luego compara):**
1. Cambia el color primario (`Color.kt:8`) y el texto de una pestaña (`MainActivity.kt:127`).
2. Agrega una ficha nueva `ft_017` y verifica que aparece en el catálogo y pasa `FichaRepositoryTest`.
3. Agrega una pestaña "Acerca de" (Receta 5).
4. Agrega un test nuevo al ViewModel (Receta 6, paso 4).
5. Genera el APK y instálalo en tu celular (o en el emulador).
6. **Simulacro:** pide a alguien que te haga 10 de las 25 preguntas al azar; responde en voz alta sin leer, con archivo y línea.
7. Abre la sección de limitaciones (pregunta 25) y prepara cómo explicarías cada una y qué harías para mejorarla.

**Checklist final (¿ya lo domino?)**
- [ ] Puedo explicar la arquitectura en 2 minutos con el diagrama.
- [ ] Puedo abrir cualquier archivo y decir qué hace y quién lo llama.
- [ ] Puedo compilar, correr en emulador y en celular, y ejecutar tests.
- [ ] Puedo hacer un cambio pequeño (texto, color, ficha, pestaña) en vivo sin ayuda.
- [ ] Puedo resolver un error de Gradle típico mirando el panel Build.
- [ ] Sé defender decisiones y reconocer limitaciones sin ponerme a la defensiva.
- [ ] Respondí bien al menos 20 de las 25 preguntas sin mirar las respuestas.

## Si te falta tiempo (versión mínima de 1 día)
Lee `00`, la sección 3 y 4 de `04`, las preguntas 1–14 de `07`, y practica el rastreo de un clic (Día 3, ejercicio 1) y el flujo del ícono a la pantalla (`05`, sección 2).
