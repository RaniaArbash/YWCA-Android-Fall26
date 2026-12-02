package com.example.weatherapp.DataLayer.location.firebase

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp


data class SavedCity(
    val id: String = "",
    val geocodingId: Long = 0L,
    val name: String = "",
    val country: String = "",
    val admin1: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    @ServerTimestamp
    val savedAt: Timestamp? = null
)
