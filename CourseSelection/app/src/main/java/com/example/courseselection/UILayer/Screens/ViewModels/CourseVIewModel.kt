package com.example.courseselection.UILayer.Screens.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.courseselection.DataLayer.AuthRepository
import com.example.courseselection.DataLayer.Course
import com.example.courseselection.DataLayer.CourseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CourseVIewModel(
    private val courseRepo: CourseRepository = CourseRepository(),
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val currentUserId = MutableStateFlow<String?>(authRepo.currentUserId)

    val couses: StateFlow<List<Course>> = courseRepo.getCoursesFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val courses: StateFlow<List<Course>> get() = couses

    val favoriteIds: StateFlow<Set<String>> = authRepo.currentUserFlow
        .flatMapLatest { user ->
            val uid = user?.uid
            currentUserId.value = uid
            if (uid != null) {
                courseRepo.getFavoriteIdsFlow(uid)
            } else {
                flowOf(emptySet())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    fun updateFavIDs(id: String) {
        val uid = currentUserId.value ?: authRepo.currentUserId ?: return
        val isFav = id in favoriteIds.value
        viewModelScope.launch {
            if (isFav) {
                courseRepo.removeFavorite(uid, id)
            } else {
                courseRepo.addFavorite(uid, id)
            }
        }
    }
}
