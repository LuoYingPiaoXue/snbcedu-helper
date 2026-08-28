package com.snbc.eduhelper.data

import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.EventType
import com.snbc.eduhelper.model.ScheduleConfig
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.model.TodoItem
import com.snbc.eduhelper.model.WeekType
import java.time.LocalDate

object MockDataProvider {

    val SINGLE_TIME_SLOTS: Map<Int, Pair<String, String>> = mapOf(
        1 to ("08:30" to "09:20"),
        2 to ("09:20" to "10:10"),
        3 to ("10:20" to "11:10"),
        4 to ("11:10" to "12:00"),
        5 to ("13:30" to "14:20"),
        6 to ("14:20" to "15:10"),
        7 to ("15:20" to "16:10"),
        8 to ("16:10" to "17:00"),
        9 to ("17:40" to "18:30"),
        10 to ("18:30" to "19:20"),
        11 to ("19:30" to "20:20"),
        12 to ("20:20" to "21:10")
    )

    val defaultTimeSections: List<TimeSection> = SINGLE_TIME_SLOTS.map { (section, times) ->
        TimeSection(
            section = section,
            name = "第${section}节",
            startTime = times.first,
            endTime = times.second
        )
    }

    val defaultScheduleConfig = ScheduleConfig(
        semesterName = "2026-2027学年 秋季学期",
        semesterStartDate = "2026-09-01",
        totalWeeks = 20,
        currentWeek = 5,
        totalSectionsPerDay = 12,
        defaultCourseDurationMinutes = 50,
        timeSections = defaultTimeSections
    )

    val mockCourses: List<CourseItem> = listOf(
        // Monday
        CourseItem(
            id = "c1",
            name = "高等数学 (上)",
            room = "教3-201",
            teacher = "张伟 教授",
            dayOfWeek = 1,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 0,
            note = "请携带教材与高数练习册"
        ),
        CourseItem(
            id = "c2",
            name = "大学英语 (III)",
            room = "教1-105",
            teacher = "Sarah Johnson",
            dayOfWeek = 1,
            startSection = 3,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ODD,
            colorIndex = 1,
            note = "单周线下上课，双周网络自主学习"
        ),
        CourseItem(
            id = "c3",
            name = "英语视听说",
            room = "实1-302",
            teacher = "李明 讲师",
            dayOfWeek = 1,
            startSection = 3,
            sectionCount = 2,
            startWeek = 2,
            endWeek = 16,
            weekType = WeekType.EVEN,
            colorIndex = 2,
            note = "双周语音室上课"
        ),
        CourseItem(
            id = "c4",
            name = "操作系统原理",
            room = "信科楼402",
            teacher = "陈建国 教授",
            dayOfWeek = 1,
            startSection = 5,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 3,
            note = "重点关注进程同步与内存分页章节"
        ),
        CourseItem(
            id = "c5",
            name = "移动应用开发 (Android)",
            room = "信科机房501",
            teacher = "王强 副教授",
            dayOfWeek = 1,
            startSection = 9,
            sectionCount = 3,
            startWeek = 1,
            endWeek = 18,
            weekType = WeekType.ALL,
            colorIndex = 4,
            note = "携带个人笔记本电脑进行 Compose 实验"
        ),

        // Tuesday
        CourseItem(
            id = "c6",
            name = "线性代数",
            room = "教2-301",
            teacher = "刘芳 副教授",
            dayOfWeek = 2,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 5
        ),
        CourseItem(
            id = "c7",
            name = "数据结构与算法",
            room = "教4-203",
            teacher = "赵敏 教授",
            dayOfWeek = 2,
            startSection = 5,
            sectionCount = 3,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 6,
            note = "包含上机实践环节"
        ),
        CourseItem(
            id = "c8",
            name = "形势与政策",
            room = "大学生活动中心",
            teacher = "辅导员团队",
            dayOfWeek = 2,
            startSection = 8,
            sectionCount = 1,
            startWeek = 1,
            endWeek = 8,
            weekType = WeekType.ALL,
            colorIndex = 7
        ),

        // Wednesday
        CourseItem(
            id = "c9",
            name = "大学物理 (A)",
            room = "物理楼101",
            teacher = "孙博 教授",
            dayOfWeek = 3,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 0
        ),
        CourseItem(
            id = "c10",
            name = "计算机网络",
            room = "信科楼305",
            teacher = "周杰 副教授",
            dayOfWeek = 3,
            startSection = 3,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 1
        ),
        CourseItem(
            id = "c11",
            name = "数据库系统设计",
            room = "信科机房302",
            teacher = "吴敏 讲师",
            dayOfWeek = 3,
            startSection = 7,
            sectionCount = 2,
            startWeek = 2,
            endWeek = 16,
            weekType = WeekType.EVEN,
            colorIndex = 2
        ),

        // Thursday
        CourseItem(
            id = "c12",
            name = "高等数学 (上)",
            room = "教3-201",
            teacher = "张伟 教授",
            dayOfWeek = 4,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 0
        ),
        CourseItem(
            id = "c13",
            name = "软件工程导论",
            room = "教2-108",
            teacher = "郑凯 副教授",
            dayOfWeek = 4,
            startSection = 5,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 3
        ),
        CourseItem(
            id = "c14",
            name = "算法分析与复杂性",
            room = "教3-102",
            teacher = "赵敏 教授",
            dayOfWeek = 4,
            startSection = 7,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ODD,
            colorIndex = 6
        ),
        CourseItem(
            id = "c15",
            name = "羽毛球初级班",
            room = "体育馆2楼羽毛球场",
            teacher = "黄教练",
            dayOfWeek = 4,
            startSection = 10,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 4
        ),

        // Friday
        CourseItem(
            id = "c16",
            name = "计算机硬件体系实验",
            room = "信科硬件实验室A102",
            teacher = "陈建国 教授",
            dayOfWeek = 5,
            startSection = 1,
            sectionCount = 4,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 5,
            note = "4节连堂硬件连线实验"
        ),
        CourseItem(
            id = "c17",
            name = "编译原理",
            room = "信科楼201",
            teacher = "何明 教授",
            dayOfWeek = 5,
            startSection = 5,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            colorIndex = 7
        ),

        // Saturday
        CourseItem(
            id = "c18",
            name = "创新创业与专利实务",
            room = "创客空间201",
            teacher = "业界专家讲师",
            dayOfWeek = 6,
            startSection = 3,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 8,
            weekType = WeekType.ALL,
            colorIndex = 1
        )
    )

