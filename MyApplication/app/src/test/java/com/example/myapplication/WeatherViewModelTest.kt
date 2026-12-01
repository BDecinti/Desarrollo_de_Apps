package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.remote.CurrentWeatherDto
import com.example.myapplication.data.remote.WeatherApi
import com.example.myapplication.data.remote.WeatherRepository
import com.example.myapplication.data.remote.WeatherResponse
import com.example.myapplication.ui.viewmodel.DisenaMaderaViewModel
import com.example.myapplication.ui.viewmodel.WeatherState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private class FakeApi(private val block: () -> WeatherResponse) : WeatherApi {
        var calls = 0
        override suspend fun getCurrentWeather(
            latitude: Double, longitude: Double, current: String, timezone: String
        ): WeatherResponse {
            calls++
            return block()
        }
    }

    @Before fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @After fun tearDown() { Dispatchers.resetMain() }

    private fun viewModel(api: WeatherApi) =
        DisenaMaderaViewModel(Application(), null, WeatherRepository(api))

    @Test
    fun `ubicacion en Chile consulta la API y publica el clima`() {
        val api = FakeApi {
            WeatherResponse(current = CurrentWeatherDto(temperature = 14.0, humidity = 80))
        }
        val vm = viewModel(api)

        assertTrue(vm.onLocationDetected(-39.8, -73.2))

        val state = vm.uiState.value.weather
        assertTrue(state is WeatherState.Success)
        assertEquals(80, (state as WeatherState.Success).clima.humedadPct)
        assertEquals(1, api.calls)
    }

    @Test
    fun `ubicacion fuera de Chile no consulta la API`() {
        val api = FakeApi { error("no deberia llamarse") }
        val vm = viewModel(api)

        assertFalse(vm.onLocationDetected(40.4, -3.7))

        assertEquals(WeatherState.Idle, vm.uiState.value.weather)
        assertEquals(0, api.calls)
    }

    @Test
    fun `fallo de red deja la zona climatica y reporta error`() {
        val vm = viewModel(FakeApi { throw IOException("sin red") })

        assertTrue(vm.onLocationDetected(-33.4, -70.6))

        assertTrue(vm.uiState.value.weather is WeatherState.Error)
        assertEquals("Interior y Templado", vm.uiState.value.climateZone?.label)
    }
}
