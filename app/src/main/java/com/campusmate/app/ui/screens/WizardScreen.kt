package com.campusmate.app.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.campusmate.app.data.Att
import com.campusmate.app.data.ClassRecord
import com.campusmate.app.data.Course
import com.campusmate.app.data.CourseColors
import com.campusmate.app.data.DayNames
import com.campusmate.app.data.DayNamesFull
import com.campusmate.app.data.Slot
import com.campusmate.app.data.Store
import com.campusmate.app.data.fmtTime
import com.campusmate.app.data.iso
import com.campusmate.app.data.newId
import com.campusmate.app.data.today
import com.campusmate.app.data.weekday
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.Route
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmDropdown
import com.campusmate.app.ui.components.CmField
import com.campusmate.app.ui.components.CmProgress
import com.campusmate.app.ui.components.CmTimeField
import com.campusmate.app.ui.components.GradientCard
import com.campusmate.app.ui.components.IntField
import com.campusmate.app.ui.components.PrimaryButton
import com.campusmate.app.ui.components.SecondaryButton
import com.campusmate.app.ui.components.SectionRow
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.components.rememberSnack
import com.campusmate.app.ui.theme.CardShape
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.cm

private val StepNames = listOf("Courses", "Schedule", "Attendance")

private fun courseColor(idx: Int): Color = Color(CourseColors[idx.mod(CourseColors.size)])

