package com.campusmate.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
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
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Store
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.ConfirmDialog
import com.campusmate.app.ui.components.EmptyState
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.theme.CardShape
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.cm

@Composable
fun NotificationsScreen() {
    val s by Store.state.collectAsState()
    var confirmClear by remember { mutableStateOf(false) }
    val unread = s.notifs.count { !it.read }

    CmPage(navBar = true) {
        TopBar("Notifications", onBack = { Nav.back() }) {
            if (s.notifs.isNotEmpty()) {
                Text(
                    "Clear all", style = CmType.label, color = cm.red,
                    modifier = Modifier.clip(PillShape).clickable { confirmClear = true }.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (s.notifs.isEmpty()) {
            EmptyState(
                Icons.Rounded.NotificationsNone, "You're all caught up",
                "Class reminders, task alerts and attendance warnings will appear here."
            )
        } else {
            if (unread > 0) {
                Text(
                    "Mark all read", style = CmType.label, color = cm.primaryDark,
                    modifier = Modifier.clip(PillShape)
                        .clickable { Store.edit { st -> st.notifs.forEach { it.read = true } } }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
                Spacer(Modifier.height(10.dp))
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                s.notifs.forEach { n ->
                    CmCard(
                        modifier = if (!n.read) Modifier.border(1.dp, cm.primary.copy(alpha = 0.3f), CardShape) else Modifier,
                        onClick = { Store.edit { st -> st.notifs.find { it.id == n.id }?.read = true } }
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(cm.chipBg),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Rounded.Notifications, null, tint = cm.primary, modifier = Modifier.size(20.dp)) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(n.title, style = CmType.title, color = cm.ink, modifier = Modifier.weight(1f))
                                    if (!n.read) {
                                        Spacer(Modifier.width(8.dp))
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(cm.primary))
                                    }
                                }
                                Text(n.body, style = CmType.small, color = cm.muted)
                                Text(timeAgo(n.at), style = CmType.small, color = cm.faint)
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmClear) {
        ConfirmDialog(
            title = "Clear all notifications?",
            body = "This will remove every notification from your inbox.",
            confirmText = "Clear all",
            onConfirm = {
                Store.edit { it.notifs.clear() }
                confirmClear = false
            },
            onDismiss = { confirmClear = false }
        )
    }
}

private fun timeAgo(at: Long): String {
    val mins = ((System.currentTimeMillis() - at) / 60000).coerceAtLeast(0)
    return when {
        mins < 60 -> "${mins}m ago"
        mins < 1440 -> "${mins / 60}h ago"
        else -> "${mins / 1440}d ago"
    }
}