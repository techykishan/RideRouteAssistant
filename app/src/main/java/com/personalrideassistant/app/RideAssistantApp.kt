package com.personalrideassistant.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.personalrideassistant.app.navigation.RideAssistantNavHost
import com.personalrideassistant.app.navigation.Route
import com.personalrideassistant.app.navigation.navigationItems
import com.personalrideassistant.app.theme.PersonalRideAssistantTheme

@Composable
fun RideAssistantApp(navController: NavHostController) {
    PersonalRideAssistantTheme {
        Scaffold(
            bottomBar = {
                RideAssistantBottomNavigation(navController)
            },
        ) { paddingValues ->
            RideAssistantNavHost(
                navController = navController,
            )
        }
    }
}

@Composable
fun RideAssistantBottomNavigation(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        navigationItems.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = when (item) {
                            Route.Dashboard -> Icons.Outlined.Dashboard
                            Route.Platforms -> Icons.Outlined.Store
                            Route.Evaluate -> Icons.Outlined.CheckCircle
                            Route.History -> Icons.Outlined.Assessment
                            Route.Settings -> Icons.Outlined.Settings
                        },
                        contentDescription = null,
                    )
                },
                label = {
                    Text(
                        text = when (item) {
                            Route.Dashboard -> "Dashboard"
                            Route.Platforms -> "Platforms"
                            Route.Evaluate -> "Evaluate"
                            Route.History -> "History"
                            Route.Settings -> "Settings"
                        },
                    )
                },
            )
        }
    }
}
