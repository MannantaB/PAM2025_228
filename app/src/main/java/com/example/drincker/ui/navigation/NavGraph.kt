package com.example.drincker.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.drincker.ui.screen.AddDrinkScreen
import com.example.drincker.ui.screen.DashboardScreen
import com.example.drincker.ui.screen.HistoryScreen
import com.example.drincker.ui.screen.LoginScreen
import com.example.drincker.ui.screen.RegisterScreen
import com.example.drincker.ui.screen.TargetScreen
import com.example.drincker.ui.viewmodel.AuthViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    // Handle initial loading state
    if (isLoggedIn == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = if (isLoggedIn == true) Screen.Dashboard.route else Screen.Login.route

    // Global navigation handler for login state changes
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn == false) {
            // User logged out - navigate to login and clear backstack
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToAddDrink = {
                    navController.navigate(Screen.AddDrink.route)
                },
                onLogout = {
                    authViewModel.logout()
                }
            )
        }

        composable(Screen.AddDrink.route) {
            AddDrinkScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onLogout = {
                    authViewModel.logout()
                }
            )
        }

        composable(Screen.Target.route) {
            TargetScreen(
                onLogout = {
                    authViewModel.logout()
                    // Navigation will be handled by LaunchedEffect above
                }
            )
        }
    }
}
