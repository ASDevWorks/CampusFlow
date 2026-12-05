package com.campusmate.app.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ISO = DateTimeFormatter.ISO_LOCAL_DATE
private val SHORT = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private val LONG = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)
private val MONTH_DAY = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)

fun today(): LocalDate = LocalDate.now()
fun iso(d: LocalDate): String = d.format(ISO)
fun parseDate(s: String): LocalDate = LocalDate.parse(s, ISO)
fun fmtShort(s: String): String = parseDate(s).format(SHORT)
fun fmtLong(d: LocalDate): String = d.format(LONG)
fun fmtMonthDay(s: String): String = parseDate(s).format(MONTH_DAY)
fun weekday(d: LocalDate): Int = d.dayOfWeek.value // 1 Mon … 7 Sun

fun fmtTime(mins: Int, ampm: Boolean = false): String {
    val h24 = mins / 60
    val m = mins % 60
    if (!ampm) return String.format(Locale.US, "%d:%02d", h24, m)
    val ap = if (h24 < 12) "AM" else "PM"
    val h = when (h24 % 12) { 0 -> 12; else -> h24 % 12 }
    return String.format(Locale.US, "%d:%02d %s", h, m, ap)
}

fun fmtRange(start: Int, end: Int, ampm: Boolean = false): String =
    "${fmtTime(start, ampm)} – ${fmtTime(end, ampm)}"

fun nowMins(): Int = LocalTime.now().let { it.hour * 60 + it.minute }

val DayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
val DayNamesFull = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

/** Monday of the week containing d. */
fun weekStart(d: LocalDate): LocalDate = d.with(DayOfWeek.MONDAY)

/** "Due today · 6:00 PM", "Overdue · 8 Nov", "Due tomorrow · 11 Nov" */
fun dueLabel(date: String, time: Int?): String {
    val d = parseDate(date)
    val t = today()
    val timePart = time?.let { " · ${fmtTime(it, true)}" } ?: ""
    return when {
        d.isBefore(t) -> "Overdue · ${fmtShort(date)}"
        d == t -> "Due today$timePart"
        d == t.plusDays(1) -> "Due tomorrow · ${fmtShort(date)}"
        else -> "Due ${fmtShort(date)}$timePart"
    }
}