package org.foss.calendar.domain.repository

import kotlinx.coroutines.flow.Flow
import org.foss.calendar.domain.model.CalendarEvent

interface EventRepository {
    fun observeAllEvents(): Flow<List<CalendarEvent>>
    fun observeEventsInRange(startMillis: Long, endMillis: Long): Flow<List<CalendarEvent>>
    suspend fun getEventById(id: Long): CalendarEvent?
    suspend fun getUpcomingEventsWithReminders(nowMillis: Long): List<CalendarEvent>
    suspend fun createEvent(event: CalendarEvent): Long
    suspend fun updateEvent(event: CalendarEvent)
    suspend fun deleteEvent(event: CalendarEvent)
    suspend fun syncWithCalendarContract(startMillis: Long, endMillis: Long): Result<Int>
}
