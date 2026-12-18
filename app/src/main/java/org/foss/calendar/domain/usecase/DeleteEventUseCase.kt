package org.foss.calendar.domain.usecase

import org.foss.calendar.domain.model.CalendarEvent
import org.foss.calendar.domain.repository.EventRepository
import org.foss.calendar.notification.EventAlarmScheduler
import javax.inject.Inject

class DeleteEventUseCase @Inject constructor(
    private val repository: EventRepository,
    private val alarmScheduler: EventAlarmScheduler
) {
    suspend operator fun invoke(event: CalendarEvent) {
        alarmScheduler.cancelReminder(event.id)
        repository.deleteEvent(event)
    }
}
