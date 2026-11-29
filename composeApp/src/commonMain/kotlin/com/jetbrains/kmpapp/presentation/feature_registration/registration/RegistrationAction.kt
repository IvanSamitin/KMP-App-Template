package com.jetbrains.kmpapp.presentation.feature_registration.registration

sealed interface RegistrationAction {
    data class EmailChanged(val email: String) : RegistrationAction

    data class LoginChanged(val login: String) : RegistrationAction
    data class PasswordChanged(val password: String) : RegistrationAction
    data class RepeatedPasswordChanged(
        val repeatedPassword: String
    ) : RegistrationAction

    data object Submit : RegistrationAction

    data object NavigateBack : RegistrationAction



}