    val mockTodos: List<TodoItem> = listOf(
        TodoItem(
            id = "t1",
            title = "课间向张伟教授请教高数第4题",
            isDone = false,
            targetTime = "09:40",
            isBetweenClasses = true,
            relatedCourseName = "高等数学 (上)",
            dayOfWeek = 1
        ),
        TodoItem(
            id = "t2",
            title = "中午去第二食堂二楼拿快递",
            isDone = false,
            targetTime = "11:50",
            isBetweenClasses = false,
            dayOfWeek = 1
        ),
        TodoItem(
            id = "t3",
            title = "课前提交操作系统第2次实验报告",
            isDone = true,
            targetTime = "13:50",
            isBetweenClasses = false,
            relatedCourseName = "操作系统原理",
            dayOfWeek = 1
        ),
        TodoItem(
            id = "t4",
            title = "课间去打印店打印Android实验指导书",
            isDone = false,
            targetTime = "16:45",
            isBetweenClasses = true,
            relatedCourseName = "移动应用开发 (Android)",
            dayOfWeek = 1
        ),
        TodoItem(
            id = "t5",
            title = "晚上复习今日算法笔记并提交打卡",
            isDone = false,
            targetTime = "21:30",
            isBetweenClasses = false,
            dayOfWeek = 1
        )
    )

    val mockEvents: List<ScheduleEvent>
        get() {
            val today = LocalDate.now()
            return listOf(
                ScheduleEvent(
                    id = "e1",
                    title = "ACM集训队周常技术研讨会",
                    location = "信科楼 205",
                    time = "18:40",
                    durationMinutes = 60,
                    eventType = EventType.MEETING,
                    dayOfWeek = today.dayOfWeek.value,
                    week = 1,
                    note = "讨论动态规划与树状数组专题",
                    date = today.toString()
                ),
                ScheduleEvent(
                    id = "e2",
                    title = "操作系统期中阶段测验",
                    location = "教3-101",
                    time = "14:30",
                    durationMinutes = 90,
                    eventType = EventType.EXAM,
                    dayOfWeek = today.plusDays(2).dayOfWeek.value,
                    week = 1,
                    note = "开卷考试，请携带纸质笔记与参考书",
                    date = today.plusDays(2).toString()
                ),
                ScheduleEvent(
                    id = "e3",
                    title = "青协迎新志愿活动通气会",
                    location = "大学生活动中心 302",
                    time = "12:30",
                    durationMinutes = 30,
                    eventType = EventType.ACTIVITY,
                    dayOfWeek = today.plusDays(6).dayOfWeek.value,
                    week = 2,
                    note = "领取志愿者证件与服装",
                    date = today.plusDays(6).toString()
                ),
                ScheduleEvent(
                    id = "e4",
                    title = "前沿学术讲座：AI 与移动计算",
                    location = "实训楼 302",
                    time = "15:00",
                    durationMinutes = 90,
                    eventType = EventType.LECTURE,
                    dayOfWeek = today.plusDays(10).dayOfWeek.value,
                    week = 2,
                    note = "签到可获取第二课堂学分",
                    date = today.plusDays(10).toString()
                )
            )
        }

    val mockCourseIds: Set<String> by lazy { mockCourses.map { it.id }.toSet() }
    val mockTodoIds: Set<String> by lazy { mockTodos.map { it.id }.toSet() }
    val mockEventIds: Set<String> by lazy { mockEvents.map { it.id }.toSet() }

    fun isMockCourse(course: CourseItem): Boolean = mockCourseIds.contains(course.id) || course.id.startsWith("mock_")
    fun isMockTodo(todo: TodoItem): Boolean = mockTodoIds.contains(todo.id) || todo.id.startsWith("mock_todo_")
    fun isMockEvent(event: ScheduleEvent): Boolean = mockEventIds.contains(event.id) || event.id.startsWith("mock_event_")
}
