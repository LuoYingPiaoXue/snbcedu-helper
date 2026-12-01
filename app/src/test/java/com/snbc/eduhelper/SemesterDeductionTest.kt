package com.snbc.eduhelper

import com.snbc.eduhelper.data.model.MobileCourseItem
import com.snbc.eduhelper.data.repository.ScheduleRepository
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 学期推导回归测试: 重新同步后学期偶发跳到上学期
 *
 * 课程列表的顺序与子集并不稳定 (服务器返回顺序波动、week=all 失败时只剩本周课表),
 * 学期不能由"第一条可解析课程"决定。
 */
class SemesterDeductionTest {

    private val current = "2026-2027学年 第一学期" to "2026-2027-1"
    private val previous = "2025-2026学年 第二学期" to "2025-2026-2"

    // 本学期教学任务
    private val courseA = course("202620271000730", "示例课程A")
    private val courseB = course("202620271001298", "示例课程B")

    // 沿用旧学期教学任务 ID 的课程 (如重修), 会混在本学期课表里返回
    private val retakeCourse = course("202520262001298", "重修课程")
    private val anotherRetakeCourse = course("202520262001455", "重修课程2")

    @Test
    fun `test previous-semester course listed first does not hijack the semester`() {
        val courses = listOf(retakeCourse, courseA, courseB)

        assertEquals(current, ScheduleRepository.deduceSemesterNameAndCode(courses, "2026-08-31"))
    }

    @Test
    fun `test deduction does not depend on course order`() {
        val semesterStart = "2026-08-31"

        val orders = listOf(
            listOf(retakeCourse, courseA, courseB),
            listOf(courseA, retakeCourse, courseB),
            listOf(courseA, courseB, retakeCourse),
            listOf(retakeCourse, courseB, courseA),
            listOf(courseB, courseA, retakeCourse)
        )

        orders.forEach { assertEquals(current, ScheduleRepository.deduceSemesterNameAndCode(it, semesterStart)) }
    }

    // week=all 失败时只剩本周课表, 本周恰好以重修课为主
    @Test
    fun `test current-week-only subset resolves to the semester of the start date`() {
        val thisWeekOnly = listOf(retakeCourse, anotherRetakeCourse, courseA)

        assertEquals(current, ScheduleRepository.deduceSemesterNameAndCode(thisWeekOnly, "2026-08-31"))
    }

    @Test
    fun `test unanimous course ids win as before`() {
        val courses = listOf(courseA, courseB, course("202620271002146", "示例课程C"))

        assertEquals(current, ScheduleRepository.deduceSemesterNameAndCode(courses, "2026-08-31"))
        // 课程 ID 一致时不被开学日期的月份推断覆盖
        assertEquals(current, ScheduleRepository.deduceSemesterNameAndCode(courses, "2026-03-02"))
    }

    @Test
    fun `test unparseable ids fall back to the start date`() {
        val courses = listOf(
            course("", "无ID课程"),
            course("A1000000000000000000000000000001", "UUID课程"),
            course("20262027", "短ID课程")
        )

        assertEquals(current, ScheduleRepository.deduceSemesterNameAndCode(courses, "2026-08-31"))
        assertEquals(previous, ScheduleRepository.deduceSemesterNameAndCode(courses, "2026-03-02"))
        assertEquals(current, ScheduleRepository.deduceSemesterNameAndCode(emptyList(), null))
    }

    @Test
    fun `test blank and non-numeric ids are skipped in favour of a parseable one`() {
        val courses = listOf(course("", "无ID课程"), course("A1000000000000000000000000000001", "UUID课程"), courseA)

        assertEquals(current, ScheduleRepository.deduceSemesterNameAndCode(courses, "2026-08-31"))
    }

    // 开学日期所属学期不在候选里时退回票数最多者; 票数相同保留先出现者, 与旧的"取首条"取向一致
    @Test
    fun `test split votes with a foreign start date fall back to the most-voted`() {
        val older = "2024-2025学年 第一学期" to "2024-2025-1"
        val middle = "2025-2026学年 第一学期" to "2025-2026-1"

        val mostVotedWins = listOf(
            course("202420251000111"),
            course("202520261000222"),
            course("202520261000333")
        )
        assertEquals(middle, ScheduleRepository.deduceSemesterNameAndCode(mostVotedWins, "2026-08-31"))

        val tieKeepsFirst = listOf(course("202420251000111"), course("202520261000222"))
        assertEquals(older, ScheduleRepository.deduceSemesterNameAndCode(tieKeepsFirst, "2026-08-31"))
    }

    private fun course(id: String, name: String = "示例课程") = MobileCourseItem(courseName = name, jx0404id = id)
}
