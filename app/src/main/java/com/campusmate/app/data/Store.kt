package com.campusmate.app.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

fun classKey(slotId: String?, date: String): String = "${slotId ?: "none"}|$date"

object Store {
    lateinit var context: Context
        private set
    val state = MutableStateFlow(AppState())
    private lateinit var file: File

    fun init(ctx: Context) {
        context = ctx.applicationContext
        file = File(context.filesDir, "campusmate.json")
        state.value = if (file.exists()) {
            runCatching { fromJson(JSONObject(file.readText())) }.getOrElse { AppState() }
        } else AppState()
    }

    /** Mutate state, bump revision so collectors recompose, persist atomically. */
    fun edit(block: (AppState) -> Unit) {
        val s = state.value
        block(s)
        state.value = s.copy(rev = s.rev + 1)
        persist()
    }

    fun replace(s: AppState) {
        state.value = s.copy(rev = state.value.rev + 1)
        persist()
    }

    private fun persist() {
        runCatching {
            val tmp = File(context.filesDir, "campusmate.json.tmp")
            tmp.writeText(toJson(state.value).toString())
            tmp.renameTo(file)
        }
    }

    // ---- media files ----
    fun mediaDir(): File = File(context.filesDir, "media").apply { mkdirs() }
    fun mediaFile(name: String): File = File(mediaDir(), name)

    private val safeMediaName = Regex("""[A-Za-z0-9_-]{1,64}\.(png|jpg|jpeg|webp|gif|pdf|bin)""")
    private fun storedMediaName(name: String): String? = name.takeIf { safeMediaName.matches(it) }

    /** Copies picked content into app storage, returns stored filename. */
    fun importMedia(uri: Uri): String? = runCatching {
        val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
        val ext = when {
            mime.contains("png") -> "png"
            mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
            mime.contains("webp") -> "webp"
            mime.contains("gif") -> "gif"
            mime.contains("pdf") -> "pdf"
            else -> "bin"
        }
        val name = "${newId()}.$ext"
        context.contentResolver.openInputStream(uri)!!.use { input ->
            mediaFile(name).outputStream().use { input.copyTo(it) }
        }
        name
    }.getOrNull()

    // ---- backup ----
    fun exportTo(uri: Uri): Boolean = runCatching {
        context.contentResolver.openOutputStream(uri)!!.use {
            it.write(toJson(state.value).toString(2).toByteArray())
        }
        true
    }.getOrElse { false }

    fun importFrom(uri: Uri): Boolean = runCatching {
        val text = context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
        val s = fromJson(JSONObject(text))
        replace(s)
        true
    }.getOrElse { false }

