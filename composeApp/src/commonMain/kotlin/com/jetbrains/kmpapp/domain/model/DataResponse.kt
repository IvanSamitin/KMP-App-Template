package com.jetbrains.kmpapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class DataResponse<T>(val data: T)
