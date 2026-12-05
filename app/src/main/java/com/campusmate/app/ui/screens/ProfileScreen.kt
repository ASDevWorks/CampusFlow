package com.campusmate.app.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.campusmate.app.data.Att
import com.campusmate.app.data.CampusWidget
import com.campusmate.app.data.Store
import com.campusmate.app.data.currentSlot
import com.campusmate.app.data.fmtRange
import com.campusmate.app.data.iso
import com.campusmate.app.data.today
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.Route
import com.campusmate.app.ui.components.AttendanceRing
import com.campusmate.app.ui.components.Avatar
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmChip
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.CmSegmented
import com.campusmate.app.ui.components.CmSwitch
import com.campusmate.app.ui.components.GradientCard
import com.campusmate.app.ui.components.OngoingLabel
import com.campusmate.app.ui.components.PACircles
import com.campusmate.app.ui.components.PrimaryButton
import com.campusmate.app.ui.components.SecondaryButton
import com.campusmate.app.ui.components.Stepper
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.components.rememberSnack
import com.campusmate.app.ui.theme.CardShape
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.cm

@Composable
fun ProfileScreen() {
    val s by Store.state.collectAsState()
    val ctx = LocalContext.current
    val snack = rememberSnack()
    var targetDialog by remember { mutableStateOf(false) }
    var targetDraft by remember { mutableStateOf(s.settings.target) }
    var eraseDialog by remember { mutableStateOf(false) }
    var eraseBackupReady by remember { mutableStateOf(false) }
    var eraseBackupFailed by remember { mutableStateOf(false) }

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { snack(if (Store.exportTo(it)) "Backup exported" else "Export failed") }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { snack(if (Store.importFrom(it)) "Backup restored" else "Import failed — not a CampusMate backup") }
    }
    val eraseBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) {
            eraseBackupReady = false
            eraseBackupFailed = false
        } else {
            eraseBackupReady = Store.exportTo(uri)
            eraseBackupFailed = !eraseBackupReady
            snack(if (eraseBackupReady) "Backup downloaded — erase is now available" else "Backup download failed — try again")
        }
    }

    val initials = s.profile.name.trim().split(Regex("\\s+")).mapNotNull { it.firstOrNull() }
        .joinToString("").take(2).uppercase().ifEmpty { "?" }
    val current = currentSlot(s)
    val currentCourse = current?.let { c -> s.courses.find { it.id == c.first.courseId } }

    CmPage(navBar = true) {
        TopBar("Profile", onBack = { Nav.back() }) {
            Box(Modifier.clip(PillShape).background(cm.chipBg).clickable { Nav.push(Route.ProfileEdit) }
                .padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Edit", style = CmType.chip, color = cm.primaryDark)
            }
        }
        Spacer(Modifier.height(16.dp))

        GradientCard {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(initials, s.profile.avatarColor, 62.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(s.profile.name.ifEmpty { "Student" }, style = CmType.h2, color = cm.ink)
                    Text(
                        listOf(s.profile.program, s.profile.year, s.profile.semester).filter { it.isNotBlank() }
                            .joinToString(" · ").ifEmpty { "Add your program and year" },
                        style = CmType.small, color = cm.muted
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        SectionLabel("TIMETABLE")
        SettingRow(Icons.Rounded.CalendarMonth, "Edit and manage timetable", "Courses, weekly lectures, venues and attendance") {
            Nav.push(Route.Wizard(fromOnboarding = false))
        }
        Spacer(Modifier.height(10.dp))
        SettingRow(Icons.Rounded.Event, "Holidays", "Select and edit holidays") {
            Nav.push(Route.Holidays)
        }
        Spacer(Modifier.height(18.dp))

        SectionLabel("ATTENDANCE")
        SettingRow(Icons.Rounded.GpsFixed, "Attendance target", "Warn me when I fall below",
            trailing = { Text("${s.settings.target}%", style = CmType.h3, color = cm.primaryDark) }) {
            targetDraft = s.settings.target
            targetDialog = true
        }
        Spacer(Modifier.height(18.dp))

        SectionLabel("CLASS REMINDER")
        CmCard {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.Notifications)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Remind me before class", style = CmType.title, color = cm.ink)
                        Text(if (s.settings.classReminder) "${s.settings.reminderMins} min before each class" else "Off",
                            style = CmType.small, color = cm.muted)
                    }
                    CmSwitch(s.settings.classReminder) { on ->
                        Store.edit { it.settings.classReminder = on }
                        snack(if (on) "Class reminders on" else "Class reminders off")
                    }
                }
                if (s.settings.classReminder) {
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 30).forEach { m ->
                            CmChip("$m min", s.settings.reminderMins == m,
                                { Store.edit { it.settings.reminderMins = m } }, bg = cm.chipBg, fg = cm.primaryDark)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        SectionLabel("APPEARANCE")
        CmCard {
            Column(Modifier.padding(16.dp)) {
                CmSegmented(
                    listOf("Light", "Dark"), if (s.settings.dark) 1 else 0,
                    { idx -> Store.edit { it.settings.dark = idx == 1 } },
                    icons = listOf(Icons.Rounded.LightMode, Icons.Rounded.DarkMode)
                )
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = cm.border)
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.Widgets)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Home screen widget", style = CmType.title, color = cm.ink)
                        Text("Running class with quick Present and Absent", style = CmType.small, color = cm.muted)
                    }
                }
                Spacer(Modifier.height(12.dp))
                GradientCard {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            if (current != null && current.second == com.campusmate.app.data.SlotStatus.ONGOING) {
                                OngoingLabel(); Spacer(Modifier.height(4.dp))
                            }
                            Text(currentCourse?.name ?: "No class right now", style = CmType.title, color = cm.ink)
                            Text(current?.let { "${fmtRange(it.first.start, it.first.end)} · ${it.first.room}" } ?: "Add the widget to your home screen",
                                style = CmType.small, color = cm.muted)
                        }
                        if (current != null) {
                            PACircles(
                                onP = { Store.mark(current.first.id, iso(today()), Att.P); snack("Marked present") },
                                onA = { Store.mark(current.first.id, iso(today()), Att.A); snack("Marked absent") }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Add to home screen", onClick = {
                    val mgr = AppWidgetManager.getInstance(ctx)
                    val provider = ComponentName(ctx, CampusWidget::class.java)
                    if (mgr.isRequestPinAppWidgetSupported) {
                        mgr.requestPinAppWidget(provider, null, null)
                    } else {
                        snack("Long-press your home screen → Widgets → CampusMate")
                    }
                })
            }
        }
        Spacer(Modifier.height(18.dp))

        SectionLabel("YOUR DATA")
        SettingRow(Icons.Rounded.Download, "Export as JSON", "Full backup of your data") {
            export.launch("campusmate-backup.json")
        }
        Spacer(Modifier.height(10.dp))
        SettingRow(Icons.Rounded.Upload, "Import backup", "Restore from a JSON backup") {
            import.launch(arrayOf("application/json"))
        }
        Spacer(Modifier.height(10.dp))
        SettingRow(Icons.Rounded.Delete, "Erase all data", "Download a backup before permanently erasing") {
            eraseBackupReady = false
            eraseBackupFailed = false
            eraseDialog = true
        }
        Spacer(Modifier.height(18.dp))

        SectionLabel("ABOUT")
        SettingRow(Icons.Rounded.Shield, "Privacy Policy", "How CampusMate handles your data") {
            Nav.push(Route.Privacy)
        }
        Spacer(Modifier.height(16.dp))
        Text("CampusMate v1.0", style = CmType.small, color = cm.faint, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }

    if (eraseDialog) {
        Dialog(onDismissRequest = {
            eraseDialog = false
            eraseBackupReady = false
            eraseBackupFailed = false
        }) {
            Column(Modifier.clip(CardShape).background(cm.surface).padding(20.dp)) {
                Text("Erase all data?", style = CmType.h3, color = cm.ink)
                Spacer(Modifier.height(6.dp))
                Text(
                    "This permanently removes your profile, timetable, attendance, tasks, notes and media. " +
                        "Download a JSON backup before continuing.",
                    style = CmType.small, color = cm.muted
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton("Download backup", onClick = { eraseBackup.launch("campusmate-backup.json") })
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        eraseBackupReady -> "Backup downloaded. You can now erase all data."
                        eraseBackupFailed -> "Backup download failed. Try again before erasing."
                        else -> "A successful backup download is required to enable erasing."
                    },
                    style = CmType.small,
                    color = if (eraseBackupReady) cm.green else cm.muted
                )
                Spacer(Modifier.height(16.dp))
                Row {
                    SecondaryButton("Cancel", {
                        eraseDialog = false
                        eraseBackupReady = false
                        eraseBackupFailed = false
                    }, Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    PrimaryButton(
                        "Erase all data",
                        enabled = eraseBackupReady,
                        onClick = {
                            Store.erase()
                            eraseDialog = false
                            eraseBackupReady = false
                            eraseBackupFailed = false
                            Nav.reset(Route.Onboarding)
                            snack("All CampusMate data erased")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (targetDialog) {
        Dialog(onDismissRequest = { targetDialog = false }) {
            Column(Modifier.clip(CardShape).background(cm.surface).padding(20.dp)) {
                Text("Attendance target", style = CmType.h3, color = cm.ink)
                Spacer(Modifier.height(6.dp))
                Text("Warn me when any course falls below this percentage.", style = CmType.small, color = cm.muted)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Stepper(targetDraft, { targetDraft = it }, min = 50, max = 100)
                    Text("%", style = CmType.h3, color = cm.ink)
                }
                Spacer(Modifier.height(16.dp))
                Row {
                    SecondaryButton("Cancel", { targetDialog = false }, Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    PrimaryButton("Save", {
                        Store.edit { it.settings.target = targetDraft }
                        targetDialog = false
                        snack("Target set to $targetDraft%")
                    }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = CmType.tiny, color = cm.faint, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun IconBox(icon: ImageVector) {
    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(cm.chipBg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = cm.primary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SettingRow(icon: ImageVector, title: String, subtitle: String, trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    CmCard(onClick = onClick) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBox(icon)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = CmType.title, color = cm.ink)
                Text(subtitle, style = CmType.small, color = cm.muted)
            }
            if (trailing != null) trailing() else Icon(Icons.Rounded.ChevronRight, null, tint = cm.faint, modifier = Modifier.size(20.dp))
        }
    }
}