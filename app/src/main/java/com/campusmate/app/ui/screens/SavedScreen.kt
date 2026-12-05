package com.campusmate.app.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Store
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.Route
import com.campusmate.app.ui.components.BigTitle
import com.campusmate.app.ui.components.CmCard
import com.campusmate.app.ui.components.CmPage
import com.campusmate.app.ui.components.ConfirmDialog
import com.campusmate.app.ui.components.CountChip
import com.campusmate.app.ui.components.EmptyState
import com.campusmate.app.ui.components.SearchField
import com.campusmate.app.ui.components.openUrl
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.cm

private data class SavedItem(
    val type: String,
    val id: String,
    val title: String,
    val subtitle: String,
    val body: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconFg: Color,
    val starred: Boolean
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SavedScreen() {
    val s by Store.state.collectAsState()
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("All") }
    var confirmDelete by remember { mutableStateOf<SavedItem?>(null) }

    val total = s.links.size + s.notes.size + s.media.size
    val selectedType = when (filter) {
        "Links" -> "Link"
        "Notes" -> "Note"
        else -> filter
    }
    val items = buildList {
        s.links.forEach { l ->
            add(SavedItem("Link", l.id, l.title, "Link · ${l.source.ifEmpty { "Web" }}", l.url,
                Icons.Rounded.Link, Color(0xFFE3ECFD), Color(0xFF2456D6), l.starred))
        }
        s.notes.forEach { n ->
            add(SavedItem("Note", n.id, n.title, "Note · Note", n.body,
                Icons.Rounded.Description, cm.amberBg, cm.amber, n.starred))
        }
        s.media.forEach { m ->
            add(SavedItem("Media", m.id, m.title, "Media · ${if (m.mime.startsWith("image")) "Image" else "File"}", m.file,
                Icons.Rounded.Image, cm.pinkBg, cm.pink, m.starred))
        }
    }.filter { item ->
        (filter == "All" || item.type == selectedType) &&
            (query.isBlank() || item.title.contains(query, ignoreCase = true) ||
                item.subtitle.contains(query, ignoreCase = true) ||
                item.body.contains(query, ignoreCase = true))
    }.sortedWith(compareByDescending<SavedItem> { it.starred }.thenBy { it.title.lowercase() })

    CmPage(navBar = true) {
        BigTitle(kicker = "$total saved items", title = "Saved", action = {
            IconButton(onClick = {
                if (searchOpen) {
                    searchOpen = false
                    query = ""
                } else {
                    searchOpen = true
                }
            }) {
                Icon(
                    if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = if (searchOpen) "Close search" else "Search saved items",
                    tint = cm.muted
                )
            }
            Box(
                Modifier.clip(PillShape).background(cm.primary).clickable { Nav.push(Route.AddNew("Note")) }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) { Text("Notes", style = CmType.chip, color = Color.White) }
        })
        Spacer(Modifier.height(16.dp))
        if (searchOpen) {
            SearchField(query, { query = it }, placeholder = "Search links, notes, media")
            Spacer(Modifier.height(12.dp))
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CountChip("All", total, filter == "All") { filter = "All" }
            CountChip("Links", s.links.size, filter == "Links") { filter = "Links" }
            CountChip("Notes", s.notes.size, filter == "Notes") { filter = "Notes" }
            CountChip("Media", s.media.size, filter == "Media") { filter = "Media" }
        }
        Spacer(Modifier.height(16.dp))
        if (items.isEmpty()) {
            EmptyState(
                Icons.Rounded.BookmarkBorder, "Nothing saved yet",
                "Save links, notes and media with the + button.",
                "Add new", { Nav.addPickerVisible.value = true }
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { item ->
                    CmCard(modifier = Modifier.combinedClickable(
                        onClick = {
                            when (item.type) {
                                "Link" -> s.links.find { it.id == item.id }?.let { openUrl(ctx, it.url) }
                                "Note" -> Nav.push(Route.NoteEdit(item.id))
                                "Media" -> Nav.push(Route.MediaView(item.id))
                            }
                        },
                        onLongClick = { confirmDelete = item }
                    )) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(item.iconBg),
                                contentAlignment = Alignment.Center
                            ) { Icon(item.icon, null, tint = item.iconFg, modifier = Modifier.size(20.dp)) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, style = CmType.title, color = cm.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.subtitle, style = CmType.small, color = cm.muted)
                            }
                            IconButton(onClick = {
                                Store.edit { st ->
                                    when (item.type) {
                                        "Link" -> st.links.find { it.id == item.id }?.let { it.starred = !it.starred }
                                        "Note" -> st.notes.find { it.id == item.id }?.let { it.starred = !it.starred }
                                        "Media" -> st.media.find { it.id == item.id }?.let { it.starred = !it.starred }
                                    }
                                }
                            }) {
                                Icon(
                                    if (item.starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = if (item.starred) "Unstar" else "Star",
                                    tint = if (item.starred) cm.primary else cm.faint
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    confirmDelete?.let { item ->
        ConfirmDialog(
            title = "Delete item?",
            body = "This removes \"${item.title}\" from Saved.",
            onConfirm = {
                Store.edit { st ->
                    when (item.type) {
                        "Link" -> st.links.removeAll { it.id == item.id }
                        "Note" -> st.notes.removeAll { it.id == item.id }
                        "Media" -> {
                            st.media.find { it.id == item.id }?.let { m ->
                                runCatching { Store.mediaFile(m.file).delete() }
                            }
                            st.media.removeAll { it.id == item.id }
                        }
                    }
                }
                confirmDelete = null
            },
            onDismiss = { confirmDelete = null }
        )
    }
}