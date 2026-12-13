package com.jetbrains.kmpapp.presentation.listfilm_feature

import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.domain.model.City
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import kotlinx.datetime.LocalDate

sealed interface ListFilmAction {
    data class SessionClick(val sessionUi: SessionUi) : ListFilmAction

    data class ChangeDataClick(val data: LocalDate) : ListFilmAction

    data class ToggleButtonClick(val tabType: TabType) : ListFilmAction

    data class MovieClick(val movie: Movie) : ListFilmAction

    data object OpenMenu : ListFilmAction

    data object NavigateToRegistration : ListFilmAction

    data object CloseAllBottomShield : ListFilmAction

    data class ChangeCity(val city: City) : ListFilmAction

    data object UpdateCityPicker : ListFilmAction

    data class ChangeCinema(val cinema: Cinema) : ListFilmAction

    data object UpdateCinemaPicker : ListFilmAction

    data object LogOut : ListFilmAction

    data object NavigateToOrders : ListFilmAction

    data object NavigateToAboutCinema : ListFilmAction
}
