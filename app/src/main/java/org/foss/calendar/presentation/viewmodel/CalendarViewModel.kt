package org.foss.calendar.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.foss.calendar.domain.model.CalendarEvent
import org.foss.calendar.domain.repository.EventRepository
import org.foss.calendar.domain.usecase.DeleteEventUseCase
import org.foss.calendar.domain.usecase.SyncCalendarContractUseCase
import org.foss.calendar.presentation.state.CalendarUiState
import org.foss.calendar.presentation.state.CalendarViewMode
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val deleteEventUseCase: DeleteEventUseCase,
    private val syncCalendarContractUseCase: SyncCalendarContractUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            eventRepository.observeAllEvents().collect { events ->
                _uiState.update { it.copy(events = events) }
            }
        }
    }

    fun setViewMode(mode: CalendarViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update {
            it.copy(
                selectedDate = date,
                displayedMonth = YearMonth.from(date)
            )
        }
    }

    fun goToToday() {
        val today = LocalDate.now()
        _uiState.update {
            it.copy(
                selectedDate = today,
                displayedMonth = YearMonth.from(today)
            )
        }
    }

    fun previousPeriod() {
        _uiState.update { state ->
            when (state.viewMode) {
                CalendarViewMode.MONTH, CalendarViewMode.EVENT_LIST -> {
                    val prev = state.displayedMonth.minusMonths(1)
                    state.copy(displayedMonth = prev, selectedDate = prev.atDay(1))
                }
                CalendarViewMode.WEEK -> {
                    val prev = state.selectedDate.minusWeeks(1)
                    state.copy(selectedDate = prev, displayedMonth = YearMonth.from(prev))
                }
                CalendarViewMode.DAY -> {
                    val prev = state.selectedDate.minusDays(1)
                    state.copy(selectedDate = prev, displayedMonth = YearMonth.from(prev))
                }
            }
        }
    }

    fun nextPeriod() {
        _uiState.update { state ->
            when (state.viewMode) {
                CalendarViewMode.MONTH, CalendarViewMode.EVENT_LIST -> {
                    val next = state.displayedMonth.plusMonths(1)
                    state.copy(displayedMonth = next, selectedDate = next.atDay(1))
                }
                CalendarViewMode.WEEK -> {
                    val next = state.selectedDate.plusWeeks(1)
                    state.copy(selectedDate = next, displayedMonth = YearMonth.from(next))
                }
                CalendarViewMode.DAY -> {
                    val next = state.selectedDate.plusDays(1)
                    state.copy(selectedDate = next, displayedMonth = YearMonth.from(next))
                }
            }
        }
    }

    fun syncWithSystemCalendar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, statusMessage = null) }
            val zone = ZoneId.systemDefault()
            val startMillis = _uiState.value.displayedMonth
                .minusMonths(2)
                .atDay(1)
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli()
            val endMillis = _uiState.value.displayedMonth
                .plusMonths(6)
                .atEndOfMonth()
                .plusDays(1)
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli()

            val result = syncCalendarContractUseCase(startMillis, endMillis)
            _uiState.update { state ->
                result.fold(
                    onSuccess = { count ->
                        state.copy(
                            isSyncing = false,
                            statusMessage = "Synced $count event(s) from device calendars"
                        )
                    },
                    onFailure = { error ->
                        state.copy(
                            isSyncing = false,
                            statusMessage = error.message ?: "Calendar sync unavailable"
                        )
                    }
                )
            }
        }
    }

    fun deleteEvent(event: CalendarEvent) {
        viewModelScope.launch {
            deleteEventUseCase(event)
            _uiState.update { it.copy(statusMessage = "Deleted \"${event.title}\"") }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun eventsOnDate(events: List<CalendarEvent>, date: LocalDate): List<CalendarEvent> {
        val zone = ZoneId.systemDefault()
        val dayStart = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return events.filter { it.startTimeMillis < dayEnd && it.endTimeMillis >= dayStart }
            .sortedBy { it.startTimeMillis }
    }

    fun formatDateFromMillis(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
}
