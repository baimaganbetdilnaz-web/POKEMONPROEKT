package com.example.pokeverse.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pokeverse.presentation.auth.AuthViewModel
import com.example.pokeverse.presentation.auth.LoginScreen
import com.example.pokeverse.presentation.auth.RegisterScreen
import com.example.pokeverse.presentation.auth.WelcomeScreen
import com.example.pokeverse.presentation.theme.BgDark
import com.example.pokeverse.presentation.theme.NeonYellow

@Composable
fun AppNavGraph(
    authVm: AuthViewModel = viewModel(),
    onMainAppContent: @Composable () -> Unit
) {
    val navController = rememberNavController()
    val authState by authVm.uiState.collectAsState()

    if (!authState.sessionReady) {
        Box(
            modifier = Modifier.fillMaxSize().background(BgDark),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = NeonYellow)
        }
        return
    }

    LaunchedEffect(authState.sessionReady, authState.isLoggedIn) {
        if (!authState.isLoggedIn &&
            navController.currentDestination?.route == Screen.Main.route
        ) {
            navController.navigate(Screen.Welcome.route) {
                popUpTo(Screen.Main.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val startDestination = if (authState.isLoggedIn) Screen.Main.route else Screen.Welcome.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onGuestLogin = {
                    authVm.loginAsGuest {
                        navController.navigate(Screen.Main.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                authVm = authVm,
                onBack = { navController.popBackStack() },
                onLoginSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authVm = authVm,
                onBack = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Main.route) {
            onMainAppContent()
        }
    }
}
