package com.smartcampuskct

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartcampuskct.data.EventsRepository

@Composable
fun AppNav() {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(navController, startDestination = "login") {

        composable("home") {
            HomeScreen(
                onOpenMap = { navController.navigate("map") },
                onOpenEvents = { navController.navigate("events") },
                onOpenLogin = { navController.navigate("login") }
            )
        }

        composable(
            route = "map?focusId={focusId}",
            arguments = listOf(navArgument("focusId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val focusId = backStackEntry.arguments?.getString("focusId")
            MapScreen(
                focusId = focusId,
                onBack = { navController.popBackStack() },
                onOpenDirections = { latLng -> openGoogleMapsDirections(context, latLng) }
            )
        }

        composable("events") {
            EventsListScreen(
                events = EventsRepository.events,
                onBack = { navController.popBackStack() },
                onOpenOnMap = { event ->
                    navController.navigate("map?focusId=${event.id}")
                }
            )
        }

        composable("login") {
            LoginScreen(
                onBack = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
    }
}
