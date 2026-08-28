package com.snbc.eduhelper

import com.snbc.eduhelper.data.MockDataProvider
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.WeekType
import com.snbc.eduhelper.ui.today.CourseTimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class CourseTimeUtilsTest {

    private val timeSections = MockDataProvider.defaultTimeSections

    private val courseMorning = CourseItem(
        id = "c1",
        name = "高等数学",
        room = "教3-201",
        teacher = "张老师",
        dayOfWeek = 1,
        startSection = 1,
        sectionCount = 2, // 1-2: 08:30 - 10:10
        startWeek = 1,
        endWeek = 16,
        weekType = WeekType.ALL
    )

    private val courseNoon = CourseItem(
        id = "c2",
        name = "大学英语",
        room = "综A-102",
        teacher = "李老师",
        dayOfWeek = 1,
        startSection = 3,
        sectionCount = 2, // 3-4: 10:20 - 12:00
        startWeek = 1,
        endWeek = 16,
        weekType = WeekType.ALL
    )

    private val courseAfternoon = CourseItem(
        id = "c3",
        name = "操作系统",
        room = "实验楼-402",
        teacher = "王老师",
        dayOfWeek = 1,
        startSection = 7,
        sectionCount = 2, // 7-8: 15:20 - 17:00
        startWeek = 1,
        endWeek = 16,
        weekType = WeekType.ALL
    )

    private val todayCourses = listOf(courseMorning, courseNoon, courseAfternoon)

    @Test
    fun testCourseStartAndEndTimeResolution() {
        val start1 = CourseTimeUtils.getCourseStartTime(courseMorning, timeSections)
        val end1 = CourseTimeUtils.getCourseEndTime(courseMorning, timeSections)
        assertEquals(LocalTime.of(8, 30), start1)
        assertEquals(LocalTime.of(10, 10), end1)

        val start2 = CourseTimeUtils.getCourseStartTime(courseNoon, timeSections)
        val end2 = CourseTimeUtils.getCourseEndTime(courseNoon, timeSections)
        assertEquals(LocalTime.of(10, 20), start2)
        assertEquals(LocalTime.of(12, 0), end2)

        val start3 = CourseTimeUtils.getCourseStartTime(courseAfternoon, timeSections)
        val end3 = CourseTimeUtils.getCourseEndTime(courseAfternoon, timeSections)
        assertEquals(LocalTime.of(15, 20), start3)
        assertEquals(LocalTime.of(17, 0), end3)
    }

    @Test
    fun testCourseFinishedState() {
        // At 08:00 (before morning class)
        val at0800 = LocalTime.of(8, 0)
        assertFalse(CourseTimeUtils.isCourseFinished(courseMorning, timeSections, at0800))
        assertFalse(CourseTimeUtils.isCourseFinished(courseNoon, timeSections, at0800))

        // At 10:09 (1 minute before end of morning class)
        val at1009 = LocalTime.of(10, 9)
        assertFalse(CourseTimeUtils.isCourseFinished(courseMorning, timeSections, at1009))
        assertTrue(CourseTimeUtils.isCourseInProgress(courseMorning, timeSections, at1009))

        // At 10:10 (morning class ended)
        val at1010 = LocalTime.of(10, 10)
        assertTrue(CourseTimeUtils.isCourseFinished(courseMorning, timeSections, at1010))
        assertFalse(CourseTimeUtils.isCourseFinished(courseNoon, timeSections, at1010))

        // At 18:25 (evening after 17:00)
        val at1825 = LocalTime.of(18, 25)
        assertTrue(CourseTimeUtils.isCourseFinished(courseMorning, timeSections, at1825))
        assertTrue(CourseTimeUtils.isCourseFinished(courseNoon, timeSections, at1825))
        assertTrue(CourseTimeUtils.isCourseFinished(courseAfternoon, timeSections, at1825))
    }

    @Test
    fun testFindNextOrCurrentCourseAtDifferentTimes() {
        // 08:00 -> Next is Morning class
        val nextAt0800 = CourseTimeUtils.findNextOrCurrentCourse(todayCourses, timeSections, LocalTime.of(8, 0))
        assertEquals(courseMorning.id, nextAt0800?.id)

        // 09:30 (during Morning class) -> Current is Morning class
        val nextAt0930 = CourseTimeUtils.findNextOrCurrentCourse(todayCourses, timeSections, LocalTime.of(9, 30))
        assertEquals(courseMorning.id, nextAt0930?.id)

        // 10:15 (between Morning and Noon class) -> Next is Noon class
        val nextAt1015 = CourseTimeUtils.findNextOrCurrentCourse(todayCourses, timeSections, LocalTime.of(10, 15))
        assertEquals(courseNoon.id, nextAt1015?.id)

        // 16:00 (during Afternoon class) -> Current is Afternoon class
        val nextAt1600 = CourseTimeUtils.findNextOrCurrentCourse(todayCourses, timeSections, LocalTime.of(16, 0))
        assertEquals(courseAfternoon.id, nextAt1600?.id)

        // 18:25 (after all classes ended at 17:00) -> null (all classes ended)
        val nextAt1825 = CourseTimeUtils.findNextOrCurrentCourse(todayCourses, timeSections, LocalTime.of(18, 25))
        assertNull(nextAt1825)
    }

    @Test
    fun testCountdownTextCalculation() {
        val termStatus = TermStatus.InTerm(1)

        // 30 mins before morning class (at 08:00)
        val countdown0800 = CourseTimeUtils.calculateCourseCountdownText(
            nextCourse = courseMorning,
            timeSections = timeSections,
            termStatus = termStatus,
            now = LocalTime.of(8, 0)
        )
        assertEquals("30分钟后上课", countdown0800)

        // In progress (at 09:00)
        val countdown0900 = CourseTimeUtils.calculateCourseCountdownText(
            nextCourse = courseMorning,
            timeSections = timeSections,
            termStatus = termStatus,
            now = LocalTime.of(9, 0)
        )
        assertEquals("📍 进行中", countdown0900)

        // All classes ended (at 18:25)
        val countdown1825 = CourseTimeUtils.calculateCourseCountdownText(
            nextCourse = null,
            timeSections = timeSections,
            termStatus = termStatus,
            now = LocalTime.of(18, 25)
        )
        assertEquals("今日课程已结束", countdown1825)
    }
}
