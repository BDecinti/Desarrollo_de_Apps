package com.example.myapplication.domain

import com.example.myapplication.data.models.ClimaActual
import com.example.myapplication.domain.weather.ConsejoMaderaPolicy
import com.example.myapplication.domain.weather.NivelRiesgo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsejoMaderaPolicyTest {

    private fun clima(temp: Double = 20.0, hum: Int = 55, lluvia: Double = 0.0) =
        ClimaActual(temperaturaC = temp, humedadPct = hum, precipitacionMm = lluvia, vientoKmh = 5.0)

    @Test
    fun `condiciones normales son favorables`() {
        assertEquals(NivelRiesgo.BAJO, ConsejoMaderaPolicy.evaluar(clima()).nivel)
    }

    @Test
    fun `lluvia tiene prioridad sobre cualquier otra condicion`() {
        val consejo = ConsejoMaderaPolicy.evaluar(clima(hum = 20, lluvia = 1.2))
        assertEquals(NivelRiesgo.ALTO, consejo.nivel)
        assertTrue(consejo.mensaje.contains("lloviendo"))
    }

    @Test
    fun `humedad en el umbral alto es riesgo alto`() {
        assertEquals(NivelRiesgo.ALTO, ConsejoMaderaPolicy.evaluar(clima(hum = ConsejoMaderaPolicy.HUMEDAD_ALTA)).nivel)
        assertEquals(NivelRiesgo.BAJO, ConsejoMaderaPolicy.evaluar(clima(hum = ConsejoMaderaPolicy.HUMEDAD_ALTA - 1)).nivel)
    }

    @Test
    fun `ambiente seco advierte riesgo de grietas`() {
        val consejo = ConsejoMaderaPolicy.evaluar(clima(hum = ConsejoMaderaPolicy.HUMEDAD_BAJA))
        assertEquals(NivelRiesgo.MEDIO, consejo.nivel)
        assertTrue(consejo.mensaje.contains("grietas"))
    }

    @Test
    fun `calor intenso con humedad normal es atencion`() {
        assertEquals(NivelRiesgo.MEDIO, ConsejoMaderaPolicy.evaluar(clima(temp = 35.0)).nivel)
    }
}
