package com.example.myapplication.domain.ficha

import com.example.myapplication.data.models.FichaTecnica
import java.text.Normalizer

/**
 * Valores numéricos de desempeño extraídos de los textos de cada ficha.
 * Se usan para comparar soluciones y para el asistente de recomendación.
 * Un valor null significa "no aplica" (por ejemplo, una viga no tiene transmitancia térmica).
 */
data class Desempeno(
    val fuegoMinutos: Int?,
    val transmitanciaU: Double?,
    val stcDb: Int?
)

object DesempenoParser {

    private val fuegoRegex = Regex("""F-(\d+)""")
    private val uRegex = Regex("""U\s*=\s*(\d+(?:[.,]\d+)?)""")
    private val stcRegex = Regex("""STC\s*(\d+)""")

    /** "F-30 / F-60 según escuadría" -> 30 (se toma el valor mínimo garantizado). */
    fun fuegoMinutos(texto: String): Int? =
        fuegoRegex.findAll(texto).mapNotNull { it.groupValues[1].toIntOrNull() }.minOrNull()

    /** "U = 0.35 W/m²K (...)" -> 0.35 */
    fun transmitancia(texto: String): Double? =
        uRegex.find(texto)?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull()

    /** "STC 52 dB / Ln,w 58 dB" -> 52 */
    fun stc(texto: String): Int? =
        stcRegex.find(texto)?.groupValues?.get(1)?.toIntOrNull()

    fun de(ficha: FichaTecnica): Desempeno = Desempeno(
        fuegoMinutos = fuegoMinutos(ficha.resistenciaFuego),
        transmitanciaU = transmitancia(ficha.aislacionTermica),
        stcDb = stc(ficha.aislacionAcustica)
    )
}

/** Búsqueda de texto tolerante: ignora mayúsculas y tildes, y exige que todas las palabras aparezcan. */
object BuscadorFichas {

    fun normalizar(texto: String): String =
        Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")

    fun coincide(ficha: FichaTecnica, consulta: String): Boolean {
        val palabras = normalizar(consulta).split(Regex("\\s+")).filter { it.isNotBlank() }
        if (palabras.isEmpty()) return true
        val texto = normalizar(
            listOf(
                ficha.titulo, ficha.codigo, ficha.descripcion, ficha.categoria,
                ficha.sistemaConstructivo, ficha.material, ficha.aplicacion,
                ficha.resistenciaFuego, ficha.aislacionAcustica
            ).joinToString(" ") + " " + ficha.normativaRelacionada.joinToString(" ")
        )
        return palabras.all { texto.contains(it) }
    }
}
