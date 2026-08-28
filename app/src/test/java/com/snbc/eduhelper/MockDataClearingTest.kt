package com.snbc.eduhelper

import com.snbc.eduhelper.data.MockDataProvider
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.EventType
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.TodoItem
import com.snbc.eduhelper.model.WeekType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MockDataClearingTest {

    @Test
    fun testIsMockCourseIdentification() {
        // Mock courses from MockDataProvider
        val mockCourse = MockDataProvider.mockCourses.first()
        assertTrue(MockDataProvider.isMockCourse(mockCourse))

        // Real parsed course from QiangZhi system
        val realCourse = CourseItem(
            id = "c_real_101",
            name = "计算机组成原理",
            room = "工科楼-301",
            teacher = "刘老师",
            dayOfWeek = 2,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL
        )
        assertFalse(MockDataProvider.isMockCourse(realCourse))
    }

    @Test
    fun testMockCourseClearingFilter() {
        val realCourse = CourseItem(
            id = "c_real_101",
            name = "计算机组成原理",
            room = "工科楼-301",
            teacher = "刘老师",
            dayOfWeek = 2,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL
        )
        val mixedCourses = MockDataProvider.mockCourses + listOf(realCourse)
        val cleanedCourses = mixedCourses.filterNot { MockDataProvider.isMockCourse(it) }

        assertEquals(1, cleanedCourses.size)
        assertEquals(listOf(realCourse), cleanedCourses)
    }

    @Test
    fun testIsMockTodoIdentification() {
        // Mock test todos by ID
        val mockTodo1 = MockDataProvider.mockTodos.first()
        assertTrue(MockDataProvider.isMockTodo(mockTodo1))

        val mockTodoWithPrefix = TodoItem(
            id = "mock_todo_999",
            title = "自定义Mock待办"
        )
        assertTrue(MockDataProvider.isMockTodo(mockTodoWithPrefix))

        // Real user todo with same title as mock data should NOT be considered mock
        val userTodoWithSameTitle = TodoItem(
            id = "custom_id_1",
            title = "课间向张伟教授请教高数第4题"
        )
        assertFalse(MockDataProvider.isMockTodo(userTodoWithSameTitle))

        // Real user created todo
        val userTodo = TodoItem(
            id = "user_todo_123",
            title = "周五前提交数据结构实验报告",
            targetTime = "15:00"
        )
        assertFalse(MockDataProvider.isMockTodo(userTodo))
    }

    @Test
    fun testMockTodoClearingFilter() {
        val userTodo1 = TodoItem(id = "u1", title = "买高数教材")
        val userTodo2 = TodoItem(id = "u2", title = "借阅《深入理解计算机系统》")
        val mixedList = MockDataProvider.mockTodos + listOf(userTodo1, userTodo2)

        val cleanedList = mixedList.filterNot { MockDataProvider.isMockTodo(it) }

        assertEquals(2, cleanedList.size)
        assertEquals(listOf(userTodo1, userTodo2), cleanedList)
    }

    @Test
    fun testIsMockEventIdentification() {
        // Mock test events by ID
        val mockEvent1 = MockDataProvider.mockEvents.first()
        assertTrue(MockDataProvider.isMockEvent(mockEvent1))

        val mockEventWithPrefix = ScheduleEvent(
            id = "mock_event_999",
            title = "自定义Mock日程",
            time = "12:00"
        )
        assertTrue(MockDataProvider.isMockEvent(mockEventWithPrefix))

        // Real user event with same title as mock data should NOT be considered mock
        val userEventWithSameTitle = ScheduleEvent(
            id = "custom_event_999",
            title = "ACM集训队周常技术研讨会",
            location = "信科楼205",
            time = "18:40",
            eventType = EventType.MEETING
        )
        assertFalse(MockDataProvider.isMockEvent(userEventWithSameTitle))

        // Real user created event
        val userEvent = ScheduleEvent(
            id = "user_event_001",
            title = "班级期末总结与表彰大会",
            location = "大学生活动中心101",
            time = "19:00",
            eventType = EventType.MEETING
        )
        assertFalse(MockDataProvider.isMockEvent(userEvent))
    }

    @Test
    fun testMockEventClearingFilter() {
        val userEvent1 = ScheduleEvent(
            id = "ue1",
            title = "考研数学经验分享会",
            time = "14:00",
            eventType = EventType.MEETING
        )
        val userEvent2 = ScheduleEvent(
            id = "ue2",
            title = "校园十佳歌手初赛",
            time = "18:30",
            eventType = EventType.ACTIVITY
        )
        val mixedEvents = MockDataProvider.mockEvents + listOf(userEvent1, userEvent2)

        val cleanedEvents = mixedEvents.filterNot { MockDataProvider.isMockEvent(it) }

        assertEquals(2, cleanedEvents.size)
        assertEquals(listOf(userEvent1, userEvent2), cleanedEvents)
    }
}
