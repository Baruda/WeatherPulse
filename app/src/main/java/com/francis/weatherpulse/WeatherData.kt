package com.francis.weatherpulse

import com.squareup.moshi.Json

// Data classes to match the OpenWeatherMap API JSON response
data class WeatherData(
    val name: String?,
    val main: Main?,
    val weather: List<Weather>?,
    val sys: Sys?
)

data class Main(
    val temp: Double?,
    val humidity: Int?
)

data class Weather(
    val main: String?,
    val description: String?,
    val icon: String?
)

data class Sys(
    val sunrise: Long?,
    val sunset: Long?
)