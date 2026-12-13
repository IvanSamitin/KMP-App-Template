package com.jetbrains.kmpapp.presentation.listfilm_feature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.data.repository.CalendarRepository
import com.jetbrains.kmpapp.data.repository.CinemaRepository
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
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
    private val cinemaRepository: CinemaRepository,
) : ViewModel() {

    private var hasLoadedInitialData = false
    private var currentCityId: Int? = null

    val currentMoment: Instant = Clock.System.now()
    val localZone = TimeZone.currentSystemDefault()
    val zonedDateTime = currentMoment.toLocalDateTime(localZone).date

    private var selectedDate: LocalDate = zonedDateTime
    private var movieJob: Job? = null
    private var calendarJob: Job? = null
    private var cinemaJob: Job? = null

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
                if (city != null) {
                    var targetCity = city
                    if (targetCity.id == -1) {
                        val migrated = cityRepository.tryMigrateLegacyCity(_state.value.listCities, targetCity.name)
                        if (migrated != null) {
                            targetCity = migrated
                        }
                    }

                    if (targetCity.id != -1) {
                        val cityChanged = targetCity.id != currentCityId
                        currentCityId = targetCity.id
                        if (cityChanged) {
                            val restoredCinemaId = cinemaRepository.getSelectedCinemaId().first()
                            _state.update { state ->
                                state.copy(
                                    city = targetCity.name,
                                    listCinema = emptyList(),
                                    selectedCinemaId = restoredCinemaId,
                                )
                            }
                        } else {
                            _state.update { state -> state.copy(city = targetCity.name) }
                        }
                        loadMovie(selectedDate, targetCity.id)
                        loadCalendar(targetCity.id)
                        if (cityChanged || _state.value.listCinema.isEmpty()) {
                            loadCinemas(targetCity.id)
                        }
                    } else {
                        _state.update { state -> state.copy(city = targetCity.name) }
                    }
                } else {
                    _state.update { state -> state.copy(showCityPicker = true) }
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
                    val currentCity = cityRepository.getCurrentCity().first()
                    if (currentCity != null && currentCity.id == -1) {
                        cityRepository.tryMigrateLegacyCity(cities, currentCity.name)
                    }
                }
                .onError {
                }
        }

    private fun loadMovie(date: LocalDate, cityId: Int) {
        movieJob?.cancel()
        movieJob = viewModelScope.launch(Dispatchers.IO) {
            delay(100)
            scheduleRepository.getMovie(date, cityId)
                .onSuccess { list ->
                    if (cityId == currentCityId) {
                        _state.update { it.copy(listSchedule = list, isLoading = false) }
                    }
                }
                .onError { error ->
                }
        }
    }

    private fun loadCalendar(cityId: Int) {
        calendarJob?.cancel()
        calendarJob = viewModelScope.launch {
            calendarRepository.getCalendar(cityId)
                .onSuccess { list ->
                    if (cityId == currentCityId) {
                        _state.update { it.copy(listCalendarDate = list, calendarLoading = false) }
                    }
                }
                .onError { error ->
                    _state.update { it.copy(calendarLoading = true) }
                }
        }
    }

    private fun loadCinemas(cityId: Int) {
        cinemaJob?.cancel()
        cinemaJob = viewModelScope.launch(Dispatchers.IO) {
            cinemaRepository.getCinemas(cityId)
                .onSuccess { list ->
                    if (cityId == currentCityId) {
                        val currentSelection = _state.value.selectedCinemaId
                        val validSelection = currentSelection?.takeIf { id -> list.any { it.id == id } }
                        _state.update { it.copy(listCinema = list, selectedCinemaId = validSelection) }
                        if (currentSelection != null && validSelection == null) {
                            cinemaRepository.saveSelectedCinemaId(null)
                        }
                    }
                }
                .onError { error ->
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
                    selectedDate = action.data
                    _state.update {
                        it.copy(
                            selectedButton = TabType.CALENDAR,
                            isCalendarOpen = false,
                        )
                    }
                    currentCityId?.let { loadMovie(action.data, it) }
                }
            }

            is ListFilmAction.ToggleButtonClick -> {
                when (action.tabType) {
                    TabType.TODAY -> {
                        selectedDate = zonedDateTime
                        selectTab(action.tabType)
                        currentCityId?.let { loadMovie(zonedDateTime, it) }
                    }

                    TabType.TOMORROW -> {
                        selectedDate = zonedDateTime.plus(1, DateTimeUnit.DAY)
                        selectTab(action.tabType)
                        currentCityId?.let { loadMovie(zonedDateTime.plus(1, DateTimeUnit.DAY), it) }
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
                        showCinemaPicker = false,
                    )
                }
            }

            is ListFilmAction.ChangeCity -> {
                if (action.city.id != currentCityId) {
                    currentCityId = action.city.id
                    _state.update {
                        it.copy(
                            city = action.city.name,
                            showCityPicker = false,
                            listCinema = emptyList(),
                            selectedCinemaId = null,
                        )
                    }
                    loadMovie(selectedDate, action.city.id)
                    loadCalendar(action.city.id)
                    loadCinemas(action.city.id)
                    viewModelScope.launch {
                        cityRepository.saveCity(action.city)
                    }
                } else {
                    _state.update { it.copy(city = action.city.name, showCityPicker = false) }
                }
            }

            is ListFilmAction.UpdateCityPicker -> {
                _state.update { it.copy(showCityPicker = !it.showCityPicker) }
            }

            is ListFilmAction.ChangeCinema -> {
                val cinema = action.cinema
                val belongsToCurrentCity = cinema.cityId == currentCityId &&
                    _state.value.listCinema.any { it.id == cinema.id }
                if (belongsToCurrentCity) {
                    viewModelScope.launch {
                        cinemaRepository.saveSelectedCinemaId(cinema.id)
                        _state.update {
                            it.copy(
                                selectedCinemaId = cinema.id,
                                showCinemaPicker = false,
                            )
                        }
                    }
                }
            }

            is ListFilmAction.UpdateCinemaPicker -> {
                _state.update { it.copy(showCinemaPicker = !it.showCinemaPicker) }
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
