package com.example.courseselection.UILayer.Screens.Composables

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun MyButtomBar(
    currentRoute: String? = "home",
    onNavigate: (String) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            onClick = { onNavigate("home") },
            selected = currentRoute == "home",
            label = { Text("Home") },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") }
        )
        NavigationBarItem(
            onClick = { onNavigate("selectedCourse") },
            selected = currentRoute == "selectedCourse",
            label = { Text("Favorite") },
            icon = { Icon(Icons.Default.Star, contentDescription = "Favorite") }
        )
    }
}
