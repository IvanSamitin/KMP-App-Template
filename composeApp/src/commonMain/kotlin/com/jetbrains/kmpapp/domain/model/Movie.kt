package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    val image: String,
    val name: String,
    val description: String,
    val age: String,
    val year: Int,
    val genres: List<String>,
    val countries: List<String>,
    val filmLength: Int = 2,
    val ratingKinopoisk: Double = 2.4,
)