    // ---- JSON ----
    fun toJson(s: AppState): JSONObject = JSONObject().apply {
        put("version", 2)
        put("profile", JSONObject().apply {
            put("name", s.profile.name); put("program", s.profile.program)
            put("year", s.profile.year); put("avatarColor", s.profile.avatarColor)
            put("semester", s.profile.semester)
        })
        put("courses", JSONArray().apply { s.courses.forEach { c ->
            put(JSONObject().apply { put("id", c.id); put("name", c.name); put("color", c.color); put("total", c.totalLectures ?: JSONObject.NULL) })
        } })
        put("slots", JSONArray().apply { s.slots.forEach { x ->
            put(JSONObject().apply { put("id", x.id); put("courseId", x.courseId); put("day", x.day); put("start", x.start); put("end", x.end); put("room", x.room) })
        } })
        put("records", JSONArray().apply { s.records.forEach { r ->
            put(JSONObject().apply {
                put("id", r.id); put("courseId", r.courseId); put("slotId", r.slotId ?: "")
                put("date", r.date); put("status", r.status?.name ?: "")
                put("topic", r.topic); put("desc", r.desc); put("media", JSONArray(r.media))
            })
        } })
        put("tasks", JSONArray().apply { s.tasks.forEach { t ->
            put(JSONObject().apply {
                put("id", t.id); put("title", t.title); put("priority", t.priority.name)
                put("dueDate", t.dueDate); put("dueTime", t.dueTime ?: -1)
                put("reminder", t.reminder); put("done", t.done); put("subject", t.subject); put("starred", t.starred)
            })
        } })
        put("notes", JSONArray().apply { s.notes.forEach { n ->
            put(JSONObject().apply { put("id", n.id); put("title", n.title); put("body", n.body); put("updated", n.updated); put("starred", n.starred) })
        } })
        put("links", JSONArray().apply { s.links.forEach { l ->
            put(JSONObject().apply { put("id", l.id); put("title", l.title); put("url", l.url); put("source", l.source); put("starred", l.starred) })
        } })
        put("media", JSONArray().apply { s.media.forEach { m ->
            put(JSONObject().apply { put("id", m.id); put("title", m.title); put("file", m.file); put("mime", m.mime); put("starred", m.starred) })
        } })
        put("mediaFiles", JSONArray().apply {
            val names = (s.media.map { it.file } + s.records.flatMap { it.media }).distinct()
            names.forEach { name ->
                val stored = storedMediaName(name) ?: return@forEach
                val file = mediaFile(stored)
                if (file.isFile) {
                    put(JSONObject().apply {
                        put("file", stored)
                        put("data", Base64.encodeToString(file.readBytes(), Base64.NO_WRAP))
                    })
                }
            }
        })
        put("events", JSONArray().apply { s.events.forEach { e ->
            put(JSONObject().apply { put("id", e.id); put("title", e.title); put("date", e.date); put("time", e.time ?: -1); put("location", e.location); put("reminder", e.reminder) })
        } })
        put("holidays", JSONArray(s.holidays))
        put("cancelledClasses", JSONArray(s.cancelledClasses))
        put("notifs", JSONArray().apply { s.notifs.forEach { n ->
            put(JSONObject().apply { put("id", n.id); put("title", n.title); put("body", n.body); put("at", n.at); put("read", n.read) })
        } })
        put("settings", JSONObject().apply {
            put("dark", s.settings.dark); put("target", s.settings.target)
            put("classReminder", s.settings.classReminder); put("reminderMins", s.settings.reminderMins)
            put("onboarded", s.settings.onboarded)
        })
    }

