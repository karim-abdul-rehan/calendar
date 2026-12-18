package org.foss.calendar

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.foss.calendar.notification.EventAlarmScheduler
import javax.inject.Inject

@HiltAndroidApp
class CalendarApplication : Application() {

    @Inject
    lateinit var alarmScheduler: EventAlarmScheduler

    override fun onCreate() {
        super.onCreate()
        alarmScheduler.createNotificationChannel()
    }
}
