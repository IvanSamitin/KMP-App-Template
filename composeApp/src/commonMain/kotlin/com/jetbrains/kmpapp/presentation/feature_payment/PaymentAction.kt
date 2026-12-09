package com.jetbrains.kmpapp.presentation.feature_payment

sealed interface PaymentAction {

    data class CardNumberChange(val cardNumber: String) : PaymentAction

    data class CardDateChange(val cardDate: String) : PaymentAction

    data class CvcNumberChange(val cvcNumber: String) : PaymentAction

    data object NavigateBack : PaymentAction

    data object Submit : PaymentAction

    data object UpdateAlertDialog : PaymentAction

    data object OpenOrderDialog : PaymentAction

    data object NavigateHome : PaymentAction
}
