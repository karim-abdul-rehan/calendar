package org.foss.calendar.domain.model

/**
 * Pure domain model representing a calendar event.
 */
data class CalendarEvent(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val location: String = "",
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val isAllDay: Boolean = false,
    val colorArgb: Int = DEFAULT_EVENT_COLOR,
    val reminderMinutesBefore: Int? = 15,
    val calendarContractEventId: Long? = null,
    val sourceCalendarName: String = "Local"
) {
    companion object {
        const val DEFAULT_EVENT_COLOR: Int = 0xFF1E88E5.toInt()
    }
}
