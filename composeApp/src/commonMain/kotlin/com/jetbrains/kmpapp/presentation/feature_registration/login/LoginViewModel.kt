package com.jetbrains.kmpapp.presentation.feature_registration.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.presentation.feature_registration.RegistrationNavigationChannel
import com.jetbrains.kmpapp.presentation.feature_registration.RegistrationNavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userRepository: UserRepository
) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private fun navigateBack(){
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
                _state.update { it.copy(login = action.login) }
            }
            is LoginAction.PasswordChanged -> {
                _state.update { it.copy(password = action.password) }
            }

            is LoginAction.Submit -> {
                viewModelScope.launch {
                    userRepository.saveIsLogin(true)
                    navigateBack()
                }
            }
        }
    }
}