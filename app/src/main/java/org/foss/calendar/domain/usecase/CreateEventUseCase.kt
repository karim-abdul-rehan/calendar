package org.foss.calendar.domain.usecase

import org.foss.calendar.domain.model.CalendarEvent
import org.foss.calendar.domain.repository.EventRepository
import org.foss.calendar.notification.EventAlarmScheduler
import javax.inject.Inject

class CreateEventUseCase @Inject constructor(
    private val repository: EventRepository,
    private val alarmScheduler: EventAlarmScheduler
) {
    suspend operator fun invoke(event: CalendarEvent): Long {
        val insertedId = repository.createEvent(event)
        val saved = event.copy(id = insertedId)
        alarmScheduler.scheduleReminder(saved)
        return insertedId
    }
}
