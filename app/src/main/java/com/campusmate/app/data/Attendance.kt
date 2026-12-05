package com.campusmate.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

data class Stats(val held: Int, val present: Int) {
    val absent: Int get() = held - present
    val pct: Int get() = if (held == 0) 0 else (present * 100.0 / held).roundToInt()
}

fun statsFor(s: AppState, courseId: String): Stats {
    val recs = Store.attendanceRecords(s).filter { it.courseId == courseId }
    return Stats(recs.size, recs.count { it.status == Att.P })
}

/** How many future classes can be missed while staying at/above target. */
fun safeToMiss(attended: Int, held: Int, target: Int): Int =
    max(0, floor(attended * 100.0 / target - held + 1e-9).toInt())

fun projectedPct(attended: Int, held: Int, miss: Int): Int =
    if (held + miss == 0) 0 else (attended * 100.0 / (held + miss)).roundToInt()

data class WeekBar(val label: String, val present: Int, val held: Int) {
    val pct: Int get() = if (held == 0) 0 else (present * 100.0 / held).roundToInt()
}

/** Last n weeks, oldest first; current week is the last bar. */
fun weeklyTrend(s: AppState, courseId: String, n: Int = 6): List<WeekBar> {
    val thisWeek = weekStart(today())
    val bars = Array(n) { WeekBar("W${it + 1}", 0, 0) }
    val pres = IntArray(n)
    Store.attendanceRecords(s).filter { it.courseId == courseId }.forEach { r ->
        val ago = ChronoUnit.WEEKS.between(weekStart(parseDate(r.date)), thisWeek).toInt()
        val idx = n - 1 - ago
        if (idx in 0 until n) {
            pres[idx] += if (r.status == Att.P) 1 else 0
            bars[idx] = WeekBar(bars[idx].label, pres[idx], bars[idx].held + 1)
        }
    }
    return bars.toList()
}

enum class SlotStatus { ONGOING, LATER, DONE }

fun slotsFor(s: AppState, date: LocalDate): List<Slot> =
    s.slots.filter { it.day == weekday(date) && it.day <= 6 }.sortedBy { it.start }

fun slotStatus(slot: Slot, mins: Int = nowMins()): SlotStatus = when {
    mins < slot.start -> SlotStatus.LATER
    mins < slot.end -> SlotStatus.ONGOING
    else -> SlotStatus.DONE
}

/** The class the widget/quick actions should show: ongoing first, else next today. */
fun currentSlot(s: AppState): Pair<Slot, SlotStatus>? {
    val date = today()
    if (iso(date) in s.holidays) return null
    val list = slotsFor(s, date).filterNot { Store.isClassCancelled(it.id, iso(date)) }
    val ongoing = list.find { slotStatus(it) == SlotStatus.ONGOING }
    if (ongoing != null) return ongoing to SlotStatus.ONGOING
    val next = list.find { slotStatus(it) == SlotStatus.LATER }
    if (next != null) return next to SlotStatus.LATER
    return null
}

fun quoteOfDay(): String = Quotes[(today().dayOfYear - 1) % Quotes.size]

/** Warning message if marking dropped the course below target, else null. */
fun attendanceWarning(s: AppState, courseId: String): String? {
    val st = statsFor(s, courseId)
    if (st.held == 0 || st.pct >= s.settings.target) return null
    val name = s.courses.find { it.id == courseId }?.name ?: "Course"
    return "$name attendance is ${st.pct}%, below your ${s.settings.target}% target."
}

/** Classes needed consecutively to climb back to target. */
fun classesToRecover(attended: Int, held: Int, target: Int): Int {
    if (target >= 100) return Int.MAX_VALUE
    var n = 0
    while ((attended + n) * 100 < target * (held + n) && n < 500) n++
    return n
}

data class AttendanceGoal(val needed: Int, val remaining: Int, val possible: Boolean)

fun classesNeededForTotal(total: Int?, attended: Int, held: Int, target: Int): AttendanceGoal? {
    if (total == null) return null
    val remaining = (total - held).coerceAtLeast(0)
    if (held > 0 && attended * 100 >= held * target) return AttendanceGoal(0, remaining, true)
    if (target >= 100) return AttendanceGoal(Int.MAX_VALUE, remaining, false)
    val needed = ceil((target * held - attended * 100).coerceAtLeast(0).toDouble() / (100 - target)).toInt()
    return AttendanceGoal(needed, remaining, needed <= remaining)
}