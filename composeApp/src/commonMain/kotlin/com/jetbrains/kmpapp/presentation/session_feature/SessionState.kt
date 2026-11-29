package com.jetbrains.kmpapp.presentation.session_feature

import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import com.jetbrains.kmpapp.domain.model.Seat

data class SessionState(
    val sessionUi: SessionUi? = null,
    val selectedSeats: Set<Seat> = emptySet(),
    val numberOfSelected: Int = 0,
    val summaryPrice: Int = 0,
    val showAlertDialog: Boolean = false
)