package com.jetbrains.kmpapp.domain

import com.jetbrains.kmpapp.domain.model.CinemaSchedule
import com.jetbrains.kmpapp.domain.model.Schedule

fun filterScheduleByCinemaId(schedule: Schedule, cinemaId: Int?): List<CinemaSchedule> =
    cinemaId?.let { selectedId ->
        schedule.listCinemaSchedule.filter { it.cinemaId == selectedId }
    } ?: schedule.listCinemaSchedule
