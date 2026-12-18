package org.foss.calendar.notification

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.foss.calendar.MainActivity
import org.foss.calendar.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class EventAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getLongExtra(EventAlarmScheduler.EXTRA_EVENT_ID, 0L)
        val title = intent.getStringExtra(EventAlarmScheduler.EXTRA_EVENT_TITLE) ?: "Upcoming event"
        val location = intent.getStringExtra(EventAlarmScheduler.EXTRA_EVENT_LOCATION).orEmpty()
        val startMillis = intent.getLongExtra(EventAlarmScheduler.EXTRA_EVENT_START, 0L)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val timeText = if (startMillis > 0L) {
            val localTime = Instant.ofEpochMilli(startMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
            localTime.format(DateTimeFormatter.ofPattern("HH:mm"))
        } else {
            ""
        }

        val bodyText = buildString {
            if (timeText.isNotEmpty()) append("Starts at $timeText")
            if (location.isNotEmpty()) {
                if (isNotEmpty()) append(" • ")
                append(location)
            }
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            eventId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, EventAlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(bodyText.ifEmpty { "Calendar reminder" })
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(eventId.toInt(), notification)
    }
}
