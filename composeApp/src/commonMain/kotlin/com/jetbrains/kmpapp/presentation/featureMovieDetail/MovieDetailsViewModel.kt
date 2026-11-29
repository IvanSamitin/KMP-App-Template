package com.jetbrains.kmpapp.presentation.featureMovieDetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.savedstate.savedState
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.domain.model.Movie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class MovieDetailsViewModel(
//    private val movie: Movie,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(MovieDetailsState())
    val state =
        _state
            .onStart {
                if (!hasLoadedInitialData) {
                    updateMovie()
                    hasLoadedInitialData = true
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = MovieDetailsState(),
            )

    private fun updateSheet() {
        _state.value = state.value.copy(
            isSheetOpen = !state.value.isSheetOpen
        )
    }

    private fun updateMovie() {
//        _state.value = state.value.copy(
//            movieDetails = movie
//        )
        _state.value = state.value.copy(
            movieDetails = Json.decodeFromString<Movie>(savedStateHandle.get<String>("movie")!!)
        )

    }

    private fun sendNavigationEvent(event: NavigationEvent) {
        viewModelScope.launch {
            NavigationChannel.sendEvent(event = event)
        }
    }

    fun onAction(action: MovieDetailsAction) {
        when (action) {
            is MovieDetailsAction.SheetUpdate -> updateSheet()
            is MovieDetailsAction.NavigateBack -> sendNavigationEvent(
                NavigationEvent.OnNavigateBack
            )
        }
    }
}
