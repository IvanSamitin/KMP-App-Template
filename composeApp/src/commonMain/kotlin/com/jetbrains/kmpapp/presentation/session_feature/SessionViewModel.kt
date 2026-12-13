package com.jetbrains.kmpapp.presentation.session_feature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.data.repository.ScheduleRepository
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.ui_text.asUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SessionViewModel(
    private val sessionUi: SessionUi,
    private val userRepository: UserRepository,
    private val scheduleRepository: ScheduleRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionState())
    val state = _state
        .onStart { loadSession() }
        .stateIn(
            scope = viewModelScope,
            // Без grace-периода: collectAsStateWithLifecycle отписывается при уходе
            // с экрана и подписывается заново при возврате (в т.ч. быстром, с оплаты).
            // Каждая новая подписка запускает onStart -> loadSession, поэтому
            // занятость обновляется при каждом возврате на экран, а не только
            // после 5 секунд отсутствия подписчика.
            started = SharingStarted.WhileSubscribed(),
            initialValue = SessionState(),
        )

    // Номер последнего запроса занятости. Каждый loadSession() запускает
    // отдельную корутину, и ответы могут приходить в обратном порядке
    // (быстрый возврат на экран при медленном первом ответе). Применять
    // результат — включая ошибку — может только последний запрос.
    private var loadRequestId = 0

    // KINO-4: при каждом открытии схемы занятость мест запрашивается с сервера
    // по ID сеанса. Снимок мест из афиши (sessionUi.session) не используется:
    // место мог забронировать другой зритель на другом устройстве.
    private fun loadSession() {
        val requestId = ++loadRequestId
        viewModelScope.launch {
            _state.update { it.copy(sessionUi = sessionUi, isLoading = true, error = null) }
            when (val result = scheduleRepository.getSession(sessionUi.session.id)) {
                is Result.Success -> {
                    // Устаревший ответ: пока ждали, стартовал более новый запрос.
                    if (requestId != loadRequestId) return@launch
                    val session = result.data
                    _state.update { current ->
                        val seatsById = session.listSelectedSeat.associateBy { it.id }
                        // Выбранные места сверяются со свежей занятостью:
                        // занятые другим устройством места больше выбрать нельзя.
                        val selected = current.selectedSeats
                            .mapNotNull { seatsById[it.id] }
                            .filterNot { it.isReserved }
                            .toSet()
                        current.copy(
                            sessionUi = (current.sessionUi ?: sessionUi).copy(session = session),
                            isLoading = false,
                            error = null,
                            selectedSeats = selected,
                            numberOfSelected = selected.size,
                            summaryPrice = selected.sumOf { it.price },
                        )
                    }
                }

                is Result.Error -> {
                    if (requestId != loadRequestId) return@launch
                    _state.update { it.copy(isLoading = false, error = result.error.asUiText()) }
                }
            }
        }
    }

    private fun updateDialog(isVisible: Boolean) {
        _state.update { it.copy(showAlertDialog = isVisible) }
    }

    fun onAction(action: SessionAction) {
        when (action) {
            is SessionAction.NavigateBack -> {
                viewModelScope.launch {
                    NavigationChannel.sendEvent(NavigationEvent.OnNavigateBack)
                }
            }

            is SessionAction.SelectedSeat -> {
                if (action.selectedSeat.size <= 5) {
                    _state.value = _state.value.copy(
                        selectedSeats = action.selectedSeat,
                        numberOfSelected = action.selectedSeat.size,
                        // Сумма — по ценам конкретных выбранных мест,
                        // а не количество * минимальная цена зала.
                        summaryPrice = action.selectedSeat.sumOf { it.price },
                    )
                } else {
                    updateDialog(true)
                }
            }

            is SessionAction.CloseAlertDialog -> {
                updateDialog(false)
            }

            is SessionAction.Retry -> {
                loadSession()
            }

            is SessionAction.ToPayment -> {
                val sessionId = _state.value.sessionUi?.session?.id ?: return
                viewModelScope.launch {
                    // Одно решение на клик: бесконечный collect приводил бы к повторной
                    // навигации после входа. Выбор мест остаётся в этой ViewModel,
                    // пока экран входа открыт поверх схемы.
                    if (!userRepository.getIsLogin().first()) {
                        NavigationChannel.sendEvent(NavigationEvent.NavigateToRegistration)
                    } else {
                        NavigationChannel.sendEvent(
                            NavigationEvent.OnPaymentClick(
                                sessionId = sessionId,
                                seats = _state.value.selectedSeats,
                            ),
                        )
                    }
                }
            }
        }
    }
}
