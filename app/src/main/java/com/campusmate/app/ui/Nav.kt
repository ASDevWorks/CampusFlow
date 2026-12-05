package com.campusmate.app.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.campusmate.app.data.CampusWidget
import com.campusmate.app.data.Reminders
import com.campusmate.app.data.Store
import com.campusmate.app.ui.components.AddTypeSheet
import com.campusmate.app.ui.components.LocalSnackbar
import com.campusmate.app.ui.screens.AddNewScreen
import com.campusmate.app.ui.screens.AttendanceScreen
import com.campusmate.app.ui.screens.DashboardScreen
import com.campusmate.app.ui.screens.EventsScreen
import com.campusmate.app.ui.screens.HolidayScreen
import com.campusmate.app.ui.screens.LectureScreen
import com.campusmate.app.ui.screens.MediaViewerScreen
import com.campusmate.app.ui.screens.NoteEditorScreen
import com.campusmate.app.ui.screens.NotificationsScreen
import com.campusmate.app.ui.screens.OnboardingScreen
import com.campusmate.app.ui.screens.PrivacyScreen
import com.campusmate.app.ui.screens.ProfileEditScreen
import com.campusmate.app.ui.screens.ProfileScreen
import com.campusmate.app.ui.screens.ProfileSetupScreen
import com.campusmate.app.ui.screens.SavedScreen
import com.campusmate.app.ui.screens.TasksScreen
import com.campusmate.app.ui.screens.TimetableScreen
import com.campusmate.app.ui.screens.WizardScreen
import com.campusmate.app.ui.theme.CampusMateTheme
import com.campusmate.app.ui.theme.cm

sealed interface Route {
    data object Onboarding : Route
    data object ProfileSetup : Route
    data object Home : Route
    data object Tasks : Route
    data object Timetable : Route
    data object Saved : Route
    data object Events : Route
    data object Notifications : Route
    data object Profile : Route
    data object ProfileEdit : Route
    data object Privacy : Route
    data object Holidays : Route
    data class AddNew(val type: String? = null, val editTaskId: String? = null, val editEventId: String? = null) : Route
    data class Lecture(val slotId: String, val date: String) : Route
    data class Attendance(val courseId: String) : Route
    data class Wizard(val fromOnboarding: Boolean = false) : Route
    data class NoteEdit(val noteId: String? = null) : Route
    data class MediaView(val mediaId: String) : Route
}

object Nav {
    val stack = mutableStateListOf<Route>()
    val addPickerVisible = mutableStateOf(false)
    val current: Route get() = stack.last()
    fun push(r: Route) { stack.add(r) }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun reset(r: Route) { stack.clear(); stack.add(r) }
}

private fun tabOf(r: Route): String = when (r) {
    Route.Tasks -> "tasks"
    Route.Timetable, Route.Holidays, is Route.Lecture, is Route.Attendance -> "timetable"
    Route.Saved -> "saved"
    else -> "home"
}

private fun showsNav(r: Route): Boolean = when (r) {
    Route.Home, Route.Tasks, Route.Timetable, Route.Saved, Route.Profile,
    Route.Events, Route.Notifications, is Route.Attendance -> true
    else -> false
}

@Composable
fun App() {
    val s by Store.state.collectAsState()
    val ctx = LocalContext.current
    val view = LocalView.current
    if (Nav.stack.isEmpty()) Nav.stack.add(if (s.settings.onboarded) Route.Home else Route.Onboarding)

    CampusMateTheme(dark = s.settings.dark) {
        val snack = remember { SnackbarHostState() }
        val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
        LaunchedEffect(s.settings.onboarded) {
            if (s.settings.onboarded && android.os.Build.VERSION.SDK_INT >= 33) {
                if (ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    notifPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
        LaunchedEffect(s.rev) {
            Reminders.scheduleAll(ctx, s)
            Reminders.checkAttendanceAlerts(ctx, s)
            CampusWidget.updateAll(ctx)
        }
        SideEffect {
            (ctx as? Activity)?.window?.let { w ->
                WindowCompat.getInsetsController(w, view).apply {
                    isAppearanceLightStatusBars = !s.settings.dark
                    isAppearanceLightNavigationBars = !s.settings.dark
                }
            }
        }
        CompositionLocalProvider(LocalSnackbar provides snack) {
            val r = Nav.current
            BackHandler(enabled = Nav.stack.size > 1) { Nav.back() }
            Scaffold(
                containerColor = cm.bg,
                contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0.dp),
                snackbarHost = { SnackbarHost(snack) },
                bottomBar = { if (showsNav(r)) BottomNav(tabOf(r)) }
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    when (r) {
                        Route.Onboarding -> OnboardingScreen()
                        Route.ProfileSetup -> ProfileSetupScreen()
                        Route.Home -> DashboardScreen()
                        Route.Tasks -> TasksScreen()
                        Route.Timetable -> TimetableScreen()
                        Route.Saved -> SavedScreen()
                        Route.Events -> EventsScreen()
                        Route.Notifications -> NotificationsScreen()
                        Route.Profile -> ProfileScreen()
                        Route.ProfileEdit -> ProfileEditScreen()
                        Route.Privacy -> PrivacyScreen()
                        Route.Holidays -> HolidayScreen()
                        is Route.AddNew -> AddNewScreen(r.type, r.editTaskId, r.editEventId)
                        is Route.Lecture -> LectureScreen(r.slotId, r.date)
                        is Route.Attendance -> AttendanceScreen(r.courseId)
                        is Route.Wizard -> WizardScreen(r.fromOnboarding)
                        is Route.NoteEdit -> NoteEditorScreen(r.noteId)
                        is Route.MediaView -> MediaViewerScreen(r.mediaId)
                    }
                    if (Nav.addPickerVisible.value) {
                        AddTypeSheet(
                            onDismiss = { Nav.addPickerVisible.value = false },
                            onSelect = { type ->
                                Nav.addPickerVisible.value = false
                                Nav.push(Route.AddNew(type))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomNav(tab: String) {
    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp).padding(bottom = 12.dp, top = 6.dp)) {
        Row(
            Modifier.fillMaxWidth().height(64.dp).shadow(10.dp, RoundedCornerShape(32.dp))
                .clip(RoundedCornerShape(32.dp)).background(cm.surface).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NavItem(Icons.Rounded.Home, "home", tab) { Nav.reset(Route.Home) }
            NavItem(Icons.Rounded.CheckBox, "tasks", tab) { Nav.reset(Route.Tasks) }
            Box(
                Modifier.size(50.dp).offset(y = (-4).dp).shadow(6.dp, CircleShape).clip(CircleShape)
                    .background(cm.fab).clickable { Nav.addPickerVisible.value = true },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Add, "Add new", tint = Color.White, modifier = Modifier.size(26.dp)) }
            NavItem(Icons.Rounded.CalendarMonth, "timetable", tab) { Nav.reset(Route.Timetable) }
            NavItem(Icons.Rounded.Bookmark, "saved", tab) { Nav.reset(Route.Saved) }
        }
    }
}

@Composable
private fun NavItem(icon: ImageVector, key: String, tab: String, onClick: () -> Unit) {
    val active = key == tab
    Box(
        Modifier.size(46.dp).clip(RoundedCornerShape(16.dp))
            .background(if (active) cm.primary else Color.Transparent).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, key, tint = if (active) Color.White else cm.chipGrayText, modifier = Modifier.size(23.dp))
    }
}