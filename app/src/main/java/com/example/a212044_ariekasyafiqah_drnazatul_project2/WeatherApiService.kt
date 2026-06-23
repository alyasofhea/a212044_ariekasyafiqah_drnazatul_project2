package com.example.a212044_ariekasyafiqah_drnazatul_project2

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,uv_index,wind_speed_10m,weather_code",
        @Query("daily") daily: String = "uv_index_max",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") days: Int = 1
    ): WeatherResponse
}