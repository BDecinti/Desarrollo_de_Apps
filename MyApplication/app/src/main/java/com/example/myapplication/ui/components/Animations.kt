package com.example.myapplication.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Sistema de movimiento de la app: todas las transiciones comparten duración y curva
 * para que el paso entre pantallas se sienta coherente.
 */
object Motion {
    /** Duración estándar para pantallas que entran o salen (detalle, comparador, asistente). */
    const val DURATION = 300

    /** Duración del fade-through entre pestañas. */
    const val TAB_DURATION = 250

    /** Curva "emphasized decelerate" de Material 3: arranca rápido y frena suave. */
    val Easing: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** Curva para salidas: acelera hacia el final. */
    val ExitEasing: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    fun <T> enterSpec(duration: Int = DURATION): FiniteAnimationSpec<T> = tween(duration, easing = Easing)
    fun <T> exitSpec(duration: Int = DURATION): FiniteAnimationSpec<T> = tween((duration * 0.8f).toInt(), easing = ExitEasing)

    /** Fade-through entre pestañas: la nueva aparece creciendo levemente mientras la anterior se desvanece. */
    val tabTransition: ContentTransform
        get() = (fadeIn(tween(TAB_DURATION, delayMillis = TAB_DURATION / 3, easing = Easing)) +
            scaleIn(tween(TAB_DURATION, delayMillis = TAB_DURATION / 3, easing = Easing), initialScale = 0.92f)) togetherWith
            fadeOut(tween(TAB_DURATION / 3, easing = ExitEasing))

    /** Detalle de ficha: entra desde la derecha. */
    val detailEnter: EnterTransition get() = slideInHorizontally(enterSpec()) { it } + fadeIn(enterSpec())
    val detailExit: ExitTransition get() = slideOutHorizontally(exitSpec()) { it } + fadeOut(exitSpec())

    /** Comparador y asistente: suben desde abajo. */
    val sheetEnter: EnterTransition get() = slideInVertically(enterSpec()) { it } + fadeIn(enterSpec())
    val sheetExit: ExitTransition get() = slideOutVertically(exitSpec()) { it } + fadeOut(exitSpec())

    /** Cambio de contenido dentro de una misma pantalla (por ejemplo, ficha -> ficha relacionada). */
    val contentSwap: ContentTransform
        get() = fadeIn(enterSpec(TAB_DURATION)) togetherWith fadeOut(exitSpec(TAB_DURATION / 2))
}

/**
 * Sacude horizontalmente el componente cada vez que [trigger] aumenta.
 * Se usa para dar retroalimentación cuando un formulario se envía con errores.
 */
fun Modifier.shake(trigger: Int): Modifier = composed {
    val offsetX = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            for (target in listOf(-14f, 14f, -10f, 10f, -5f, 0f)) {
                offsetX.animateTo(target, tween(durationMillis = 45))
            }
        }
    }
    graphicsLayer { translationX = offsetX.value }
}
