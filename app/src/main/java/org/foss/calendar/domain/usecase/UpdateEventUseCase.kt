package org.foss.calendar.domain.usecase

import org.foss.calendar.domain.model.CalendarEvent
import org.foss.calendar.domain.repository.EventRepository
import org.foss.calendar.notification.EventAlarmScheduler
import javax.inject.Inject

class UpdateEventUseCase @Inject constructor(
    private val repository: EventRepository,
    private val alarmScheduler: EventAlarmScheduler
) {
    suspend operator fun invoke(event: CalendarEvent) {
        repository.updateEvent(event)
        alarmScheduler.cancelReminder(event.id)
        alarmScheduler.scheduleReminder(event)
    }
}
