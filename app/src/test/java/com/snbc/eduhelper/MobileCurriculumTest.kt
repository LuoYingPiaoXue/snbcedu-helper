package com.snbc.eduhelper

import com.snbc.eduhelper.data.model.CourseEntity
import com.snbc.eduhelper.data.model.CurriculumResponse
import com.snbc.eduhelper.data.model.MobileCourseItem
import com.snbc.eduhelper.data.model.TeachingWeekResponse
import com.snbc.eduhelper.data.model.WeekDateItem
import com.snbc.eduhelper.model.WeekType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MobileCurriculumTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val sampleCurriculumJson = """
    {
      "code": "1",
      "Msg": "success~",
      "needClassName": "0",
      "needClassRoomNub": "0",
      "data": [
        {
          "week": "all",
          "nodes": "12",
          "weekday": "3",
          "bz": null,
          "topInfo": null,
          "date": [
            {
              "xqmc": "一",
              "mxrq": "2026-08-31",
              "zc": "1",
              "xqid": "1",
              "rq": "31"
            },
            {
              "xqmc": "二",
              "mxrq": "2026-09-01",
              "zc": "1",
              "xqid": "2",
              "rq": "01"
            },
            {
              "xqmc": "日",
              "mxrq": "2026-09-06",
              "zc": "1",
              "xqid": "0",
              "rq": "06"
            }
          ],
          "courses": [
            {
              "courseName": "影视特效",
              "teacherName": "王老师",
              "location": "实训楼305",
              "classroomName": "实训楼305",
              "classroomNub": "01149",
              "buildingName": "第一教学楼",
              "classWeek": "1-16",
              "classWeekDetails": ",1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,",
              "weekDay": "1",
              "classTime": "10102",
              "weekNoteDetail": "101,102",
              "startTime": "08:30",
              "endTIme": "10:10",
              "coursesNote": 2,
              "ktmc": "示例专业(25)01班",
              "xkrs": 52,
              "khfs": "考试",
              "fzmc": "",
              "jx0404id": "202620271000730",
              "jx0408id": "A1000000000000000000000000000001",
              "isRepeatCode": "0",
              "buttonCode": "0"
            },
            {
              "courseName": "体育（3）",
              "teacherName": "李老师",
              "location": "",
              "classroomName": "乒乓球馆",
              "classroomNub": "",
              "buildingName": "",
              "classWeek": "1-16",
              "classWeekDetails": ",1,3,5,7,9,11,13,15,",
              "weekDay": "5",
              "classTime": "50506",
              "weekNoteDetail": "505,506",
              "startTime": "13:30",
              "endTIme": "15:10",
              "coursesNote": 2,
              "ktmc": "示例专业(25)[01-02]班",
              "xkrs": 40,
              "khfs": "考试",
              "fzmc": "乒乓球",
              "jx0404id": "202620271001298",
              "jx0408id": "A1000000000000000000000000000002",
              "isRepeatCode": "0",
              "buttonCode": "0"
            }
          ]
        }
      ]
    }
    """.trimIndent()

    @Test
    fun testCurriculumResponseDeserialization() {
        val response = json.decodeFromString<CurriculumResponse>(sampleCurriculumJson)
        assertTrue(response.isSuccess)
        assertEquals("1", response.code)
        assertEquals(1, response.data.size)

        val curriculumData = response.data.first()
        assertEquals("all", curriculumData.week)
        assertEquals("12", curriculumData.nodes)
        assertEquals(3, curriculumData.date.size)
        assertEquals(2, curriculumData.courses.size)
    }

    @Test
    fun testErrorResponseWithNullData() {
        val errorJson = """
        {
          "code": "0",
          "Msg": "未登录或登录已超时！",
          "data": null
        }
        """.trimIndent()

        val response = json.decodeFromString<CurriculumResponse>(errorJson)
        assertFalse(response.isSuccess)
        assertEquals("0", response.code)
        assertEquals("未登录或登录已超时！", response.msg)
        assertTrue(response.data.isEmpty())
    }

    @Test
    fun testCurriculumWithNumericAndNullFields() {
        val jsonWithNumbersAndNulls = """
        {
          "code": 1,
          "msg": "success",
          "data": [
            {
              "week": 1,
              "nodes": 12,
              "date": [
                {
                  "xqmc": "一",
                  "mxrq": "2026-08-31",
                  "zc": 1,
                  "xqid": 1,
                  "rq": 31
                }
              ],
              "courses": [
                {
                  "courseName": "测试课程",
                  "teacherName": null,
                  "location": null,
                  "classroomName": null,
                  "classWeek": "1-16",
                  "classWeekDetails": ",1,2,3,4,",
                  "weekDay": 2,
                  "classTime": 20102,
                  "startTime": "08:30",
                  "endTime": "10:10",
                  "coursesNote": "2",
                  "xkrs": "45"
                }
              ]
            }
          ]
        }
        """.trimIndent()

        val response = json.decodeFromString<CurriculumResponse>(jsonWithNumbersAndNulls)
        assertTrue(response.isSuccess)
        assertEquals("1", response.code)
        assertEquals(1, response.data.size)

        val course = response.data.first().courses.first()
        assertEquals("测试课程", course.courseName)
        assertEquals("任课教师", course.effectiveTeacher)
        assertEquals("待定地点", course.effectiveLocation)
        assertEquals("2", course.weekDay)
        assertEquals("10:10", course.endTIme)
        assertEquals(2, course.coursesNote)
        assertEquals(45, course.xkrs)
        assertEquals(listOf(1, 2, 3, 4), course.parseActiveWeeks())
    }

    @Test
    fun testCurriculumWithSingleObjectData() {
        val singleObjectJson = """
        {
          "code": "1",
          "Msg": "success",
          "data": {
            "week": "all",
            "nodes": "12",
            "courses": [
              {
                "courseName": "单对象测试",
                "classWeekDetails": ",1,2,"
              }
            ]
          }
        }
        """.trimIndent()

        val response = json.decodeFromString<CurriculumResponse>(singleObjectJson)
        assertTrue(response.isSuccess)
        assertEquals(1, response.data.size)
        assertEquals("单对象测试", response.data.first().courses.first().courseName)
    }

    @Test
    fun testDeduceSemesterStartDateArbitraryWeek() {
        fun deduceStartDate(allDates: List<WeekDateItem>): String? {
            for (item in allDates) {
                if (item.mxrq.isBlank()) continue
                val date = try { LocalDate.parse(item.mxrq.trim()) } catch (e: Exception) { null } ?: continue
                val zc = item.zc.toIntOrNull() ?: 1
                val xqid = when (item.xqid.trim()) {
                    "1" -> 1
                    "2" -> 2
                    "3" -> 3
                    "4" -> 4
                    "5" -> 5
                    "6" -> 6
                    "0", "7" -> 7
                    else -> when (item.xqmc.trim()) {
                        "一" -> 1
                        "二" -> 2
                        "三" -> 3
                        "四" -> 4
                        "五" -> 5
                        "六" -> 6
                        "日", "天" -> 7
                        else -> date.dayOfWeek.value
                    }
                }
                val mondayOfThisWeek = date.minusDays((xqid - 1).toLong())
                val week1Monday = mondayOfThisWeek.minusWeeks((zc - 1).coerceAtLeast(0).toLong())
                return week1Monday.toString()
            }
            return null
        }

        // Case 1: Week 1 Monday
        val dates1 = listOf(WeekDateItem(xqmc = "一", mxrq = "2026-08-31", zc = "1", xqid = "1"))
        assertEquals("2026-08-31", deduceStartDate(dates1))

        // Case 2: Week 1 Wednesday
        val dates2 = listOf(WeekDateItem(xqmc = "三", mxrq = "2026-09-02", zc = "1", xqid = "3"))
        assertEquals("2026-08-31", deduceStartDate(dates2))

        // Case 3: Week 12 Wednesday (2026-11-18)
        val dates3 = listOf(WeekDateItem(xqmc = "三", mxrq = "2026-11-18", zc = "12", xqid = "3"))
        assertEquals("2026-08-31", deduceStartDate(dates3))

        // Case 4: Week 15 Sunday (2026-12-13)
        val dates4 = listOf(WeekDateItem(xqmc = "日", mxrq = "2026-12-13", zc = "15", xqid = "0"))
        assertEquals("2026-08-31", deduceStartDate(dates4))
    }

    @Test
    fun testSemesterNameAndCodeExtraction() {
        fun extractSemester(id: String): Pair<String, String>? {
            if (id.length >= 9 && id.take(8).all { it.isDigit() }) {
                val y1 = id.substring(0, 4)
                val y2 = id.substring(4, 8)
                val semNum = id.substring(8, 9)
                val semText = when (semNum) {
                    "1" -> "第一学期"
                    "2" -> "第二学期"
                    "3" -> "第三学期"
                    else -> "第${semNum}学期"
                }
                return Pair("$y1-${y2}学年 $semText", "$y1-$y2-$semNum")
            }
            return null
        }

        val result1 = extractSemester("202620271000730")
        assertNotNull(result1)
        assertEquals("2026-2027学年 第一学期", result1?.first)
        assertEquals("2026-2027-1", result1?.second)

        val result2 = extractSemester("202520262001298")
        assertNotNull(result2)
        assertEquals("2025-2026学年 第二学期", result2?.first)
        assertEquals("2025-2026-2", result2?.second)
    }

    @Test
    fun testTimeSectionSplitting() {
        fun timeToMinutes(timeStr: String): Int {
            val parts = timeStr.trim().split(":")
            return parts[0].toInt() * 60 + parts[1].toInt()
        }
        fun minutesToTime(totalMinutes: Int): String {
            val h = (totalMinutes / 60) % 24
            val m = totalMinutes % 60
            return "%02d:%02d".format(h, m)
        }

        // Split 2-section block 08:30 - 10:10 (100 min total)
        val startMin = timeToMinutes("08:30")
        val endMin = timeToMinutes("10:10")
        val totalInterval = endMin - startMin
        val singleLen = (totalInterval - 10) / 2
        assertEquals(45, singleLen)

        val sec1Start = minutesToTime(startMin)
        val sec1End = minutesToTime(startMin + singleLen)
        val sec2Start = minutesToTime(startMin + singleLen + 10)
        val sec2End = minutesToTime(endMin)

        assertEquals("08:30", sec1Start)
        assertEquals("09:15", sec1End)
        assertEquals("09:25", sec2Start)
        assertEquals("10:10", sec2End)
    }

    @Test
    fun testMobileCourseItemParsingAndWeeks() {
        val response = json.decodeFromString<CurriculumResponse>(sampleCurriculumJson)
        val courses = response.data.first().courses

        val course1 = courses[0]
        assertEquals("影视特效", course1.courseName)
        assertEquals("王老师", course1.teacherName)
        assertEquals("实训楼305", course1.effectiveLocation)
        assertEquals("08:30", course1.startTime)
        assertEquals("10:10", course1.endTIme)
        assertEquals("10102", course1.classTime)

        val weeks1 = course1.parseActiveWeeks()
        assertEquals(16, weeks1.size)
        assertEquals(1, weeks1.first())
        assertEquals(16, weeks1.last())

        val course2 = courses[1]
        assertEquals("体育（3）", course2.courseName)
        assertEquals("乒乓球馆", course2.effectiveLocation)
        val weeks2 = course2.parseActiveWeeks()
        assertEquals(listOf(1, 3, 5, 7, 9, 11, 13, 15), weeks2)
    }

    @Test
    fun testClassTimeSectionExtraction() {
        fun extractSectionAndCount(classTime: String, defaultNote: Int): Pair<Int, Int> {
            var startSection = 1
            var sectionCount = defaultNote.coerceAtLeast(1)
            if (classTime.length >= 5) {
                val sSec = classTime.substring(1, 3).toIntOrNull()
                val eSec = classTime.substring(3, 5).toIntOrNull()
                if (sSec != null && eSec != null && eSec >= sSec) {
                    startSection = sSec
                    sectionCount = eSec - sSec + 1
                }
            } else if (classTime.length == 4) {
                val sSec = classTime.substring(0, 2).toIntOrNull()
                val eSec = classTime.substring(2, 4).toIntOrNull()
                if (sSec != null && eSec != null && eSec >= sSec) {
                    startSection = sSec
                    sectionCount = eSec - sSec + 1
                }
            }
            return Pair(startSection, sectionCount)
        }

        val (s1, c1) = extractSectionAndCount("10102", 2)
        assertEquals(1, s1)
        assertEquals(2, c1)

        val (s2, c2) = extractSectionAndCount("50506", 2)
        assertEquals(5, s2)
        assertEquals(2, c2)

        val (s3, c3) = extractSectionAndCount("30708", 2)
        assertEquals(7, s3)
        assertEquals(2, c3)

        val (s4, c4) = extractSectionAndCount("0304", 2)
        assertEquals(3, s4)
        assertEquals(2, c4)
    }

    @Test
    fun testCourseEntityConversion() {
        val entity = CourseEntity(
            id = "202620271000730_1_1",
            name = "影视特效",
            room = "西305",
            teacher = "王老师",
            dayOfWeek = 1,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            weeksList = (1..16).toList(),
            colorIndex = 2
        )

        val item = entity.toCourseItem()
        assertEquals(entity.id, item.id)
        assertEquals(entity.name, item.name)
        assertEquals(entity.room, item.room)
        assertEquals(entity.teacher, item.teacher)
        assertEquals(entity.dayOfWeek, item.dayOfWeek)
        assertEquals(entity.startSection, item.startSection)
        assertEquals(entity.sectionCount, item.sectionCount)
        assertEquals(2, item.endSection)
        assertTrue(item.isActiveInWeek(5))
        assertTrue(item.isActiveInWeek(16))
        assertEquals("第1-2节 (2节连上)", item.sectionRangeDescription)
    }

    @Test
    fun testTeachingWeekResponse() {
        val sampleWeeksJson = """
        {
          "code": "1",
          "Msg": "success",
          "data": [
            { "week": "1" },
            { "week": "2" },
            { "week": "20" }
          ]
        }
        """.trimIndent()

        val response = json.decodeFromString<TeachingWeekResponse>(sampleWeeksJson)
        assertTrue(response.isSuccess)
        assertEquals(3, response.data.size)
        val maxWeek = response.data.mapNotNull { it.week.toIntOrNull() }.maxOrNull()
        assertEquals(20, maxWeek)
    }
}
