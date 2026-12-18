package org.foss.calendar.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.foss.calendar.domain.model.CalendarEvent
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun DayView(
    selectedDate: LocalDate,
    dayEvents: List<CalendarEvent>,
    onEventClick: (Long) -> Unit
) {
    val hours = (0..23).toList()
    val zone = ZoneId.systemDefault()
    val allDayEvents = dayEvents.filter { it.isAllDay }
    val timedEvents = dayEvents.filterNot { it.isAllDay }

    Column(modifier = Modifier.fillMaxSize()) {
        if (allDayEvents.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "ALL DAY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                allDayEvents.forEach { ev ->
                    EventRowCard(event = ev, onClick = { onEventClick(ev.id) })
                }
            }
            HorizontalDivider()
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(hours, key = { it }) { hour ->
                val hourEvents = timedEvents.filter { ev ->
                    Instant.ofEpochMilli(ev.startTimeMillis).atZone(zone).hour == hour
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = String.format("%02d:00", hour),
                        modifier = Modifier.width(52.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        hourEvents.forEach { ev ->
                            val startStr = Instant.ofEpochMilli(ev.startTimeMillis)
                                .atZone(zone).toLocalTime()
                                .format(DateTimeFormatter.ofPattern("HH:mm"))
                            val endStr = Instant.ofEpochMilli(ev.endTimeMillis)
                                .atZone(zone).toLocalTime()
                                .format(DateTimeFormatter.ofPattern("HH:mm"))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(ev.colorArgb).copy(alpha = 0.16f))
                                    .clickable { onEventClick(ev.id) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Column {
                                    Text(
                                        text = ev.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$startStr – $endStr" +
                                            if (ev.location.isNotEmpty()) " • ${ev.location}" else "",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (hourEvents.isEmpty()) {
                            Spacer(modifier = Modifier.height(28.dp))
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
