package com.jetbrains.kmpapp.data.dto

data class PaymentDto(
    val sessionId: Int,
    val seatIds: List<Int>
)
