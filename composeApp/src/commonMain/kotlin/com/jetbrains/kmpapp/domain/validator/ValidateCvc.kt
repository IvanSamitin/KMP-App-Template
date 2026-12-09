package com.jetbrains.kmpapp.domain.validator

import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.ValidationError

class ValidateCvc {
    operator fun invoke(cardDate: String): Result<Unit, ValidationError> {
        if (cardDate.isBlank()) {
            return Result.Error(ValidationError.Validation.EMPTY_TEXT)
        }

        if (cardDate.length < 3) {
            return Result.Error(ValidationError.Validation.INVALID_LENGTH)
        }

        return Result.Success(Unit)
    }
}
