package com.example.weatherapp.DataLayer.weather.repository

import com.example.courseselection.data.remote.api.RetrofitClient
import com.example.weatherapp.BuildConfig
import com.example.weatherapp.DataLayer.weather.model.WeatherResponse
import retrofit2.HttpException
import java.io.IOException

class WeatherRepository {

    suspend fun getCurrentWeather(lat: Double, lon: Double): Result<WeatherResponse> {
        return try {
            val apiKey = BuildConfig.OPENWEATHER_API_KEY
            if (apiKey.isBlank()) {
                return Result.failure(Exception("OpenWeatherMap API key is missing. Please configure OPENWEATHER_API_KEY in local.properties."))
            }
            val response = RetrofitClient.weatherApiService.getCurrentWeather(
                lat = lat,
                lon = lon,
                apiKey = apiKey
            )
            Result.success(response)
        } catch (e: HttpException) {
            val errorMessage = when (e.code()) {
                401 -> "Invalid OpenWeatherMap API key (401 Unauthorized)."
                404 -> "Weather data not found for location (404)."
                else -> "Server error (${e.code()}): ${e.message()}"
            }
            Result.failure(Exception(errorMessage))
        } catch (e: IOException) {
            Result.failure(Exception("Network error. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unknown error occurred while fetching weather."))
        }
    }
}
