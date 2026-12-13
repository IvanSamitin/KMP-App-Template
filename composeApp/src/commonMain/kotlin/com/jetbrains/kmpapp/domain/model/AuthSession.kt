package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

// Ответ POST /api/auth/login: data.accessToken, data.user.
// expiresIn — время жизни токена в секундах.
@Serializable
data class AuthSession(
    val accessToken: String,
    val tokenType: String = "bearer",
    val expiresIn: Long = 0,
    val user: User,
)
