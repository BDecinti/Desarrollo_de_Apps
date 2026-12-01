package com.example.myapplication.domain

import com.example.myapplication.data.repository.FichaRepository
import com.example.myapplication.domain.ficha.DesempenoParser
import com.example.myapplication.domain.recommendation.CriteriosRecomendacion
import com.example.myapplication.domain.recommendation.FichaRecommender
import com.example.myapplication.domain.recommendation.Prioridad
import com.example.myapplication.domain.recommendation.UsoObjetivo
import org.junit.Assert.*
import org.junit.Test

class FichaRecommenderTest {

    private val fichas = FichaRepository.fichasMuestra

    @Test
    fun `solo recomienda fichas del uso elegido`() {
        val recs = FichaRecommender.recomendar(fichas, CriteriosRecomendacion(UsoObjetivo.ENTREPISO, Prioridad.ACUSTICO))
        assertTrue(recs.isNotEmpty())
        assertTrue(recs.all { it.ficha.aplicacion.contains("Entrepiso") })
    }

    @Test
    fun `prioridad acustica ordena por mayor STC`() {
        val recs = FichaRecommender.recomendar(fichas, CriteriosRecomendacion(UsoObjetivo.ENTREPISO, Prioridad.ACUSTICO))
        val stcs = recs.map { DesempenoParser.stc(it.ficha.aislacionAcustica) ?: 0 }
        assertEquals(stcs.sortedDescending(), stcs)
    }

    @Test
    fun `respeta la exigencia minima de fuego`() {
        val recs = FichaRecommender.recomendar(
            fichas,
            CriteriosRecomendacion(UsoObjetivo.MURO_EXTERIOR, Prioridad.TERMICO, fuegoMinimo = 30)
        )
        assertTrue(recs.isNotEmpty())
        assertTrue(recs.all { (DesempenoParser.fuegoMinutos(it.ficha.resistenciaFuego) ?: 0) >= 30 })
    }

    @Test
    fun `cada recomendacion explica sus motivos`() {
        val recs = FichaRecommender.recomendar(fichas, CriteriosRecomendacion(UsoObjetivo.TECHUMBRE, Prioridad.RAPIDEZ))
        assertTrue(recs.all { it.motivos.isNotEmpty() })
        assertTrue(recs.size <= 3)
    }
}
