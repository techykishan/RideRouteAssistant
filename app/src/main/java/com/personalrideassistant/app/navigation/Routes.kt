package com.personalrideassistant.app.navigation

sealed class Route(val route: String) {
    object Dashboard : Route("dashboard")
    object Platforms : Route("platforms")
    object Evaluate : Route("evaluate")
    object History : Route("history")
    object Settings : Route("settings")
}

val navigationItems = listOf(
    Route.Dashboard,
    Route.Platforms,
    Route.Evaluate,
    Route.History,
    Route.Settings,
)
