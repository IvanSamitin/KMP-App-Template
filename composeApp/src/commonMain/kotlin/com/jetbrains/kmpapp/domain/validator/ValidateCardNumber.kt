package com.jetbrains.kmpapp.domain.validator

import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.ValidationError

class ValidateCardNumber {

    operator fun invoke(cardNumber: String): Result<Unit, ValidationError> {
        if (cardNumber.isBlank()) {
            return Result.Error(ValidationError.Validation.EMPTY_TEXT)
        }

        if (cardNumber.length !in 13..19) {
            return Result.Error(ValidationError.Validation.INVALID_LENGTH)
        }

        if (!luhnCheck(cardNumber)) {
            return Result.Error(ValidationError.Validation.NOT_VALID_CARD)
        }

        return Result.Success(Unit)
    }

    private fun luhnCheck(cardNumber: String): Boolean {
        var sum = 0
        var isEven = false

        for (i in cardNumber.length - 1 downTo 0) {
            val digit = cardNumber[i].digitToInt()

            var processedDigit = digit
            if (isEven) {
                processedDigit *= 2
                if (processedDigit > 9) {
                    processedDigit -= 9
                }
            }

            sum += processedDigit
            isEven = !isEven
        }

        return sum % 10 == 0
    }
}
