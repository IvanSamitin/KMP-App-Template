package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthSession(
    val accessToken: String,
    val tokenType: String = "bearer",
    val expiresIn: Long = 0,
    val user: User,
)
