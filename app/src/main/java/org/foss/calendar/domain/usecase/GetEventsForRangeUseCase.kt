package org.foss.calendar.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.foss.calendar.domain.model.CalendarEvent
import org.foss.calendar.domain.repository.EventRepository
import javax.inject.Inject

class GetEventsForRangeUseCase @Inject constructor(
    private val repository: EventRepository
) {
    operator fun invoke(startMillis: Long, endMillis: Long): Flow<List<CalendarEvent>> =
        repository.observeEventsInRange(startMillis, endMillis)
}
