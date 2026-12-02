package com.example.weatherapp.DataLayer.weather.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("name") val name: String,
    @SerializedName("sys") val sys: SysResponse? = null,
    @SerializedName("main") val main: MainResponse? = null,
    @SerializedName("weather") val weather: List<Weather>? = null,
    @SerializedName("wind") val wind: WindResponse? = null
)

data class SysResponse(
    @SerializedName("country") val country: String? = null
)

data class MainResponse(
    @SerializedName("temp") val temp: Double = 0.0,
    @SerializedName("feels_like") val feelsLike: Double = 0.0,
    @SerializedName("temp_min") val tempMin: Double = 0.0,
    @SerializedName("temp_max") val tempMax: Double = 0.0,
    @SerializedName("pressure") val pressure: Int = 0,
    @SerializedName("humidity") val humidity: Int = 0
)

data class Weather(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("main") val main: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("icon") val icon: String = ""
)

data class WindResponse(
    @SerializedName("speed") val speed: Double = 0.0
)
