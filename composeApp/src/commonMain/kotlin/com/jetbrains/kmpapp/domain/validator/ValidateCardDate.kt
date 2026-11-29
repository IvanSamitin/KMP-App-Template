package com.jetbrains.kmpapp.domain.validator



import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.ValidationError
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class ValidateCardDate {

    operator fun invoke(cardDate: String): Result<Unit, ValidationError> {
        if (cardDate.isBlank()) {
            return Result.Error(ValidationError.Validation.EMPTY_TEXT)
        }

        if (cardDate.length < 4) {
            return Result.Error(ValidationError.Validation.INVALID_LENGTH)
        }

        if (!checkCorrectDate(cardDate)) {
            return Result.Error(ValidationError.Validation.NOT_VALID_CARD_DATE)
        }
        return Result.Success(Unit)
    }

    @OptIn(ExperimentalTime::class)
    private fun checkCorrectDate(text: String): Boolean {
        val month = text.take(2).toInt()

        val year = text.takeLast(2).toInt() + 2000

        if (month !in 1..12) return false

        val cardDate = LocalDate(year, month, 1)


        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

        //добавь преобразование до последнего числа месяца ебланище

        return cardDate >= today
    }
}

