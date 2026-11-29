package com.jetbrains.kmpapp.presentation.feature_orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.data.repository.OrderRepository
import com.jetbrains.kmpapp.domain.error_handling.onError
import com.jetbrains.kmpapp.domain.error_handling.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OrdersViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(OrdersState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                getUserOrders()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = OrdersState()
        )

    fun getUserOrders() {
        viewModelScope.launch {
            orderRepository.getUserOrders()
                .onSuccess { orders ->
                    _state.update {
                        it.copy(listOrders = orders)
                    }
                }
                .onError {  }
        }
    }

    fun onAction(action: OrdersAction) {
        when (action) {
            OrdersAction.NavigateBack -> {
                viewModelScope.launch {
                    NavigationChannel.sendEvent(NavigationEvent.OnNavigateBack)
                }
            }
        }
    }
}