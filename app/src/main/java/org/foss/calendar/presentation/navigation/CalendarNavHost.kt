package org.foss.calendar.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.foss.calendar.presentation.screens.CalendarMainScreen
import org.foss.calendar.presentation.screens.EventDetailScreen
import org.foss.calendar.presentation.screens.EventEditorScreen
import org.foss.calendar.presentation.viewmodel.CalendarViewModel

object CalendarRoutes {
    const val MAIN = "main"
    const val EVENT_DETAIL = "event_detail/{eventId}"
    const val EVENT_EDITOR = "event_editor?eventId={eventId}&epochDay={epochDay}"

    fun detail(eventId: Long) = "event_detail/$eventId"
    fun create(epochDay: Long) = "event_editor?eventId=-1&epochDay=$epochDay"
    fun edit(eventId: Long) = "event_editor?eventId=$eventId&epochDay=-1"
}

@Composable
fun CalendarNavHost() {
    val navController = rememberNavController()
    val sharedCalendarViewModel: CalendarViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = CalendarRoutes.MAIN) {
        composable(CalendarRoutes.MAIN) {
            CalendarMainScreen(
                viewModel = sharedCalendarViewModel,
                onEventClick = { eventId ->
                    navController.navigate(CalendarRoutes.detail(eventId))
                },
                onAddEventClick = { selectedDate ->
                    navController.navigate(CalendarRoutes.create(selectedDate.toEpochDay()))
                }
            )
        }

        composable(
            route = CalendarRoutes.EVENT_DETAIL,
            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getLong("eventId") ?: return@composable
            EventDetailScreen(
                eventId = eventId,
                viewModel = sharedCalendarViewModel,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(CalendarRoutes.edit(eventId)) }
            )
        }

        composable(
            route = CalendarRoutes.EVENT_EDITOR,
            arguments = listOf(
                navArgument("eventId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument("epochDay") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawEventId = backStackEntry.arguments?.getLong("eventId") ?: -1L
            val rawEpochDay = backStackEntry.arguments?.getLong("epochDay") ?: -1L
            EventEditorScreen(
                eventId = rawEventId.takeIf { it > 0L },
                initialDateEpochDay = rawEpochDay.takeIf { it >= 0L },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
