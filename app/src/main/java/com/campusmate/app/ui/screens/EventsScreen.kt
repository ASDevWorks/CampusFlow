package com.campusmate.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.MoreVert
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.EventItem
import com.campusmate.app.data.Store
import com.campusmate.app.data.fmtTime
import com.campusmate.app.data.parseDate
import com.campusmate.app.data.today
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.Route
import com.campusmate.app.ui.components.BigTitle
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.ConfirmDialog
import com.campusmate.app.ui.components.EmptyState
import com.campusmate.app.ui.components.GradientCard
import com.campusmate.app.ui.components.SectionRow
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.cm
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun EventsScreen() {
    val s by Store.state.collectAsState()
    val t = today()
    var deleteId by remember { mutableStateOf<String?>(null) }

    val cmp = compareBy<EventItem> { it.date }.thenBy { it.time ?: 0 }
    val upcoming = s.events.filter { !parseDate(it.date).isBefore(t) }.sortedWith(cmp)
    val past = s.events.filter { parseDate(it.date).isBefore(t) }.sortedWith(cmp.reversed())

    CmPage(navBar = true) {
        BigTitle(kicker = "${upcoming.size} upcoming", title = "Events", action = {
            Box(
                Modifier.clip(PillShape).background(cm.primary)
                    .clickable { Nav.push(Route.AddNew("Event")) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) { Text("+ Add event", style = CmType.chip, color = Color.White) }
        })
        Spacer(Modifier.height(16.dp))
        if (s.events.isEmpty()) {
            EmptyState(
                Icons.Rounded.Event, "No events yet", "Add events to see them here and on your dashboard.",
                "Add an event", { Nav.push(Route.AddNew("Event")) }
            )
        } else {
            SectionRow("Upcoming")
            Spacer(Modifier.height(12.dp))
            if (upcoming.isEmpty()) {
                Text("Nothing coming up right now.", style = CmType.small, color = cm.muted)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    upcoming.forEach { e ->
                        EventCard(
                            e,
                            past = false,
                            onEdit = { Nav.push(Route.AddNew("Event", editEventId = e.id)) },
                            onDelete = { deleteId = e.id }
                        )
                    }
                }
            }
            if (past.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                SectionRow("Past")
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    past.forEach { e ->
                        EventCard(
                            e,
                            past = true,
                            onEdit = { Nav.push(Route.AddNew("Event", editEventId = e.id)) },
                            onDelete = { deleteId = e.id }
                        )
                    }
                }
            }
        }
    }

    deleteId?.let { id ->
        ConfirmDialog(
            title = "Delete event?",
            body = "This event will be removed from your list.",
            confirmText = "Delete",
            onConfirm = {
                Store.edit { st -> st.events.removeAll { it.id == id } }
                deleteId = null
            },
            onDismiss = { deleteId = null }
        )
    }
}

@Composable
private fun EventCard(e: EventItem, past: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    val d = parseDate(e.date)
    val sub = "${e.location}${e.time?.let { " · ${fmtTime(it, true)}" } ?: ""}"
    var menuOpen by remember { mutableStateOf(false) }

    GradientCard(modifier = if (past) Modifier.alpha(0.6f) else Modifier) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.width(52.dp).clip(RoundedCornerShape(12.dp)).background(cm.surface).padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(d.dayOfMonth.toString(), style = CmType.h3, color = cm.primaryDark)
                Text(d.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).uppercase(Locale.ENGLISH), style = CmType.tiny, color = cm.muted)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(e.title, style = CmType.title, color = cm.ink)
                if (sub.isNotEmpty()) Text(sub, style = CmType.small, color = cm.muted)
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = cm.muted)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = {
                            menuOpen = false
                            onEdit()
                        },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        },
                        leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) }
                    )
                }
            }
        }
    }
}