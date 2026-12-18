package org.foss.calendar.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import org.foss.calendar.domain.model.CalendarEvent

@Entity(
    tableName = "events",
    indices = [
        Index(value = ["startTimeMillis"]),
        Index(value = ["calendarContractEventId"], unique = true)
    ]
)
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val location: String = "",
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val isAllDay: Boolean = false,
    val colorArgb: Int = CalendarEvent.DEFAULT_EVENT_COLOR,
    val reminderMinutesBefore: Int? = 15,
    val calendarContractEventId: Long? = null,
    val sourceCalendarName: String = "Local"
)

fun EventEntity.toDomain(): CalendarEvent = CalendarEvent(
    id = id,
    title = title,
    description = description,
    location = location,
    startTimeMillis = startTimeMillis,
    endTimeMillis = endTimeMillis,
    isAllDay = isAllDay,
    colorArgb = colorArgb,
    reminderMinutesBefore = reminderMinutesBefore,
    calendarContractEventId = calendarContractEventId,
    sourceCalendarName = sourceCalendarName
)

fun CalendarEvent.toEntity(): EventEntity = EventEntity(
    id = id,
    title = title,
    description = description,
    location = location,
    startTimeMillis = startTimeMillis,
    endTimeMillis = endTimeMillis,
    isAllDay = isAllDay,
    colorArgb = colorArgb,
    reminderMinutesBefore = reminderMinutesBefore,
    calendarContractEventId = calendarContractEventId,
    sourceCalendarName = sourceCalendarName
)
