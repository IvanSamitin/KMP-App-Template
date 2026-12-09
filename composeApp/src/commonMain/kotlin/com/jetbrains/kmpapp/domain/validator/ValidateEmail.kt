package com.jetbrains.kmpapp.domain.validator

import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.ValidationError

class ValidateEmail {

    operator fun invoke(email: String): Result<Unit, ValidationError> {
        if (email.isBlank()) {
            return Result.Error(ValidationError.Validation.EMPTY_TEXT)
        }
        val emailRegex = Regex(
            pattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}\$",
            option = RegexOption.IGNORE_CASE,
        )
        if (!emailRegex.matches(email)) {
            return Result.Error(ValidationError.Validation.NOT_VALID_EMAIL)
        }
        return Result.Success(Unit)
    }
}
