package com.example.courseselection.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object SearchCities : Screen("search_cities", "Search Cities", Icons.Default.Search)
    object MyLocation : Screen("my_location", "My Location", Icons.Default.LocationOn)
    object Map : Screen("map", "Map", Icons.Default.Map)
}

val bottomNavItems = listOf(
    Screen.SearchCities,
    Screen.MyLocation,
    Screen.Map
)
