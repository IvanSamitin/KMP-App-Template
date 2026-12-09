package com.jetbrains.kmpapp.presentation.feature_orders

sealed interface OrdersAction {
    data object NavigateBack : OrdersAction
}
