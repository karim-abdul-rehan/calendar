package org.foss.calendar.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.foss.calendar.data.local.EventDao
import org.foss.calendar.data.local.toDomain
import org.foss.calendar.data.local.toEntity
import org.foss.calendar.data.provider.CalendarContractHelper
import org.foss.calendar.domain.model.CalendarEvent
import org.foss.calendar.domain.repository.EventRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val eventDao: EventDao,
    private val calendarContractHelper: CalendarContractHelper
) : EventRepository {

    override fun observeAllEvents(): Flow<List<CalendarEvent>> =
        eventDao.observeAllEvents().map { list -> list.map { it.toDomain() } }

    override fun observeEventsInRange(startMillis: Long, endMillis: Long): Flow<List<CalendarEvent>> =
        eventDao.observeEventsInRange(startMillis, endMillis).map { list -> list.map { it.toDomain() } }

    override suspend fun getEventById(id: Long): CalendarEvent? =
        withContext(Dispatchers.IO) { eventDao.getEventById(id)?.toDomain() }

    override suspend fun getUpcomingEventsWithReminders(nowMillis: Long): List<CalendarEvent> =
        withContext(Dispatchers.IO) {
            eventDao.getUpcomingEventsWithReminders(nowMillis).map { it.toDomain() }
        }

    override suspend fun createEvent(event: CalendarEvent): Long =
        withContext(Dispatchers.IO) {
            val contractId = calendarContractHelper.insertEvent(event)
            val entity = event.copy(calendarContractEventId = contractId).toEntity()
            eventDao.insertEvent(entity)
        }

    override suspend fun updateEvent(event: CalendarEvent) =
        withContext(Dispatchers.IO) {
            event.calendarContractEventId?.let { contractId ->
                calendarContractHelper.updateEvent(contractId, event)
            }
            eventDao.updateEvent(event.toEntity())
        }

    override suspend fun deleteEvent(event: CalendarEvent) =
        withContext(Dispatchers.IO) {
            event.calendarContractEventId?.let { contractId ->
                calendarContractHelper.deleteEvent(contractId)
            }
            eventDao.deleteEvent(event.toEntity())
        }

    override suspend fun syncWithCalendarContract(startMillis: Long, endMillis: Long): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!calendarContractHelper.hasReadPermission()) {
                    throw SecurityException("READ_CALENDAR permission not granted")
                }
                val externalEvents = calendarContractHelper.fetchEvents(startMillis, endMillis)
                var syncedCount = 0
                for (external in externalEvents) {
                    val contractId = external.calendarContractEventId ?: continue
                    val existing = eventDao.getByCalendarContractId(contractId)
                    if (existing == null) {
                        eventDao.insertEvent(external.toEntity())
                    } else {
                        eventDao.updateEvent(
                            existing.copy(
                                title = external.title,
                                description = external.description,
                                location = external.location,
                                startTimeMillis = external.startTimeMillis,
                                endTimeMillis = external.endTimeMillis,
                                isAllDay = external.isAllDay,
                                colorArgb = external.colorArgb,
                                sourceCalendarName = external.sourceCalendarName
                            )
                        )
                    }
                    syncedCount++
                }
                syncedCount
            }
        }
}
