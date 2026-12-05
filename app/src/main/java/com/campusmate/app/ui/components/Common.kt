package com.campusmate.app.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.campusmate.app.data.Att
import com.campusmate.app.data.CourseColors
import com.campusmate.app.data.Priority
import com.campusmate.app.data.Store
import com.campusmate.app.data.fmtTime
import com.campusmate.app.data.parseDate
import com.campusmate.app.ui.theme.CardShape
import com.campusmate.app.ui.theme.CmType
import com.campusmate.app.ui.theme.FieldShape
import com.campusmate.app.ui.theme.PillShape
import com.campusmate.app.ui.theme.Poppins
import com.campusmate.app.ui.theme.cm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

val LocalSnackbar = staticCompositionLocalOf<SnackbarHostState> { error("no snackbar") }

@Composable
fun rememberSnack(): (String) -> Unit {
    val host = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    return { msg -> scope.launch { host.showSnackbar(msg) } }
}

/** Standard page: inset-safe (status bar, keyboard, nav bar when no bottom bar), scrolls. */
@Composable
fun CmPage(
    scroll: Boolean = true,
    navBar: Boolean = false,
    pad: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    var m = Modifier
        .fillMaxSize()
        .background(cm.bg)
        .statusBarsPadding()
    if (!navBar) m = m.navigationBarsPadding()
    m = m.imePadding()
    if (scroll) m = m.verticalScroll(rememberScrollState())
    if (pad) m = m.padding(horizontal = 20.dp, vertical = 16.dp)
    Column(modifier = m, content = content)
}

@Composable
fun CmCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = CardShape
    val base = modifier
        .fillMaxWidth()
        .shadow(1.dp, shape, clip = false)
        .clip(shape)
        .background(cm.surface)
    Column(
        modifier = if (onClick != null) base.clickable { onClick() } else base,
        content = content
    )
}

@Composable
fun GradientCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val base = modifier
        .fillMaxWidth()
        .clip(CardShape)
        .background(Brush.horizontalGradient(listOf(cm.gradA, cm.gradB)))
    Column(
        modifier = if (onClick != null) base.clickable { onClick() } else base,
        content = content
    )
}

@Composable
fun SectionRow(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = CmType.h3, color = cm.ink, modifier = Modifier.weight(1f))
        if (action != null) {
            Text(action, style = CmType.label, color = cm.primaryDark,
                modifier = Modifier.clickable(enabled = onAction != null) { onAction?.invoke() })
        }
    }
}

@Composable
fun BigTitle(kicker: String?, title: String, action: (@Composable RowScope.() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            if (kicker != null) Text(kicker, style = CmType.small, color = cm.muted)
            Text(title, style = CmType.h1, color = cm.ink)
        }
        action?.invoke(this)
    }
}

@Composable
fun TopBar(title: String, subtitle: String? = null, onBack: () -> Unit, action: (@Composable RowScope.() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        CircleIcon(Icons.AutoMirrored.Rounded.ArrowBack, onBack, contentDesc = "Back")
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = CmType.h2, color = cm.ink)
            if (subtitle != null) Text(subtitle, style = CmType.small, color = cm.muted)
        }
        action?.invoke(this)
    }
}

@Composable
fun CircleIcon(icon: ImageVector, onClick: () -> Unit, bg: Color = cm.surface, fg: Color = cm.ink, size: Dp = 40.dp, contentDesc: String? = null) {
    Box(
        Modifier.size(size).shadow(1.dp, CircleShape).clip(CircleShape).background(bg).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = contentDesc, tint = fg, modifier = Modifier.size(size * 0.5f)) }
}

@Composable
fun CmChip(
    label: String, selected: Boolean, onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bg: Color = cm.surface, fg: Color = cm.primaryDark
) {
    Box(
        modifier.clip(PillShape)
            .background(if (selected) cm.primary else bg)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, style = CmType.chip, color = if (selected) Color.White else fg)
    }
}

