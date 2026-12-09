package com.jetbrains.kmpapp.presentation.feature_registration.login

data class LoginState(
    val login: String = "",
    val loginError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
)
