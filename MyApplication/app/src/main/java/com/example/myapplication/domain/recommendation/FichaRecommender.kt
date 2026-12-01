package com.example.myapplication.domain.recommendation

import com.example.myapplication.data.models.FichaTecnica
import com.example.myapplication.domain.ficha.DesempenoParser

/** ¿Qué parte de la edificación quiere resolver el usuario? */
enum class UsoObjetivo(val label: String, private val palabrasAplicacion: Set<String>) {
    MURO_EXTERIOR("Muro exterior / fachada", setOf("Muro Exterior")),
    MURO_INTERIOR("Muro divisorio o tabique", setOf("Muro Divisorio", "Tabique")),
    ENTREPISO("Entrepiso entre pisos", setOf("Entrepiso")),
    TECHUMBRE("Techumbre / cubierta", setOf("Cubierta", "Techumbre")),
    ESTRUCTURA("Estructura soportante", setOf("Estructura", "Muro Estructural", "Vigas"));

    /** Se compara contra el campo "aplicación" de la ficha. */
    fun aplicaA(ficha: FichaTecnica): Boolean =
        palabrasAplicacion.any { ficha.aplicacion.contains(it, ignoreCase = true) }
}

/** Exigencia técnica más importante para el usuario. */
enum class Prioridad(val label: String) {
    FUEGO("Resistencia al fuego"),
    TERMICO("Aislación térmica"),
    ACUSTICO("Aislación acústica"),
    RAPIDEZ("Montaje rápido / prefabricado")
}

data class CriteriosRecomendacion(
    val uso: UsoObjetivo,
    val prioridad: Prioridad,
    val fuegoMinimo: Int = 0
)

data class Recomendacion(
    val ficha: FichaTecnica,
    val puntaje: Int,
    val motivos: List<String>
)

/**
 * Recomendador simulado (reglas simples y explicables, sin IA ni servicios externos).
 * Puntúa cada ficha según el uso elegido, la prioridad técnica y la exigencia mínima de fuego.
 */
object FichaRecommender {

    private val sistemasPrefabricados = setOf("CLT", "MLE", "SIP")

    fun recomendar(
        fichas: List<FichaTecnica>,
        criterios: CriteriosRecomendacion,
        maxResultados: Int = 3
    ): List<Recomendacion> {
        return fichas
            .filter { criterios.uso.aplicaA(it) }
            .filter { ficha ->
                criterios.fuegoMinimo == 0 ||
                    (DesempenoParser.fuegoMinutos(ficha.resistenciaFuego) ?: 0) >= criterios.fuegoMinimo
            }
            .map { evaluar(it, criterios) }
            .sortedByDescending { it.puntaje }
            .take(maxResultados)
    }

    fun evaluar(ficha: FichaTecnica, criterios: CriteriosRecomendacion): Recomendacion {
        val d = DesempenoParser.de(ficha)
        val motivos = mutableListOf("Sirve para ${criterios.uso.label.lowercase()} (${ficha.aplicacion})")
        var puntaje = 40

        when (criterios.prioridad) {
            Prioridad.FUEGO -> d.fuegoMinutos?.let {
                puntaje += it / 2
                motivos += "Resistencia al fuego ${ficha.resistenciaFuego.substringBefore(" (")}"
            }
            Prioridad.TERMICO -> d.transmitanciaU?.let {
                puntaje += ((1.0 - it) * 60).toInt().coerceAtLeast(0)
                motivos += "Transmitancia U = $it W/m²K (menor es mejor)"
            }
            Prioridad.ACUSTICO -> d.stcDb?.let {
                puntaje += (it - 30).coerceAtLeast(0)
                motivos += "Aislación acústica STC $it dB"
            }
            Prioridad.RAPIDEZ -> if (sistemasPrefabricados.any { ficha.sistemaConstructivo.contains(it) }) {
                puntaje += 30
                motivos += "Sistema prefabricado (${ficha.sistemaConstructivo})"
            }
        }

        if (criterios.fuegoMinimo > 0) {
            motivos += "Cumple la exigencia mínima F-${criterios.fuegoMinimo}"
        }
        if (ficha.esDestacado) puntaje += 5

        return Recomendacion(ficha, puntaje, motivos)
    }
}
