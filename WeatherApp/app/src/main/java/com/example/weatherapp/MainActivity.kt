package com.example.weatherapp.UILayer.viewmodels

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.R
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.courseselection.ui.components.AppBottomNavBar
import com.example.courseselection.ui.navigation.Screen
import com.example.courseselection.ui.screens.MapScreen
import com.example.weatherapp.UILayer.screens.MyLocationScreen
import com.example.weatherapp.UILayer.screens.SearchCitiesScreen
import com.example.weatherapp.ui.theme.WeatherAppTheme

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent  {
            WeatherAppTheme() {
                val navController = rememberNavController()
                val searchCitiesViewModel: SearchCitiesViewModel = viewModel()
                val locationViewModel: LocationViewModel = viewModel()
                val mapViewModel: MapViewModel = viewModel()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: Screen.SearchCities.route

                val topBarTitle = when (currentRoute) {
                    Screen.SearchCities.route -> "Search Cities"
                    Screen.MyLocation.route -> "My Location"
                    Screen.Map.route -> "Google Maps"
                    else -> "Weather App"
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = topBarTitle,
                                    fontSize = 20.sp
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    },
                    bottomBar = {
                        AppBottomNavBar(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                navController.navigate(route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.SearchCities.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(route = Screen.SearchCities.route) {
                            SearchCitiesScreen(viewModel = searchCitiesViewModel)
                        }

                        composable(route = Screen.MyLocation.route) {
                            MyLocationScreen(viewModel = locationViewModel)
                        }

                        composable(route = Screen.Map.route) {
                            MapScreen(mapVM = mapViewModel,searchVM= searchCitiesViewModel)
                        }
                    }
                }
            }
        }
    }
}
