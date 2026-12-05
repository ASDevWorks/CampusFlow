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
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Store
import com.campusmate.app.data.iso
import com.campusmate.app.data.parseDate
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.components.CircleIcon
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.SectionRow
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.cm
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MONTH_YEAR = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
private val HOLIDAY_DATE = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)

@Composable
fun HolidayScreen() {
    val s by Store.state.collectAsState()
    var month by remember { mutableStateOf(YearMonth.now()) }
    val holidayKeys = s.holidays.toSet()
    val selectedDates = s.holidays.distinct()
        .mapNotNull { stored -> runCatching { stored to parseDate(stored) }.getOrNull() }
        .filterNot { it.second.dayOfWeek == DayOfWeek.SUNDAY }
        .sortedBy { it.second }

    CmPage(navBar = false) {
        TopBar("Holidays", onBack = { Nav.back() })
        Spacer(Modifier.height(16.dp))

        Text(
            "Sundays are already holidays and cannot be selected. Holidays are not counted in attendance.",
            style = CmType.small,
            color = cm.muted
        )
        Spacer(Modifier.height(16.dp))

        CmCard {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    CircleIcon(
                        Icons.Rounded.ChevronLeft,
                        { month = month.minusMonths(1) },
                        size = 38.dp,
                        contentDesc = "Previous month"
                    )
                    Text(
                        month.format(MONTH_YEAR),
                        style = CmType.h3,
                        color = cm.ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    CircleIcon(
                        Icons.Rounded.ChevronRight,
                        { month = month.plusMonths(1) },
                        size = 38.dp,
                        contentDesc = "Next month"
                    )
                }
                Spacer(Modifier.height(18.dp))

                val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    weekdays.forEach { day ->
                        Text(
                            day,
                            style = CmType.tiny,
                            color = if (day == "Sun") cm.faint else cm.muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                val firstDay = month.atDay(1)
                val leadingDays = firstDay.dayOfWeek.value - 1
                val daysInMonth = month.lengthOfMonth()
                val weeks = (leadingDays + daysInMonth + 6) / 7
                val today = LocalDate.now()

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(weeks) { week ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(7) { weekday ->
                                val dayIndex = week * 7 + weekday - leadingDays
                                if (dayIndex !in 0 until daysInMonth) {
                                    Spacer(Modifier.weight(1f).height(44.dp))
                                } else {
                                    val date = month.atDay(dayIndex + 1)
                                    val dateKey = iso(date)
                                    val sunday = date.dayOfWeek == DayOfWeek.SUNDAY
                                    val selected = !sunday && dateKey in holidayKeys
                                    val cellColor = when {
                                        selected -> cm.primary
                                        sunday -> cm.chipGray
                                        date == today -> cm.chipBg
                                        else -> Color.Transparent
                                    }
                                    Box(
                                        Modifier.weight(1f).height(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(cellColor)
                                            .clickable(enabled = !sunday) {
                                                Store.edit { state ->
                                                    if (dateKey in state.holidays) {
                                                        state.holidays.removeAll { it == dateKey }
                                                    } else {
                                                        state.holidays.add(dateKey)
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            date.dayOfMonth.toString(),
                                            style = CmType.bodyMed,
                                            color = when {
                                                selected -> Color.White
                                                sunday -> cm.faint
                                                else -> cm.ink
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionRow("Selected holidays")
        Spacer(Modifier.height(4.dp))
        Text("${selectedDates.size} across all months", style = CmType.small, color = cm.muted)
        Spacer(Modifier.height(12.dp))

        if (selectedDates.isEmpty()) {
            CmCard {
                Text(
                    "No holidays selected. Tap a date above to add one.",
                    style = CmType.small,
                    color = cm.muted,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                selectedDates.forEach { (stored, date) ->
                    CmCard {
                        Row(
                            Modifier.padding(start = 16.dp, top = 6.dp, end = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                date.format(HOLIDAY_DATE),
                                style = CmType.bodyMed,
                                color = cm.ink,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                Store.edit { state -> state.holidays.removeAll { it == stored } }
                            }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Remove ${date.format(HOLIDAY_DATE)}",
                                    tint = cm.red,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
