package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Cinema(
    val name: String = "Кинцо под пивцо",
    val address: String = "",
    val city: String = "Добавь!!!",
    val contactNumber: String = "8(928)228-14-88",
    val workingHours: String = "C 8:00 до 23:00",
    @SerialName("lat")
    val latitude: Double = 2.3,
    @SerialName("long")
    val longitude: Double = 2.4,
)
