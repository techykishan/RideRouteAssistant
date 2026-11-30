package com.personalrideassistant.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.personalrideassistant.feature.dashboard.DashboardScreen
import com.personalrideassistant.feature.platforms.PlatformsScreen
import com.personalrideassistant.feature.evaluate.EvaluateScreen
import com.personalrideassistant.feature.history.HistoryScreen
import com.personalrideassistant.feature.settings.SettingsScreen

@Composable
fun RideAssistantNavHost(
    navController: NavHostController,
    startDestination: String = Route.Dashboard.route,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Route.Dashboard.route) {
            DashboardScreen()
        }
        composable(Route.Platforms.route) {
            PlatformsScreen()
        }
        composable(Route.Evaluate.route) {
            EvaluateScreen()
        }
        composable(Route.History.route) {
            HistoryScreen()
        }
        composable(Route.Settings.route) {
            SettingsScreen()
        }
    }
}