@Composable
fun CountChip(label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    CmChip("$label · $count", selected, onClick)
}

@Composable
fun ReminderOptions(value: Int, onChange: (Int) -> Unit) {
    var customOpen by remember { mutableStateOf(false) }
    var customValue by remember { mutableStateOf(if (value > 0) value.toString() else "30") }
    var unitMinutes by remember { mutableStateOf(60) }
    val standard = listOf(15, 60, 1440)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(15 to "15 min", 60 to "1 hour", 1440 to "1 day", -2 to "Custom").forEach { (minutes, label) ->
            val selected = if (minutes == -2) value !in standard && value != -1 else value == minutes
            Box(
                Modifier.weight(1f).clip(PillShape)
                    .background(if (selected) cm.primary else cm.chipBg)
                    .clickable {
                        if (minutes == -2) {
                            if (value > 0) {
                                unitMinutes = when {
                                    value % 1440 == 0 -> 1440
                                    value % 60 == 0 -> 60
                                    else -> 1
                                }
                                customValue = (value / unitMinutes).toString()
                            } else {
                                unitMinutes = 1
                                customValue = "30"
                            }
                            customOpen = true
                        } else onChange(minutes)
                    }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, style = CmType.tiny, color = if (selected) Color.White else cm.primaryDark, maxLines = 1)
            }
        }
    }
    if (customOpen) {
        AlertDialog(
            onDismissRequest = { customOpen = false },
            title = { Text("Custom reminder", style = CmType.h3, color = cm.ink) },
            text = {
                Column {
                    OutlinedTextField(
                        value = customValue,
                        onValueChange = { customValue = it.filter(Char::isDigit).take(4) },
                        label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = FieldShape,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = cm.ink, unfocusedTextColor = cm.ink)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1 to "Minutes", 60 to "Hours", 1440 to "Days").forEach { (multiplier, label) ->
                            Box(
                                Modifier.weight(1f).clip(PillShape)
                                    .background(if (unitMinutes == multiplier) cm.primary else cm.chipBg)
                                    .clickable { unitMinutes = multiplier }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) { Text(label, style = CmType.tiny, color = if (unitMinutes == multiplier) Color.White else cm.primaryDark) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    customValue.toIntOrNull()?.takeIf { it > 0 }?.let { onChange(it * unitMinutes) }
                    customOpen = false
                }) { Text("Set", style = CmType.title, color = cm.primaryDark) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { onChange(-1); customOpen = false }) {
                        Text("No reminder", style = CmType.small, color = cm.muted)
                    }
                    TextButton(onClick = { customOpen = false }) { Text("Cancel", style = CmType.small, color = cm.muted) }
                }
            },
            containerColor = cm.surface,
            shape = CardShape
        )
    }
}

@Composable
fun Pill(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Box(modifier.clip(PillShape).background(bg).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, style = CmType.chip.copy(fontSize = 11.sp), color = fg)
    }
}

@Composable
fun PriorityBadge(p: Priority) {
    val (bg, fg, text) = when (p) {
        Priority.HIGH -> Triple(cm.redBg, cm.red, "High")
        Priority.MEDIUM -> Triple(cm.amberBg, cm.amber, "Medium")
        Priority.LOW -> Triple(cm.greenBg, cm.green, "Low")
    }
    Pill(text, bg, fg)
}

@Composable
fun OngoingLabel(color: Color = cm.green) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text("ONGOING", style = CmType.tiny, color = color)
    }
}

@Composable
fun PACircles(onP: () -> Unit, onA: () -> Unit, size: Dp = 36.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(size).clip(CircleShape).background(cm.green).clickable { onP() }, contentAlignment = Alignment.Center) {
            Text("P", style = CmType.title, color = Color.White)
        }
        Box(Modifier.size(size).clip(CircleShape).background(cm.red).clickable { onA() }, contentAlignment = Alignment.Center) {
            Text("A", style = CmType.title, color = Color.White)
        }
    }
}

