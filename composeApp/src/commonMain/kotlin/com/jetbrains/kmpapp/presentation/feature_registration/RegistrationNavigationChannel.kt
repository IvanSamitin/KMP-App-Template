package com.jetbrains.kmpapp.presentation.feature_registration

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

sealed interface RegistrationNavigationEvent {

    data object OnNavigateBack : RegistrationNavigationEvent

    data object NavigateToRegistration : RegistrationNavigationEvent

}

object RegistrationNavigationChannel {
    private val navigationChannel = Channel<RegistrationNavigationEvent>()
    val navigationEventsChannelFlow = navigationChannel.receiveAsFlow()

    suspend fun sendEvent(event: RegistrationNavigationEvent) {
        navigationChannel.send(event)
    }
}