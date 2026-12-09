package com.jetbrains.kmpapp.presentation.feature_registration.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.validator.ValidateEmail
import com.jetbrains.kmpapp.domain.validator.ValidateLogin
import com.jetbrains.kmpapp.domain.validator.ValidatePassword
import com.jetbrains.kmpapp.domain.validator.ValidateRepeatedPassword
import com.jetbrains.kmpapp.presentation.feature_registration.RegistrationNavigationChannel
import com.jetbrains.kmpapp.presentation.feature_registration.RegistrationNavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.ui_text.asUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistrationViewModel(
    private val validateLogin: ValidateLogin,
    private val validateEmail: ValidateEmail,
    private val validatePassword: ValidatePassword,
    private val validateRepeatedPassword: ValidateRepeatedPassword,
) : ViewModel() {
    private val _state = MutableStateFlow(RegistrationState())
    val state = _state.asStateFlow()

    fun onAction(action: RegistrationAction) {
        when (action) {
            is RegistrationAction.EmailChanged -> {
                _state.value = state.value.copy(email = action.email)
            }

            is RegistrationAction.PasswordChanged -> {
                _state.value = state.value.copy(password = action.password)
            }

            is RegistrationAction.RepeatedPasswordChanged -> {
                _state.value = state.value.copy(repeatedPassword = action.repeatedPassword)
            }

            is RegistrationAction.LoginChanged -> {
                _state.value = state.value.copy(login = action.login)
            }

            is RegistrationAction.Submit -> {
                submitData()
            }

            is RegistrationAction.NavigateBack -> {
                viewModelScope.launch {
                    RegistrationNavigationChannel.sendEvent(RegistrationNavigationEvent.OnNavigateBack)
                }
            }
        }
    }

    private fun submitData() {
        val loginResult = validateLogin(state.value.login)
        val emailResult = validateEmail(state.value.email)
        val passwordResult = validatePassword(state.value.password)
        val repeatedPasswordResult = validateRepeatedPassword(
            state.value.password,
            state.value.repeatedPassword,
        )

        _state.update {
            it.copy(
                emailError = if (emailResult is Result.Error) emailResult.error.asUiText() else null,
                passwordError = if (passwordResult is Result.Error) passwordResult.error.asUiText() else null,
                repeatedPasswordError = if (repeatedPasswordResult is Result.Error) {
                    repeatedPasswordResult
                        .error.asUiText()
                } else {
                    null
                },
                loginError = if (loginResult is Result.Error) loginResult.error.asUiText() else null,
            )
        }

        val hasError =
            listOf(emailResult, passwordResult, repeatedPasswordResult).any { it is Result.Error }

        if (hasError) return

        viewModelScope.launch {
            NavigationChannel.sendEvent(NavigationEvent.OnNavigateBack)
        }
    }
}
