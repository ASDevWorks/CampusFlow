package com.campusmate.app.data

import java.util.UUID

fun newId(): String = UUID.randomUUID().toString().take(8)

data class Profile(
    var name: String = "",
    var program: String = "",
    var year: String = "",
    var avatarColor: Int = 0,
    var semester: String = ""
)

data class Course(
    val id: String = newId(),
    var name: String,
    var color: Int,
    var totalLectures: Int? = null
)

/** day: 1 = Mon … 6 = Sat. start/end: minutes since midnight. */
data class Slot(
    val id: String = newId(),
    val courseId: String,
    val day: Int,
    val start: Int,
    val end: Int,
    val room: String
)

enum class Att { P, A }

/** One held class on a date. status null = notes saved before attendance was marked. */
data class ClassRecord(
    val id: String = newId(),
    val courseId: String,
    val slotId: String?,
    val date: String,
    var status: Att?,
    var topic: String = "",
    var desc: String = "",
    val media: MutableList<String> = mutableListOf()
)

enum class Priority { HIGH, MEDIUM, LOW }

/** reminder: -1 = none, otherwise minutes before due. dueTime: minutes, null = no time. */
data class Task(
    val id: String = newId(),
    var title: String,
    var priority: Priority = Priority.MEDIUM,
    var dueDate: String,
    var dueTime: Int? = null,
    var reminder: Int = -1,
    var done: Boolean = false,
    var subject: String = "",
    var starred: Boolean = false
)

data class Note(
    val id: String = newId(),
    var title: String,
    var body: String = "",
    var updated: Long = System.currentTimeMillis(),
    var starred: Boolean = false
)

data class LinkItem(
    val id: String = newId(),
    var title: String,
    var url: String,
    var source: String = "",
    var starred: Boolean = false
)

data class MediaItem(
    val id: String = newId(),
    var title: String,
    var file: String,
    var mime: String = "image/*",
    var starred: Boolean = false
)

/** time: minutes since midnight, null = all day. */
data class EventItem(
    val id: String = newId(),
    var title: String,
    var date: String,
    var time: Int? = null,
    var location: String = "",
    var reminder: Int = -1
)

data class Notif(
    val id: String = newId(),
    val title: String,
    val body: String,
    val at: Long = System.currentTimeMillis(),
    var read: Boolean = false
)

data class Settings(
    var dark: Boolean = false,
    var target: Int = 75,
    var classReminder: Boolean = false,
    var reminderMins: Int = 10,
    var onboarded: Boolean = false
)

data class AppState(
    val rev: Int = 0,
    var profile: Profile = Profile(),
    val courses: MutableList<Course> = mutableListOf(),
    val slots: MutableList<Slot> = mutableListOf(),
    val records: MutableList<ClassRecord> = mutableListOf(),
    val holidays: MutableList<String> = mutableListOf(),
    val cancelledClasses: MutableList<String> = mutableListOf(),
    val tasks: MutableList<Task> = mutableListOf(),
    val notes: MutableList<Note> = mutableListOf(),
    val links: MutableList<LinkItem> = mutableListOf(),
    val media: MutableList<MediaItem> = mutableListOf(),
    val events: MutableList<EventItem> = mutableListOf(),
    val notifs: MutableList<Notif> = mutableListOf(),
    var settings: Settings = Settings()
)

val CourseColors = listOf(0xFF6D4AFF, 0xFFE0568B, 0xFF147D8C, 0xFFB45A0F, 0xFF178A50, 0xFF2456D6)

val Quotes = listOf(
    "Small steps every day lead to big achievements.",
    "The secret of getting ahead is getting started.",
    "Don't watch the clock; do what it does. Keep going.",
    "Success is the sum of small efforts, repeated day in and day out.",
    "Push yourself, because no one else is going to do it for you.",
    "A little progress each day adds up to big results.",
    "Study now, shine later. Your future self will thank you."
)