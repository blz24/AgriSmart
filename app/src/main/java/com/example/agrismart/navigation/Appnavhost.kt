package com.example.agrismart.navigation


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.agrismart.screens.camera.CameraScreen
import com.example.agrismart.screens.crops.CropDetailScreen
import com.example.agrismart.screens.crops.CropsScreen
import com.example.agrismart.screens.dashboard.DashboardScreen
import com.example.agrismart.screens.login.LoginScreen
import com.example.agrismart.screens.messages.MessagesScreen
import com.example.agrismart.screens.profile.ProfileScreen
import com.example.agrismart.screens.register.RegisterScreen
import com.example.agrismart.screens.weather.WeatherScreen
import com.example.agrismart.screens.settings.SettingsScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_LOGIN
) {

    NavHost(
        navController = navController,
        modifier = modifier,
        startDestination = startDestination,
    ) {

        // 🔐 LOGIN
        composable(ROUTE_LOGIN) {
            LoginScreen(navController = navController)
        }

        // 📝 REGISTER
        composable(ROUTE_REGISTER) {
            RegisterScreen(navController = navController)
        }

        // 🌿 DASHBOARD (FIXED: pass NavController)
        composable(ROUTE_DASHBOARD) {
            DashboardScreen(navController = navController)
        }

        // 📸 CAMERA
        composable(ROUTE_CAMERA) {
            CameraScreen(navController = navController)
        }

        // 👤 PROFILE
        composable(ROUTE_PROFILE) {
            ProfileScreen(navController)
        }

        // ⚙️ SETTINGS
        composable(ROUTE_SETTINGS) {
            SettingsScreen(navController)
        }

        // 🌱 CROPS
        composable(ROUTE_CROPS) {
            CropsScreen(navController)
        }

        composable(
            route = "cropDetails/{cropId}"
        ) { backStackEntry ->

            val cropId = backStackEntry.arguments?.getString("cropId") ?: ""

            CropDetailScreen(
                navController = navController,
                cropId = cropId
            )
        }
        // 🌦️ WEATHER
        composable(ROUTE_WEATHER) {
            WeatherScreen(navController)
        }

        // 📊 MARKET
        composable(ROUTE_MARKET) {
            PlaceholderScreen("Market")
        }

        // 💬 MESSAGES
        composable(ROUTE_MESSAGES) {
            MessagesScreen()
        }
    }
}

@Composable
fun PlaceholderScreen(name: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "$name Screen coming soon! 🌿")
    }
}