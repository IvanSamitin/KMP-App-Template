package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Hall(
    val name: String,
    val rowNumber: Int,
    val seatNumber: Int
)
