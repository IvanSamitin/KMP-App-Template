package com.jetbrains.kmpapp.presentation.feature_registration.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.onError
import com.jetbrains.kmpapp.domain.error_handling.onSuccess
import com.jetbrains.kmpapp.presentation.feature_registration.RegistrationNavigationChannel
import com.jetbrains.kmpapp.presentation.feature_registration.RegistrationNavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.ui_text.UiText
import com.jetbrains.kmpapp.presentation.ui.util.ui_text.asUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(private val userRepository: UserRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private fun navigateBack() {
        viewModelScope.launch {
            NavigationChannel.sendEvent(NavigationEvent.OnNavigateBack)
        }
    }

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.NavigateToRegistration -> {
                viewModelScope.launch {
                    RegistrationNavigationChannel.sendEvent(RegistrationNavigationEvent.NavigateToRegistration)
                }
            }

            is LoginAction.NavigationBack -> {
                navigateBack()
            }

            is LoginAction.LoginChanged -> {
                _state.update { it.copy(login = action.login, loginError = null, generalError = null) }
            }
            is LoginAction.PasswordChanged -> {
                _state.update { it.copy(password = action.password, passwordError = null, generalError = null) }
            }

            is LoginAction.Submit -> {
                submit()
            }
        }
    }

    // KINO-17: реальный вход через POST /auth/login (по имени, не по email).
    // При успехе токен сохранён в UserRepository — возвращаемся на схему,
    // где ждут прежний sessionId и выбранные места. При отказе остаёмся
    // на экране входа и показываем ошибку.
    private fun submit() {
        if (_state.value.isLoading) return
        _state.update {
            it.copy(isLoading = true, loginError = null, passwordError = null, generalError = null)
        }
        viewModelScope.launch {
            userRepository.login(name = _state.value.login.trim(), password = _state.value.password)
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                    navigateBack()
                }
                .onError { error ->
                    _state.update {
                        when (error) {
                            // 401: неверные данные, а не отсутствие сети.
                            DataError.Network.INVALID_CREDENTIALS -> it.copy(
                                isLoading = false,
                                passwordError = error.asUiText(),
                            )

                            // 422: ошибки полей из корня ответа.
                            is DataError.Validation -> it.copy(
                                isLoading = false,
                                loginError = error.fieldErrors["name"]?.firstOrNull()
                                    ?.let(UiText::DynamicString),
                                passwordError = error.fieldErrors["password"]?.firstOrNull()
                                    ?.let(UiText::DynamicString),
                                generalError = if (error.fieldErrors.isEmpty()) error.asUiText() else null,
                            )

                            else -> it.copy(isLoading = false, generalError = error.asUiText())
                        }
                    }
                }
        }
    }
}
