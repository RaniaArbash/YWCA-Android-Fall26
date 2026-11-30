package com.example.courseselection

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.courseselection.UILayer.Screens.AuthScreen
import com.example.courseselection.UILayer.Screens.Composables.MyButtomBar
import com.example.courseselection.UILayer.Screens.HomeScreen
import com.example.courseselection.UILayer.Screens.SelectedCoursesScreen
import com.example.courseselection.UILayer.Screens.ViewModels.AuthViewModel
import com.example.courseselection.UILayer.Screens.ViewModels.CourseVIewModel
import com.example.courseselection.ui.theme.CourseSelectionTheme

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CourseSelectionTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()
                val courseViewModel: CourseVIewModel = viewModel()

                val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
                val courseList by courseViewModel.couses.collectAsStateWithLifecycle()
                val favList by courseViewModel.favoriteIds.collectAsStateWithLifecycle()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                LaunchedEffect(currentUser) {
                    if (currentUser == null) {
                        if (currentRoute != "auth") {
                            navController.navigate("auth") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    } else if (currentRoute == "auth" || currentRoute == null) {
                        navController.navigate("home") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

                val isAuthenticated = currentUser != null

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (isAuthenticated && currentRoute != "auth") {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "Course Selection",
                                        fontSize = 20.sp
                                    )
                                },
                                actions = {
                                    IconButton(
                                        onClick = {
                                            authViewModel.logout()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                            contentDescription = "Logout"
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    },
                    bottomBar = {
                        if (isAuthenticated && currentRoute != "auth") {
                            MyButtomBar(
                                currentRoute = currentRoute,
                                onNavigate = { path ->
                                    navController.navigate(path) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = if (isAuthenticated) "home" else "auth"
                    ) {
                        composable(route = "auth") {
                            AuthScreen(viewModel = authViewModel)
                        }

                        composable(route = "home") {
                            HomeScreen(
                                padding = innerPadding,
                                viewModel = courseViewModel,
                                favoritClicked = { selectedID ->
                                    courseViewModel.updateFavIDs(selectedID)
                                }
                            )
                        }

                        composable(route = "selectedCourse") {
                            val favoriteCourses = courseList.filter {
                                it.id in favList
                            }
                            SelectedCoursesScreen(
                                padding = innerPadding,
                                courseList = favoriteCourses,
                                onRemoveFavorite = { selectedID ->
                                    courseViewModel.updateFavIDs(selectedID)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CourseSelectionTheme {
    }
}
