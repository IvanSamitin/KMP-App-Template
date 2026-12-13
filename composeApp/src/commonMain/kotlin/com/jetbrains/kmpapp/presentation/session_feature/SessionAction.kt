package com.jetbrains.kmpapp.presentation.session_feature

import com.jetbrains.kmpapp.domain.model.Seat

sealed interface SessionAction {
    data object NavigateBack : SessionAction
    data class SelectedSeat(val selectedSeat: Set<Seat>) : SessionAction

    data object CloseAlertDialog : SessionAction

    data object ToPayment : SessionAction

    data object Retry : SessionAction
}
