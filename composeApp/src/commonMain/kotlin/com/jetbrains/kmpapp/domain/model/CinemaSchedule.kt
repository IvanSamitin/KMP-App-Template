package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CinemaSchedule(val cinemaId: Int, val cinema: Cinema, val listHallSchedule: List<HallSchedule>)
