package com.jetbrains.kmpapp.presentation.featureMovieDetail

sealed interface MovieDetailsAction {

    data object NavigateBack : MovieDetailsAction

    data object SheetUpdate : MovieDetailsAction

}
