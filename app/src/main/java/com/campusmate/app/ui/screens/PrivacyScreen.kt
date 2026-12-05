package com.campusmate.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.cm

@Composable
fun PrivacyScreen() {
    val sections = listOf(
        "Your data stays on your device" to
            "CampusMate stores your profile, timetable, attendance, tasks, notes, links, media and settings only in on-device app storage. No account is required, and nothing you enter is uploaded to any server. Your data never leaves your phone unless you explicitly export or share it yourself.",
        "No tracking, no ads" to
            "CampusMate contains no analytics, no advertising SDKs and no third-party tracking of any kind. We do not collect usage statistics, device identifiers or personal information, and we never show ads. The app works fully offline.",
        "Permissions" to
            "The notifications permission is used only for the class, task and event reminders you choose to enable. The boot permission simply re-schedules those reminders after your device restarts so they keep working. Files you pick (such as images or PDFs) are copied into app-private storage so they remain available inside the app; no other files on your device are read.",
        "Backups are in your control" to
            "Export as JSON writes a backup file only to the location you choose through the system file picker — CampusMate never uploads it anywhere. Importing a backup replaces your current data with the contents of that file, so keep a copy of anything you want to preserve before importing.",
        "Deleting your data" to
            "You can delete individual items at any time from within the app, and deleted media files are removed from app storage immediately. To erase everything permanently, uninstall CampusMate or clear its app storage in Android settings. There is no cloud copy to delete because none is ever made.",
        "Contact" to
            "If you have questions about this policy or how CampusMate handles your data, reach out through the support channel where you obtained the app and mention the app name CampusMate and version 1.0 so we can help you faster."
    )

    CmPage {
        TopBar("Privacy Policy", onBack = { Nav.back() })
        Spacer(Modifier.height(16.dp))
        Text("Last updated: 9 November 2026", style = CmType.small, color = cm.faint)
        Spacer(Modifier.height(12.dp))
        sections.forEachIndexed { i, (title, body) ->
            if (i > 0) Spacer(Modifier.height(12.dp))
            CmCard {
                Column(Modifier.padding(16.dp)) {
                    Text(title, style = CmType.h3, color = cm.ink)
                    Spacer(Modifier.height(6.dp))
                    Text(body, style = CmType.small, color = cm.muted)
                }
            }
        }
    }
}