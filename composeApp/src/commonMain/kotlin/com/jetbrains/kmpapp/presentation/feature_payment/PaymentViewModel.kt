package com.jetbrains.kmpapp.presentation.feature_payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.data.repository.OrderRepository
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.onError
import com.jetbrains.kmpapp.domain.error_handling.onSuccess
import com.jetbrains.kmpapp.domain.model.Seat
import com.jetbrains.kmpapp.domain.validator.ValidateCardDate
import com.jetbrains.kmpapp.domain.validator.ValidateCardNumber
import com.jetbrains.kmpapp.domain.validator.ValidateCvc
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.ui_text.asUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PaymentViewModel(
    private val sessionId: Int,
    private val seats: Set<Seat>,
    private val orderRepository: OrderRepository,
    private val userRepository: UserRepository,
    private val validateCardNumber: ValidateCardNumber,
    private val validateCardDate: ValidateCardDate,
    private val validateCvc: ValidateCvc,
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(PaymentState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                updatePrice()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = PaymentState(),
        )

    private fun sendNavigationEvent(event: NavigationEvent) {
        viewModelScope.launch {
            NavigationChannel.sendEvent(event)
        }
    }

    private fun updatePrice() {
        _state.update { it.copy(summaryPrice = seats.sumOf { prise -> prise.price }) }
    }

    private fun submit() {
        val cardNumberResult = validateCardNumber(_state.value.cardNumber)
        val cardDateResult = validateCardDate(_state.value.cardDate)
        val cardCvcResult = validateCvc(_state.value.cvcNumber)

        _state.update {
            it.copy(
                cardNumberError = if (cardNumberResult is Result.Error) cardNumberResult.error.asUiText() else null,
                cardDateError = if (cardDateResult is Result.Error) cardDateResult.error.asUiText() else null,
                cvcNumberError = if (cardCvcResult is Result.Error) cardCvcResult.error.asUiText() else null,
            )
        }

        val hasError =
            listOf(cardNumberResult, cardDateResult, cardCvcResult).any { it is Result.Error }

        if (hasError) return

        _state.update {
            it.copy(
                isOrderDialogOpen = true,
                orderLoading = true,
            )
        }

        viewModelScope.launch {
            orderRepository.payment(sessionId = sessionId, seatId = seats.map { it.id })
                .onSuccess { order ->
                    _state.update {
                        it.copy(
                            order = order,
                            isOrderDialogOpen = true,
                            orderLoading = false,
                            orderError = false,
                        )
                    }
                }
                .onError { error ->
                    // KINO-17: 401 на защищённом запросе — токен сбрасывается,
                    // пользователь ведётся на вход, бронь не создаётся.
                    if (error == DataError.Network.UNAUTHORIZED) {
                        userRepository.clearSession()
                        _state.update {
                            it.copy(isOrderDialogOpen = false, orderLoading = false)
                        }
                        sendNavigationEvent(NavigationEvent.NavigateToRegistration)
                    } else {
                        _state.update {
                            it.copy(
                                isOrderDialogOpen = true,
                                orderLoading = false,
                                orderError = true,
                            )
                        }
                    }
                }
        }
    }

    fun onAction(action: PaymentAction) {
        when (action) {
            is PaymentAction.CardDateChange -> {
                _state.update { it.copy(cardDate = action.cardDate) }
            }

            is PaymentAction.CardNumberChange -> {
                _state.update { it.copy(cardNumber = action.cardNumber) }
            }

            is PaymentAction.CvcNumberChange -> {
                _state.update { it.copy(cvcNumber = action.cvcNumber) }
            }

            is PaymentAction.NavigateBack -> {
                _state.update { it.copy(isCancelAlert = false) }
                sendNavigationEvent(event = NavigationEvent.OnNavigateBack)
            }

            is PaymentAction.Submit -> {
                submit()
            }

            is PaymentAction.UpdateAlertDialog -> {
                _state.update { it.copy(isCancelAlert = !it.isCancelAlert) }
            }

            PaymentAction.OpenOrderDialog -> {
                _state.update { it.copy(isOrderDialogOpen = !it.isOrderDialogOpen) }
            }

            PaymentAction.NavigateHome -> {
                sendNavigationEvent(event = NavigationEvent.NavigateToListScreen)
            }
        }
    }
}
