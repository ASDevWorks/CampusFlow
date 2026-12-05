package com.campusmate.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Att
import com.campusmate.app.data.Slot
import com.campusmate.app.data.SlotStatus
import com.campusmate.app.data.Store
import com.campusmate.app.data.fmtRange
import com.campusmate.app.data.fmtTime
import com.campusmate.app.data.iso
import com.campusmate.app.data.quoteOfDay
import com.campusmate.app.data.slotStatus
import com.campusmate.app.data.slotsFor
import com.campusmate.app.data.today
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.Route
import com.campusmate.app.ui.components.Avatar
import com.campusmate.app.ui.components.CircleIcon
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.ConfirmDialog
import com.campusmate.app.ui.components.GradientCard
import com.campusmate.app.ui.components.OngoingLabel
import com.campusmate.app.ui.components.PACircles
import com.campusmate.app.ui.components.Pill
import com.campusmate.app.ui.components.SectionRow
import com.campusmate.app.ui.components.rememberSnack
import com.campusmate.app.ui.theme.CardShape
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.cm
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreen() {
    val s by Store.state.collectAsState()
    val snack = rememberSnack()
    val date = today()
    val dateKey = iso(date)
    val slots = slotsFor(s, date)
    val explicitHoliday = Store.isHoliday(dateKey)
    val isSunday = date.dayOfWeek == DayOfWeek.SUNDAY
    val isHoliday = explicitHoliday || isSunday
    val unread = s.notifs.count { !it.read }
    val initials = s.profile.name.trim().split(Regex("\\s+")).mapNotNull { it.firstOrNull() }
        .joinToString("").take(2).uppercase().ifEmpty { "?" }
    val nextEvent = s.events.filter { it.date >= dateKey }
        .minByOrNull { it.date + (it.time ?: 0).toString().padStart(4, '0') }
    var classesMenuOpen by remember { mutableStateOf(false) }
    var holidayChange by remember { mutableStateOf<Boolean?>(null) }
    var classMenuId by remember { mutableStateOf<String?>(null) }
    var pendingCancelledSlot by remember { mutableStateOf<Slot?>(null) }
    var eventMenuOpen by remember { mutableStateOf(false) }
    var deleteEventId by remember { mutableStateOf<String?>(null) }

    fun mark(slot: Slot, status: Att) {
        if (isHoliday || Store.isClassCancelled(slot.id, dateKey)) return
        Store.mark(slot.id, dateKey, status)
        snack(if (status == Att.P) "Marked present" else "Marked absent")
    }

    CmPage(navBar = true) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)), style = CmType.small, color = cm.muted)
                Text("Hello, ${s.profile.name.ifEmpty { "there" }} !", style = CmType.h1, color = cm.ink)
            }
            Box {
                CircleIcon(Icons.Rounded.NotificationsNone, { Nav.push(Route.Notifications) }, contentDesc = "Notifications")
                if (unread > 0) Box(
                    Modifier.size(10.dp).align(Alignment.TopEnd).clip(CircleShape).background(cm.red)
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.clickable { Nav.push(Route.Profile) }) { Avatar(initials, s.profile.avatarColor) }
        }
        Spacer(Modifier.height(18.dp))

        GradientCard {
            Column(Modifier.padding(16.dp)) {
                Text("QUOTE OF THE DAY", style = CmType.tiny, color = cm.primaryDark)
                Spacer(Modifier.height(6.dp))
                Text("\"${quoteOfDay()}\"", style = CmType.h3, color = cm.ink)
            }
        }
        Spacer(Modifier.height(22.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Today's classes", style = CmType.h3, color = cm.ink, modifier = Modifier.weight(1f))
            Box {
                IconButton(onClick = { classesMenuOpen = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Today's classes options", tint = cm.muted)
                }
                DropdownMenu(expanded = classesMenuOpen, onDismissRequest = { classesMenuOpen = false }) {
                    if (!isSunday) {
                        DropdownMenuItem(
                            text = { Text(if (explicitHoliday) "Unmark today as holiday" else "Mark today as holiday") },
                            onClick = {
                                classesMenuOpen = false
                                holidayChange = !explicitHoliday
                            },
                            leadingIcon = { Icon(Icons.Rounded.EventBusy, contentDescription = null) }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Manage holidays") },
                        onClick = {
                            classesMenuOpen = false
                            Nav.push(Route.Holidays)
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (isHoliday) {
            CmCard {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(cm.chipBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.EventBusy,
                            contentDescription = null,
                            tint = cm.primaryDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (explicitHoliday) "Today is a holiday" else "Happy Sunday",
                            style = CmType.title,
                            color = cm.ink
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Attendance will not be counted for today's classes.",
                            style = CmType.small,
                            color = cm.muted
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        if (slots.isEmpty()) {
            CmCard {
                Text("No classes today. Enjoy your day!", style = CmType.bodyMed, color = cm.muted,
                    modifier = Modifier.padding(16.dp))
            }
        }
        slots.forEach { slot ->
            val course = s.courses.find { it.id == slot.courseId }
            val rec = s.records.find { it.slotId == slot.id && it.date == dateKey }
            val status = slotStatus(slot)
            val cancelled = Store.isClassCancelled(slot.id, dateKey)
            val ongoing = status == SlotStatus.ONGOING && !cancelled && !isHoliday
            val canMark = ongoing && rec?.status == null
            CmCard(
                onClick = { Nav.push(Route.Lecture(slot.id, dateKey)) },
                modifier = if (ongoing) Modifier.border(1.5.dp, cm.primary, CardShape) else Modifier
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            if (ongoing) { OngoingLabel(); Spacer(Modifier.height(4.dp)) }
                            Text(course?.name ?: "Class", style = CmType.title, color = cm.ink)
                            Spacer(Modifier.height(4.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AccessTime, null, tint = cm.muted, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    fmtRange(slot.start, slot.end),
                                    style = CmType.small,
                                    color = cm.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(12.dp))
                                Icon(Icons.Rounded.LocationOn, null, tint = cm.muted, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    slot.room,
                                    style = CmType.small,
                                    color = cm.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Box {
                            IconButton(onClick = { classMenuId = slot.id }) {
                                Icon(
                                    Icons.Rounded.MoreVert,
                                    contentDescription = "Class options",
                                    tint = cm.muted
                                )
                            }
                            DropdownMenu(
                                expanded = classMenuId == slot.id,
                                onDismissRequest = { classMenuId = null }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(if (cancelled) "Restore cancelled class" else "Cancel class")
                                    },
                                    onClick = {
                                        classMenuId = null
                                        pendingCancelledSlot = slot
                                    }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        when {
                            cancelled -> Pill("Cancelled", cm.amberBg, cm.amber)
                            isHoliday -> Pill("Holiday", cm.chipBg, cm.primaryDark)
                            rec?.status == Att.P -> Pill("Present", cm.greenBg, cm.green)
                            rec?.status == Att.A -> Pill("Absent", cm.redBg, cm.red)
                            status == SlotStatus.LATER -> Pill("Later", cm.chipGray, cm.chipGrayText)
                            status == SlotStatus.DONE -> Pill("Ended", cm.chipGray, cm.chipGrayText)
                            else -> Unit
                        }
                        Spacer(Modifier.weight(1f))
                        if (canMark) {
                            PACircles(onP = { mark(slot, Att.P) }, onA = { mark(slot, Att.A) })
                            Spacer(Modifier.width(12.dp))
                        }
                        CircleIcon(
                            Icons.Rounded.ChevronRight,
                            { Nav.push(Route.Lecture(slot.id, dateKey)) },
                            bg = cm.chipBg,
                            fg = cm.primaryDark,
                            size = 32.dp,
                            contentDesc = "Open lecture details"
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(12.dp))

        SectionRow("Upcoming Events", "See all") { Nav.push(Route.Events) }
        Spacer(Modifier.height(12.dp))
        if (nextEvent == null) {
            CmCard {
                Text("No upcoming events. Add one with the + button.", style = CmType.bodyMed, color = cm.muted,
                    modifier = Modifier.padding(16.dp))
            }
        } else {
            val e = nextEvent
            GradientCard {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        Modifier.width(52.dp).clip(RoundedCornerShape(12.dp)).background(cm.surface).padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${com.campusmate.app.data.parseDate(e.date).dayOfMonth}", style = CmType.h3, color = cm.primaryDark)
                        Text(com.campusmate.app.data.parseDate(e.date).month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH).uppercase(),
                            style = CmType.tiny, color = cm.primaryDark)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.title, style = CmType.title, color = cm.ink)
                        Text("${e.location}${e.time?.let { " · ${fmtTime(it, true)}" } ?: ""}", style = CmType.small, color = cm.muted)
                    }
                    Box {
                        IconButton(onClick = { eventMenuOpen = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Event options", tint = cm.muted)
                        }
                        DropdownMenu(expanded = eventMenuOpen, onDismissRequest = { eventMenuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                onClick = {
                                    eventMenuOpen = false
                                    Nav.push(Route.AddNew("Event", editEventId = e.id))
                                },
                                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    eventMenuOpen = false
                                    deleteEventId = e.id
                                },
                                leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) }
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    holidayChange?.let { markHoliday ->
        ConfirmDialog(
            title = if (markHoliday) "Mark today as a holiday?" else "Unmark today as a holiday?",
            body = if (markHoliday) {
                "Attendance will not be counted for today's classes."
            } else {
                "The holiday marker will be removed from today."
            },
            confirmText = if (markHoliday) "Mark holiday" else "Unmark holiday",
            onConfirm = {
                if (Store.isHoliday(dateKey) != markHoliday) Store.toggleHoliday(dateKey)
                snack(if (markHoliday) "Today marked as a holiday" else "Holiday marker removed")
                holidayChange = null
            },
            onDismiss = { holidayChange = null }
        )
    }

    pendingCancelledSlot?.let { slot ->
        val cancelled = Store.isClassCancelled(slot.id, dateKey)
        val courseName = s.courses.find { it.id == slot.courseId }?.name ?: "Class"
        ConfirmDialog(
            title = if (cancelled) "Restore cancelled class?" else "Cancel class?",
            body = if (cancelled) {
                "$courseName will be restored to normal attendance tracking."
            } else {
                "$courseName will be marked as cancelled and excluded from attendance."
            },
            confirmText = if (cancelled) "Restore class" else "Cancel class",
            onConfirm = {
                Store.toggleClassCancelled(slot.id, dateKey)
                snack(if (cancelled) "Class restored" else "Class cancelled")
                pendingCancelledSlot = null
            },
            onDismiss = { pendingCancelledSlot = null }
        )
    }

    deleteEventId?.let { id ->
        val eventName = s.events.find { it.id == id }?.title?.takeIf { it.isNotBlank() } ?: "This event"
        ConfirmDialog(
            title = "Delete event?",
            body = "$eventName will be removed from your events.",
            confirmText = "Delete",
            onConfirm = {
                Store.edit { st -> st.events.removeAll { it.id == id } }
                snack("Event deleted")
                deleteEventId = null
            },
            onDismiss = { deleteEventId = null }
        )
    }
}