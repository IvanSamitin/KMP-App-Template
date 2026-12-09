package com.jetbrains.kmpapp.presentation.feature_payment

import com.jetbrains.kmpapp.domain.model.Order
import com.jetbrains.kmpapp.presentation.ui.util.ui_text.UiText

data class PaymentState(
    val summaryPrice: Int = 0,

    val cardNumber: String = "",
    val cardNumberError: UiText? = null,

    val cardDate: String = "",
    val cardDateError: UiText? = null,

    val cvcNumber: String = "",
    val cvcNumberError: UiText? = null,

    val isCancelAlert: Boolean = false,

    val orderLoading: Boolean = true,
    val order: Order? = null,
    val orderError: Boolean = false,
    val isOrderDialogOpen: Boolean = false,
)