@Composable
fun PABigButtons(selected: Att?, onP: () -> Unit, onA: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(Att.P to "Present", Att.A to "Absent").forEach { (att, label) ->
            val c = if (att == Att.P) cm.green else cm.red
            val isSel = selected == att
            Row(
                Modifier.weight(1f).height(50.dp).clip(PillShape)
                    .background(if (isSel || selected == null) c else c.copy(alpha = 0.25f))
                    .clickable { if (att == Att.P) onP() else onA() },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
            ) {
                Box(Modifier.size(26.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                    Text(if (att == Att.P) "P" else "A", style = CmType.label, color = Color.White)
                }
                Spacer(Modifier.width(8.dp))
                Text(label, style = CmType.title, color = Color.White)
            }
        }
    }
}

@Composable
fun AttendanceRing(pct: Int, size: Dp = 110.dp, stroke: Dp = 10.dp, label: String = "ATTENDANCE", target: Int = 75) {
    val track = cm.ringTrack
    val color = if (pct >= target) cm.green else cm.red
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val d = this.size.minDimension - sw
            val tl = androidx.compose.ui.geometry.Offset((this.size.width - d) / 2, (this.size.height - d) / 2)
            val sz = androidx.compose.ui.geometry.Size(d, d)
            drawArc(track, 0f, 360f, false, tl, sz, style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
            if (pct > 0) drawArc(color, -90f, pct * 3.6f, false, tl, sz,
                style = androidx.compose.ui.graphics.drawscope.Stroke(sw, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$pct%", style = CmType.h2.copy(fontSize = if (size > 90.dp) 22.sp else 16.sp), color = cm.ink)
            Text(label, style = CmType.tiny.copy(fontSize = if (size > 90.dp) 9.sp else 7.sp), color = cm.muted)
        }
    }
}

@Composable
fun CmProgress(fraction: Float, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    Box(modifier.fillMaxWidth().height(height).clip(PillShape).background(cm.surface.copy(alpha = 0.7f))) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(height).clip(PillShape).background(cm.primary))
    }
}

@Composable
fun CmField(
    label: String?, value: String, onValueChange: (String) -> Unit,
    placeholder: String = "", singleLine: Boolean = true, minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text, modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth()) {
        if (label != null) {
            Text(label, style = CmType.label, color = cm.ink)
            Spacer(Modifier.height(6.dp))
        }
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            placeholder = { Text(placeholder, style = CmType.body, color = cm.faint) },
            singleLine = singleLine, minLines = minLines,
            textStyle = CmType.body.copy(color = cm.ink),
            shape = FieldShape,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = cm.primary, unfocusedBorderColor = cm.fieldBorder,
                focusedContainerColor = cm.surface, unfocusedContainerColor = cm.surface,
                cursorColor = cm.primary
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun IntField(value: Int?, onValueChange: (Int?) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value?.toString().orEmpty(),
        onValueChange = { text -> onValueChange(text.filter(Char::isDigit).take(4).toIntOrNull()) },
        placeholder = { Text("—", color = cm.faint) },
        singleLine = true,
        textStyle = CmType.body.copy(color = cm.ink),
        shape = FieldShape,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cm.primary, unfocusedBorderColor = cm.fieldBorder,
            focusedContainerColor = cm.surface, unfocusedContainerColor = cm.surface,
            cursorColor = cm.primary
        ),
        modifier = modifier.width(86.dp)
    )
}

