package com.campusmate.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.campusmate.app.ui.theme.CardShape
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.cm

private data class AddOption(val type: String, val label: String, val detail: String, val icon: ImageVector, val bg: Color, val fg: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTypeSheet(onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    val options = listOf(
        AddOption("Task", "Task", "Something you need to do", Icons.Rounded.TaskAlt, cm.primary.copy(alpha = 0.12f), cm.primary),
        AddOption("Note", "Note", "Save a thought or study note", Icons.Rounded.Description, cm.amberBg, cm.amber),
        AddOption("Link", "Link", "Keep a useful website", Icons.Rounded.Link, Color(0xFFE3ECFD), Color(0xFF2456D6)),
        AddOption("Media", "Media", "Add a photo, PDF or file", Icons.Rounded.Image, cm.pinkBg, cm.pink),
        AddOption("Event", "Event", "Plan something on a date", Icons.Rounded.Event, cm.greenBg, cm.green)
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cm.surface,
        shape = CardShape
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("Add new", style = CmType.h2, color = cm.ink)
            Spacer(Modifier.height(4.dp))
            options.forEach { option ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(option.type) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(option.bg),
                        contentAlignment = Alignment.Center
                    ) { Icon(option.icon, null, tint = option.fg, modifier = Modifier.size(22.dp)) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                        Text(option.label, style = CmType.title, color = cm.ink)
                        Text(option.detail, style = CmType.small, color = cm.muted)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}
