package com.campusmate.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Store
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmImage
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.ConfirmDialog
import com.campusmate.app.ui.components.EmptyState
import com.campusmate.app.ui.components.Pill
import com.campusmate.app.ui.components.PrimaryButton
import com.campusmate.app.ui.components.SecondaryButton
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.components.openMediaFile
import com.campusmate.app.ui.theme.CardShape
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.cm

@Composable
fun MediaViewerScreen(mediaId: String) {
    val s by Store.state.collectAsState()
    val ctx = LocalContext.current
    var showDelete by remember { mutableStateOf(false) }
    val item = s.media.find { it.id == mediaId }

    if (item == null) {
        CmPage {
            TopBar("Media", onBack = { Nav.back() })
            EmptyState(
                Icons.Rounded.Image, "Media not found",
                "This item may have been deleted from your saved media.",
                "Go back", { Nav.back() }
            )
        }
        return
    }

    val isImage = item.mime.startsWith("image")

    CmPage {
        TopBar(item.title, onBack = { Nav.back() })
        Spacer(Modifier.height(16.dp))
        if (isImage) {
            CmImage(
                item.file,
                Modifier.fillMaxWidth().clip(CardShape).clickable { openMediaFile(ctx, item.file, item.mime) }
            )
        } else {
            CmCard {
                Column(
                    Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.InsertDriveFile, null, tint = cm.primary, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(item.file, style = CmType.small, color = cm.muted)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        CmCard {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Pill(if (isImage) "Image" else "File", cm.pinkBg, cm.pink)
                Spacer(Modifier.width(8.dp))
                Text(
                    item.file, style = CmType.small, color = cm.muted,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    Store.edit { st -> st.media.find { it.id == item.id }?.let { it.starred = !it.starred } }
                }) {
                    Icon(
                        if (item.starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = if (item.starred) "Unstar" else "Star",
                        tint = if (item.starred) cm.primary else cm.faint
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton("Open with", { openMediaFile(ctx, item.file, item.mime) }, Modifier.weight(1f))
            SecondaryButton("Delete", { showDelete = true }, Modifier.weight(1f))
        }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Delete media?",
            body = "This removes \"${item.title}\" and its stored file from your device.",
            onConfirm = {
                Store.edit { st -> st.media.removeAll { it.id == item.id } }
                runCatching { Store.mediaFile(item.file).delete() }
                showDelete = false
                Nav.back()
            },
            onDismiss = { showDelete = false }
        )
    }
}