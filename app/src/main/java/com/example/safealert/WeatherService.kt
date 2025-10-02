package com.example.safealert

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherService {
    @GET("data/2.5/weather")
    fun getWeatherMyLocation(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Call<WeatherResponse>
}

data class WeatherResponse(
    val weather: List<WeatherCondition>,
    val main: MainWeatherInfo,
    val name: String
)

data class WeatherCondition(
    val id: Int,
    val main: String,
    val description: String
)

data class MainWeatherInfo(
    val temp: Double,
    val humidity: Int
)
