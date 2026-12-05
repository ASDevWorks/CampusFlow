package com.campusmate.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Att
import com.campusmate.app.data.ClassRecord
import com.campusmate.app.data.SlotStatus
import com.campusmate.app.data.Store
import com.campusmate.app.data.fmtRange
import com.campusmate.app.data.fmtShort
import com.campusmate.app.data.iso
import com.campusmate.app.data.slotStatus
import com.campusmate.app.data.statsFor
import com.campusmate.app.data.today
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmField
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.OngoingLabel
import com.campusmate.app.ui.components.PABigButtons
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.components.rememberSnack
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.cm

@Composable
fun LectureScreen(slotId: String, date: String) {
    val s by Store.state.collectAsState()
    val ctx = LocalContext.current
    val snack = rememberSnack()
    val slot = s.slots.find { it.id == slotId }
    val course = s.courses.find { it.id == slot?.courseId }
    val rec = s.records.find { it.slotId == slotId && it.date == date }
    val stats = slot?.let { statsFor(s, it.courseId) }

    var topic by remember(slotId, date) { mutableStateOf(rec?.topic ?: "") }
    var desc by remember(slotId, date) { mutableStateOf(rec?.desc ?: "") }
    val media = remember(slotId, date) { mutableStateListOf<String>().apply { rec?.media?.let { addAll(it) } } }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            val name = Store.importMedia(it)
            if (name != null) media.add(name) else snack("Could not import file")
        }
    }

    if (slot == null || course == null) {
        CmPage(navBar = false) { TopBar("Lecture details", onBack = { Nav.back() }) }
        return
    }

    fun saveNotes() {
        Store.edit { st ->
            val r = st.records.find { it.slotId == slotId && it.date == date }
                ?: ClassRecord(courseId = slot.courseId, slotId = slotId, date = date, status = null).also { st.records.add(it) }
            r.topic = topic.trim()
            r.desc = desc.trim()
            r.media.clear()
            r.media.addAll(media)
        }
    }

    fun saveAndBack() {
        saveNotes()
        Nav.back()
    }

    BackHandler { saveAndBack() }

    fun mark(status: Att) {
        Store.mark(slotId, date, status)
        snack(if (status == Att.P) "Marked present" else "Marked absent")
    }

    CmPage(navBar = false) {
        TopBar("Lecture details", onBack = { saveAndBack() }) {
            IconButton(onClick = {
                saveNotes()
                snack("Lecture notes saved")
            }) {
                Icon(Icons.Rounded.Check, "Save lecture notes", tint = cm.primaryDark)
            }
        }
        Spacer(Modifier.height(16.dp))

        CmCard {
            Column(Modifier.padding(16.dp)) {
                if (date == iso(today()) && slotStatus(slot) == SlotStatus.ONGOING) {
                    OngoingLabel(); Spacer(Modifier.height(6.dp))
                }
                Text(course.name, style = CmType.h2, color = cm.ink)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AccessTime, null, tint = cm.muted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(fmtRange(slot.start, slot.end), style = CmType.small, color = cm.muted)
                    Spacer(Modifier.width(14.dp))
                    Icon(Icons.Rounded.LocationOn, null, tint = cm.muted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(slot.room, style = CmType.small, color = cm.muted)
                    Spacer(Modifier.width(14.dp))
                    Text(fmtShort(date), style = CmType.small, color = cm.faint)
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        CmCard {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Attendance", style = CmType.h3, color = cm.ink, modifier = Modifier.weight(1f))
                    Text("${stats?.present ?: 0} of ${stats?.held ?: 0} attended", style = CmType.label, color = cm.primaryDark)
                }
                Spacer(Modifier.height(12.dp))
                PABigButtons(selected = rec?.status, onP = { mark(Att.P) }, onA = { mark(Att.A) })
            }
        }
        Spacer(Modifier.height(14.dp))

        CmCard {
            Column(Modifier.padding(16.dp)) {
                CmField("Topic :", topic, { topic = it }, placeholder = "What was covered?")
                Spacer(Modifier.height(14.dp))
                CmField("Description :", desc, { desc = it }, placeholder = "Key points, homework…", singleLine = false, minLines = 2)
                Spacer(Modifier.height(14.dp))
                Text("Media :", style = CmType.label, color = cm.ink)
                Spacer(Modifier.height(8.dp))
                media.forEach { name ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(cm.chipBg)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.InsertDriveFile, null, tint = cm.primaryDark, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(name, style = CmType.small, color = cm.ink, modifier = Modifier.weight(1f))
                        IconButton(onClick = { media.remove(name) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, "Remove", tint = cm.red, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                val dashColor = cm.fieldBorder
                Box(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cm.chipBg.copy(alpha = 0.4f))
                        .drawBehind {
                            val sw = 1.5.dp.toPx()
                            drawRoundRect(
                                color = dashColor,
                                topLeft = Offset(sw / 2, sw / 2),
                                size = Size(size.width - sw, size.height - sw),
                                cornerRadius = CornerRadius(14.dp.toPx()),
                                style = Stroke(width = sw, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                            )
                        }
                        .clickable { picker.launch(arrayOf("*/*")) }.padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.UploadFile, null, tint = cm.primary, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("Tap to choose photos, PDFs or files", style = CmType.chip, color = cm.primaryDark)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}