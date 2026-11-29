package com.jetbrains.kmpapp.presentation.featureMovieDetail

import com.jetbrains.kmpapp.domain.model.Movie


data class MovieDetailsState(
    val movieDetails: Movie? = null,
    val isFavorite: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val isSheetOpen: Boolean = false,
)
