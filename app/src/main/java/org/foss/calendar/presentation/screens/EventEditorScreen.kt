package org.foss.calendar.presentation.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.foss.calendar.presentation.theme.EventColorPalette
import org.foss.calendar.presentation.viewmodel.EventEditorViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorScreen(
    eventId: Long?,
    initialDateEpochDay: Long?,
    onBack: () -> Unit,
    viewModel: EventEditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")

    LaunchedEffect(eventId, initialDateEpochDay) {
        viewModel.loadEvent(eventId, initialDateEpochDay)
    }

    val reminderOptions = listOf(
        null to "None",
        5 to "5m",
        15 to "15m",
        30 to "30m",
        60 to "1h"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.eventId != null) "Edit Event" else "New Event") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cancel")
                    }
                },
                actions = {
                    if (uiState.eventId != null) {
                        IconButton(onClick = { viewModel.deleteCurrentEvent(onBack) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete event")
                        }
                    }
                    IconButton(
                        onClick = { viewModel.saveEvent(onBack) },
                        enabled = !uiState.isSaving
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Save event")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::updateTitle,
                label = { Text("Title") },
                isError = uiState.errorMessage != null,
                supportingText = uiState.errorMessage?.let { msg -> { Text(msg) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.location,
                onValueChange = viewModel::updateLocation,
                label = { Text("Location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::updateDescription,
                label = { Text("Description") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("All-day event", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = uiState.isAllDay,
                    onCheckedChange = viewModel::updateAllDay
                )
            }

            // Start date & time pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> viewModel.updateStartDate(LocalDate.of(y, m + 1, d)) },
                            uiState.startDate.year,
                            uiState.startDate.monthValue - 1,
                            uiState.startDate.dayOfMonth
                        ).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Start: ${uiState.startDate.format(dateFormatter)}", maxLines = 1)
                }

                if (!uiState.isAllDay) {
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min -> viewModel.updateStartTime(h, min) },
                                uiState.startHour,
                                uiState.startMinute,
                                true
                            ).show()
                        }
                    ) {
                        Text(String.format("%02d:%02d", uiState.startHour, uiState.startMinute))
                    }
                }
            }

            // End date & time pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> viewModel.updateEndDate(LocalDate.of(y, m + 1, d)) },
                            uiState.endDate.year,
                            uiState.endDate.monthValue - 1,
                            uiState.endDate.dayOfMonth
                        ).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("End: ${uiState.endDate.format(dateFormatter)}", maxLines = 1)
                }

                if (!uiState.isAllDay) {
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min -> viewModel.updateEndTime(h, min) },
                                uiState.endHour,
                                uiState.endMinute,
                                true
                            ).show()
                        }
                    ) {
                        Text(String.format("%02d:%02d", uiState.endHour, uiState.endMinute))
                    }
                }
            }

            // Reminder selector
            Text("Reminder", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                reminderOptions.forEach { (minutes, label) ->
                    FilterChip(
                        selected = uiState.reminderMinutesBefore == minutes,
                        onClick = { viewModel.updateReminder(minutes) },
                        label = { Text(label) }
                    )
                }
            }

            // Color palette
            Text("Color", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EventColorPalette.forEach { colorInt ->
                    val selected = uiState.colorArgb == colorInt
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(colorInt))
                            .then(
                                if (selected) {
                                    Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { viewModel.updateColor(colorInt) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
