package com.example.myapplication.data

import com.example.myapplication.data.remote.WeatherApi
import com.example.myapplication.data.remote.WeatherRepository
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/** Prueba Retrofit + repositorio contra un servidor simulado: no usa la red real. */
class WeatherRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: WeatherRepository

    @Before
    fun setUp() {
        server = MockWebServer().also { it.start() }
        repository = WeatherRepository(WeatherApi.create(server.url("/").toString()))
    }

    @After
    fun tearDown() {
        runCatching { server.shutdown() }
    }

    @Test
    fun `respuesta valida se convierte en ClimaActual`() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """{"latitude":-33.45,"longitude":-70.66,"current":{"time":"2026-12-01T15:00",
                "temperature_2m":18.4,"relative_humidity_2m":62,"precipitation":0.2,"wind_speed_10m":11.5}}"""
            )
        )

        val clima = repository.getClima(-33.45, -70.66).getOrThrow()

        assertEquals(18.4, clima.temperaturaC, 0.001)
        assertEquals(62, clima.humedadPct)
        assertEquals(0.2, clima.precipitacionMm, 0.001)
        assertEquals(11.5, clima.vientoKmh, 0.001)
    }

    @Test
    fun `la peticion envia coordenadas y campos esperados`() = runTest {
        server.enqueue(MockResponse().setBody("""{"current":{"temperature_2m":10.0,"relative_humidity_2m":50}}"""))

        repository.getClima(-41.47, -72.94)

        val request = server.takeRequest()
        assertEquals("/v1/forecast", request.requestUrl?.encodedPath)
        assertEquals("-41.47", request.requestUrl?.queryParameter("latitude"))
        assertEquals("-72.94", request.requestUrl?.queryParameter("longitude"))
        assertTrue(request.requestUrl?.queryParameter("current")?.contains("relative_humidity_2m") == true)
    }

    @Test
    fun `precipitacion y viento ausentes se asumen en cero`() = runTest {
        server.enqueue(MockResponse().setBody("""{"current":{"temperature_2m":10.0,"relative_humidity_2m":50}}"""))

        val clima = repository.getClima(-33.0, -70.0).getOrThrow()

        assertEquals(0.0, clima.precipitacionMm, 0.0)
        assertEquals(0.0, clima.vientoKmh, 0.0)
    }

    @Test
    fun `respuesta sin datos actuales es un fallo`() = runTest {
        server.enqueue(MockResponse().setBody("""{"latitude":-33.0}"""))

        assertTrue(repository.getClima(-33.0, -70.0).isFailure)
    }

    @Test
    fun `error HTTP 500 es un fallo controlado`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = repository.getClima(-33.0, -70.0)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("500") == true)
    }

    @Test
    fun `JSON malformado es un fallo controlado`() = runTest {
        server.enqueue(MockResponse().setBody("{esto no es json"))

        assertTrue(repository.getClima(-33.0, -70.0).isFailure)
    }

    @Test
    fun `servidor caido se reporta como error de conexion`() = runTest {
        server.shutdown()

        val result = repository.getClima(-33.0, -70.0)

        assertTrue(result.exceptionOrNull() is IOException)
    }
}
