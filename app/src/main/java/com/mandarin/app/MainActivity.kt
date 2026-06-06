package com.mandarin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mandarin.app.ui.home.HomeScreen
import com.mandarin.app.ui.review.ReviewScreen
import com.mandarin.app.ui.theme.MandarinAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MandarinAppTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        HomeScreen(onStart = { navController.navigate("review") })
                    }
                    composable("review") {
                        ReviewScreen(onComplete = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
