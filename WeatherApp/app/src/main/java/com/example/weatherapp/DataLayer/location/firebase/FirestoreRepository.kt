package com.example.weatherapp.DataLayer.location.firebase

import android.util.Log
import com.example.weatherapp.DataLayer.location.remot.GeocodingCity
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await


class FirestoreRepository {

    private val firestore:
            FirebaseFirestore = FirebaseFirestore.getInstance()
            private val citiesCollection = firestore.collection("savedCities")


    fun getSavedCitiesFlow(): Flow<List<SavedCity>> = callbackFlow {
        val listener = citiesCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("citiesCollection", "Error fetching cities", error)
                return@addSnapshotListener
            }

            if (snapshot != null && !snapshot.isEmpty) {
                val cities = snapshot.documents.mapNotNull { doc ->
                  var city = doc.toObject(SavedCity::class.java)
                    city?.copy(id = doc.id)
                }?: emptyList()
                trySend(cities)// suspend function
            }
        }
        awaitClose { listener.remove() }
    }

   suspend fun saveCity(city: GeocodingCity) : Boolean {
         try {
            val docID = city.id.toString()
            val docRef =
                citiesCollection.document(docID)// I am creating a new document with city id

             var newDocSnapshot = docRef.get().await()
            if (newDocSnapshot.exists()) {
                return false // the city already in the database
            }
            else {
                val cityMap = hashMapOf(
                    "geocodingId" to city.id,
                    "name" to city.name,
                    "country" to (city.country ?: ""),
                    "admin1" to (city.admin1 ?: ""),
                    "latitude" to city.latitude,
                    "longitude" to city.longitude,
                    "savedAt" to FieldValue.serverTimestamp()
                )// Kotlin into json string (hashmap = key-value pair)
                docRef.set(cityMap).await()
               return true
            }
        } catch (e: Exception) {
            return false
        }
        return false
    }

    suspend fun removeCity(docId: String): Result<Unit> {
        return try {
            citiesCollection.document(docId).delete().await()
            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}