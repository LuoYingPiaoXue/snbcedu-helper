package com.snbc.eduhelper

import com.snbc.eduhelper.data.MockDataProvider
import com.snbc.eduhelper.data.model.GradeApiResponse
import com.snbc.eduhelper.data.model.MobileCourseItem
import com.snbc.eduhelper.data.model.MobileLoginResponse
import com.snbc.eduhelper.data.model.TeachingWeekItem
import com.snbc.eduhelper.data.model.TeachingWeekResponse
import com.snbc.eduhelper.data.model.WeekDateItem
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.EventType
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.model.TimelineItem
import com.snbc.eduhelper.model.TodoItem
import com.snbc.eduhelper.model.WeekType
import com.snbc.eduhelper.model.parseTimeToSeconds
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class P2DefectsComprehensiveTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    // ==========================================
    // P2-1: 时间线按时间数值秒数排序测试
    // ==========================================

    @Test
    fun `test timeline sorting with unpadded times like 9 30 vs 14 30`() {
        val eventMorning = ScheduleEvent(
            id = "e1",
            title = "早读",
            location = "教室",
            time = "9:30", // 未补零
            durationMinutes = 45,
            eventType = EventType.LECTURE,
            dayOfWeek = 1,
            week = 1
        )
        val eventAfternoon = ScheduleEvent(
            id = "e2",
            title = "午后讲座",
            location = "报告厅",
            time = "14:30",
            durationMinutes = 90,
            eventType = EventType.ACTIVITY,
            dayOfWeek = 1,
            week = 1
        )
        val nodeMorning = TimelineItem.EventNode(eventMorning)
        val nodeAfternoon = TimelineItem.EventNode(eventAfternoon)

        assertEquals(9 * 3600 + 30 * 60, nodeMorning.sortSeconds)
        assertEquals(14 * 3600 + 30 * 60, nodeAfternoon.sortSeconds)

        val list = listOf(nodeAfternoon, nodeMorning).sortedBy { it.sortKey }
        // 9:30 必须正确排在 14:30 之前
        assertEquals("e1", list[0].event.id)
        assertEquals("e2", list[1].event.id)

        // 异常时间恒排最后
        assertEquals(Int.MAX_VALUE, parseTimeToSeconds("invalid_time"))
    }

    // ==========================================
    // P2-2: 非连续周次智能折叠显示测试
    // ==========================================

    @Test
    fun `test weekRangeDescription for non-contiguous and odd even weeks`() {
        // 1. 跳周课程：1-8周与10-16周（第9周停课）
        val splitCourse = CourseItem(
            id = "c_split",
            name = "高等数学",
            room = "教101",
            teacher = "王老师",
            dayOfWeek = 1,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            weeksList = (1..8).toList() + (10..16).toList(),
            colorIndex = 0
        )
        assertEquals("1-8, 10-16周", splitCourse.weekRangeDescription)

        // 2. 单周课程：1, 3, 5, 7周
        val oddCourse = CourseItem(
            id = "c_odd",
            name = "大学物理实验",
            room = "物化楼202",
            teacher = "张老师",
            dayOfWeek = 2,
            startSection = 3,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 7,
            weekType = WeekType.ODD,
            weeksList = listOf(1, 3, 5, 7),
            colorIndex = 1
        )
        assertEquals("1-7周 (单)", oddCourse.weekRangeDescription)

        // 3. 双周课程：2, 4, 6, 8周
        val evenCourse = CourseItem(
            id = "c_even",
            name = "电路实验",
            room = "电工楼101",
            teacher = "李老师",
            dayOfWeek = 3,
            startSection = 5,
            sectionCount = 2,
            startWeek = 2,
            endWeek = 8,
            weekType = WeekType.EVEN,
            weeksList = listOf(2, 4, 6, 8),
            colorIndex = 2
        )
        assertEquals("2-8周 (双)", evenCourse.weekRangeDescription)

        // 4. 连续全周：1-16周
        val fullCourse = CourseItem(
            id = "c_full",
            name = "大学英语",
            room = "文科楼301",
            teacher = "刘老师",
            dayOfWeek = 4,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            weeksList = (1..16).toList(),
            colorIndex = 3
        )
        assertEquals("1-16周", fullCourse.weekRangeDescription)
    }

    // ==========================================
    // P2-3: 节次时间合法性校验测试
    // ==========================================

    @Test
    fun `test section time order validation`() {
        val validStart = "08:00"
        val validEnd = "09:40"
        assertTrue(parseTimeToSeconds(validEnd) > parseTimeToSeconds(validStart))

        val invalidStart = "10:00"
        val invalidEnd = "09:00"
        assertFalse(parseTimeToSeconds(invalidEnd) > parseTimeToSeconds(invalidStart))

        val equalStart = "08:00"
        val equalEnd = "08:00"
        assertFalse(parseTimeToSeconds(equalEnd) > parseTimeToSeconds(equalStart))
    }

    // ==========================================
    // P2-5: Mock 判定只按 ID 匹配防误删测试
    // ==========================================

    @Test
    fun `test mock item predicate matches strictly by ID without false positives on title`() {
        // 用户创建了一个与默认 Mock 待办标题完全相同的真实待办
        val userTodoWithMockTitle = TodoItem(
            id = "real_user_todo_999",
            title = "晚上复习今日算法笔记并提交打卡",
            isDone = false
        )
        assertFalse("用户真实待办绝不应被判定为 Mock 待办", MockDataProvider.isMockTodo(userTodoWithMockTitle))

        // 真正的 Mock 待办
        val realMockTodo = MockDataProvider.mockTodos.first()
        assertTrue(MockDataProvider.isMockTodo(realMockTodo))

        // 用户创建了一个与默认 Mock 日程标题相同的真实日程
        val userEventWithMockTitle = ScheduleEvent(
            id = "real_user_event_888",
            title = "ACM 算法集训例会",
            location = "实验室",
            time = "18:00",
            durationMinutes = 60,
            eventType = EventType.MEETING,
            dayOfWeek = 3,
            week = 1
        )
        assertFalse("用户真实日程绝不应被判定为 Mock 日程", MockDataProvider.isMockEvent(userEventWithMockTitle))
    }

    // ==========================================
    // P2-11: deduceTotalWeeks 1..40 范围钳制测试
    // ==========================================

    @Test
    fun `test deduceTotalWeeks clamped to 1 to 40`() {
        // 1. 正常 18 周
        val weeks = ScheduleRepository.deduceTotalWeeks(
            teachingWeeksResponse = TeachingWeekResponse(rawCode = "1", data = listOf(TeachingWeekItem("18"))),
            mobileCourses = emptyList(),
            allDates = emptyList()
        )
        assertEquals(18, weeks)

        // 2. 超大周数 50 周 -> 钳制为 40 周
        val hugeWeeks = ScheduleRepository.deduceTotalWeeks(
            teachingWeeksResponse = TeachingWeekResponse(rawCode = "1", data = listOf(TeachingWeekItem("50"))),
            mobileCourses = emptyList(),
            allDates = emptyList()
        )
        assertEquals(40, hugeWeeks)

        // 3. 空数据兜底 20 周
        val defaultWeeks = ScheduleRepository.deduceTotalWeeks(null, emptyList(), emptyList())
        assertEquals(20, defaultWeeks)
    }

    // ==========================================
    // P2-13: 宽容反序列化模型测试
    // ==========================================

    @Test
    fun `test lenient deserialization for MobileLoginResponse and GradeApiResponse`() {
        // 服务端返回数字 code: 1 而非字符串 "1"
        val jsonWithIntCode = """{"code": 1, "Msg": "success", "data": {"userNo": "202301", "name": "张三", "token": "jwt_token_123"}}"""
        val loginResponse = json.decodeFromString<MobileLoginResponse>(jsonWithIntCode)
        assertTrue(loginResponse.isSuccess)
        assertEquals("1", loginResponse.code)
        assertEquals("202301", loginResponse.data?.userNo)

        // 服务端返回 null code
        val jsonWithNullCode = """{"code": null, "Msg": "ok", "data": []}"""
        val gradeResponse = json.decodeFromString<GradeApiResponse<String>>(jsonWithNullCode)
        assertEquals("", gradeResponse.code)
        assertFalse(gradeResponse.isSuccess)
    }

    // ==========================================
    // P2-14: TeachingWeekItem 非法周返回 -1 测试
    // ==========================================

    @Test
    fun `test TeachingWeekItem returns -1 for invalid week string`() {
        val validWeek = TeachingWeekItem("16")
        assertEquals(16, validWeek.weekNumber)

        val invalidWeek = TeachingWeekItem("abc")
        assertEquals(-1, invalidWeek.weekNumber)

        val emptyWeek = TeachingWeekItem("")
        assertEquals(-1, emptyWeek.weekNumber)
    }
}
