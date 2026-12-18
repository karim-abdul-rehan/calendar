package org.foss.calendar.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    @Query("SELECT * FROM events ORDER BY startTimeMillis ASC")
    fun observeAllEvents(): Flow<List<EventEntity>>

    @Query(
        """
        SELECT * FROM events
        WHERE startTimeMillis < :endMillis AND endTimeMillis >= :startMillis
        ORDER BY startTimeMillis ASC
        """
    )
    fun observeEventsInRange(startMillis: Long, endMillis: Long): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getEventById(id: Long): EventEntity?

    @Query("SELECT * FROM events WHERE calendarContractEventId = :contractId LIMIT 1")
    suspend fun getByCalendarContractId(contractId: Long): EventEntity?

    @Query(
        """
        SELECT * FROM events
        WHERE reminderMinutesBefore IS NOT NULL AND startTimeMillis > :nowMillis
        ORDER BY startTimeMillis ASC
        """
    )
    suspend fun getUpcomingEventsWithReminders(nowMillis: Long): List<EventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity): Long

    @Update
    suspend fun updateEvent(event: EventEntity)

    @Delete
    suspend fun deleteEvent(event: EventEntity)
}
