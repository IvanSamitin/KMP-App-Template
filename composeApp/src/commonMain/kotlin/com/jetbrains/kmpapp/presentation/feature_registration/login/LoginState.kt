package com.jetbrains.kmpapp.presentation.feature_registration.login

import com.jetbrains.kmpapp.presentation.ui.util.ui_text.UiText

data class LoginState(
    val login: String = "",
    val loginError: UiText? = null,
    val password: String = "",
    val passwordError: UiText? = null,
    val isLoading: Boolean = false,
    val generalError: UiText? = null,
)
