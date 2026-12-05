package com.campusmate.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.CourseColors
import com.campusmate.app.data.Priority
import com.campusmate.app.data.Profile
import com.campusmate.app.data.Store
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.Route
import com.campusmate.app.ui.components.AttendanceRing
import com.campusmate.app.ui.components.Avatar
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmChip
import com.campusmate.app.ui.components.CmDropdown
import com.campusmate.app.ui.components.CmField
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.CmSwitch
import com.campusmate.app.ui.components.GradientCard
import com.campusmate.app.ui.components.OngoingLabel
import com.campusmate.app.ui.components.PACircles
import com.campusmate.app.ui.components.Pill
import com.campusmate.app.ui.components.PrimaryButton
import com.campusmate.app.ui.components.PriorityBadge
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.components.rememberSnack
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.cm
import kotlinx.coroutines.launch

private val SlideTitles = listOf(
    "Your day, at a glance",
    "Never fall below 75%",
    "Tasks, notes & events, together"
)

private val SlideBodies = listOf(
    "See today's classes, mark attendance in one tap and keep every lecture note in one place.",
    "Track attendance per course, spot weekly trends and know exactly how many classes you can safely miss.",
    "Capture tasks with reminders, save links, notes and media, and get notified before classes and events."
)

@Composable
fun OnboardingScreen() {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().background(cm.bg).statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
            Text(
                "Skip", style = CmType.label, color = cm.primaryDark,
                modifier = Modifier.clip(PillShape).clickable { Nav.push(Route.ProfileSetup) }.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                when (page) {
                    0 -> DaySlideArt()
                    1 -> AttendanceSlideArt()
                    else -> TogetherSlideArt()
                }
                Spacer(Modifier.height(28.dp))
                Text(SlideTitles[page], style = CmType.h1, color = cm.ink, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text(SlideBodies[page], style = CmType.body, color = cm.muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { i ->
                val active = pagerState.currentPage == i
                val w by animateDpAsState(targetValue = if (active) 24.dp else 8.dp, label = "indicator")
                Box(
                    Modifier.clip(PillShape).clickable { scope.launch { pagerState.animateScrollToPage(i) } }.padding(horizontal = 4.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.width(w).height(8.dp).clip(PillShape).background(if (active) cm.primary else cm.fieldBorder))
                }
            }
        }
        PrimaryButton(
            text = if (pagerState.currentPage == 2) "Get started" else "Next",
            onClick = {
                if (pagerState.currentPage < 2) scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                else Nav.push(Route.ProfileSetup)
            }
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun DaySlideArt() {
    GradientCard {
        Column(Modifier.padding(16.dp)) {
            CmCard {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        OngoingLabel()
                        Spacer(Modifier.height(6.dp))
                        Text("Engineering Physics", style = CmType.title, color = cm.ink)
                        Text("9:00 – 10:00 · Room 204", style = CmType.small, color = cm.muted)
                    }
                    Spacer(Modifier.width(8.dp))
                    PACircles(onP = {}, onA = {})
                }
            }
            Spacer(Modifier.height(10.dp))
            CmCard {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Mathematics · 11:00", style = CmType.bodyMed, color = cm.ink, modifier = Modifier.weight(1f))
                    Pill("Later", cm.chipGray, cm.chipGrayText)
                }
            }
        }
    }
}

@Composable
private fun AttendanceSlideArt() {
    CmCard {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AttendanceRing(pct = 82, size = 130.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("18 of 22 classes", style = CmType.title, color = cm.ink)
                Text("attended", style = CmType.small, color = cm.muted)
                Spacer(Modifier.height(8.dp))
                Pill("On track", cm.greenBg, cm.green)
            }
        }
    }
}

