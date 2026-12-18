package com.raul.showstream

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.raul.showstream.data.SessionManager
import com.raul.showstream.ui.theme.ShowStreamTheme
import kotlinx.coroutines.delay
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.raul.showstream.presentation.SeriesDetailScreen
import kotlin.time.Duration.Companion.seconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ShowStreamTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    ShowStreamNavigation(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ShowStreamNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val sessionManager = remember(context) {
        SessionManager(context)
    }

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = modifier
    ) {
        composable("splash") {
            SplashScreen()

            LaunchedEffect(Unit) {
                delay(2.seconds)

                // Consulto la sesión para elegir la pantalla de destino.
                val destination = if (sessionManager.isLoggedIn()) {
                    "series"
                } else {
                    "login"
                }

                navController.navigate(destination) {
                    popUpTo("splash") {
                        inclusive = true
                    }

                    launchSingleTop = true
                }
            }
        }

        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("series") {
                        popUpTo("login") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },
                onRegister = {
                    navController.navigate("register") {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                onRegistered = {
                    // Abro un login nuevo y retiro los formularios anteriores.
                    navController.navigate("login") {
                        popUpTo("login") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("series") {
            SeriesListScreen(
                onLogout = {
                    sessionManager.clearSession()

                    navController.navigate("login") {
                        popUpTo("series") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },
                onSeriesClick = { seriesId ->
                    navController.navigate("detail/$seriesId")
                }
            )
        }

        composable(
            route = "detail/{seriesId}",
            arguments = listOf(
                navArgument("seriesId") {
                    type = NavType.IntType
                }
            )
        ) {
            SeriesDetailScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}