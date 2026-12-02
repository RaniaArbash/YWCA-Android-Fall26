package com.example.courseselection.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.weatherapp.UILayer.viewmodels.LocationViewModel
import com.example.weatherapp.UILayer.viewmodels.MapViewModel
import com.example.weatherapp.UILayer.viewmodels.SearchCitiesViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun MapScreen(
    mapVM: MapViewModel,
    searchVM: SearchCitiesViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val savedCities by searchVM.savedCities.collectAsStateWithLifecycle()
    val userLocation by mapVM.userLocation.collectAsStateWithLifecycle()

    val defaultLocation = LatLng(24.45118, 54.39696)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 3f)
    }

    LaunchedEffect(Unit) {
        mapVM.fetchUserLocation(context)
    }

    LaunchedEffect(userLocation, savedCities) {
        val currentLoc = userLocation
        if (currentLoc != null) {
            cameraPositionState.position = CameraPosition.fromLatLngZoom(currentLoc, 6f)
        } else if (savedCities.isNotEmpty()) {
            val first = savedCities.first()
            cameraPositionState.position = CameraPosition.fromLatLngZoom(
                LatLng(first.latitude, first.longitude), 5f
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            // Render User's Current Location Marker (Azure Blue)
            userLocation?.let { location ->
                Marker(
                    state = MarkerState(position = location),
                    title = "My Location",
                    snippet = "Current Device Location",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                )
            }

            // Render Saved Cities Markers (Default Red)
            savedCities.forEach { city ->
                Marker(
                    state = MarkerState(position = LatLng(city.latitude, city.longitude)),
                    title = city.name,
                    snippet = if (city.country.isNotEmpty()) city.country else "Saved City"
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
        ) {
            val statusText = when {
                userLocation != null && savedCities.isNotEmpty() ->
                    "My Location + ${savedCities.size} saved cities"
                userLocation != null ->
                    "Showing My Location (No saved cities)"
                savedCities.isNotEmpty() ->
                    "Displaying ${savedCities.size} saved cities"
                else ->
                    "No location or saved cities available"
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}
