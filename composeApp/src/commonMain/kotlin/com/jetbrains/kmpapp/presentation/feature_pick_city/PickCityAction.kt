package com.jetbrains.kmpapp.presentation.feature_pick_city

sealed interface PickCityAction {
    data class CityClick(val city: String) : PickCityAction
}
