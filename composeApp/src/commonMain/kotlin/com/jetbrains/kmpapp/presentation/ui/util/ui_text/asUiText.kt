package com.jetbrains.kmpapp.presentation.ui.util.ui_text

import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.ValidationError
import kmp_app_template.composeapp.generated.resources.INVALID_LENGTH
import kmp_app_template.composeapp.generated.resources.Res
import kmp_app_template.composeapp.generated.resources.april
import kmp_app_template.composeapp.generated.resources.august
import kmp_app_template.composeapp.generated.resources.december
import kmp_app_template.composeapp.generated.resources.empty_text
import kmp_app_template.composeapp.generated.resources.february
import kmp_app_template.composeapp.generated.resources.invalid_credentials
import kmp_app_template.composeapp.generated.resources.january
import kmp_app_template.composeapp.generated.resources.july
import kmp_app_template.composeapp.generated.resources.june
import kmp_app_template.composeapp.generated.resources.march
import kmp_app_template.composeapp.generated.resources.may
import kmp_app_template.composeapp.generated.resources.no_digit_or_letters
import kmp_app_template.composeapp.generated.resources.no_internet
import kmp_app_template.composeapp.generated.resources.not_valid_card
import kmp_app_template.composeapp.generated.resources.not_valid_card_date
import kmp_app_template.composeapp.generated.resources.not_valid_email
import kmp_app_template.composeapp.generated.resources.not_valid_login
import kmp_app_template.composeapp.generated.resources.november
import kmp_app_template.composeapp.generated.resources.october
import kmp_app_template.composeapp.generated.resources.password_dont_match
import kmp_app_template.composeapp.generated.resources.september
import kmp_app_template.composeapp.generated.resources.server_error
import kmp_app_template.composeapp.generated.resources.session_not_found
import kmp_app_template.composeapp.generated.resources.short_password
import kmp_app_template.composeapp.generated.resources.unauthorized
import kmp_app_template.composeapp.generated.resources.unknown_error
import kotlinx.datetime.Month
import kotlinx.datetime.Month.APRIL
import kotlinx.datetime.Month.AUGUST
import kotlinx.datetime.Month.DECEMBER
import kotlinx.datetime.Month.FEBRUARY
import kotlinx.datetime.Month.JANUARY
import kotlinx.datetime.Month.JULY
import kotlinx.datetime.Month.JUNE
import kotlinx.datetime.Month.MARCH
import kotlinx.datetime.Month.MAY
import kotlinx.datetime.Month.NOVEMBER
import kotlinx.datetime.Month.OCTOBER
import kotlinx.datetime.Month.SEPTEMBER

fun DataError.asUiText(): UiText = when (this) {
    DataError.Network.NO_INTERNET -> UiText.StringResourceId(
        Res.string.no_internet,
    )

    DataError.Network.NOT_FOUND -> UiText.StringResourceId(
        Res.string.session_not_found,
    )

    DataError.Network.SERVER_ERROR -> UiText.StringResourceId(
        Res.string.server_error,
    )

    DataError.Network.UNAUTHORIZED -> UiText.StringResourceId(
        Res.string.unauthorized,
    )

    DataError.Network.INVALID_CREDENTIALS -> UiText.StringResourceId(
        Res.string.invalid_credentials,
    )

    DataError.Network.UNKNOWN -> UiText.StringResourceId(
        Res.string.unknown_error,
    )

    is DataError.Validation -> UiText.DynamicString(
        fieldErrors.values.firstOrNull()?.firstOrNull() ?: message ?: "",
    )
}

fun ValidationError.asUiText(): UiText = when (this) {
    ValidationError.Validation.NOT_VALID_EMAIL -> UiText.StringResourceId(
        Res.string.not_valid_email,
    )

    ValidationError.Validation.PASSWORD_DONT_MATCH -> UiText.StringResourceId(
        Res.string.password_dont_match,
    )

    ValidationError.Validation.UNKNOWN -> UiText.StringResourceId(
        Res.string.unknown_error,
    )

    ValidationError.Validation.NO_DIGIT_OR_LETTERS -> UiText.StringResourceId(
        Res.string.no_digit_or_letters,
    )

    ValidationError.Validation.EMPTY_TEXT -> UiText.StringResourceId(
        Res.string.empty_text,
    )

    ValidationError.Validation.SHORT_PASSWORD -> UiText.StringResourceId(
        Res.string.short_password,
    )

    ValidationError.Validation.NOT_VALID_LOGIN -> UiText.StringResourceId(
        Res.string.not_valid_login,
    )

    ValidationError.Validation.NOT_VALID_CARD -> UiText.StringResourceId(
        Res.string.not_valid_card,
    )
    ValidationError.Validation.INVALID_LENGTH -> UiText.StringResourceId(
        Res.string.INVALID_LENGTH,
    )

    ValidationError.Validation.NOT_VALID_CARD_DATE -> UiText.StringResourceId(
        Res.string.not_valid_card_date,
    )
}

fun Month.asUiText(): UiText = when (this) {
    APRIL -> UiText.StringResourceId(
        Res.string.april,
    )

    AUGUST -> UiText.StringResourceId(
        Res.string.august,
    )

    DECEMBER -> UiText.StringResourceId(
        Res.string.december,
    )

    FEBRUARY -> UiText.StringResourceId(
        Res.string.february,
    )

    JANUARY -> UiText.StringResourceId(
        Res.string.january,
    )

    JULY -> UiText.StringResourceId(
        Res.string.july,
    )

    JUNE -> UiText.StringResourceId(
        Res.string.june,
    )

    MARCH -> UiText.StringResourceId(
        Res.string.march,
    )

    MAY -> UiText.StringResourceId(
        Res.string.may,
    )

    NOVEMBER -> UiText.StringResourceId(
        Res.string.november,
    )

    OCTOBER -> UiText.StringResourceId(
        Res.string.october,
    )

    SEPTEMBER -> UiText.StringResourceId(
        Res.string.september,
    )
}

// fun Result.Error<*, DataError>.asErrorUiText(): UiText {
//    return error.asUiText()
// }
//
// fun Result.Error<*, ValidationError>.asErrorValidationUiText(): UiText {
//    return error.asUiText()
// }
