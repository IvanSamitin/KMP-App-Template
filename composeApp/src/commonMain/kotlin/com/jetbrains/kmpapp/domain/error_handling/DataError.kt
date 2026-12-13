package com.jetbrains.kmpapp.domain.error_handling

sealed interface DataError : Error {
    enum class Network : DataError {
        NO_INTERNET,
        NOT_FOUND,
        UNAUTHORIZED,
        INVALID_CREDENTIALS,
        SERVER_ERROR,
        UNKNOWN,
    }

    data class Validation(val message: String?, val fieldErrors: Map<String, List<String>> = emptyMap()) : DataError
}
