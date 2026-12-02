package com.example.weatherapp.UILayer.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.courseselection.data.remote.api.RetrofitClient

import com.example.weatherapp.DataLayer.location.firebase.FirestoreRepository
import com.example.weatherapp.DataLayer.location.firebase.SavedCity
import com.example.weatherapp.DataLayer.location.remot.GeocodingCity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class SearchState {
    object Idle : SearchState()
    object Loading : SearchState()
    data class Success(val cities: List<GeocodingCity>) : SearchState()
    object Empty : SearchState()
    data class Error(val message: String) : SearchState()
}

class SearchCitiesViewModel(
    private val firestoreRepository: FirestoreRepository = FirestoreRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchState = MutableStateFlow<SearchState>(SearchState.Idle)
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    val savedCities: StateFlow<List<SavedCity>> = firestoreRepository.getSavedCitiesFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun searchCities() {
        val query = searchQuery.value.trim()
        if (query.isEmpty()) {
            _searchState.value = SearchState.Error("Please enter a city name to search")
            return
        }

        viewModelScope.launch {
            _searchState.value = SearchState.Loading
            try {
                val response = RetrofitClient.geocodingApiService.searchCities(name = query)
                val results = response.results
                if (results.isNullOrEmpty()) {
                    _searchState.value = SearchState.Empty
                } else {
                    _searchState.value = SearchState.Success(results)
                }
            } catch (e: Exception) {
                _searchState.value = SearchState.Error(
                    e.localizedMessage ?: "Failed to fetch search results. Check network connection."
                )
            }
        }
    }

    fun saveCity(city: GeocodingCity) {
        viewModelScope.launch {
            val saved = firestoreRepository.saveCity(city)

            if (saved) {
                // City saved successfully
                _userMessage.value = "${city.name} saved to Firestore successfully!"

            } else {
                // City already exists or saving failed
            }
        }

    }

    fun removeCity(docId: String, cityName: String) {
        viewModelScope.launch {
            firestoreRepository.removeCity(docId)
                .onSuccess {
                    _userMessage.value = "$cityName removed from saved cities."
                }
                .onFailure {
                    _userMessage.value = "Failed to remove $cityName."
                }
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }
}
