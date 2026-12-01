package com.example.myapplication.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API pública externa: Open-Meteo (https://open-meteo.com). No requiere API key.
 * Se consume con Retrofit y se integra en la tarjeta de zona climática de la pantalla Muebles.
 */
interface WeatherApi {

    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT_FIELDS,
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val CURRENT_FIELDS = "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m"

        /** Crea el cliente Retrofit. [baseUrl] es inyectable para probar con un servidor simulado. */
        fun create(baseUrl: String = BASE_URL): WeatherApi =
            Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(WeatherApi::class.java)
    }
}

data class WeatherResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val current: CurrentWeatherDto? = null
)

data class CurrentWeatherDto(
    val time: String? = null,
    @SerializedName("temperature_2m") val temperature: Double? = null,
    @SerializedName("relative_humidity_2m") val humidity: Int? = null,
    val precipitation: Double? = null,
    @SerializedName("wind_speed_10m") val windSpeed: Double? = null
)