@Composable
private fun TogetherSlideArt() {
    CmCard {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckBoxOutlineBlank, null, tint = cm.primary, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text("Submit physics report", style = CmType.bodyMed, color = cm.ink, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                PriorityBadge(Priority.HIGH)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Description, null, tint = cm.amber, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text("Viva questions to revise", style = CmType.bodyMed, color = cm.ink, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Event, null, tint = cm.pink, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text("Hackathon kickoff · 5:00 PM", style = CmType.bodyMed, color = cm.ink, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ProfileSetupScreen() {
    val initial = Store.state.value.profile
    val snack = rememberSnack()
    var name by remember { mutableStateOf(initial.name) }
    var program by remember { mutableStateOf(initial.program) }
    var year by remember { mutableStateOf(initial.year) }
    var semester by remember { mutableStateOf(initial.semester) }
    var color by remember { mutableStateOf(initial.avatarColor) }
    var classReminder by remember { mutableStateOf(Store.state.value.settings.classReminder) }
    var reminderMins by remember { mutableStateOf(Store.state.value.settings.reminderMins) }
    val initials = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "?" }

    val importBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            if (Store.importFrom(it)) {
                val imported = Store.state.value
                if (imported.settings.onboarded) {
                    Nav.reset(Route.Home)
                    snack("Backup restored")
                } else if (imported.profile.name.isBlank() || imported.profile.semester.isBlank()) {
                    name = imported.profile.name
                    program = imported.profile.program
                    year = imported.profile.year
                    semester = imported.profile.semester
                    color = imported.profile.avatarColor
                    classReminder = imported.settings.classReminder
                    reminderMins = imported.settings.reminderMins
                    Nav.reset(Route.ProfileSetup)
                    snack("Backup restored — finish setting up your profile")
                } else {
                    Nav.reset(Route.Wizard(fromOnboarding = true))
                    snack("Backup restored — continue setting up your timetable")
                }
            } else {
                snack("Import failed — choose a valid CampusMate JSON backup")
            }
        }
    }

    CmPage {
        TopBar("Set up your profile", "Tell us a little about you", onBack = { Nav.back() })
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Avatar(initials = initials, colorIdx = color, size = 88.dp)
        }
        Spacer(Modifier.height(20.dp))
        Text("Avatar colour", style = CmType.label, color = cm.ink)
        Spacer(Modifier.height(10.dp))
        ColorDotsRow(selected = color, onSelect = { color = it })
        Spacer(Modifier.height(20.dp))
        CmField("Your name", name, { name = it }, placeholder = "e.g. Aditya")
        Spacer(Modifier.height(14.dp))
        CmField("Program / branch", program, { program = it }, placeholder = "e.g. B.Tech Computer Science")
        Spacer(Modifier.height(14.dp))
        Text("Year", style = CmType.label, color = cm.ink)
        Spacer(Modifier.height(6.dp))
        CmDropdown(
            value = year.ifEmpty { "Select year" },
            options = listOf("First year", "Second year", "Third year", "Fourth year"),
            onSelect = { year = it }
        )
        Spacer(Modifier.height(14.dp))
        Text("Semester", style = CmType.label, color = cm.ink)
        Spacer(Modifier.height(6.dp))
        CmDropdown(
            value = semester.ifEmpty { "Select semester" },
            options = listOf(
                "Semester 1", "Semester 2", "Semester 3", "Semester 4",
                "Semester 5", "Semester 6", "Semester 7", "Semester 8"
            ),
            onSelect = { semester = it }
        )
        Spacer(Modifier.height(20.dp))
        CmCard {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Notifications, null, tint = cm.primary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Remind me before class", style = CmType.title, color = cm.ink)
                        Text(
                            if (classReminder) "$reminderMins min before each class" else "Off",
                            style = CmType.small, color = cm.muted
                        )
                    }
                    CmSwitch(classReminder) { classReminder = it }
                }
                if (classReminder) {
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 30).forEach { mins ->
                            CmChip(
                                "$mins min", reminderMins == mins,
                                { reminderMins = mins }, bg = cm.chipBg, fg = cm.primaryDark
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = "Continue to timetable",
            enabled = name.isNotBlank(),
            onClick = {
                Store.edit {
                    it.profile = Profile(name.trim(), program.trim(), year, color, semester)
                    it.settings.classReminder = classReminder
                    it.settings.reminderMins = reminderMins
                }
                Nav.push(Route.Wizard(fromOnboarding = true))
            }
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(
                "Import a JSON backup", style = CmType.label, color = cm.primaryDark,
                modifier = Modifier.clip(PillShape)
                    .clickable { importBackup.launch(arrayOf("application/json")) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ColorDotsRow(selected: Int, onSelect: (Int) -> Unit) {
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