package com.example.myapplication.domain

import com.example.myapplication.data.repository.FichaRepository
import com.example.myapplication.domain.ficha.BuscadorFichas
import com.example.myapplication.domain.ficha.DesempenoParser
import org.junit.Assert.*
import org.junit.Test

class DesempenoYBusquedaTest {

    @Test
    fun `extrae minutos de fuego tomando el minimo garantizado`() {
        assertEquals(60, DesempenoParser.fuegoMinutos("F-60 (Cálculo por carbonatación NCh 1198)"))
        assertEquals(30, DesempenoParser.fuegoMinutos("F-30 / F-60 segun escuadría"))
        assertNull(DesempenoParser.fuegoMinutos("No aplica"))
    }

    @Test
    fun `extrae transmitancia y STC`() {
        assertEquals(0.35, DesempenoParser.transmitancia("U = 0.35 W/m²K (Cumple Zona 1 a 6 OGUC)")!!, 0.0001)
        assertNull(DesempenoParser.transmitancia("No aplica (Elemento puntual)"))
        assertEquals(52, DesempenoParser.stc("STC 52 dB / Ln,w 58 dB"))
    }

    @Test
    fun `la busqueda ignora tildes y mayusculas`() {
        val ficha = FichaRepository.fichaById("ft_015")!! // "Muro Arriostrado Sísmico ..."
        assertTrue(BuscadorFichas.coincide(ficha, "sismico"))
        assertTrue(BuscadorFichas.coincide(ficha, "MURO osb"))
    }

    @Test
    fun `la busqueda exige todas las palabras`() {
        val clt = FichaRepository.fichaById("ft_003")!!
        assertTrue(BuscadorFichas.coincide(clt, "CLT 5 capas"))
        assertFalse(BuscadorFichas.coincide(clt, "CLT cercha"))
    }

    @Test
    fun `consulta vacia coincide con todo`() {
        assertTrue(FichaRepository.fichasMuestra.all { BuscadorFichas.coincide(it, "  ") })
    }
}
