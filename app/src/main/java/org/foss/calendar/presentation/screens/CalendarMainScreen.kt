package org.foss.calendar.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.foss.calendar.presentation.state.CalendarViewMode
import org.foss.calendar.presentation.viewmodel.CalendarViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarMainScreen(
    viewModel: CalendarViewModel,
    onEventClick: (Long) -> Unit,
    onAddEventClick: (LocalDate) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearStatusMessage()
    }

    val headerTitle = remember(uiState.viewMode, uiState.displayedMonth, uiState.selectedDate) {
        when (uiState.viewMode) {
            CalendarViewMode.MONTH, CalendarViewMode.EVENT_LIST ->
                uiState.displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
            CalendarViewMode.WEEK ->
                "Week of ${uiState.selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))}"
            CalendarViewMode.DAY ->
                uiState.selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Calendar",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(onClick = { viewModel.goToToday() }) {
                        Icon(Icons.Default.Today, contentDescription = "Go to today")
                    }
                    IconButton(
                        onClick = { viewModel.syncWithSystemCalendar() },
                        enabled = !uiState.isSyncing
                    ) {
                        if (uiState.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Sync, contentDescription = "Sync device calendars")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddEventClick(uiState.selectedDate) }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create event")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // View mode switcher
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                CalendarViewMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = CalendarViewMode.entries.size
                        ),
                        onClick = { viewModel.setViewMode(mode) },
                        selected = uiState.viewMode == mode
                    ) {
                        Text(text = mode.label, maxLines = 1)
                    }
                }
            }

            // Period navigation row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { viewModel.previousPeriod() }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous")
                }
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = { viewModel.nextPeriod() }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next")
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState.viewMode) {
                    CalendarViewMode.MONTH -> MonthView(
                        displayedMonth = uiState.displayedMonth,
                        selectedDate = uiState.selectedDate,
                        events = uiState.events,
                        eventsOnDate = viewModel::eventsOnDate,
                        onDateSelected = { viewModel.selectDate(it) },
                        onEventClick = onEventClick
                    )
                    CalendarViewMode.WEEK -> WeekView(
                        selectedDate = uiState.selectedDate,
                        events = uiState.events,
                        eventsOnDate = viewModel::eventsOnDate,
                        onDateSelected = { viewModel.selectDate(it) },
                        onEventClick = onEventClick
                    )
                    CalendarViewMode.DAY -> DayView(
                        selectedDate = uiState.selectedDate,
                        dayEvents = viewModel.eventsOnDate(uiState.events, uiState.selectedDate),
                        onEventClick = onEventClick
                    )
                    CalendarViewMode.EVENT_LIST -> EventListView(
                        events = uiState.events,
                        onEventClick = onEventClick
                    )
                }
            }
        }
    }
}
