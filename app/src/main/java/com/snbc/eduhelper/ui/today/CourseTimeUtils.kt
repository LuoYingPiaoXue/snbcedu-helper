package com.snbc.eduhelper.ui.today

import com.snbc.eduhelper.data.MockDataProvider
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TimeSection
import java.time.LocalTime
import java.time.temporal.ChronoUnit

object CourseTimeUtils {

    fun parseLocalTime(timeStr: String?, defaultHour: Int = 8, defaultMinute: Int = 0): LocalTime {
        if (timeStr.isNullOrBlank()) return LocalTime.of(defaultHour, defaultMinute)
        return try {
            val parts = timeStr.trim().split(":")
            if (parts.size >= 2) {
                LocalTime.of(parts[0].toInt(), parts[1].toInt())
            } else {
                LocalTime.of(defaultHour, defaultMinute)
            }
        } catch (e: Exception) {
            LocalTime.of(defaultHour, defaultMinute)
        }
    }

    fun getCourseStartTime(course: CourseItem, timeSections: List<TimeSection>): LocalTime {
        val section = timeSections.firstOrNull { it.section == course.startSection }
        val timeStr = section?.startTime ?: MockDataProvider.SINGLE_TIME_SLOTS[course.startSection]?.first ?: "08:30"
        return parseLocalTime(timeStr, defaultHour = 8, defaultMinute = 30)
    }

    fun getCourseEndTime(course: CourseItem, timeSections: List<TimeSection>): LocalTime {
        val section = timeSections.firstOrNull { it.section == course.endSection }
        val timeStr = section?.endTime ?: MockDataProvider.SINGLE_TIME_SLOTS[course.endSection]?.second ?: "21:10"
        return parseLocalTime(timeStr, defaultHour = 21, defaultMinute = 10)
    }

    fun isCourseFinished(
        course: CourseItem,
        timeSections: List<TimeSection>,
        now: LocalTime = LocalTime.now()
    ): Boolean {
        val endTime = getCourseEndTime(course, timeSections)
        return !now.isBefore(endTime) // now >= endTime
    }

    fun isCourseInProgress(
        course: CourseItem,
        timeSections: List<TimeSection>,
        now: LocalTime = LocalTime.now()
    ): Boolean {
        val startTime = getCourseStartTime(course, timeSections)
        val endTime = getCourseEndTime(course, timeSections)
        return !now.isBefore(startTime) && now.isBefore(endTime) // startTime <= now < endTime
    }

    /**
     * Finds the first active course today that hasn't finished yet (now < course.endTime).
     * Returns null if all courses for today have already ended.
     */
    fun findNextOrCurrentCourse(
        todayCourses: List<CourseItem>,
        timeSections: List<TimeSection>,
        now: LocalTime = LocalTime.now()
    ): CourseItem? {
        return todayCourses.firstOrNull { course ->
            val endTime = getCourseEndTime(course, timeSections)
            now.isBefore(endTime)
        }
    }

    fun calculateCourseCountdownText(
        nextCourse: CourseItem?,
        timeSections: List<TimeSection>,
        termStatus: TermStatus,
        now: LocalTime = LocalTime.now()
    ): String {
        return when (termStatus) {
            is TermStatus.BeforeTerm -> "距开学还有 ${termStatus.daysLeft} 天"
            is TermStatus.AfterTerm -> "已结课 ${termStatus.daysPassed} 天"
            is TermStatus.InFinalWeek -> {
                if (nextCourse != null) {
                    val start = getCourseStartTime(nextCourse, timeSections)
                    if (!now.isBefore(start)) "终章 · 进行中" else "终章第${nextCourse.startSection}节"
                } else {
                    "冲刺全力以赴"
                }
            }
            is TermStatus.InTerm -> {
                if (nextCourse != null) {
                    val start = getCourseStartTime(nextCourse, timeSections)
                    val end = getCourseEndTime(nextCourse, timeSections)
                    when {
                        !now.isBefore(start) && now.isBefore(end) -> "📍 进行中"
                        now.isBefore(start) -> {
                            val minutes = ChronoUnit.MINUTES.between(now, start)
                            if (minutes in 1..60) "${minutes}分钟后上课" else "第${nextCourse.startSection}节上课"
                        }
                        else -> "第${nextCourse.startSection}节上课"
                    }
                } else {
                    "今日课程已结束"
                }
            }
        }
    }
}
