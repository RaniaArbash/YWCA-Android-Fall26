package com.example.weatherapp.UILayer.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.DataLayer.location.LocationProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LocationViewModel : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _latitude = MutableStateFlow<Double?>(null)
    val latitude: StateFlow<Double?> = _latitude.asStateFlow()

    private val _longitude = MutableStateFlow<Double?>(null)
    val longitude: StateFlow<Double?> = _longitude.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isPermissionDenied = MutableStateFlow(false)
    val isPermissionDenied: StateFlow<Boolean> = _isPermissionDenied.asStateFlow()

    fun onPermissionDenied() {
        _isLoading.value = false
        _isPermissionDenied.value = true
        _latitude.value = null
        _longitude.value = null
        _errorMessage.value = null
    }

    fun fetchLocation(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _isPermissionDenied.value = false

            val locationProvider = LocationProvider(context)
            val location = locationProvider.getCurrentLocation()
            if (location != null) {
                _latitude.value = location.latitude
                _longitude.value = location.longitude
                _errorMessage.value = null
            } else {
                _latitude.value = null
                _longitude.value = null
                _errorMessage.value = "Unable to retrieve device location. Make sure location services are enabled."
            }
            _isLoading.value = false
        }
    }
}
