package com.francis.weatherpulse

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class WeatherRepository {

    private val weatherApiService: WeatherApiService

    init {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        weatherApiService = retrofit.create(WeatherApiService::class.java)
    }

    suspend fun getWeatherData(location: String, apiKey: String): WeatherData {
        return weatherApiService.getWeatherData(location, apiKey)
    }

    suspend fun getWeatherData(lat: Double, lon: Double, apiKey: String): WeatherData {
        return weatherApiService.getWeatherData(lat, lon, apiKey)
    }
}