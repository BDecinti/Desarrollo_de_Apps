package com.example.myapplication.domain.weather

import com.example.myapplication.data.models.ClimaActual

/** Nivel de exposición de la madera según el clima actual. */
enum class NivelRiesgo(val etiqueta: String) { BAJO("Favorable"), MEDIO("Atención"), ALTO("Precaución") }

data class ConsejoMadera(val nivel: NivelRiesgo, val mensaje: String)

/**
 * Lógica pura (sin Android): traduce el clima actual en una recomendación para trabajar o instalar madera.
 * La madera absorbe y pierde humedad con el ambiente: sobre ~75 % de humedad relativa se hincha y
 * se hace más vulnerable a hongos; bajo ~30 % tiende a secarse y agrietarse.
 */
object ConsejoMaderaPolicy {
    const val HUMEDAD_ALTA = 75
    const val HUMEDAD_BAJA = 30

    fun evaluar(clima: ClimaActual): ConsejoMadera = when {
        clima.precipitacionMm > 0.0 -> ConsejoMadera(
            NivelRiesgo.ALTO,
            "Está lloviendo: evita barnizar o instalar madera a la intemperie y protégela del agua."
        )
        clima.humedadPct >= HUMEDAD_ALTA -> ConsejoMadera(
            NivelRiesgo.ALTO,
            "Humedad alta (${clima.humedadPct} %): la madera se hincha. Deja que aclimate y sella los cantos."
        )
        clima.humedadPct <= HUMEDAD_BAJA -> ConsejoMadera(
            NivelRiesgo.MEDIO,
            "Ambiente seco (${clima.humedadPct} %): riesgo de grietas. Aplica aceite o sellador y evita sol directo."
        )
        clima.temperaturaC >= 32.0 -> ConsejoMadera(
            NivelRiesgo.MEDIO,
            "Calor intenso: los barnices secan demasiado rápido. Trabaja a la sombra o en horas frescas."
        )
        else -> ConsejoMadera(
            NivelRiesgo.BAJO,
            "Condiciones favorables para trabajar, secar y aplicar acabados sobre madera."
        )
    }
}
