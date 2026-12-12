package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Cinema(
    val id: Int,
    val name: String,
    val address: String,
    val workingHours: String,
    val contactNumber: String,
    val cityId: Int,
    val city: String,
    @SerialName("latitude")
    val latitude: Double,
    @SerialName("longitude")
    val longitude: Double,
)
