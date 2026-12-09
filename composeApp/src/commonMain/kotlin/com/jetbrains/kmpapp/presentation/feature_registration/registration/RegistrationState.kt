package com.jetbrains.kmpapp.presentation.feature_registration.registration

import com.jetbrains.kmpapp.presentation.ui.util.ui_text.UiText

data class RegistrationState(
    val login: String = "",
    val loginError: UiText? = null,
    val email: String = "",
    val emailError: UiText? = null,
    val password: String = "",
    val passwordError: UiText? = null,
    val repeatedPassword: String = "",
    val repeatedPasswordError: UiText? = null,

)
