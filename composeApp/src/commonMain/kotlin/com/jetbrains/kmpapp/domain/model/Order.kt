package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Order(
    val movie: Movie,
    val hall: Hall,
    val session: Session,
    val cinema: Cinema,
    val listSeat: List<Seat>,
    val ticketNumber: String?,
)
