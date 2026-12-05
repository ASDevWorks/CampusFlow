package com.campusmate.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.campusmate.app.data.Note
import com.campusmate.app.data.Store
import com.campusmate.app.ui.Nav
import com.campusmate.app.ui.components.CmField
import com.campusmate.app.ui.components.ConfirmDialog
import com.campusmate.app.ui.components.PrimaryButton
import com.campusmate.app.ui.components.TopBar
import com.campusmate.app.ui.components.rememberSnack
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.FieldShape
import com.campusmate.app.ui.theme.cm

@Composable
fun NoteEditorScreen(noteId: String?) {
    val s by Store.state.collectAsState()
    val snack = rememberSnack()
    val note = s.notes.find { it.id == noteId }
    var title by remember(noteId) { mutableStateOf(note?.title ?: "") }
    var body by remember(noteId) { mutableStateOf(note?.body ?: "") }
    var starred by remember(noteId) { mutableStateOf(note?.starred ?: false) }
    var showDelete by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(cm.bg).statusBarsPadding().imePadding()
            .navigationBarsPadding().padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        TopBar(title = if (note == null) "New note" else "Note", onBack = { Nav.back() }) {
            IconButton(onClick = { starred = !starred }) {
                Icon(
                    if (starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = if (starred) "Unstar note" else "Star note",
                    tint = if (starred) cm.primary else cm.faint
                )
            }
            if (note != null) {
                IconButton(onClick = { showDelete = true }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note", tint = cm.red)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        CmField(null, title, { title = it }, placeholder = "Title", singleLine = true)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = body, onValueChange = { body = it },
            placeholder = { Text("Start writing…", style = CmType.body, color = cm.faint) },
            singleLine = false, minLines = 10,
            textStyle = CmType.body.copy(color = cm.ink),
            shape = FieldShape,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = cm.primary, unfocusedBorderColor = cm.fieldBorder,
                focusedContainerColor = cm.surface, unfocusedContainerColor = cm.surface,
                cursorColor = cm.primary
            ),
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        PrimaryButton(
            text = "Save note",
            enabled = title.isNotBlank(),
            modifier = Modifier.padding(vertical = 12.dp),
            onClick = {
                Store.edit { st ->
                    val existing = st.notes.find { it.id == noteId }
                    if (existing != null) {
                        existing.title = title.trim()
                        existing.body = body
                        existing.starred = starred
                        existing.updated = System.currentTimeMillis()
                    } else {
                        st.notes.add(Note(title = title.trim(), body = body, starred = starred))
                    }
                }
                Nav.back()
                snack("Note saved")
            }
        )
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Delete note?",
            body = "This permanently deletes \"${title.ifBlank { "Untitled" }}\".",
            onConfirm = {
                Store.edit { st -> st.notes.removeAll { it.id == noteId } }
                showDelete = false
                Nav.back()
            },
            onDismiss = { showDelete = false }
        )
    }
}