package com.campusmate.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.TaskAlt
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Store
import com.campusmate.app.data.Task
import com.campusmate.app.data.dueLabel
import com.campusmate.app.data.parseDate
import com.campusmate.app.data.today
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.Route
import com.campusmate.app.ui.components.BigTitle
import com.campusmate.app.ui.components.CircleIcon
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.CmProgress
import com.campusmate.app.ui.components.CountChip
import com.campusmate.app.ui.components.EmptyState
import com.campusmate.app.ui.components.rememberSnack
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.cm

@Composable
fun TasksScreen() {
    val s by Store.state.collectAsState()
    val snack = rememberSnack()
    val t = today()
    var filter by remember { mutableStateOf("All") }
    var sortAsc by remember { mutableStateOf(true) }

    val total = s.tasks.size
    val doneCount = s.tasks.count { it.done }
    val open = total - doneCount
    val overdue = s.tasks.count { !it.done && parseDate(it.dueDate).isBefore(t) }
    val deadlineCount = s.tasks.count { task ->
        val due = parseDate(task.dueDate)
        !task.done && due >= t && due <= t.plusDays(1)
    }
    val progress = if (total == 0) 0f else doneCount.toFloat() / total
    val progressPercent = if (total == 0) 0 else doneCount * 100 / total

    val base = when (filter) {
        "All" -> s.tasks.filter { !it.done }
        "Deadline" -> s.tasks.filter { task ->
            val due = parseDate(task.dueDate)
            !task.done && due >= t && due <= t.plusDays(1)
        }
        "Done" -> s.tasks.filter { it.done }
        else -> emptyList()
    }
    val dueCmp = compareBy<Task> { it.dueDate }.thenBy { it.dueTime ?: 0 }
    val ordered = if (sortAsc) dueCmp else dueCmp.reversed()
    val shown = base.sortedWith(ordered)

    CmPage(navBar = true) {
        BigTitle(kicker = "$open open · $overdue overdue", title = "Tasks", action = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier.clip(PillShape).background(cm.chipBg)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$progressPercent%", style = CmType.chip, color = cm.primaryDark)
                    CmProgress(progress, Modifier.width(32.dp), height = 5.dp)
                }
                Box(
                    Modifier.clip(PillShape).background(cm.primary)
                        .clickable { Nav.push(Route.AddNew("Task")) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) { Text("+ Add task", style = CmType.chip, color = Color.White) }
            }
        })
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CountChip("All", open, filter == "All") { filter = "All" }
            CountChip("Deadline", deadlineCount, filter == "Deadline") { filter = "Deadline" }
            CountChip("Done", doneCount, filter == "Done") { filter = "Done" }
            CircleIcon(Icons.AutoMirrored.Rounded.Sort, { sortAsc = !sortAsc }, size = 36.dp, contentDesc = "Toggle sort order")
        }
        Spacer(Modifier.height(16.dp))
        if (shown.isEmpty()) {
            EmptyState(
                Icons.Rounded.TaskAlt, "Nothing here", "Tasks you add will appear in this list.",
                "Add a task", { Nav.push(Route.AddNew("Task")) }
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                shown.forEach { task ->
                    val isOverdue = parseDate(task.dueDate).isBefore(t)
                    val isToday = parseDate(task.dueDate) == t
                    val dueColor = when {
                        task.done -> cm.green
                        isOverdue -> cm.red
                        isToday -> cm.amber
                        else -> cm.primaryDark
                    }
                    CmCard(onClick = { Nav.push(Route.AddNew("Task", editTaskId = task.id)) }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(28.dp).clip(CircleShape).clickable {
                                    val nowDone = !task.done
                                    Store.edit { st -> st.tasks.find { it.id == task.id }?.done = nowDone }
                                    snack(if (nowDone) "Task completed" else "Task reopened")
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (task.done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                    contentDescription = if (task.done) "Mark incomplete" else "Mark complete",
                                    tint = if (task.done) cm.primary else cm.fieldBorder,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    task.title, style = CmType.title,
                                    color = if (task.done) cm.faint else cm.ink,
                                    textDecoration = if (task.done) TextDecoration.LineThrough else null
                                )
                                Text(
                                    if (task.done) "Completed" else dueLabel(task.dueDate, task.dueTime),
                                    style = CmType.small, color = dueColor
                                )
                                if (task.subject.isNotEmpty()) Text(task.subject, style = CmType.small, color = cm.muted)
                            }
                            Spacer(Modifier.width(8.dp))
                            IconButton(onClick = {
                                val nowStarred = !task.starred
                                Store.edit { st -> st.tasks.find { it.id == task.id }?.starred = nowStarred }
                                snack(if (nowStarred) "Task starred" else "Task unstarred")
                            }) {
                                Icon(
                                    if (task.starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = if (task.starred) "Unstar task" else "Star task",
                                    tint = if (task.starred) Color(0xFFF4B400) else cm.faint
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}