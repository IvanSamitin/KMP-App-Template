package com.jetbrains.kmpapp.domain.validator

import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.ValidationError

class ValidateLogin {

    operator fun invoke(login: String): Result<Unit, ValidationError> {
        if (login.isBlank()) {
            return Result.Error(ValidationError.Validation.EMPTY_TEXT)
        }

        if (!login.matches(Regex("^[a-zA-Zа-яА-Я]+$"))) {
            return Result.Error(ValidationError.Validation.NOT_VALID_LOGIN)
        }

        return Result.Success(Unit)
    }
}
