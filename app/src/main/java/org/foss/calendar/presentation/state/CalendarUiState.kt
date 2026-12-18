package org.foss.calendar.presentation.state

import org.foss.calendar.domain.model.CalendarEvent
import java.time.LocalDate
import java.time.YearMonth

enum class CalendarViewMode(val label: String) {
    MONTH("Month"),
    WEEK("Week"),
    DAY("Day"),
    EVENT_LIST("Events")
}

data class CalendarUiState(
    val viewMode: CalendarViewMode = CalendarViewMode.MONTH,
    val selectedDate: LocalDate = LocalDate.now(),
    val displayedMonth: YearMonth = YearMonth.now(),
    val events: List<CalendarEvent> = emptyList(),
    val isSyncing: Boolean = false,
    val statusMessage: String? = null
)

data class EventEditorUiState(
    val eventId: Long? = null,
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val startDate: LocalDate = LocalDate.now(),
    val startHour: Int = 9,
    val startMinute: Int = 0,
    val endDate: LocalDate = LocalDate.now(),
    val endHour: Int = 10,
    val endMinute: Int = 0,
    val isAllDay: Boolean = false,
    val colorArgb: Int = CalendarEvent.DEFAULT_EVENT_COLOR,
    val reminderMinutesBefore: Int? = 15,
    val calendarContractEventId: Long? = null,
    val sourceCalendarName: String = "Local",
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)
