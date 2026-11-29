package com.jetbrains.kmpapp.presentation.feature_pick_city

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.data.repository.CityRepository
import com.jetbrains.kmpapp.domain.error_handling.onError
import com.jetbrains.kmpapp.domain.error_handling.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PickCityViewModel(
    private val cityRepository: CityRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PickCityState())
    val state = _state
        .onStart {
            getCity()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = PickCityState()
        )


    private fun getCity() {
        viewModelScope.launch {
            cityRepository.getCities()
                .onSuccess { cities ->
                    _state.update { it.copy(listCity = cities.map { it.name }) }
                }
                .onError {

                }
        }
    }

    fun onAction(action: PickCityAction) {
        when (action) {
            is PickCityAction.CityClick -> {
                viewModelScope.launch {
                    cityRepository.saveCity(action.city)
                    NavigationChannel.sendEvent(NavigationEvent.NavigateToListScreen)
                }
            }
        }
    }
}