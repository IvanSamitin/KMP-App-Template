package com.jetbrains.kmpapp.presentation.feature_pick_city

import com.jetbrains.kmpapp.domain.model.City

sealed interface PickCityAction {
    data class CityClick(val city: City) : PickCityAction
}