    fun fromJson(o: JSONObject): AppState {
        val s = AppState()
        val restoredMedia = mutableMapOf<String, String>()
        o.optJSONArray("mediaFiles")?.each { item ->
            val original = storedMediaName(item.optString("file")) ?: return@each
            val data = item.optString("data")
            if (data.isNotBlank()) {
                runCatching {
                    val bytes = Base64.decode(data, Base64.DEFAULT)
                    val extension = original.substringAfterLast('.')
                    val target = mediaFile("${newId()}.$extension")
                    target.writeBytes(bytes)
                    restoredMedia[original] = target.name
                }
            }
        }
        o.optJSONObject("profile")?.let { p ->
            s.profile = Profile(
                name = p.optString("name"), program = p.optString("program"),
                year = p.optString("year"), avatarColor = p.optInt("avatarColor", 0),
                semester = p.optString("semester")
            )
        }
        o.optJSONArray("courses")?.each { c ->
            s.courses.add(Course(
                id = c.getString("id"), name = c.getString("name"), color = c.getInt("color"),
                totalLectures = if (c.isNull("total")) null else c.optInt("total").takeIf { it > 0 }
            ))
        }
        o.optJSONArray("slots")?.each { x -> s.slots.add(Slot(x.getString("id"), x.getString("courseId"), x.getInt("day"), x.getInt("start"), x.getInt("end"), x.optString("room"))) }
        o.optJSONArray("records")?.each { r ->
            val media = mutableListOf<String>()
            r.optJSONArray("media")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val original = arr.getString(i)
                    val restored = restoredMedia[original] ?: storedMediaName(original)
                    if (restored != null) media.add(restored)
                }
            }
            s.records.add(ClassRecord(r.getString("id"), r.getString("courseId"), r.optString("slotId").ifEmpty { null }, r.getString("date"), r.optString("status").ifEmpty { null }?.let { Att.valueOf(it) }, r.optString("topic"), r.optString("desc"), media))
        }
        o.optJSONArray("tasks")?.each { t ->
            s.tasks.add(Task(
                id = t.getString("id"), title = t.getString("title"),
                priority = Priority.valueOf(t.optString("priority", Priority.MEDIUM.name)),
                dueDate = t.getString("dueDate"), dueTime = t.optInt("dueTime", -1).takeIf { it >= 0 },
                reminder = t.optInt("reminder", -1), done = t.optBoolean("done"),
                subject = t.optString("subject"), starred = t.optBoolean("starred")
            ))
        }
        o.optJSONArray("notes")?.each { n -> s.notes.add(Note(n.getString("id"), n.getString("title"), n.optString("body"), n.optLong("updated"), n.optBoolean("starred"))) }
        o.optJSONArray("links")?.each { l -> s.links.add(LinkItem(l.getString("id"), l.getString("title"), l.getString("url"), l.optString("source"), l.optBoolean("starred"))) }
        o.optJSONArray("media")?.each { m ->
            val original = m.getString("file")
            val restored = restoredMedia[original] ?: storedMediaName(original)
            if (restored != null) {
                s.media.add(MediaItem(m.getString("id"), m.getString("title"), restored, m.optString("mime", "image/*"), m.optBoolean("starred")))
            }
        }
        o.optJSONArray("events")?.each { e ->
            val reminder = if (e.has("reminder")) e.optInt("reminder", -1)
                else if (e.optBoolean("remind")) 60 else -1
            s.events.add(EventItem(
                id = e.getString("id"), title = e.getString("title"), date = e.getString("date"),
                time = e.optInt("time", -1).takeIf { it >= 0 }, location = e.optString("location"),
                reminder = reminder
            ))
        }
        o.optJSONArray("holidays")?.let { arr -> for (i in 0 until arr.length()) s.holidays.add(arr.getString(i)) }
        o.optJSONArray("cancelledClasses")?.let { arr -> for (i in 0 until arr.length()) s.cancelledClasses.add(arr.getString(i)) }
        o.optJSONArray("notifs")?.each { n -> s.notifs.add(Notif(n.getString("id"), n.getString("title"), n.optString("body"), n.optLong("at"), n.optBoolean("read"))) }
        o.optJSONObject("settings")?.let { x ->
            s.settings = Settings(x.optBoolean("dark"), x.optInt("target", 75), x.optBoolean("classReminder"), x.optInt("reminderMins", 10), x.optBoolean("onboarded"))
        }
        return s
    }

    private inline fun JSONArray.each(block: (JSONObject) -> Unit) {
        for (i in 0 until length()) block(getJSONObject(i))
    }

    // ---- lookups ----
    fun course(id: String): Course? = state.value.courses.find { it.id == id }
    fun slot(id: String): Slot? = state.value.slots.find { it.id == id }
    fun recordFor(slotId: String, date: String): ClassRecord? =
        state.value.records.find { it.slotId == slotId && it.date == date }

    fun isHoliday(date: String): Boolean = date in state.value.holidays
    fun isClassCancelled(slotId: String?, date: String): Boolean = classKey(slotId, date) in state.value.cancelledClasses
    fun attendanceRecords(s: AppState = state.value): List<ClassRecord> = s.records.filter {
        it.status != null && it.date !in s.holidays && classKey(it.slotId, it.date) !in s.cancelledClasses
    }

    fun toggleHoliday(date: String) = edit { s ->
        if (date in s.holidays) s.holidays.remove(date) else s.holidays.add(date)
    }

    fun toggleClassCancelled(slotId: String, date: String) = edit { s ->
        val key = classKey(slotId, date)
        if (key in s.cancelledClasses) s.cancelledClasses.remove(key) else s.cancelledClasses.add(key)
    }

    fun erase() {
        Reminders.cancelAll(context)
        context.getSharedPreferences("attendance_alerts", Context.MODE_PRIVATE).edit().clear().apply()
        runCatching { file.delete() }
        runCatching { mediaDir().deleteRecursively() }
        state.value = AppState(rev = state.value.rev + 1)
    }

    /** Creates or updates today's record for a slot. Returns the record. */
    fun mark(slotId: String, date: String, status: Att): ClassRecord {
        var rec = recordFor(slotId, date)
        edit { s ->
            val slot = s.slots.find { it.id == slotId } ?: return@edit
            val existing = s.records.find { it.slotId == slotId && it.date == date }
            if (existing != null) {
                existing.status = status
                rec = existing
            } else {
                val r = ClassRecord(courseId = slot.courseId, slotId = slotId, date = date, status = status)
                s.records.add(r)
                rec = r
            }
        }
        if (status == Att.A && !isHoliday(date) && !isClassCancelled(slotId, date)) {
            rec?.courseId?.let { Reminders.attendanceAlert(context, it) }
        }
        return rec!!
    }

    fun notify(title: String, body: String) {
        edit { it.notifs.add(0, Notif(title = title, body = body)) }
    }
}