@Composable
fun CmDateField(label: String?, dateIso: String?, onChange: (String) -> Unit, placeholder: String = "Select date") {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxWidth()) {
        if (label != null) { Text(label, style = CmType.label, color = cm.ink); Spacer(Modifier.height(6.dp)) }
        val display = dateIso?.let { runCatching { parseDate(it).format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy")) }.getOrNull() } ?: ""
        Box {
            OutlinedTextField(
                value = display, onValueChange = {}, readOnly = true,
                placeholder = { Text(placeholder, style = CmType.body, color = cm.faint) },
                trailingIcon = { Icon(Icons.Rounded.CalendarMonth, null, tint = cm.muted, modifier = Modifier.size(20.dp)) },
                textStyle = CmType.body.copy(color = cm.ink), shape = FieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = cm.primary, unfocusedBorderColor = cm.fieldBorder,
                    focusedContainerColor = cm.surface, unfocusedContainerColor = cm.surface),
                modifier = Modifier.fillMaxWidth()
            )
            Box(Modifier.matchParentSize().clickable {
                val d = dateIso?.let { runCatching { parseDate(it) }.getOrNull() } ?: LocalDate.now()
                DatePickerDialog(ctx, { _, y, m, day ->
                    onChange(LocalDate.of(y, m + 1, day).toString())
                }, d.year, d.monthValue - 1, d.dayOfMonth).show()
            })
        }
    }
}

@Composable
fun CmTimeField(label: String?, mins: Int?, onChange: (Int?) -> Unit, placeholder: String = "Select time") {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxWidth()) {
        if (label != null) { Text(label, style = CmType.label, color = cm.ink); Spacer(Modifier.height(6.dp)) }
        Box {
            OutlinedTextField(
                value = mins?.let { fmtTime(it, true) } ?: "", onValueChange = {}, readOnly = true,
                placeholder = { Text(placeholder, style = CmType.body, color = cm.faint) },
                trailingIcon = { Icon(Icons.Rounded.AccessTime, null, tint = cm.muted, modifier = Modifier.size(20.dp)) },
                textStyle = CmType.body.copy(color = cm.ink), shape = FieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = cm.primary, unfocusedBorderColor = cm.fieldBorder,
                    focusedContainerColor = cm.surface, unfocusedContainerColor = cm.surface),
                modifier = Modifier.fillMaxWidth()
            )
            Box(Modifier.matchParentSize().clickable {
                val h = (mins ?: 9 * 60) / 60
                val m = (mins ?: 0) % 60
                TimePickerDialog(ctx, { _, hh, mm -> onChange(hh * 60 + mm) }, h, m, false).show()
            })
        }
    }
}

@Composable
fun CmDropdown(value: String, options: List<String>, onSelect: (String) -> Unit, dotColor: Color? = null, modifier: Modifier = Modifier) {
    val open = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(cm.surface).border(1.5.dp, cm.primary, RoundedCornerShape(14.dp))
            .clickable { open.value = true }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dotColor != null) { Box(Modifier.size(10.dp).clip(CircleShape).background(dotColor)); Spacer(Modifier.width(10.dp)) }
        Text(value, style = CmType.title, color = cm.ink, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.KeyboardArrowDown, null, tint = cm.primaryDark)
    }
    if (open.value) {
        Dialog(onDismissRequest = { open.value = false }) {
            Column(Modifier.clip(CardShape).background(cm.surface).padding(vertical = 8.dp)) {
                options.forEach { opt ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(opt); open.value = false }
                            .background(if (opt == value) cm.chipBg else Color.Transparent)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(opt, style = CmType.bodyMed, color = if (opt == value) cm.primaryDark else cm.ink)
                    }
                }
            }
        }
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth().height(52.dp),
        shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = cm.primary, contentColor = Color.White,
            disabledContainerColor = cm.primary.copy(alpha = 0.4f), disabledContentColor = Color.White)
    ) { Text(text, style = CmType.title) }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick, modifier = modifier.height(52.dp), shape = PillShape,
        colors = ButtonDefaults.buttonColors(containerColor = cm.chipBg, contentColor = cm.primaryDark)
    ) { Text(text, style = CmType.title) }
}

@Composable
fun Avatar(initials: String, colorIdx: Int = 0, size: Dp = 44.dp) {
    val base = Color(CourseColors[colorIdx % CourseColors.size])
    Box(
        Modifier.size(size).clip(CircleShape).background(Brush.linearGradient(listOf(base, Color(0xFFAD74E0)))),
        contentAlignment = Alignment.Center
    ) { Text(initials, style = CmType.title.copy(fontSize = (size.value * 0.36f).sp), color = Color.White) }
}

