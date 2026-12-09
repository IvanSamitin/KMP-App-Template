package com.jetbrains.kmpapp.presentation.session_feature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SessionViewModel(private val sessionUi: SessionUi, private val userRepository: UserRepository) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(SessionState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                loadData()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SessionState(),
        )

    private fun loadData() {
        _state.value = _state.value.copy(sessionUi = sessionUi)
    }

    private fun updateDialog(isVisible: Boolean) {
        _state.update { it.copy(showAlertDialog = isVisible) }
    }

    fun onAction(action: SessionAction) {
        when (action) {
            is SessionAction.NavigateBack -> {
                viewModelScope.launch {
                    NavigationChannel.sendEvent(NavigationEvent.OnNavigateBack)
                }
            }

            is SessionAction.SelectedSeat -> {
                if (action.selectedSeat.size <= 5) {
                    _state.value = _state.value.copy(
                        selectedSeats = action.selectedSeat,
                        numberOfSelected = action.selectedSeat.size,
                        summaryPrice = action.selectedSeat.size * sessionUi.session.listSelectedSeat.minOf { it.price },
                    )
                } else {
                    updateDialog(true)
                }
            }

            is SessionAction.CloseAlertDialog -> {
                updateDialog(false)
            }

            is SessionAction.ToPayment -> {
                viewModelScope.launch {
                    userRepository.getIsLogin().collect {
                        if (!it) {
                            NavigationChannel.sendEvent(NavigationEvent.NavigateToRegistration)
                        } else {
                            NavigationChannel.sendEvent(
                                NavigationEvent.OnPaymentClick(
                                    sessionId = _state.value.sessionUi?.session?.id!!,
                                    seats = _state.value.selectedSeats,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
