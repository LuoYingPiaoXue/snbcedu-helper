package com.snbc.eduhelper.model

import androidx.compose.runtime.Immutable

@Immutable
sealed interface TimelineItem {
    val id: String
    val time: String
    val sortSeconds: Int
    val sortKey: String get() = "%05d".format(sortSeconds)

    @Immutable
    data class CourseNode(
        val course: CourseItem,
        val timeSection: TimeSection?,
        val isCurrentOrNext: Boolean = false,
        val isFinished: Boolean = false
    ) : TimelineItem {
        override val id: String get() = "course_${course.id}"
        override val time: String get() = timeSection?.startTime ?: "08:00"
        override val sortSeconds: Int get() = parseTimeToSeconds(time)
    }

    @Immutable
    data class EventNode(
        val event: ScheduleEvent,
        val isFinished: Boolean = false
    ) : TimelineItem {
        override val id: String get() = "event_${event.id}"
        override val time: String get() = event.time
        override val sortSeconds: Int get() = parseTimeToSeconds(time)
    }
}

fun parseTimeToSeconds(timeStr: String): Int {
    return try {
        val clean = timeStr.trim()
        val parts = clean.split(":", "：")
        if (parts.size >= 2) {
            val h = parts[0].trim().toInt()
            val m = parts[1].trim().toInt()
            h * 3600 + m * 60
        } else {
            Int.MAX_VALUE
        }
    } catch (e: Exception) {
        Int.MAX_VALUE
    }
}
