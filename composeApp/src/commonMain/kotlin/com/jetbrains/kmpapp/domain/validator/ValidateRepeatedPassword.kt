package com.jetbrains.kmpapp.domain.validator

import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.ValidationError

class ValidateRepeatedPassword {

    operator fun invoke(password: String, repeatedPassword: String): Result<Unit, ValidationError> {
        if (password != repeatedPassword) {
            return Result.Error(ValidationError.Validation.PASSWORD_DONT_MATCH)
        }
        return Result.Success(Unit)
    }
}
