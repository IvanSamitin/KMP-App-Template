package com.jetbrains.kmpapp.presentation.feature_registration.login

sealed interface LoginAction {
    data object NavigateToRegistration : LoginAction
    data object NavigationBack : LoginAction

    data class LoginChanged(val login: String) : LoginAction

    data class PasswordChanged(val password: String) : LoginAction

    data object Submit : LoginAction
}
