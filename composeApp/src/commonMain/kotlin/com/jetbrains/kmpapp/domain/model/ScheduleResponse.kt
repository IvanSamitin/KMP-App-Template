package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ScheduleResponse(
    val data: List<Schedule>
)
