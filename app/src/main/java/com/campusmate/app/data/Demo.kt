package com.campusmate.app.data

import android.content.Context

/** Demo content matching the design mockups, anchored to the real current date. */
object Demo {
    fun build(ctx: Context): AppState {
        val s = AppState()
        s.profile = Profile("Aditya", "", "", 0, "Semester 3")
        s.settings.onboarded = true

        val phy = Course("c_phy", "Engineering Physics", 0, 48)
        val math = Course("c_math", "Mathematics", 1, 40)
        val lab = Course("c_lab", "Computer Lab", 2, 24)
        s.courses.addAll(listOf(phy, math, lab))

        fun slot(course: Course, day: Int, sh: Int, sm: Int, eh: Int, em: Int, room: String) =
            Slot(courseId = course.id, day = day, start = sh * 60 + sm, end = eh * 60 + em, room = room)

        s.slots.addAll(listOf(
            slot(math, 1, 9, 0, 10, 0, "Room 118"),
            slot(phy, 1, 11, 0, 12, 0, "Room 204"),
            slot(phy, 2, 9, 0, 10, 0, "Room 204"),
            slot(math, 2, 11, 0, 12, 0, "Room 118"),
            slot(lab, 2, 14, 0, 16, 0, "Lab 3"),
            slot(math, 3, 10, 0, 11, 0, "Room 118"),
            slot(lab, 3, 14, 0, 16, 0, "Lab 3"),
            slot(phy, 4, 9, 0, 10, 0, "Room 204"),
            slot(math, 4, 11, 0, 12, 0, "Room 118"),
            slot(phy, 5, 10, 0, 11, 0, "Room 204"),
            slot(lab, 5, 15, 0, 17, 0, "Lab 3")
        ))

        // Past attendance: exact mockup totals (18/22, 15/20, 9/12), most recent first.
        fun seed(course: Course, held: Int, absentAt: Set<Int>) {
            val days = s.slots.filter { it.courseId == course.id }.map { it.day }.distinct()
            val dates = mutableListOf<Pair<Slot, String>>()
            var d = today().minusDays(1)
            while (dates.size < held && d.isAfter(today().minusDays(120))) {
                if (weekday(d) in days) {
                    val sl = s.slots.first { it.courseId == course.id && it.day == weekday(d) }
                    dates.add(sl to iso(d))
                }
                d = d.minusDays(1)
            }
            dates.forEachIndexed { i, (sl, date) ->
                s.records.add(ClassRecord(
                    courseId = course.id, slotId = sl.id, date = date,
                    status = if (i in absentAt) Att.A else Att.P
                ))
            }
        }
        seed(phy, 22, setOf(0, 2, 4, 7))
        seed(math, 20, setOf(5, 6, 9, 12, 15))
        seed(lab, 12, setOf(4, 7, 10))

        s.tasks.addAll(listOf(
            Task(title = "Submit physics report", priority = Priority.HIGH, dueDate = iso(today().minusDays(1)), subject = "Engineering Physics", reminder = 1440, starred = true),
            Task(title = "Complete mathematics assignment", priority = Priority.HIGH, dueDate = iso(today()), dueTime = 18 * 60, subject = "Mathematics", reminder = 1440),
            Task(title = "Revise lecture notes", priority = Priority.MEDIUM, dueDate = iso(today().plusDays(1)), subject = "All subjects", reminder = 1440, starred = true),
            Task(title = "Prepare for lab viva", priority = Priority.LOW, dueDate = iso(today().minusDays(2)), done = true, subject = "Computer Lab", reminder = 1440)
        ))

        s.notes.addAll(listOf(
            Note(title = "Viva questions to revise", body = "1. State the principle of superposition.\n2. Difference between interference and diffraction?\n3. Why is fringe width constant in YDSE?\n4. What happens when the apparatus is immersed in water?\n5. Define coherent sources.", starred = true),
            Note(title = "Hackathon ideas", body = "- Attendance predictor with bunk planner\n- Campus event aggregator\n- Shared notes marketplace\n- Study-room booking bot")
        ))
        s.links.addAll(listOf(
            LinkItem(title = "Physics lab manual", url = "https://www.khanacademy.org/science/physics", source = "Course portal", starred = true),
            LinkItem(title = "Maths formula sheet", url = "https://www.khanacademy.org/math", source = "Shared drive")
        ))

        copyAsset(ctx, "demo/whiteboard.png", "demo_whiteboard.png")
        copyAsset(ctx, "demo/timetable.png", "demo_timetable.png")
        s.media.addAll(listOf(
            MediaItem(title = "Whiteboard photo", file = "demo_whiteboard.png", mime = "image/png"),
            MediaItem(title = "Timetable screenshot", file = "demo_timetable.png", mime = "image/png")
        ))

        s.events.add(EventItem(title = "Hackathon kickoff", date = iso(today().plusDays(2)), time = 17 * 60, location = "Auditorium", reminder = 60))
        s.notifs.add(Notif(title = "Welcome to CampusMate", body = "Mark attendance, track tasks and never miss a class."))
        return s
    }

    private fun copyAsset(ctx: Context, asset: String, name: String) {
        runCatching {
            val out = Store.mediaFile(name)
            if (!out.exists()) ctx.assets.open(asset).use { input ->
                out.outputStream().use { input.copyTo(it) }
            }
        }
    }
}