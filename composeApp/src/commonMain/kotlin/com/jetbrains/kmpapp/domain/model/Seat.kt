package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Seat(
    val id: Int,
    val rowNumber: Int,
    val seatNumber: Int,
    val price: Int,
    val isReserved: Boolean,
)
