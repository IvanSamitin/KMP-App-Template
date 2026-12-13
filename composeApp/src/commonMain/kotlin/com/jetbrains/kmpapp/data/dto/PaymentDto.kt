package com.jetbrains.kmpapp.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PaymentDto(val sessionId: Int, val seatIds: List<Int>)
