package com.jetbrains.kmpapp.presentation.feature_about_cinema

import com.jetbrains.kmpapp.domain.model.Cinema


data class AboutCinemaState(
    val listCinema: List<Cinema> = emptyList(),
    val showMaps: Boolean = false
)