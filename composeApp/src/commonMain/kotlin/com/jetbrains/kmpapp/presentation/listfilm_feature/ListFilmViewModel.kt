package com.jetbrains.kmpapp.presentation.listfilm_feature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.data.repository.CalendarRepository
import com.jetbrains.kmpapp.data.repository.CityRepository
import com.jetbrains.kmpapp.data.repository.ScheduleRepository
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.domain.error_handling.onError
import com.jetbrains.kmpapp.domain.error_handling.onSuccess
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent.AboutCinema
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent.NavigateToListOrder
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent.NavigateToRegistration
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent.OnMovieDetailsClick
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent.OnSessionClick
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalTime::class)
class ListFilmViewModel(
    private val scheduleRepository: ScheduleRepository,
    private val cityRepository: CityRepository,
    private val userRepository: UserRepository,
    private val calendarRepository: CalendarRepository,
) : ViewModel() {

    private var hasLoadedInitialData = false
    private var currentCityId: Int = 1

    val currentMoment: Instant = Clock.System.now()
    val localZone = TimeZone.currentSystemDefault()
    val zonedDateTime = currentMoment.toLocalDateTime(localZone).date

    private val _state = MutableStateFlow(ListFilmState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                loadCity()
                loadIsLogin()
                loadCities()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ListFilmState(),
        )

    private fun loadCity() =
        viewModelScope.launch {
            cityRepository.getCurrentCity().collect { city ->
                city?.let {
                    currentCityId = it.id
                    _state.update { state -> state.copy(city = it.name) }
                    loadMovie(zonedDateTime, it.id)
                    loadCalendar(it.id)
                }
            }
        }

    private fun loadIsLogin() =
        viewModelScope.launch {
            userRepository.getIsLogin().collect { isLogin ->
                _state.update { it.copy(isUserLogin = isLogin) }
            }
        }

    private fun loadCities() =
        viewModelScope.launch {
            cityRepository.getCities()
                .onSuccess { cities ->
                    _state.update { it.copy(listCities = cities) }
                }
                .onError {
                }
        }

    private fun loadMovie(date: LocalDate, cityId: Int = currentCityId) {
        viewModelScope.launch(Dispatchers.IO) {
            delay(100)
            scheduleRepository.getMovie(date, cityId)
                .onSuccess { list ->
                    _state.update { it.copy(listSchedule = list, isLoading = false) }
                }
                .onError { error ->
                }
        }
    }

    private fun loadCalendar(cityId: Int = currentCityId) {
        viewModelScope.launch {
            calendarRepository.getCalendar(cityId)
                .onSuccess { list ->
                    _state.update { it.copy(listCalendarDate = list, calendarLoading = false) }
                }
                .onError { error ->
                    _state.update { it.copy(calendarLoading = true) }
                }
        }
    }

    private fun sendNavigationEvent(event: NavigationEvent) {
        viewModelScope.launch {
            NavigationChannel.sendEvent(event)
        }
    }

    private fun selectTab(tabType: TabType) {
        _state.update {
            it.copy(
                isMenuOpen = false,
                selectedButton = tabType,
                isCalendarOpen = false,
            )
        }
    }

    fun onAction(action: ListFilmAction) {
        when (action) {
            is ListFilmAction.NavigateToRegistration -> {
                sendNavigationEvent(NavigateToRegistration)
            }

            is ListFilmAction.SessionClick -> {
                sendNavigationEvent(OnSessionClick(action.sessionUi))
            }

            is ListFilmAction.MovieClick -> {
                sendNavigationEvent(OnMovieDetailsClick(action.movie))
            }

            is ListFilmAction.ChangeDataClick -> {
                viewModelScope.launch {
                    _state.update {
                        it.copy(
                            selectedButton = TabType.CALENDAR,
                            isCalendarOpen = false,
                        )
                    }
                    loadMovie(zonedDateTime.plus(1, DateTimeUnit.DAY), currentCityId)
                }
            }

            is ListFilmAction.ToggleButtonClick -> {
                when (action.tabType) {
                    TabType.TODAY -> {
                        selectTab(action.tabType)
                        loadMovie(zonedDateTime, currentCityId)
                    }

                    TabType.TOMORROW -> {
                        selectTab(action.tabType)
                        loadMovie(zonedDateTime.plus(1, DateTimeUnit.DAY), currentCityId)
                    }

                    TabType.CALENDAR -> {
                        viewModelScope.launch {
                            if (state.value.isMenuOpen) {
                                _state.update { it.copy(isMenuOpen = false) }
                            }
                            delay(250)
                            _state.update { it.copy(isCalendarOpen = !it.isCalendarOpen) }
                        }
                    }
                }
            }

            is ListFilmAction.OpenMenu -> {
                viewModelScope.launch {
                    if (state.value.isCalendarOpen) {
                        _state.update { it.copy(isCalendarOpen = false) }
                    }
                    delay(200)
                    _state.update { it.copy(isMenuOpen = !it.isMenuOpen) }
                }
            }

            is ListFilmAction.CloseAllBottomShield -> {
                _state.update {
                    it.copy(
                        isCalendarOpen = false,
                        isMenuOpen = false,
                        showCityPicker = false,
                    )
                }
            }

            is ListFilmAction.ChangeCity -> {
                viewModelScope.launch {
                    currentCityId = action.city.id
                    cityRepository.saveCity(action.city)
                    _state.update { it.copy(city = action.city.name, showCityPicker = false) }
                    loadMovie(zonedDateTime, action.city.id)
                    loadCalendar(action.city.id)
                }
            }

            is ListFilmAction.UpdateCityPicker -> {
                _state.update { it.copy(showCityPicker = !it.showCityPicker) }
            }

            is ListFilmAction.LogOut -> {
                viewModelScope.launch {
                    userRepository.saveIsLogin(false)
                }
            }

            ListFilmAction.NavigateToOrders -> {
                sendNavigationEvent(NavigateToListOrder)
            }

            is ListFilmAction.NavigateToAboutCinema -> {
                sendNavigationEvent(AboutCinema)
            }
        }
    }
}
