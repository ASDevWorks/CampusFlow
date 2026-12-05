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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.CourseColors
import com.campusmate.app.data.Profile
import com.campusmate.app.data.Store
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.components.Avatar
import com.campusmate.app.ui.components.CmDropdown
import com.campusmate.app.ui.components.CmField
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.PrimaryButton
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.components.rememberSnack
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.cm

@Composable
fun ProfileEditScreen() {
    val s by Store.state.collectAsState()
    val snack = rememberSnack()
    var name by remember { mutableStateOf(s.profile.name) }
    var program by remember { mutableStateOf(s.profile.program) }
    var year by remember { mutableStateOf(s.profile.year) }
    var semester by remember { mutableStateOf(s.profile.semester) }
    var color by remember { mutableIntStateOf(s.profile.avatarColor) }

    val initials = name.trim().split(Regex("\\s+")).mapNotNull { it.firstOrNull() }
        .joinToString("").take(2).uppercase().ifEmpty { "?" }

    CmPage {
        TopBar("Edit profile", onBack = { Nav.back() })
        Spacer(Modifier.height(20.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(initials = initials, colorIdx = color, size = 88.dp)
        }
        Spacer(Modifier.height(16.dp))
        Text("Avatar colour", style = CmType.label, color = cm.ink)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CourseColors.forEachIndexed { i, c ->
                Box(
                    Modifier.size(38.dp).clip(CircleShape)
                        .then(if (i == color) Modifier.border(2.5.dp, cm.ink, CircleShape) else Modifier)
                        .clickable { color = i }
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.fillMaxSize().clip(CircleShape).background(Color(c)))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        CmField("Your name", name, { name = it }, placeholder = "e.g. Aarav Sharma")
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
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = "Save profile",
            enabled = name.isNotBlank(),
            onClick = {
                Store.edit { it.profile = Profile(name.trim(), program.trim(), year, color, semester) }
                Nav.back()
                snack("Profile saved")
            }
        )
    }
}