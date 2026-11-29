package com.jetbrains.kmpapp.presentation.feature_about_cinema

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.data.repository.CinemaRepository
import com.jetbrains.kmpapp.domain.error_handling.onError
import com.jetbrains.kmpapp.domain.error_handling.onSuccess
import com.jetbrains.kmpapp.domain.model.Cinema
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AboutCinemaViewModel(
    private val cinemaRepository: CinemaRepository,
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(AboutCinemaState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                getCinemaList()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = AboutCinemaState()
        )

    fun navigateBack() {
        viewModelScope.launch {
            NavigationChannel.sendEvent(NavigationEvent.OnNavigateBack)
        }
    }

    fun openMaps(cinema: Cinema) {

        viewModelScope.launch {
            NavigationChannel.sendEvent(NavigationEvent.ToMaps(cinema))
        }
    }

    private fun getCinemaList() {
        viewModelScope.launch {
            cinemaRepository.getCinemas()
                .onSuccess { listCinema ->
                    _state.update { it.copy(listCinema = listCinema) }
                }
                .onError {

                }
        }
    }


}