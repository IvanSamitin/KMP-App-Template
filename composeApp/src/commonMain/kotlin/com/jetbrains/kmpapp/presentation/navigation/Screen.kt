package com.jetbrains.kmpapp.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object ListFilm : Screen

    @Serializable
    data object RegistrationScreen : Screen

    @Serializable
    data object PickCityScreen : Screen

    @Serializable
    data class Session(val sessionUi: String) : Screen

    @Serializable
    data class MovieDetails(val movie: String) : Screen

    @Serializable
    data class Payment(val sessionId: Int, val seats: String) : Screen

    @Serializable
    data object Order : Screen

    @Serializable
    data class Maps(
        val cinema: String,
    ) : Screen

    @Serializable
    data object AboutCinema : Screen


}

