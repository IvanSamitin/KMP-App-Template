package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HallSchedule(
    val id: Long,
    val hall: Hall,
    val sessions: List<Session>
)