package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController

// sealed class pour navigation sécurisé
sealed class AppRoute(val route: String, val label: String, val icon: ImageVector) {
    object Home : AppRoute("home", "Home", Icons.Filled.Home)
    object Grid : AppRoute("grid", "Grid", Icons.Filled.Face)

    object Detail : AppRoute("detail_empty", "Detail", Icons.Filled.AccountBox) {
        fun buildRoute(id: Int): String = "detail/$id"
        const val routeWithArg = "detail/{id}"
    }
    // pour mon nouveau écran "about"
    object About : AppRoute("about", "About", Icons.Filled.Info)

    // pour mon nouveau écran "favorites"
    object Favorites : AppRoute("favorites", "Favorites", Icons.Filled.Favorite)
}

// fonction avec when pour navigaiton centralisée(
fun navigateToScreen(navController: NavController, screen: AppRoute) {
    when(screen) {
        is AppRoute.Home -> {
            navController.navigate(screen.route) {
                // logic button back : quitter l'application
                popUpTo(AppRoute.Home.route) { inclusive = true }
            }
        }

        is AppRoute.Grid -> {
            navController.navigate(screen.route) {
                // logic button back : revenir à la liste
                popUpTo(AppRoute.Home.route) { inclusive = false }
                launchSingleTop = true
            }
        }

        is AppRoute.Favorites -> {
            navController.navigate(screen.route) {
                // logic button back : revenir à la liste
                popUpTo(AppRoute.Home.route) { inclusive = false }
                launchSingleTop = true
            }
        }

        is AppRoute.Detail -> {
            // logic button back : standard
            navController.navigate(screen.route) {
                launchSingleTop = true
            }
        }

        is AppRoute.About -> {
            navController.navigate(screen.route) {
                // logic button back : revenir à la liste
                popUpTo(AppRoute.Home.route) { inclusive = false }
                launchSingleTop = true
            }
        }
    }}