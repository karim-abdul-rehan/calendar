package org.foss.calendar.domain.usecase

import org.foss.calendar.domain.repository.EventRepository
import javax.inject.Inject

class SyncCalendarContractUseCase @Inject constructor(
    private val repository: EventRepository
) {
    suspend operator fun invoke(startMillis: Long, endMillis: Long): Result<Int> =
        repository.syncWithCalendarContract(startMillis, endMillis)
}
