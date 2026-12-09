package com.jetbrains.kmpapp.domain.error_handling

sealed interface ValidationError : Error {
    enum class Validation : ValidationError {
        EMPTY_TEXT,
        NOT_VALID_EMAIL,
        SHORT_PASSWORD,
        NO_DIGIT_OR_LETTERS,
        PASSWORD_DONT_MATCH,
        NOT_VALID_LOGIN,
        NOT_VALID_CARD_DATE,
        NOT_VALID_CARD,
        INVALID_LENGTH,
        UNKNOWN,
    }
}
