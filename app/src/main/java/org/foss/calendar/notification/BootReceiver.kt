package org.foss.calendar.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.foss.calendar.domain.repository.EventRepository
import javax.inject.Inject

/**
 * Reschedules all upcoming event alarms after device reboot.
 */
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var eventRepository: EventRepository

    @Inject
    lateinit var alarmScheduler: EventAlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                alarmScheduler.createNotificationChannel()
                val upcoming = eventRepository.getUpcomingEventsWithReminders(System.currentTimeMillis())
                upcoming.forEach { event -> alarmScheduler.scheduleReminder(event) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
