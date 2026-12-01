package com.example.myapplication.domain.tools

import kotlin.math.ceil

/**
 * Fórmulas simplificadas para las herramientas de cálculo simuladas del MVP.
 * Son aproximaciones didácticas: no reemplazan un cálculo profesional.
 */
object CalculosSimulados {

    // Resistencias térmicas fijas de un muro de marco plataforma típico (m²K/W)
    private const val R_SUPERFICIES = 0.12 + 0.05     // Rsi + Rse
    private const val R_OSB = 0.011 / 0.13            // OSB 11 mm
    private const val R_YESO = 0.015 / 0.25           // yeso cartón 15 mm
    private const val LAMBDA_LANA_MINERAL = 0.040     // W/mK

    /** U máximo de muros por zona térmica OGUC (Art. 4.1.10), zonas 1 a 7. */
    val uMaximoMurosPorZona = mapOf(1 to 4.0, 2 to 3.0, 3 to 1.9, 4 to 1.7, 5 to 1.6, 6 to 1.1, 7 to 0.6)

    fun transmitanciaMuro(espesorAislacionMm: Double): Double {
        val rAislacion = (espesorAislacionMm.coerceAtLeast(0.0) / 1000.0) / LAMBDA_LANA_MINERAL
        return 1.0 / (R_SUPERFICIES + R_OSB + R_YESO + rAislacion)
    }

    fun zonasQueCumplen(u: Double): List<Int> =
        uMaximoMurosPorZona.filter { (_, uMax) -> u <= uMax }.keys.sorted()

    /** Altura de viga MLE por regla práctica L/17, redondeada hacia arriba a láminas de 45 mm. */
    fun alturaVigaMle(luzMetros: Double): Int {
        val alturaMm = luzMetros * 1000.0 / 17.0
        return (ceil(alturaMm / 45.0) * 45).toInt()
    }

    /** Velocidad de carbonización nominal para madera laminada/CLT (mm/min). */
    const val BETA_CARBONIZACION = 0.7

    fun profundidadCarbonizada(minutos: Double): Double = BETA_CARBONIZACION * minutos

    fun seccionResidual(espesorMm: Double, minutos: Double): Double =
        (espesorMm - profundidadCarbonizada(minutos)).coerceAtLeast(0.0)
}
