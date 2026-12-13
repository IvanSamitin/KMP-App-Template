package com.jetbrains.kmpapp.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(val name: String, val password: String)

@Serializable
data class AuthErrorDto(val message: String? = null, val errors: Map<String, List<String>> = emptyMap())

@Serializable
data class LogoutMessageDto(val message: String)
