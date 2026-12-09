package com.jetbrains.kmpapp.presentation.feature_registration

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jetbrains.kmpapp.presentation.feature_registration.login.LoginRoot
import com.jetbrains.kmpapp.presentation.feature_registration.registration.RegistrationRoot
import com.jetbrains.kmpapp.presentation.ui.util.ObserveAsEvents

@Composable
fun RegistrationNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    ObserveAsEvents(
        flow = RegistrationNavigationChannel.navigationEventsChannelFlow,
    ) { event ->
        when (event) {
            is RegistrationNavigationEvent.OnNavigateBack -> navController.navigateUp()

            is RegistrationNavigationEvent.NavigateToRegistration -> {
                navController.navigate("registration")
            }
        }
    }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginRoot()
        }

        composable("registration") {
            RegistrationRoot()
        }
    }
}
