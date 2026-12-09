package com.jetbrains.kmpapp.domain.error_handling

sealed interface DataError : Error {
    enum class Network : DataError {
        NO_INTERNET,
        SERVER_ERROR,
        UNKNOWN,
    }
}
