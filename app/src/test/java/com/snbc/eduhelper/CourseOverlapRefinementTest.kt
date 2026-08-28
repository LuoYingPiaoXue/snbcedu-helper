package com.snbc.eduhelper

import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.WeekType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CourseOverlapRefinementTest {

    @Test
    fun `test different weeks at same section do NOT conflict`() {
        // Course A: 周一 1-2节 (1-8周)
        val courseA = CourseItem(
            id = "c_math_1_8",
            name = "高等数学(上)",
            room = "教101",
            teacher = "王老师",
            dayOfWeek = 1,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 8,
            weekType = WeekType.ALL
        )

        // Course B: 周一 1-2节 (9-16周)
        val courseB = CourseItem(
            id = "c_physics_9_16",
            name = "大学物理(下)",
            room = "教101",
            teacher = "李老师",
            dayOfWeek = 1,
            startSection = 1,
            sectionCount = 2,
            startWeek = 9,
            endWeek = 16,
            weekType = WeekType.ALL
        )

        // 节次相同，但在不同周次，不重叠
        assertTrue(courseA.hasSectionOverlapWith(courseB))
        assertFalse("1-8周与9-16周无共同开课周", courseA.sharesAnyActiveWeekWith(courseB))
        assertFalse("不同周同节次的课程不计入重叠冲突", courseA.hasConflictWith(courseB))
        assertFalse("反向判定亦不重叠", courseB.hasConflictWith(courseA))
    }

    @Test
    fun `test odd and even alternating weeks at same section do NOT conflict`() {
        // Course Odd: 周二 3-4节 (1-15周 单周)
        val courseOdd = CourseItem(
            id = "c_odd",
            name = "单周实验课",
            room = "实验楼101",
            teacher = "张老师",
            dayOfWeek = 2,
            startSection = 3,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 15,
            weekType = WeekType.ODD
        )

        // Course Even: 周二 3-4节 (2-16周 双周)
        val courseEven = CourseItem(
            id = "c_even",
            name = "双周理论课",
            room = "实验楼101",
            teacher = "刘老师",
            dayOfWeek = 2,
            startSection = 3,
            sectionCount = 2,
            startWeek = 2,
            endWeek = 16,
            weekType = WeekType.EVEN
        )

        assertTrue(courseOdd.hasSectionOverlapWith(courseEven))
        assertFalse("单周与双周课程无共同开课周", courseOdd.sharesAnyActiveWeekWith(courseEven))
        assertFalse("单双周轮流课程不应被判定为重叠冲突", courseOdd.hasConflictWith(courseEven))
    }

    @Test
    fun `test courses with overlapping weeks and sections DO conflict`() {
        // Course 1: 周三 1-4节 (1-16周)
        val fullTermCourse = CourseItem(
            id = "c_full",
            name = "计算机网络",
            room = "信科301",
            teacher = "陈老师",
            dayOfWeek = 3,
            startSection = 1,
            sectionCount = 4,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL
        )

        // Course 2: 周三 3-4节 (5-10周)
        val partialCourse = CourseItem(
            id = "c_partial",
            name = "网络安全实战",
            room = "信科402",
            teacher = "赵老师",
            dayOfWeek = 3,
            startSection = 3,
            sectionCount = 2,
            startWeek = 5,
            endWeek = 10,
            weekType = WeekType.ALL
        )

        assertTrue(fullTermCourse.hasSectionOverlapWith(partialCourse))
        assertTrue(fullTermCourse.sharesAnyActiveWeekWith(partialCourse))
        assertTrue("节次与周次均有交集，判定为真实重叠冲突", fullTermCourse.hasConflictWith(partialCourse))
    }

    @Test
    fun `test discrete weeksList overlapping check`() {
        val courseWeeksListA = CourseItem(
            id = "c_list_a",
            name = "离散周课程A",
            room = "A101",
            teacher = "孙老师",
            dayOfWeek = 4,
            startSection = 5,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weeksList = listOf(1, 3, 5, 7, 9)
        )

        val courseWeeksListB = CourseItem(
            id = "c_list_b",
            name = "离散周课程B",
            room = "A101",
            teacher = "周老师",
            dayOfWeek = 4,
            startSection = 5,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weeksList = listOf(2, 4, 6, 8, 10)
        )

        val courseWeeksListC = CourseItem(
            id = "c_list_c",
            name = "离散周课程C",
            room = "A101",
            teacher = "钱老师",
            dayOfWeek = 4,
            startSection = 5,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weeksList = listOf(7, 8, 9)
        )

        assertFalse("A和B没有交集周", courseWeeksListA.sharesAnyActiveWeekWith(courseWeeksListB))
        assertFalse("A和B不冲突", courseWeeksListA.hasConflictWith(courseWeeksListB))

        assertTrue("A和C在第7、9周有交集", courseWeeksListA.sharesAnyActiveWeekWith(courseWeeksListC))
        assertTrue("A和C发生冲突", courseWeeksListA.hasConflictWith(courseWeeksListC))
    }
}
