package com.example.myapplication.data.remote

import com.example.myapplication.data.models.ClimaActual
import java.io.IOException

/** Convierte la respuesta de la API externa en el modelo de la app y traduce los fallos de red. */
class WeatherRepository(private val api: WeatherApi = WeatherApi.create()) {

    suspend fun getClima(latitude: Double, longitude: Double): Result<ClimaActual> = try {
        val current = api.getCurrentWeather(latitude, longitude).current
        val temperature = current?.temperature
        val humidity = current?.humidity
        if (temperature == null || humidity == null) {
            Result.failure(IllegalStateException("Respuesta incompleta del servicio de clima"))
        } else {
            Result.success(
                ClimaActual(
                    temperaturaC = temperature,
                    humedadPct = humidity,
                    precipitacionMm = current.precipitation ?: 0.0,
                    vientoKmh = current.windSpeed ?: 0.0
                )
            )
        }
    } catch (e: IOException) {
        Result.failure(IOException("Sin conexión con el servicio de clima", e))
    } catch (e: retrofit2.HttpException) {
        Result.failure(IOException("El servicio de clima respondió ${e.code()}", e))
    } catch (e: com.google.gson.JsonParseException) {
        Result.failure(IllegalStateException("Respuesta inválida del servicio de clima", e))
    }
}
