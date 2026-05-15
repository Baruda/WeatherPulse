package com.francis.weatherpulse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val weatherRepository = WeatherRepository()
    private val _weatherData = MutableStateFlow<WeatherData?>(null)
    val weatherData: StateFlow<WeatherData?> = _weatherData

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val apiKey = "e3de16d49acc2b423777b9ddea401ea6"

    fun fetchWeatherData(city: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = weatherRepository.getWeatherData(city, apiKey)
                _weatherData.value = result
            } catch (e: Exception) {
                _error.value = "Error fetching weather data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchWeatherDataByCoordinates(lat: Double, lon: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = weatherRepository.getWeatherData(lat, lon, apiKey)
                _weatherData.value = result
            } catch (e: Exception) {
                _error.value = "Error fetching weather data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setLocationError(errorMessage: String) {
        _error.value = errorMessage
    }
}