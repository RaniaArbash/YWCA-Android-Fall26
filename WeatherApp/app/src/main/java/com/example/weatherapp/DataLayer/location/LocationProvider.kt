package com.example.weatherapp.DataLayer.location

import android.Manifest
import android.content.Context
import android.location.Location
import androidx.annotation.RequiresPermission
import androidx.navigationevent.NavigationEventDispatcher
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

class LocationProvider(context: Context) {


    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context.applicationContext)


    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    suspend fun getCurrentLocation(): Location?{
        return try {
        val cancellationTokenSource = CancellationTokenSource()
       val location =  fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token)
        .await()
            location?: fusedLocationClient.lastLocation.await()
        }
        catch (e: Exception){
                null
        }

    }


}