@Composable
fun WizardScreen(fromOnboarding: Boolean) {
    val snack = rememberSnack()
    var step by remember { mutableStateOf(1) }
    val courses = remember { mutableStateListOf<Course>().apply { addAll(Store.state.value.courses.map { it.copy() }) } }
    val slots = remember { mutableStateListOf<Slot>().apply { addAll(Store.state.value.slots.map { it.copy() }) } }

    var newName by remember { mutableStateOf("") }
    var newColor by remember { mutableStateOf(0) }
    var newTotal by remember { mutableStateOf<Int?>(null) }

    var day by remember { mutableStateOf(1) }
    var showDialog by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<Slot?>(null) }

    var alreadyStarted by remember { mutableStateOf(false) }
    val past = remember { mutableStateMapOf<String, Pair<Int, Int>>() }

    fun save() {
        Store.edit { st ->
            st.courses.clear()
            st.courses.addAll(courses)
            st.slots.clear()
            st.slots.addAll(slots)
            if (alreadyStarted) {
                val holidays = st.holidays.toSet()
                courses.forEach { c ->
                    val (attended, held) = past[c.id] ?: (0 to 0)
                    if (held > 0) {
                        st.records.removeAll { it.courseId == c.id && it.slotId == null }
                        val courseSlots = slots.filter { it.courseId == c.id }
                        var d = today().minusDays(1)
                        var made = 0
                        var guard = 0
                        while (made < held && guard < 10000) {
                            guard++
                            val date = iso(d)
                            if (weekday(d) != 7 && date !in holidays) {
                                if (courseSlots.isEmpty()) {
                                    st.records.add(ClassRecord(
                                        courseId = c.id, slotId = null, date = date,
                                        status = if (made < attended) Att.P else Att.A
                                    ))
                                    made++
                                } else {
                                    val matching = courseSlots.filter { it.day == weekday(d) }
                                    if (matching.isNotEmpty()) {
                                        st.records.add(ClassRecord(
                                            courseId = c.id, slotId = matching[made % matching.size].id, date = date,
                                            status = if (made < attended) Att.P else Att.A
                                        ))
                                        made++
                                    }
                                }
                            }
                            d = d.minusDays(1)
                        }
                    }
                }
            }
            if (fromOnboarding) st.settings.onboarded = true
        }
        snack("Timetable saved")
        if (fromOnboarding) Nav.reset(Route.Home) else Nav.back()
    }

    fun advance() {
        when (step) {
            1 -> step = 2
            2 -> step = 3
            else -> save()
        }
    }

    Column(
        Modifier.fillMaxSize().background(cm.bg).statusBarsPadding().navigationBarsPadding().imePadding().padding(horizontal = 20.dp)
    ) {
        TopBar("Manage timetable", "Step $step of 3 · ${StepNames[step - 1]}", onBack = { if (step > 1) step-- else Nav.back() })
        Spacer(Modifier.height(12.dp))
        CmProgress(step / 3f, height = 6.dp)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StepNames.forEachIndexed { i, label ->
                val n = i + 1
                val done = n < step
                val current = n == step
                val bg = if (done) cm.greenBg else if (current) cm.primary else cm.surface
                val fg = if (done) cm.green else if (current) Color.White else cm.muted
                Box(
                    Modifier.weight(1f).clip(PillShape).background(bg)
                        .clickable(enabled = done) { step = n }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (done) "✓ $label" else "$n $label", style = CmType.chip, color = fg)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            when (step) {
                1 -> {
                    GradientCard {
                        Text(
                            "Start by adding every course you take this semester. You can set venues and times next.",
                            style = CmType.label, color = cm.ink, modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    CmCard {
                        Column(Modifier.padding(16.dp)) {
                            Text("Add a course", style = CmType.h3, color = cm.ink)
                            Spacer(Modifier.height(12.dp))
                            CmField("Course name", newName, { newName = it }, placeholder = "e.g. Data Structures")
                            Spacer(Modifier.height(12.dp))
                            Text("Colour", style = CmType.label, color = cm.ink)
                            Spacer(Modifier.height(8.dp))
                            WizardColorDots(selected = newColor, onSelect = { newColor = it })
                            Spacer(Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Total lectures", style = CmType.bodyMed, color = cm.ink)
                                    Text("optional", style = CmType.small, color = cm.muted)
                                }
                                WizardIntInput(newTotal, { newTotal = it }, min = 1, max = 999)
                            }
                            Spacer(Modifier.height(14.dp))
                            PrimaryButton(
                                "+ Add course",
                                enabled = newName.isNotBlank(),
                                onClick = {
                                    courses.add(Course(newId(), newName.trim(), newColor, newTotal))
                                    newName = ""
                                    newTotal = null
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    SectionRow("Your courses (${courses.size})")
                    Spacer(Modifier.height(10.dp))
                    if (courses.isEmpty()) {
                        Text("No courses yet — add your first course above.", style = CmType.small, color = cm.muted)
                        Spacer(Modifier.height(8.dp))
                    } else {
                        courses.forEachIndexed { idx, c ->
                            val perWeek = slots.count { it.courseId == c.id }
                            CmCard {
                                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(10.dp).clip(CircleShape).background(courseColor(c.color)))
                                        Spacer(Modifier.width(10.dp))
                                        Text(c.name, style = CmType.title, color = cm.ink, modifier = Modifier.weight(1f))
                                        IconButton(onClick = {
                                            slots.removeAll { it.courseId == c.id }
                                            courses.removeAt(idx)
                                            snack("Course removed")
                                        }) {
                                            Icon(Icons.Rounded.DeleteOutline, "Remove course", tint = cm.red, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("Total lectures", style = CmType.bodyMed, color = cm.ink)
                                            Text(
                                                if (c.totalLectures == null) "Not set · $perWeek per week" else "$perWeek per week",
                                                style = CmType.small, color = cm.muted
                                            )
                                        }
                                        WizardIntInput(
                                            c.totalLectures,
                                            { v -> courses[idx] = c.copy(totalLectures = v) },
                                            min = 1, max = 999
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
                2 -> {
                    GradientCard {
                        Text(
                            "Pick a day, then add each lecture with its time and venue. Use \"Repeat on\" to add the same lecture to several days at once.",
                            style = CmType.label, color = cm.ink, modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DayNames.forEachIndexed { i, name ->
                            val d = i + 1
                            val sel = d == day
                            val count = slots.count { it.day == d }
                            Column(
                                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                                    .background(if (sel) cm.primary else cm.surface)
                                    .clickable { day = d }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(name, style = CmType.tiny, color = if (sel) Color.White else cm.ink)
                                Spacer(Modifier.height(3.dp))
                                Text("$count", style = CmType.chip, color = if (sel) Color.White else cm.muted)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    val daySlots = slots.filter { it.day == day }.sortedBy { it.start }
                    Text("${DayNamesFull[day - 1]} · ${daySlots.size} lectures", style = CmType.h3, color = cm.ink)
                    Spacer(Modifier.height(10.dp))
                    daySlots.forEach { sl ->
                        val c = courses.find { it.id == sl.courseId }
                        CmCard {
                            Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(courseColor(c?.color ?: 0)))
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(c?.name ?: "Course", style = CmType.title, color = cm.ink)
                                    Text("${fmtTime(sl.start, true)} – ${fmtTime(sl.end, true)} · ${sl.room}", style = CmType.small, color = cm.muted)
                                }
                                IconButton(onClick = { editingSlot = sl; showDialog = true }) {
                                    Icon(Icons.Rounded.Edit, "Edit lecture", tint = cm.primaryDark, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { slots.remove(sl) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Remove lecture", tint = cm.red, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    val dashColor = cm.fieldBorder
                    Box(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .drawBehind {
                                val sw = 1.5.dp.toPx()
                                drawRoundRect(
                                    color = dashColor,
                                    topLeft = Offset(sw / 2, sw / 2),
                                    size = Size(size.width - sw, size.height - sw),
                                    cornerRadius = CornerRadius(16.dp.toPx() - sw / 2),
                                    style = Stroke(width = sw, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                                )
                            }
                            .clickable { editingSlot = null; showDialog = true }
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+ Add lecture", style = CmType.title, color = cm.primaryDark)
                    }
                    Spacer(Modifier.height(8.dp))
                }
                else -> {
                    if (courses.isEmpty() && slots.isEmpty()) {
                        CmCard {
                            Column(Modifier.padding(16.dp)) {
                                Text("No timetable added", style = CmType.h3, color = cm.ink)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Skip setup and save now, or go back to add your courses and lectures.",
                                    style = CmType.bodyMed, color = cm.muted
                                )
                                Spacer(Modifier.height(12.dp))
                                SecondaryButton(
                                    "Skip & save",
                                    onClick = { save() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                    GradientCard {
                        Text(
                            "Has your semester already started? If Yes, then give the past attendance data to sync.",
                            style = CmType.label, color = cm.ink, modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(true to "Already started", false to "Not started yet").forEach { (value, label) ->
                            val sel = alreadyStarted == value
                            Box(
                                Modifier.weight(1f).height(48.dp).clip(PillShape)
                                    .background(if (sel) cm.primary else cm.surface)
                                    .clickable { alreadyStarted = value },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, style = CmType.title, color = if (sel) Color.White else cm.primaryDark)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (!alreadyStarted) {
                        CmCard {
                            Text(
                                "No problem. Your attendance starts at zero and builds up as you mark P or A for each class.",
                                style = CmType.bodyMed, color = cm.muted, textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(20.dp)
                            )
                        }
                    } else {
                        courses.forEach { c ->
                            val (attended, held) = past[c.id] ?: (0 to 0)
                            CmCard {
                                Column(Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(10.dp).clip(CircleShape).background(courseColor(c.color)))
                                        Spacer(Modifier.width(10.dp))
                                        Text(c.name, style = CmType.title, color = cm.ink, modifier = Modifier.weight(1f))
                                        if (held > 0) {
                                            Text("${(attended * 100.0 / held).toInt()}%", style = CmType.chip, color = if (attended * 100 >= held * 75) cm.green else cm.red)
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Total held", style = CmType.bodyMed, color = cm.ink, modifier = Modifier.weight(1f))
                                        WizardIntInput(
                                            held,
                                            { v ->
                                                val nextHeld = (v ?: 0).coerceIn(0, 999)
                                                past[c.id] = attended.coerceAtMost(nextHeld) to nextHeld
                                            },
                                            min = 0, max = 999, blankToNull = false
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Attended", style = CmType.bodyMed, color = cm.ink, modifier = Modifier.weight(1f))
                                        WizardIntInput(
                                            attended,
                                            { v -> past[c.id] = (v ?: 0).coerceIn(0, held) to held },
                                            min = 0, max = held, blankToNull = false
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            SecondaryButton(if (step == 1) "Cancel" else "Back", onClick = { if (step > 1) step-- else Nav.back() })
            Spacer(Modifier.width(12.dp))
            PrimaryButton(
                if (step == 3) "Save" else "Next",
                modifier = Modifier.weight(1f),
                onClick = { advance() }
            )
        }
    }

    if (showDialog) {
        LectureDialog(
            slot = editingSlot,
            courses = courses,
            defaultDay = day,
            snack = snack,
            onDismiss = { showDialog = false },
            onSave = { courseId, start, end, room, days ->
                val ed = editingSlot
                if (ed == null) {
                    days.sorted().forEach { d -> slots.add(Slot(newId(), courseId, d, start, end, room)) }
                } else {
                    val i = slots.indexOfFirst { it.id == ed.id }
                    if (i >= 0) slots[i] = ed.copy(courseId = courseId, start = start, end = end, room = room)
                }
                showDialog = false
            }
        )
    }
}

@Composable
private fun WizardIntInput(
    value: Int?,
    onValueChange: (Int?) -> Unit,
    min: Int = 0,
    max: Int = 999,
    blankToNull: Boolean = true
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        val canDecrease = value != null && (value > min || blankToNull)
        Box(
            Modifier.size(32.dp).clip(CircleShape)
                .background(if (canDecrease) cm.chipBg else cm.surface)
                .clickable(enabled = canDecrease) {
                    onValueChange(when {
                        value == null -> null
                        value > min -> value - 1
                        blankToNull -> null
                        else -> value
                    })
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Remove, "Decrease",
                tint = if (canDecrease) cm.primaryDark else cm.faint,
                modifier = Modifier.size(16.dp)
            )
        }
        IntField(value, onValueChange = { entered ->
            val bounded = entered?.coerceIn(min, max)
            onValueChange(if (bounded == null && !blankToNull) 0 else bounded)
        })
        val canIncrease = (value ?: min) < max
        Box(
            Modifier.size(32.dp).clip(CircleShape)
                .background(if (canIncrease) cm.chipBg else cm.surface)
                .clickable(enabled = canIncrease) {
                    onValueChange(if (value == null) min else (value + 1).coerceAtMost(max))
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Add, "Increase",
                tint = if (canIncrease) cm.primaryDark else cm.faint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun WizardColorDots(selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        CourseColors.forEachIndexed { i, c ->
            val sel = i == selected
            Box(
                Modifier.size(43.dp).clip(CircleShape).clickable { onSelect(i) }
                    .then(if (sel) Modifier.border(2.5.dp, cm.ink, CircleShape) else Modifier)
                    .padding(if (sel) 3.dp else 5.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(Color(c)))
            }
        }
    }
}

@Composable
private fun LectureDialog(
    slot: Slot?,
    courses: List<Course>,
    defaultDay: Int,
    snack: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (courseId: String, start: Int, end: Int, room: String, days: List<Int>) -> Unit
) {
    var courseIdx by remember {
        mutableStateOf(slot?.let { s -> courses.indexOfFirst { it.id == s.courseId } }?.takeIf { it >= 0 } ?: 0)
    }
    var start by remember { mutableStateOf(slot?.start ?: 9 * 60) }
    var end by remember { mutableStateOf(slot?.end ?: 10 * 60) }
    var room by remember { mutableStateOf(slot?.room ?: "") }
    val days = remember { mutableStateListOf(slot?.day ?: defaultDay) }
    val course = courses.getOrNull(courseIdx)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().imePadding().clip(CardShape).background(cm.surface)
                .verticalScroll(rememberScrollState()).padding(20.dp)
        ) {
            Text(if (slot == null) "Add lecture" else "Edit lecture", style = CmType.h3, color = cm.ink)
            Spacer(Modifier.height(14.dp))
            Text("Course", style = CmType.label, color = cm.ink)
            Spacer(Modifier.height(6.dp))
            CmDropdown(
                value = course?.name ?: "Select course",
                options = courses.map { it.name },
                onSelect = { name -> courseIdx = courses.indexOfFirst { it.name == name }.coerceAtLeast(0) },
                dotColor = course?.let { courseColor(it.color) }
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) { CmTimeField("Start", start, { if (it != null) start = it }) }
                Box(Modifier.weight(1f)) { CmTimeField("End", end, { if (it != null) end = it }) }
            }
            Spacer(Modifier.height(14.dp))
            CmField("Venue / room", room, { room = it }, placeholder = "e.g. Room 204")
            if (slot == null) {
                Spacer(Modifier.height(14.dp))
                Text("Repeat on", style = CmType.label, color = cm.ink)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DayNames.forEachIndexed { i, name ->
                        val d = i + 1
                        val sel = d in days
                        Box(
                            Modifier.weight(1f).clip(PillShape)
                                .background(if (sel) cm.primary else cm.chipBg)
                                .clickable {
                                    if (sel) { if (days.size > 1) days.remove(d) } else days.add(d)
                                }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(name, style = CmType.chip, color = if (sel) Color.White else cm.primaryDark)
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SecondaryButton("Cancel", onClick = onDismiss)
                Spacer(Modifier.width(12.dp))
                PrimaryButton("Save", modifier = Modifier.weight(1f), onClick = {
                    if (course == null) {
                        snack("Add a course first")
                    } else if (end <= start) {
                        snack("End time must be after start time")
                    } else {
                        onSave(course.id, start, end, room.trim(), if (slot == null) days.toList() else listOf(slot.day))
                    }
                })
            }
        }
    }
}