package com.jetbrains.kmpapp.presentation.ui.model


import com.jetbrains.kmpapp.domain.model.Hall
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.domain.model.Session
import kotlinx.serialization.Serializable

@Serializable
data class SessionUi(
    val session: Session,
    val hall: Hall,
    val movie: Movie
)