@Composable
fun Stepper(value: Int, onChange: (Int) -> Unit, min: Int = 0, max: Int = 999) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(cm.chipBg).clickable { if (value > min) onChange(value - 1) }, contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Remove, "Decrease", tint = cm.primaryDark, modifier = Modifier.size(18.dp))
        }
        Text("$value", style = CmType.title, color = cm.ink, textAlign = TextAlign.Center, modifier = Modifier.width(36.dp))
        Box(Modifier.size(34.dp).clip(CircleShape).background(cm.chipBg).clickable { if (value < max) onChange(value + 1) }, contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Add, "Increase", tint = cm.primaryDark, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun CmSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(checked = checked, onCheckedChange = onChange,
        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = cm.primary,
            uncheckedThumbColor = cm.surface, uncheckedTrackColor = cm.fieldBorder, uncheckedBorderColor = cm.fieldBorder))
}

@Composable
fun SearchField(value: String, onChange: (String) -> Unit, placeholder: String = "Search") {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        placeholder = { Text(placeholder, style = CmType.body, color = cm.faint) },
        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = cm.faint, modifier = Modifier.size(20.dp)) },
        singleLine = true, textStyle = CmType.body.copy(color = cm.ink), shape = PillShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cm.primary, unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = cm.surface, unfocusedContainerColor = cm.surface, cursorColor = cm.primary),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun EmptyState(icon: ImageVector, title: String, body: String, actionText: String? = null, onAction: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(cm.chipBg), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = cm.primary, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = CmType.title, color = cm.ink)
        Spacer(Modifier.height(6.dp))
        Text(body, style = CmType.small, color = cm.muted, textAlign = TextAlign.Center)
        if (actionText != null) {
            Spacer(Modifier.height(16.dp))
            SecondaryButton(actionText, { onAction?.invoke() })
        }
    }
}

@Composable
fun ConfirmDialog(title: String, body: String, confirmText: String = "Delete", onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(title, style = CmType.h3, color = cm.ink) },
        text = { Text(body, style = CmType.body, color = cm.muted) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmText, style = CmType.title, color = cm.red) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", style = CmType.title, color = cm.muted) } },
        containerColor = cm.surface, shape = CardShape
    )
}

@Composable
fun CmSegmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, icons: List<ImageVector>? = null) {
    Row(Modifier.fillMaxWidth().clip(PillShape).background(cm.chipBg).padding(4.dp)) {
        options.forEachIndexed { i, opt ->
            Row(
                Modifier.weight(1f).clip(PillShape).background(if (i == selected) cm.primary else Color.Transparent)
                    .clickable { onSelect(i) }.padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                if (icons != null) { Icon(icons[i], null, tint = if (i == selected) Color.White else cm.primaryDark, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)) }
                Text(opt, style = CmType.chip, color = if (i == selected) Color.White else cm.primaryDark)
            }
        }
    }
}

/** Loads a stored media image off the main thread. */
@Composable
fun CmImage(fileName: String, modifier: Modifier = Modifier) {
    val bmp by produceState<ImageBitmap?>(null, fileName) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val f = Store.mediaFile(fileName)
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(f.path, opts)
                var sample = 1
                while (opts.outWidth / sample > 1600) sample *= 2
                BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = sample })?.asImageBitmap()
            }.getOrNull()
        }
    }
    if (bmp != null) Image(bmp!!, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
    else Box(modifier.background(cm.chipBg))
}

fun openUrl(ctx: Context, url: String) {
    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

fun openMediaFile(ctx: Context, fileName: String, mime: String) {
    runCatching {
        val uri = FileProvider.getUriForFile(ctx, "com.campusmate.app.files", Store.mediaFile(fileName))
        ctx.startActivity(Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        })
    }
}