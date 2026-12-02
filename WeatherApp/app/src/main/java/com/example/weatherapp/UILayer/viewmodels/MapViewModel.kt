package com.example.weatherapp.UILayer.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.DataLayer.location.LocationProvider
import com.example.weatherapp.DataLayer.location.firebase.FirestoreRepository
import com.example.weatherapp.DataLayer.location.firebase.SavedCity
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MapViewModel(
    firestoreRepository: FirestoreRepository = FirestoreRepository()
) : ViewModel() {

    private val _userLocation = MutableStateFlow<LatLng?>(null)
    val userLocation: StateFlow<LatLng?> = _userLocation.asStateFlow()

    val savedCities: StateFlow<List<SavedCity>> = firestoreRepository.getSavedCitiesFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun fetchUserLocation(context: Context) {
        viewModelScope.launch {
            val locationProvider = LocationProvider(context)
            val location = locationProvider.getCurrentLocation()
            if (location != null) {
                _userLocation.value = LatLng(location.latitude, location.longitude)
            }
        }
    }
}
