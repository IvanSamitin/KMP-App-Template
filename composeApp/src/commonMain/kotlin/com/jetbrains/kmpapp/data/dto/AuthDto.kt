package com.jetbrains.kmpapp.data.dto

import kotlinx.serialization.Serializable

// Вход по имени пользователя, а не по email (KINO-17).
@Serializable
data class LoginRequestDto(val name: String, val password: String)

// Тело ошибок 401/422: data = null, message и errors полей в корне.
@Serializable
data class AuthErrorDto(val message: String? = null, val errors: Map<String, List<String>> = emptyMap())

// Успешный POST /api/auth/logout: {"data":{"message":"Successfully logged out"}}.
@Serializable
data class LogoutMessageDto(val message: String)
