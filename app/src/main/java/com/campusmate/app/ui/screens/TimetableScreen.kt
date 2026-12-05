package com.campusmate.app.ui.screens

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
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventBusy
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Att
import com.campusmate.app.data.CourseColors
import com.campusmate.app.data.DayNames
import com.campusmate.app.data.DayNamesFull
import com.campusmate.app.data.SlotStatus
import com.campusmate.app.data.Store
import com.campusmate.app.data.fmtRange
import com.campusmate.app.data.fmtTime
import com.campusmate.app.data.iso
import com.campusmate.app.data.slotStatus
import com.campusmate.app.data.slotsFor
import com.campusmate.app.data.statsFor
import com.campusmate.app.data.today
import com.campusmate.app.data.weekStart
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.Route
import com.campusmate.app.ui.components.AttendanceRing
import com.campusmate.app.ui.components.CircleIcon
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmDropdown
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.EmptyState
import com.campusmate.app.ui.components.Pill
import com.campusmate.app.ui.components.SectionRow
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.cm
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TimetableScreen() {
    val s by Store.state.collectAsState()
    var weekOffset by remember { mutableStateOf(0) }
    val week = weekStart(today()).plusWeeks(weekOffset.toLong())
    var selectedDay by remember { mutableStateOf(week.plusDays((today().dayOfWeek.value - 1).coerceAtMost(5).toLong())) }
    var courseFilter by remember { mutableStateOf<String?>(s.courses.firstOrNull()?.id) }

    val course = s.courses.find { it.id == courseFilter }
    val stats = if (course != null) statsFor(s, course.id) else {
        val all = s.courses.map { statsFor(s, it.id) }
        com.campusmate.app.data.Stats(all.sumOf { it.held }, all.sumOf { it.present })
    }
    val target = s.settings.target
    val daySlots = slotsFor(s, selectedDay).filter { courseFilter == null || it.courseId == courseFilter }
    val weekLabel = "${week.dayOfMonth} – ${week.plusDays(5).dayOfMonth} ${week.plusDays(5).format(DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH))}"

    CmPage(navBar = true) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Week of $weekLabel", style = CmType.small, color = cm.muted)
                Text("Timetable", style = CmType.h1, color = cm.ink)
            }
            CircleIcon(Icons.Rounded.ChevronLeft, { weekOffset--; selectedDay = week.minusWeeks(1) }, size = 34.dp, contentDesc = "Previous week")
            Spacer(Modifier.width(6.dp))
            CircleIcon(Icons.Rounded.ChevronRight, { weekOffset++; selectedDay = week.plusWeeks(1) }, size = 34.dp, contentDesc = "Next week")
        }
        Spacer(Modifier.height(16.dp))

        Text("Course", style = CmType.label, color = cm.ink)
        Spacer(Modifier.height(6.dp))
        CmDropdown(
            value = course?.name ?: "All courses",
            options = listOf("All courses") + s.courses.map { it.name },
            onSelect = { name -> courseFilter = s.courses.find { it.name == name }?.id },
            dotColor = course?.let { Color(CourseColors[it.color % CourseColors.size]) } ?: cm.pink
        )
        Spacer(Modifier.height(14.dp))

        CmCard {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                AttendanceRing(stats.pct, size = 100.dp, stroke = 9.dp, target = target)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("${stats.present} of ${stats.held} classes attended", style = CmType.title, color = cm.ink)
                    Spacer(Modifier.height(4.dp))
                    Text("Minimum required is $target%.", style = CmType.small, color = cm.muted)
                    Spacer(Modifier.height(6.dp))
                    Pill(if (stats.pct >= target) "On track" else "At risk",
                        if (stats.pct >= target) cm.greenBg else cm.redBg,
                        if (stats.pct >= target) cm.green else cm.red)
                    if (course != null) {
                        Spacer(Modifier.height(8.dp))
                        Text("View full stats ›", style = CmType.label, color = cm.primaryDark,
                            modifier = Modifier.clickable { Nav.push(Route.Attendance(course.id)) })
                    }
                }
            }
        }
        if (courseFilter == null && s.courses.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            s.courses.forEach { c ->
                val st = statsFor(s, c.id)
                CmCard(onClick = { Nav.push(Route.Attendance(c.id)) }) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(CourseColors[c.color % CourseColors.size])))
                        Spacer(Modifier.width(10.dp))
                        Text(c.name, style = CmType.bodyMed, color = cm.ink, modifier = Modifier.weight(1f))
                        Text("${st.pct}%", style = CmType.title, color = if (st.pct >= target) cm.green else cm.red)
                        Icon(Icons.Rounded.ChevronRight, null, tint = cm.faint, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (0..5).forEach { i ->
                val d = week.plusDays(i.toLong())
                val sel = d == selectedDay
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .background(if (sel) cm.primary else cm.surface)
                        .clickable { selectedDay = d }.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(DayNames[i], style = CmType.chip, color = if (sel) Color.White.copy(alpha = 0.85f) else cm.muted)
                    Spacer(Modifier.height(2.dp))
                    Text("${d.dayOfMonth}", style = CmType.title, color = if (sel) Color.White else cm.ink)
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        val dayLabel = if (selectedDay == today()) "Today" else selectedDay.format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))
        SectionRow("$dayLabel · ${DayNamesFull[selectedDay.dayOfWeek.value - 1]} · ${daySlots.size} ${if (daySlots.size == 1) "class" else "classes"}")
        Spacer(Modifier.height(12.dp))
        if (daySlots.isEmpty()) {
            EmptyState(Icons.Rounded.EventBusy, "No classes", "Nothing scheduled for ${DayNamesFull[selectedDay.dayOfWeek.value - 1]}.")
        }
        daySlots.forEach { slot ->
            val c = s.courses.find { it.id == slot.courseId }
            val rec = s.records.find { it.slotId == slot.id && it.date == iso(selectedDay) }
            val st = if (selectedDay == today()) slotStatus(slot) else if (selectedDay.isBefore(today())) SlotStatus.DONE else SlotStatus.LATER
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.width(56.dp), horizontalAlignment = Alignment.End) {
                    val t = fmtTime(slot.start, true)
                    Text(t.substringBefore(" "), style = CmType.title, color = cm.ink)
                    Text(t.substringAfter(" "), style = CmType.tiny, color = cm.muted)
                }
                Spacer(Modifier.width(10.dp))
                CmCard(onClick = { Nav.push(Route.Lecture(slot.id, iso(selectedDay))) }, modifier = Modifier.weight(1f)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(c?.name ?: "Class", style = CmType.title, color = cm.ink)
                            Spacer(Modifier.height(3.dp))
                            Text("${fmtRange(slot.start, slot.end)} · ${slot.room}", style = CmType.small, color = cm.muted)
                        }
                        when {
                            rec?.status == Att.P -> Pill("Present", cm.greenBg, cm.green)
                            rec?.status == Att.A -> Pill("Absent", cm.redBg, cm.red)
                            st == SlotStatus.ONGOING -> Pill("Ongoing", cm.greenBg, cm.green)
                            st == SlotStatus.LATER -> Pill("Later", cm.chipGray, cm.chipGrayText)
                            else -> Pill("Ended", cm.chipGray, cm.chipGrayText)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(8.dp))
    }
}