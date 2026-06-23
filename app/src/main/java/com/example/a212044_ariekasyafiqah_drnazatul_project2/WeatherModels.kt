package com.example.a212044_ariekasyafiqah_drnazatul_project2

data class WeatherResponse(
    val current: CurrentWeather,
    val daily: DailyWeather
)

data class CurrentWeather(
    val temperature_2m: Float,
    val relative_humidity_2m: Int,
    val uv_index: Float,
    val wind_speed_10m: Float,
    val weather_code: Int
)

data class DailyWeather(
    val uv_index_max: List<Float>
)