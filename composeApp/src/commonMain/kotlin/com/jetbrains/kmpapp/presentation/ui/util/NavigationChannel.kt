package com.jetbrains.kmpapp.presentation.ui.util

import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.domain.model.Seat
import com.jetbrains.kmpapp.presentation.navigation.Screen
import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

sealed interface NavigationEvent {

    data object OnNavigateBack : NavigationEvent

    data object NavigateToRegistration : NavigationEvent


    data class OnSessionClick(val session: SessionUi) : NavigationEvent

    data class OnMovieDetailsClick(val movie: Movie) :
        NavigationEvent

    data class OnPaymentClick(val sessionId: Int, val seats: Set<Seat>) : NavigationEvent

    data class ToMaps(
        val cinema: Cinema,

        ) : NavigationEvent

    data object NavigateToListScreen : NavigationEvent

    data object NavigateToListOrder : NavigationEvent

    data object AboutCinema : NavigationEvent

}

object NavigationChannel {
    private val navigationChannel = Channel<NavigationEvent>()
    val navigationEventsChannelFlow = navigationChannel.receiveAsFlow()

    suspend fun sendEvent(event: NavigationEvent) {
        navigationChannel.send(event)
    }
}