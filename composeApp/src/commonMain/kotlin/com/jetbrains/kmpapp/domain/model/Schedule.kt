package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Schedule(
    val date: String,
    val movie: Movie,
    val listCinemaSchedule: List<CinemaSchedule>
)