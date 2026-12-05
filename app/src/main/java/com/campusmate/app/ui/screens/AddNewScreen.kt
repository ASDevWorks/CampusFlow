package com.campusmate.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.EventItem
import com.campusmate.app.data.LinkItem
import com.campusmate.app.data.MediaItem
import com.campusmate.app.data.Note
import com.campusmate.app.data.Store
import com.campusmate.app.data.Task
import com.campusmate.app.data.iso
import com.campusmate.app.data.today
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.components.CircleIcon
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmDateField
import com.campusmate.app.ui.components.CmField
import com.campusmate.app.ui.components.CmTimeField
import com.campusmate.app.ui.components.ConfirmDialog
import com.campusmate.app.ui.components.ReminderOptions
import com.campusmate.app.ui.components.rememberSnack
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.cm

@Composable
fun AddNewScreen(initialType: String?, editTaskId: String?, editEventId: String?) {
    val ctx = LocalContext.current
    val snack = rememberSnack()
    val editingTask = remember(editTaskId) { editTaskId?.let { Store.state.value.tasks.find { task -> task.id == it } } }
    val editingEvent = remember(editEventId) { editEventId?.let { Store.state.value.events.find { event -> event.id == it } } }
    val type = initialType ?: when {
        editTaskId != null -> "Task"
        editEventId != null -> "Event"
        else -> "Task"
    }

    var title by remember { mutableStateOf(editingTask?.title ?: editingEvent?.title ?: "") }
    var detail by remember { mutableStateOf(editingTask?.subject ?: "") }
    var dueDate by remember { mutableStateOf(editingTask?.dueDate ?: iso(today())) }
    var dueTime by remember { mutableStateOf(editingTask?.dueTime) }
    var reminder by remember { mutableStateOf(editingTask?.reminder ?: 1440) }
    var noteBody by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("") }
    var pickedFile by remember { mutableStateOf<String?>(null) }
    var pickedMime by remember { mutableStateOf("application/octet-stream") }
    var eventDate by remember { mutableStateOf(editingEvent?.date ?: iso(today())) }
    var eventTime by remember { mutableStateOf(editingEvent?.time) }
    var location by remember { mutableStateOf(editingEvent?.location ?: "") }
    var eventReminder by remember { mutableStateOf(editingEvent?.reminder ?: 60) }
    var confirmDelete by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            val imported = Store.importMedia(it)
            pickedFile = imported
            pickedMime = ctx.contentResolver.getType(it) ?: "application/octet-stream"
            if (imported == null) snack("Could not import file")
        }
    }

    val valid = when (type) {
        "Task", "Note", "Event" -> title.isNotBlank()
        "Link" -> title.isNotBlank() && url.isNotBlank()
        "Media" -> pickedFile != null
        else -> false
    }

    fun save() {
        when (type) {
            "Task" -> {
                if (title.isBlank()) return
                Store.edit { st ->
                    val existing = editingTask?.let { st.tasks.find { it.id == editingTask.id } }
                    if (existing != null) {
                        existing.title = title.trim()
                        existing.dueDate = dueDate
                        existing.dueTime = dueTime
                        existing.reminder = reminder
                        existing.subject = detail.trim()
                    } else {
                        st.tasks.add(Task(
                            title = title.trim(), dueDate = dueDate, dueTime = dueTime,
                            reminder = reminder, subject = detail.trim()
                        ))
                    }
                }
                Nav.back(); snack("Task saved")
            }
            "Note" -> {
                if (title.isBlank()) return
                Store.edit { it.notes.add(Note(title = title.trim(), body = noteBody.trim())) }
                Nav.back(); snack("Note saved")
            }
            "Link" -> {
                if (title.isBlank() || url.isBlank()) return
                val normalized = url.trim().let { if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it" }
                Store.edit { it.links.add(LinkItem(title = title.trim(), url = normalized, source = source.trim())) }
                Nav.back(); snack("Link saved")
            }
            "Media" -> {
                val file = pickedFile ?: return
                Store.edit { it.media.add(MediaItem(title = title.trim().ifBlank { file }, file = file, mime = pickedMime)) }
                Nav.back(); snack("Media saved")
            }
            "Event" -> {
                if (title.isBlank()) return
                Store.edit { st ->
                    val existing = editingEvent?.let { st.events.find { it.id == editingEvent.id } }
                    if (existing != null) {
                        existing.title = title.trim()
                        existing.date = eventDate
                        existing.time = eventTime
                        existing.location = location.trim()
                        existing.reminder = eventReminder
                    } else {
                        st.events.add(EventItem(
                            title = title.trim(), date = eventDate, time = eventTime,
                            location = location.trim(), reminder = eventReminder
                        ))
                    }
                }
                Nav.back(); snack("Event saved")
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(cm.bg).statusBarsPadding().imePadding()
            .navigationBarsPadding().padding(horizontal = 20.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleIcon(Icons.Rounded.Close, { Nav.back() }, contentDesc = "Close")
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 8.dp)) {
            CmCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    when (type) {
                        "Task" -> {
                            CmField("Task title", title, { title = it }, placeholder = "e.g. Submit lab report")
                            Row {
                                Box(Modifier.weight(1f)) { CmDateField("Due date", dueDate, { dueDate = it }) }
                                Spacer(Modifier.width(12.dp))
                                Box(Modifier.weight(1f)) { CmTimeField("Time (optional)", dueTime, { dueTime = it }) }
                            }
                            Column {
                                Text("Reminder", style = CmType.label, color = cm.ink)
                                Spacer(Modifier.height(6.dp))
                                ReminderOptions(reminder, { reminder = it })
                            }
                            CmField("Detail", detail, { detail = it }, placeholder = "Add notes or details…", singleLine = false, minLines = 3)
                        }
                        "Note" -> {
                            CmField("Title", title, { title = it }, placeholder = "e.g. Viva questions")
                            CmField("Note", noteBody, { noteBody = it }, placeholder = "Write your note…", singleLine = false, minLines = 8)
                        }
                        "Link" -> {
                            CmField("Title", title, { title = it }, placeholder = "e.g. Physics lab manual")
                            CmField("URL", url, { url = it }, placeholder = "https://…", keyboardType = KeyboardType.Uri)
                            CmField("Source (optional)", source, { source = it }, placeholder = "e.g. Course portal")
                        }
                        "Media" -> {
                            CmField("Title (optional)", title, { title = it }, placeholder = "e.g. Whiteboard photo")
                            val dashColor = cm.fieldBorder
                            Box(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                    .background(cm.chipBg.copy(alpha = 0.4f))
                                    .drawBehind {
                                        val sw = 1.5.dp.toPx()
                                        drawRoundRect(
                                            color = dashColor,
                                            topLeft = Offset(sw / 2, sw / 2),
                                            size = Size(size.width - sw, size.height - sw),
                                            cornerRadius = CornerRadius(14.dp.toPx() - sw / 2),
                                            style = Stroke(width = sw, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                                        )
                                    }
                                    .clickable { picker.launch(arrayOf("*/*")) }
                                    .padding(28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.UploadFile, null, tint = cm.primary, modifier = Modifier.size(28.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("Tap to choose photos, PDFs or files", style = CmType.chip, color = cm.primaryDark, textAlign = TextAlign.Center)
                                }
                            }
                            pickedFile?.let { file ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.InsertDriveFile, null, tint = cm.primaryDark, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(file, style = CmType.bodyMed, color = cm.ink, modifier = Modifier.weight(1f))
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.Rounded.CheckCircle, null, tint = cm.green, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        "Event" -> {
                            CmField("Event title", title, { title = it }, placeholder = "e.g. Hackathon kickoff")
                            Row {
                                Box(Modifier.weight(1f)) { CmDateField("Date", eventDate, { eventDate = it }) }
                                Spacer(Modifier.width(12.dp))
                                Box(Modifier.weight(1f)) { CmTimeField("Time (optional)", eventTime, { eventTime = it }) }
                            }
                            CmField("Location (optional)", location, { location = it }, placeholder = "e.g. Auditorium")
                            Column {
                                Text("Reminder", style = CmType.label, color = cm.ink)
                                Spacer(Modifier.height(6.dp))
                                ReminderOptions(eventReminder, { eventReminder = it })
                            }
                        }
                    }
                }
            }
            if (editingTask != null || editingEvent != null) {
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        if (editingTask != null) "Delete task" else "Delete event",
                        style = CmType.label, color = cm.red,
                        modifier = Modifier.clip(PillShape).clickable { confirmDelete = true }.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.End) {
            Box(
                Modifier.size(48.dp).clip(CircleShape)
                    .background(if (valid) cm.primary else cm.chipGray)
                    .alpha(if (valid) 1f else 0.55f)
                    .clickable(enabled = valid) { save() },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Check, "Save", tint = Color.White, modifier = Modifier.size(24.dp)) }
        }
    }

    if (confirmDelete) {
        val name = editingTask?.title ?: editingEvent?.title ?: ""
        ConfirmDialog(
            title = if (editingTask != null) "Delete task?" else "Delete event?",
            body = "\"$name\" will be permanently removed.",
            confirmText = "Delete",
            onConfirm = {
                Store.edit { st ->
                    if (editingTask != null) st.tasks.removeAll { it.id == editingTask.id }
                    if (editingEvent != null) st.events.removeAll { it.id == editingEvent.id }
                }
                confirmDelete = false
                Nav.back()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}
