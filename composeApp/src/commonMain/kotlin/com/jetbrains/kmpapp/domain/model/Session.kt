package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Session(
    val id: Int,
    val startTime: String,
    val endTime: String,
    val listSelectedSeat: List<Seat>,
    val hallScheduleId: Int = 0,
    val hallId: Int = 0,
)
