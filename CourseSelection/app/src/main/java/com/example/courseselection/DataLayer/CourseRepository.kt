package com.example.courseselection.DataLayer

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CourseRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val coursesCollection = firestore.collection("courses")

    fun getCoursesFlow(): Flow<List<Course>> = callbackFlow {
        val listener = coursesCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("CourseRepository", "Error fetching courses", error)
                return@addSnapshotListener
            }

            if (snapshot != null && !snapshot.isEmpty) {
                val courses = snapshot.documents.mapNotNull { doc ->
                    val id = doc.id
                    val code = doc.getString("courseCode") ?: doc.getString("code") ?: ""
                    val name = doc.getString("courseName") ?: doc.getString("name") ?: ""
                    val credits = doc.getLong("credits")?.toInt()
                        ?: doc.getString("credits")?.toIntOrNull() ?: 0
                    val instructor = doc.getString("instructor") ?: ""
                    val days = doc.getString("days") ?: ""
                    val time = doc.getString("time") ?: ""
                    val room = doc.getString("room") ?: ""

                    Course(
                        id = id,
                        code = code,
                        name = name,
                        credits = credits,
                        instructor = instructor,
                        days = days,
                        time = time,
                        room = room
                    )
                }
                trySend(courses)
            } else {
                seedInitialCoursesIfEmpty()
                trySend(emptyList())
            }
        }

        awaitClose { listener.remove() }
    }

    fun getFavoriteIdsFlow(userId: String): Flow<Set<String>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptySet())
            awaitClose { }
            return@callbackFlow
        }

        val favoritesRef = firestore.collection("users")
            .document(userId)
            .collection("favorites")

        val listener = favoritesRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("CourseRepository", "Error fetching favorites for $userId", error)
                return@addSnapshotListener
            }
            val favSet = snapshot?.documents?.map { it.id }?.toSet() ?: emptySet()
            trySend(favSet)
        }
        awaitClose { listener.remove() }
    }

    suspend fun addFavorite(userId: String, courseId: String): Result<Unit> {
        if (userId.isBlank() || courseId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid user or course ID"))
        }
        return try {
            firestore.collection("users")
                .document(userId)
                .collection("favorites")
                .document(courseId)
                .set(mapOf("addedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("CourseRepository", "Error adding favorite", e)
            Result.failure(e)
        }
    }

    suspend fun removeFavorite(userId: String, courseId: String): Result<Unit> {
        if (userId.isBlank() || courseId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid user or course ID"))
        }
        return try {
            firestore.collection("users")
                .document(userId)
                .collection("favorites")
                .document(courseId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("CourseRepository", "Error removing favorite", e)
            Result.failure(e)
        }
    }

    private fun seedInitialCoursesIfEmpty() {
        coursesCollection.get().addOnSuccessListener { snapshot ->
            if (snapshot == null || snapshot.isEmpty) {
                val initialCourses = listOf(
                    Course("1", "CS 101", "Introduction to Programming", 3, "Dr. Smith", "Monday / Wednesday", "10:00 - 11:30 AM", "Room 204"),
                    Course("2", "CS 205", "Data Structures", 4, "Dr. Johnson", "Tuesday / Thursday", "11:00 AM - 12:30 PM", "Room 310"),
                    Course("3", "MATH 201", "Discrete Mathematics", 3, "Dr. Brown", "Monday / Wednesday", "1:00 - 2:30 PM", "Room 105"),
                    Course("4", "CS 310", "Software Engineering", 3, "Dr. Wilson", "Sunday / Tuesday", "9:00 - 10:30 AM", "Room 220"),
                    Course("5", "CS 320", "Mobile Application Development", 4, "Dr. Davis", "Monday / Wednesday", "3:00 - 4:30 PM", "Lab 12"),
                    Course("6", "CS 350", "Database Systems", 3, "Dr. Miller", "Tuesday / Thursday", "2:00 - 3:30 PM", "Room 115"),
                    Course("7", "CS 410", "Artificial Intelligence", 3, "Dr. Taylor", "Sunday / Tuesday", "11:00 AM - 12:30 PM", "Room 305"),
                    Course("8", "CS 430", "Computer Networks", 3, "Dr. Anderson", "Monday / Wednesday", "9:00 - 10:30 AM", "Room 210")
                )

                for (course in initialCourses) {
                    val data = mapOf(
                        "courseCode" to course.code,
                        "courseName" to course.name,
                        "credits" to course.credits,
                        "instructor" to course.instructor,
                        "days" to course.days,
                        "time" to course.time,
                        "room" to course.room
                    )
                    coursesCollection.document(course.id).set(data)
                }
            }
        }
    }
}
