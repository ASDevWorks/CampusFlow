package com.campusmate.app.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.History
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Att
import com.campusmate.app.data.Store
import com.campusmate.app.data.classesNeededForTotal
import com.campusmate.app.data.classesToRecover
import com.campusmate.app.data.fmtShort
import com.campusmate.app.data.projectedPct
import com.campusmate.app.data.safeToMiss
import com.campusmate.app.data.statsFor
import com.campusmate.app.data.weeklyTrend
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.Route
import com.campusmate.app.ui.components.AttendanceRing
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.CountChip
import com.campusmate.app.ui.components.EmptyState
import com.campusmate.app.ui.components.GradientCard
import com.campusmate.app.ui.components.Pill
import com.campusmate.app.ui.components.SectionRow
import com.campusmate.app.ui.components.Stepper
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.cm

@Composable
fun AttendanceScreen(courseId: String) {
    val s by Store.state.collectAsState()
    val course = s.courses.find { it.id == courseId }
    val target = s.settings.target
    val stats = statsFor(s, courseId)
    var miss by remember(courseId) { mutableStateOf(0) }
    val weeks = weeklyTrend(s, courseId)
    var selectedWeek by remember(courseId) { mutableStateOf(5) }
    var recFilter by remember(courseId) { mutableStateOf("All") }

    if (course == null) {
        CmPage(navBar = true) { TopBar("Attendance", onBack = { Nav.back() }) }
        return
    }

    val goal = classesNeededForTotal(course.totalLectures, stats.present, stats.held, target)
    val maxMiss = goal?.remaining ?: 30
    val simulatedMiss = miss.coerceAtMost(maxMiss)
    val projected = projectedPct(stats.present, stats.held, simulatedMiss)
    val projectedAtTarget = stats.held + simulatedMiss > 0 && stats.present * 100 >= (stats.held + simulatedMiss) * target
    val safe = safeToMiss(stats.present, stats.held, target).let { available ->
        goal?.remaining?.let { available.coerceAtMost(it) } ?: available
    }
    val atTarget = stats.held > 0 && stats.present * 100 >= stats.held * target
    val lineColor = cm.targetLine
    val recent = Store.attendanceRecords(s).filter { it.courseId == courseId }.sortedByDescending { it.date }
    val filtered = when (recFilter) {
        "Present" -> recent.filter { it.status == Att.P }
        "Absent" -> recent.filter { it.status == Att.A }
        else -> recent
    }

    CmPage(navBar = true) {
        TopBar("Attendance", "${course.name} · Minimum $target%", onBack = { Nav.back() })
        Spacer(Modifier.height(16.dp))

        CmCard {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                AttendanceRing(stats.pct, size = 116.dp, stroke = 11.dp, label = "COURSE", target = target)
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    Text("${stats.present} of ${stats.held} classes attended", style = CmType.h3, color = cm.ink)
                    Spacer(Modifier.height(4.dp))
                    Text("You have missed ${stats.absent} classes so far.", style = CmType.small, color = cm.muted)
                    Spacer(Modifier.height(8.dp))
                    Pill(if (atTarget) "On track" else "At risk",
                        if (atTarget) cm.greenBg else cm.redBg,
                        if (atTarget) cm.green else cm.red)
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        if (goal != null) {
            val goalColor = when {
                stats.held == 0 -> cm.primaryDark
                goal.needed == 0 -> cm.green
                goal.possible -> cm.primaryDark
                else -> cm.red
            }
            val goalBg = when {
                stats.held == 0 -> cm.chipBg
                goal.needed == 0 -> cm.greenBg
                goal.possible -> cm.chipBg
                else -> cm.redBg
            }
            CmCard {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Target by final lecture", style = CmType.h3, color = cm.ink, modifier = Modifier.weight(1f))
                        Pill(
                            when {
                                stats.held == 0 -> "Not started"
                                goal.needed == 0 -> "Target met"
                                goal.possible -> "Possible"
                                else -> "Out of reach"
                            },
                            goalBg,
                            goalColor
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        when {
                            stats.held == 0 && goal.remaining == 0 ->
                                "No classes are marked yet and no allotted lectures remain."
                            stats.held == 0 ->
                                "No classes are marked yet. ${goal.remaining} lectures remain; attend them to work toward $target%."
                            goal.needed == 0 && goal.remaining == 0 ->
                                "You're already at $target%. All ${course.totalLectures} allotted lectures are complete; 0 remain."
                            goal.needed == 0 ->
                                "You're already at $target%. No additional classes are needed to reach it; ${goal.remaining} lectures remain. Keep attending to maintain it."
                            goal.possible -> {
                                val classes = if (goal.needed == 1) "class" else "classes"
                                "Attend the next ${goal.needed} consecutive $classes to reach $target% by the end of the ${course.totalLectures} allotted lectures. ${goal.remaining} lectures remain."
                            }
                            goal.needed == Int.MAX_VALUE ->
                                "A $target% target is no longer possible with ${goal.remaining} lectures remaining."
                            else ->
                                "You'd need ${goal.needed} consecutive classes, but only ${goal.remaining} lectures remain. The $target% target is no longer possible."
                        },
                        style = CmType.small,
                        color = cm.muted
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        GradientCard {
            Column(Modifier.padding(16.dp)) {
                Text("What if I miss classes?", style = CmType.h3, color = cm.ink)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Stepper(simulatedMiss, { miss = it }, min = 0, max = maxMiss)
                        Spacer(Modifier.height(2.dp))
                        Text("CLASSES", style = CmType.tiny, color = cm.muted)
                    }
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("$projected%", style = CmType.h1, color = cm.ink)
                        Spacer(Modifier.height(4.dp))
                        Pill(if (projectedAtTarget) "Still safe" else "Below target",
                            if (projectedAtTarget) cm.greenBg else cm.redBg,
                            if (projectedAtTarget) cm.green else cm.red)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    when {
                        stats.held == 0 -> "Mark a few classes to see your safety margin."
                        !atTarget && simulatedMiss == 0 && goal != null && !goal.possible ->
                            "The $target% target is out of reach with ${goal.remaining} lectures remaining. Attend as many as you can."
                        !atTarget && goal != null -> {
                            val afterMiss = classesNeededForTotal(course.totalLectures, stats.present, stats.held + simulatedMiss, target)
                            val recovery = afterMiss?.needed ?: classesToRecover(stats.present, stats.held + simulatedMiss, target)
                            val classes = if (recovery == 1) "class" else "classes"
                            if (afterMiss != null && !afterMiss.possible) {
                                "After missing $simulatedMiss, the $target% target is out of reach with ${afterMiss.remaining} lectures remaining."
                            } else {
                                val prefix = if (simulatedMiss == 0) "You're below target." else "After missing $simulatedMiss,"
                                "$prefix attend the next $recovery consecutive $classes to recover."
                            }
                        }
                        !atTarget && target >= 100 ->
                            "At a $target% target, every remaining class must be attended; an absence can no longer be recovered."
                        !atTarget -> {
                            val recovery = classesToRecover(stats.present, stats.held + simulatedMiss, target)
                            val classes = if (recovery == 1) "class" else "classes"
                            val prefix = if (simulatedMiss == 0) "You're below target." else "After missing $simulatedMiss,"
                            "$prefix attend the next $recovery consecutive $classes to recover."
                        }
                        goal?.remaining == 0 ->
                            "No allotted lectures remain; your final attendance is ${stats.pct}%."
                        safe > 0 && simulatedMiss == 0 ->
                            "You can miss up to $safe more classes and stay at $target% or above."
                        safe == 0 && simulatedMiss == 0 ->
                            "You're at $target%, but can't miss another class and stay there."
                        projectedAtTarget -> "Even after missing $simulatedMiss, you stay at $target% or above."
                        else -> if (safe == 0) "Missing $simulatedMiss drops you below $target%; no safe misses remain."
                            else "Missing $simulatedMiss drops you below $target%. You can safely miss $safe."
                    },
                    style = CmType.small, color = cm.muted
                )
            }
        }
        Spacer(Modifier.height(14.dp))

        CmCard {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Weekly trend", style = CmType.h3, color = cm.ink, modifier = Modifier.weight(1f))
                    Text("Tap a week", style = CmType.small, color = cm.faint)
                }
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth().height(130.dp)) {
                    Row(Modifier.fillMaxWidth().height(130.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                        weeks.forEachIndexed { i, w ->
                            val frac = if (w.held == 0) 0f else w.pct / 100f
                            Box(
                                Modifier.weight(1f).height(if (w.held == 0) 3.dp else (110 * frac).coerceAtLeast(6f).dp)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(if (i == selectedWeek) cm.primary else cm.barLight)
                                    .clickable { selectedWeek = i }
                            )
                        }
                    }
                    Canvas(Modifier.fillMaxWidth().height(130.dp)) {
                        val yy = size.height - (110.dp.toPx() * target / 100f)
                        drawLine(
                            lineColor, Offset(0f, yy), Offset(size.width, yy),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    weeks.forEachIndexed { i, w ->
                        Text(w.label, style = CmType.small, color = if (i == selectedWeek) cm.primaryDark else cm.muted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(10.dp))
                val w = weeks[selectedWeek]
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(cm.chipBg).padding(10.dp)) {
                    Text(
                        if (w.held == 0) "${w.label}: no classes · dashed line = $target% target"
                        else "${w.label}: ${w.present} of ${w.held} classes (${w.pct}%) · dashed line = $target% target",
                        style = CmType.small, color = cm.muted
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        SectionRow("Recent classes")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CountChip("All", recent.size, recFilter == "All") { recFilter = "All" }
            CountChip("Present", recent.count { it.status == Att.P }, recFilter == "Present") { recFilter = "Present" }
            CountChip("Absent", recent.count { it.status == Att.A }, recFilter == "Absent") { recFilter = "Absent" }
        }
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            EmptyState(Icons.Rounded.History, "No classes yet", "Mark P or A from the dashboard to build your history.")
        }
        filtered.take(10).forEach { r ->
            CmCard(onClick = r.slotId?.let { slotId -> { Nav.push(Route.Lecture(slotId, r.date)) } }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(if (r.status == Att.P) cm.green else cm.red),
                        contentAlignment = Alignment.Center
                    ) { Text(if (r.status == Att.P) "P" else "A", style = CmType.label, color = Color.White) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(course.name, style = CmType.title, color = cm.ink)
                        Text(fmtShort(r.date), style = CmType.small, color = cm.muted)
                    }
                    Pill(if (r.status == Att.P) "Present" else "Absent",
                        if (r.status == Att.P) cm.greenBg else cm.redBg,
                        if (r.status == Att.P) cm.green else cm.red)
                    if (r.slotId != null) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.ChevronRight, "Explore lecture", tint = cm.faint, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(8.dp))
    }
}