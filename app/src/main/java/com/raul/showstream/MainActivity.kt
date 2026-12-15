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
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.raul.showstream.ui.theme.ShowStreamTheme
import kotlinx.coroutines.delay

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
    // Uso este controlador para cambiar de pantalla.
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = modifier
    ) {
        composable("splash") {
            SplashScreen()

            LaunchedEffect(Unit) {
                // Espero dos segundos antes de mostrar el login.
                delay(2000)

                navController.navigate("login") {
                    // Retiro el splash del historial al abrir el login.
                    popUpTo("splash") {
                        inclusive = true
                    }

                    launchSingleTop = true
                }
            }
        }

        composable("login") {
            LoginScreen()
        }
    }
}