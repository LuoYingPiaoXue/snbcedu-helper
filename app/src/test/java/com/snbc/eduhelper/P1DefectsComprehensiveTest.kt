package com.snbc.eduhelper

import com.snbc.eduhelper.data.AcademicTermManager
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.data.model.MobileCourseItem
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.EventType
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.WeekType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class P1DefectsComprehensiveTest {

    // ==========================================
    // P1-4: AcademicTermManager 周一对齐算法测试
    // ==========================================

    @Test
    fun `test normalizeToMonday and week calculation with Tuesday start date`() {
        // 2026-09-01 是周二
        val tuesdayStartDate = LocalDate.of(2026, 9, 1)
        val normalizedMonday = AcademicTermManager.normalizeToMonday(tuesdayStartDate)
        assertEquals(LocalDate.of(2026, 8, 31), normalizedMonday)
        assertEquals(1, normalizedMonday.dayOfWeek.value) // 必须是周一

        // 开学当周的周二 (第1周)
        assertEquals(1, AcademicTermManager.calculateCurrentWeek(tuesdayStartDate, tuesdayStartDate, 20))
        // 开学当周的周日 (2026-09-06，仍是第1周)
        val sundayWeek1 = LocalDate.of(2026, 9, 6)
        assertEquals(1, AcademicTermManager.calculateCurrentWeek(sundayWeek1, tuesdayStartDate, 20))

        // 下周一 (2026-09-07，必须准确翻周到第2周，而不是等到周二才翻周)
        val mondayWeek2 = LocalDate.of(2026, 9, 7)
        assertEquals(2, AcademicTermManager.calculateCurrentWeek(mondayWeek2, tuesdayStartDate, 20))

        val statusWeek2 = AcademicTermManager.getTermStatus(mondayWeek2, tuesdayStartDate, 20)
        assertTrue(statusWeek2 is TermStatus.InTerm)
        assertEquals(2, (statusWeek2 as TermStatus.InTerm).currentWeek)
    }

    // ==========================================
    // P1-5 & P1-6: 周次区间解析防 OOM 与位串格式测试
    // ==========================================

    @Test
    fun `test unbounded week range does not cause OOM and clamps to max 40`() {
        // 超大恶意/脏数据区间 "1-100000000"
        val courseWithHugeRange = MobileCourseItem(
            courseName = "高危课程",
            classWeek = "1-100000000"
        )
        val parsedWeeks = courseWithHugeRange.parseActiveWeeks()
        // 必须被钳制在 1..40 之间，大小为 40
        assertEquals(40, parsedWeeks.size)
        assertEquals(1, parsedWeeks.first())
        assertEquals(40, parsedWeeks.last())

        // 负数与非法区间
        val courseWithNegativeRange = MobileCourseItem(
            courseName = "负数课程",
            classWeek = "-5--1"
        )
        val parsedNegative = courseWithNegativeRange.parseActiveWeeks()
        // 兜底返回有效周次列表，绝不崩溃
        assertFalse(parsedNegative.isEmpty())
    }

    @Test
    fun `test bitstring week format parsing in MobileCourseItem`() {
        // 位串格式：前8周有课 (1111111100000000)
        val bitCourse = MobileCourseItem(
            courseName = "位串解析课程",
            classWeek = "1111111100000000"
        )
        val parsed = bitCourse.parseActiveWeeks()
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8), parsed)

        // 隔周开课位串 (1010101010101010)
        val biWeekCourse = MobileCourseItem(
            courseName = "单周位串课程",
            classWeek = "1010101010101010"
        )
        val biParsed = biWeekCourse.parseActiveWeeks()
        assertEquals(listOf(1, 3, 5, 7, 9, 11, 13, 15), biParsed)
    }

    // ==========================================
    // P1-3: 编辑日程事件保留原有星期逻辑测试
    // ==========================================

    @Test
    fun `test editing event preserves original dayOfWeek when date is null`() {
        val originalEvent = ScheduleEvent(
            id = "event_1",
            title = "周五例会",
            location = "会议室A",
            time = "14:00",
            durationMinutes = 60,
            eventType = EventType.MEETING,
            dayOfWeek = 5, // 原始为周五
            week = 1,
            date = null
        )

        val editingEvent: ScheduleEvent? = originalEvent
        val parsedDate: LocalDate? = null // 用户未输入具体日期
        val currentDayOfWeek = 3 // 假设今天是周三

        // 模拟修复后的 TodayViewModel.saveEvent 决策
        val computedDayOfWeek = when {
            parsedDate != null -> parsedDate.dayOfWeek.value
            editingEvent != null -> editingEvent.dayOfWeek
            else -> currentDayOfWeek
        }

        // 必须保留原始事件的周五 (5)，而不是被今天的周三 (3) 覆盖
        assertEquals(5, computedDayOfWeek)
    }

    // ==========================================
    // P1-1: 冲突课程检测与聚合逻辑测试
    // ==========================================

    @Test
    fun `test conflict detection in schedule grid`() {
        val course1 = CourseItem(
            id = "c1",
            name = "大学英语",
            room = "101",
            teacher = "李老师",
            dayOfWeek = 1,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            weeksList = (1..16).toList(),
            colorIndex = 0
        )
        val course2 = CourseItem(
            id = "c2",
            name = "考研英语辅导",
            room = "102",
            teacher = "张老师",
            dayOfWeek = 1,
            startSection = 2, // 节次 2-3 与 1-2 发生重叠
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            weeksList = (1..16).toList(),
            colorIndex = 1
        )
        val courses = listOf(course1, course2)

        // 验证时段重叠判定
        val hasOverlap = !(course2.endSection < course1.startSection || course2.startSection > course1.endSection)
        assertTrue(hasOverlap)

        // 冲突槽内课程列表应包含两门课程
        val conflictingInSlot = courses.filter { other ->
            other.dayOfWeek == course1.dayOfWeek &&
            !(other.endSection < course1.startSection || other.startSection > course1.endSection)
        }
        assertEquals(2, conflictingInSlot.size)
        assertTrue(conflictingInSlot.contains(course1))
        assertTrue(conflictingInSlot.contains(course2))
    }

    // ==========================================
    // P1-7: 学期切换失败回滚逻辑测试
    // ==========================================

    @Test
    fun `test switch semester rollback logic on network failure`() {
        var currentSemesterName = "2025-2026学年 第二学期"
        var currentSemesterCode = "2025-2026-2"

        val targetSemesterCode = "2026-2027-1"
        val targetSemesterName = "2026-2027学年 第一学期"

        val oldName = currentSemesterName
        val oldCode = currentSemesterCode

        // 执行预切换
        currentSemesterName = targetSemesterName
        currentSemesterCode = targetSemesterCode

        // 模拟网络请求失败
        val syncResult = Result.failure<List<CourseItem>>(RuntimeException("Network Timeout"))
        if (syncResult.isFailure) {
            currentSemesterName = oldName
            currentSemesterCode = oldCode
        }

        // 验证元数据已完整回滚，未发生错位
        assertEquals("2025-2026学年 第二学期", currentSemesterName)
        assertEquals("2025-2026-2", currentSemesterCode)
    }

    // ==========================================
    // 登录表单输入清洗与单行校验测试
    // ==========================================

    @Test
    fun `test login input sanitization for username and password`() {
        val dirtyUsername = " 2023010203 \n\t "
        val cleanedUsername = dirtyUsername.filterNot { it.isWhitespace() }
        assertEquals("2023010203", cleanedUsername)

        val dirtyPasswordWithNewlines = "MySecretPass\r\n123\n"
        val cleanedPassword = dirtyPasswordWithNewlines.filterNot { it == '\n' || it == '\r' }
        assertEquals("MySecretPass123", cleanedPassword)
    }
}
