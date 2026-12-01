package com.example.myapplication

import com.example.myapplication.data.repository.FichaRepository
import org.junit.Assert.*
import org.junit.Test

/** Verifica la integridad de los datos de prueba y sus relaciones. */
class FichaRepositoryTest {

    @Test
    fun `ids de fichas son unicos`() {
        val ids = FichaRepository.fichasMuestra.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `todas las relaciones apuntan a elementos existentes`() {
        FichaRepository.fichasMuestra.forEach { ficha ->
            ficha.normativaIds.forEach { assertNotNull("${ficha.id} -> $it", FichaRepository.normativaById(it)) }
            ficha.herramientaIds.forEach { assertNotNull("${ficha.id} -> $it", FichaRepository.herramientaById(it)) }
            ficha.relacionadasIds.forEach {
                assertNotNull("${ficha.id} -> $it", FichaRepository.fichaById(it))
                assertNotEquals(ficha.id, it)
            }
        }
    }

    @Test
    fun `cada opcion de filtro tiene al menos una ficha`() {
        val fichas = FichaRepository.fichasMuestra
        FichaRepository.materiales.drop(1).forEach { m -> assertTrue(m, fichas.any { it.material == m }) }
        FichaRepository.sistemasConstructivos.drop(1).forEach { s -> assertTrue(s, fichas.any { it.sistemaConstructivo == s }) }
        FichaRepository.aplicaciones.drop(1).forEach { a -> assertTrue(a, fichas.any { it.aplicacion == a }) }
    }

    @Test
    fun `conteo de categorias coincide con las fichas`() {
        FichaRepository.categorias.forEach { cat ->
            assertEquals(FichaRepository.fichasMuestra.count { it.categoria == cat.nombre }, cat.cantidadFichas)
        }
        assertEquals(FichaRepository.fichasMuestra.size, FichaRepository.categorias.sumOf { it.cantidadFichas })
    }

    @Test
    fun `cada normativa es usada por alguna ficha`() {
        FichaRepository.normativas.forEach { assertTrue(it.codigo, FichaRepository.fichasConNormativa(it.id).isNotEmpty()) }
    }
}
