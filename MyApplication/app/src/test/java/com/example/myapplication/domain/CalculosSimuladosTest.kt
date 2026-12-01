package com.example.myapplication.domain

import com.example.myapplication.domain.tools.CalculosSimulados
import org.junit.Assert.*
import org.junit.Test

class CalculosSimuladosTest {

    @Test
    fun `mas aislacion reduce la transmitancia`() {
        assertTrue(CalculosSimulados.transmitanciaMuro(120.0) < CalculosSimulados.transmitanciaMuro(50.0))
    }

    @Test
    fun `muro sin aislacion no cumple zonas frias`() {
        val u = CalculosSimulados.transmitanciaMuro(0.0)
        assertFalse(7 in CalculosSimulados.zonasQueCumplen(u))
    }

    @Test
    fun `altura de viga se redondea a laminas de 45 mm`() {
        val h = CalculosSimulados.alturaVigaMle(6.0) // 6000/17 = 353 -> 360
        assertEquals(360, h)
        assertEquals(0, h % 45)
    }

    @Test
    fun `la seccion residual nunca es negativa`() {
        assertEquals(0.0, CalculosSimulados.seccionResidual(40.0, 120.0), 0.0)
        assertEquals(118.0, CalculosSimulados.seccionResidual(160.0, 60.0), 0.001)
    }
}
