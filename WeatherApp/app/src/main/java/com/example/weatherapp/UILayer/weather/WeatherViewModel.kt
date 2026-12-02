package com.example.weatherapp.UILayer.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.DataLayer.weather.model.WeatherResponse
import com.example.weatherapp.DataLayer.weather.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WeatherUiState {
    object Idle : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val weather: WeatherResponse, val locationTitle: String) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

class WeatherViewModel(
    private val repository: WeatherRepository = WeatherRepository()
) : ViewModel() {

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    fun fetchWeather(lat: Double, lon: Double, locationTitle: String = "") {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            val result = repository.getCurrentWeather(lat, lon)
            result.onSuccess { weather ->
                val title = if (locationTitle.isNotBlank()) locationTitle else weather.name
                _weatherState.value = WeatherUiState.Success(weather, title)
            }.onFailure { error ->
                _weatherState.value = WeatherUiState.Error(error.localizedMessage ?: "Failed to load weather data.")
            }
        }
    }

    fun resetState() {
        _weatherState.value = WeatherUiState.Idle
    }
}
