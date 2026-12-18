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
import org.foss.calendar.domain.usecase.CreateEventUseCase
import org.foss.calendar.domain.usecase.DeleteEventUseCase
import org.foss.calendar.domain.usecase.UpdateEventUseCase
import org.foss.calendar.presentation.state.EventEditorUiState
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class EventEditorViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val createEventUseCase: CreateEventUseCase,
    private val updateEventUseCase: UpdateEventUseCase,
    private val deleteEventUseCase: DeleteEventUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventEditorUiState())
    val uiState: StateFlow<EventEditorUiState> = _uiState.asStateFlow()

    fun loadEvent(eventId: Long?, initialDateEpochDay: Long?) {
        viewModelScope.launch {
            if (eventId != null && eventId > 0L) {
                val existing = eventRepository.getEventById(eventId) ?: return@launch
                val zone = ZoneId.systemDefault()
                val startDt = Instant.ofEpochMilli(existing.startTimeMillis).atZone(zone).toLocalDateTime()
                val endDt = Instant.ofEpochMilli(existing.endTimeMillis).atZone(zone).toLocalDateTime()
                _uiState.value = EventEditorUiState(
                    eventId = existing.id,
                    title = existing.title,
                    description = existing.description,
                    location = existing.location,
                    startDate = startDt.toLocalDate(),
                    startHour = startDt.hour,
                    startMinute = startDt.minute,
                    endDate = endDt.toLocalDate(),
                    endHour = endDt.hour,
                    endMinute = endDt.minute,
                    isAllDay = existing.isAllDay,
                    colorArgb = existing.colorArgb,
                    reminderMinutesBefore = existing.reminderMinutesBefore,
                    calendarContractEventId = existing.calendarContractEventId,
                    sourceCalendarName = existing.sourceCalendarName
                )
            } else {
                val date = initialDateEpochDay?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now()
                val nowHour = LocalTime.now().hour
                val startHour = (nowHour + 1).coerceAtMost(22)
                _uiState.value = EventEditorUiState(
                    startDate = date,
                    endDate = date,
                    startHour = startHour,
                    endHour = (startHour + 1).coerceAtMost(23)
                )
            }
        }
    }

    fun updateTitle(value: String) = _uiState.update { it.copy(title = value, errorMessage = null) }
    fun updateDescription(value: String) = _uiState.update { it.copy(description = value) }
    fun updateLocation(value: String) = _uiState.update { it.copy(location = value) }
    fun updateAllDay(value: Boolean) = _uiState.update { it.copy(isAllDay = value) }
    fun updateColor(colorArgb: Int) = _uiState.update { it.copy(colorArgb = colorArgb) }
    fun updateReminder(minutesBefore: Int?) = _uiState.update { it.copy(reminderMinutesBefore = minutesBefore) }

    fun updateStartDate(date: LocalDate) = _uiState.update {
        val newEnd = if (date.isAfter(it.endDate)) date else it.endDate
        it.copy(startDate = date, endDate = newEnd)
    }

    fun updateEndDate(date: LocalDate) = _uiState.update {
        val safeEnd = if (date.isBefore(it.startDate)) it.startDate else date
        it.copy(endDate = safeEnd)
    }

    fun updateStartTime(hour: Int, minute: Int) = _uiState.update {
        it.copy(startHour = hour, startMinute = minute)
    }

    fun updateEndTime(hour: Int, minute: Int) = _uiState.update {
        it.copy(endHour = hour, endMinute = minute)
    }

    fun saveEvent(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter an event title") }
            return
        }

        val zone = ZoneId.systemDefault()
        val startMillis = if (state.isAllDay) {
            state.startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        } else {
            LocalDateTime.of(state.startDate, LocalTime.of(state.startHour, state.startMinute))
                .atZone(zone).toInstant().toEpochMilli()
        }
        val rawEndMillis = if (state.isAllDay) {
            state.endDate.atTime(23, 59).atZone(zone).toInstant().toEpochMilli()
        } else {
            LocalDateTime.of(state.endDate, LocalTime.of(state.endHour, state.endMinute))
                .atZone(zone).toInstant().toEpochMilli()
        }
        val endMillis = if (rawEndMillis < startMillis) startMillis + 3_600_000L else rawEndMillis

        val event = CalendarEvent(
            id = state.eventId ?: 0L,
            title = state.title.trim(),
            description = state.description.trim(),
            location = state.location.trim(),
            startTimeMillis = startMillis,
            endTimeMillis = endMillis,
            isAllDay = state.isAllDay,
            colorArgb = state.colorArgb,
            reminderMinutesBefore = state.reminderMinutesBefore,
            calendarContractEventId = state.calendarContractEventId,
            sourceCalendarName = state.sourceCalendarName
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            if (state.eventId != null && state.eventId > 0L) {
                updateEventUseCase(event)
            } else {
                createEventUseCase(event)
            }
            _uiState.update { it.copy(isSaving = false) }
            onSuccess()
        }
    }

    fun deleteCurrentEvent(onDeleted: () -> Unit) {
        val id = _uiState.value.eventId ?: return
        viewModelScope.launch {
            val event = eventRepository.getEventById(id) ?: return@launch
            deleteEventUseCase(event)
            onDeleted()
        }
    }
}
