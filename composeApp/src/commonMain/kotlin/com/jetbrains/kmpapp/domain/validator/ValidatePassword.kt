package com.jetbrains.kmpapp.domain.validator

import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.ValidationError

class ValidatePassword {

    operator fun invoke(password: String): Result<Unit, ValidationError> {
        if(password.length < 8) {
            return Result.Error(ValidationError.Validation.SHORT_PASSWORD)
        }
        val containsLettersAndDigits = password.any { it.isDigit() } &&
                password.any { it.isLetter() }
        if(!containsLettersAndDigits) {
            return Result.Error(ValidationError.Validation.NO_DIGIT_OR_LETTERS)
        }
        return Result.Success(Unit)
    }
}