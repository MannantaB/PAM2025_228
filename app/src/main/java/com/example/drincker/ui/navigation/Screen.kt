package com.example.drincker.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object AddDrink : Screen("add_drink")
    object History : Screen("history")
    object Target : Screen("target")
}