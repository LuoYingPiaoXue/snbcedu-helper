package com.snbc.eduhelper.data.mock

import com.snbc.eduhelper.data.model.CourseGradeItem
import com.snbc.eduhelper.data.model.SemesterItem
import com.snbc.eduhelper.data.model.StudentGradeSummary

object GradeMockData {

    val mockSemesters = listOf(
        SemesterItem(semesterId = "2025-2026-2", semesterName = "2025-2026-2", isCurrentTerm = "1"),
        SemesterItem(semesterId = "2025-2026-1", semesterName = "2025-2026-1", isCurrentTerm = "0"),
        SemesterItem(semesterId = "2024-2025-2", semesterName = "2024-2025-2", isCurrentTerm = "0"),
        SemesterItem(semesterId = "2024-2025-1", semesterName = "2024-2025-1", isCurrentTerm = "0")
    )

    val mockCourses202520262 = listOf(
        CourseGradeItem(
            id = "mock_01",
            courseNo = "G25B2013",
            courseName = "Photoshop图像处理",
            semesterName = "2025-2026-2",
            credit = 3.0,
            score = "90.2",
            courseAttribute = "必修",
            courseNature = "专业必修课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_02",
            courseNo = "G25B2062",
            courseName = "计算机网络技术",
            semesterName = "2025-2026-2",
            credit = 2.0,
            score = "90",
            courseAttribute = "必修",
            courseNature = "专业必修课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_03",
            courseNo = "G25B2072",
            courseName = "影视后期制作",
            semesterName = "2025-2026-2",
            credit = 3.0,
            score = "91.8",
            courseAttribute = "必修",
            courseNature = "专业必修课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_04",
            courseNo = "G25B2091",
            courseName = "Web前端设计（HTML+CSS+JS）",
            semesterName = "2025-2026-2",
            credit = 4.0,
            score = "91.2",
            courseAttribute = "必修",
            courseNature = "专业必修课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_05",
            courseNo = "G25B3101",
            courseName = "华为HCIA职业认证（1）",
            semesterName = "2025-2026-2",
            credit = 4.0,
            score = "89.2",
            courseAttribute = "限选",
            courseNature = "专业限选课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_06",
            courseNo = "G25C2075",
            courseName = "平面图像设计实训",
            semesterName = "2025-2026-2",
            credit = 2.0,
            score = "89",
            courseAttribute = "必修",
            courseNature = "专业实践课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_07",
            courseNo = "G58B2009",
            courseName = "数据库应用技术",
            semesterName = "2025-2026-2",
            credit = 4.0,
            score = "88.5",
            courseAttribute = "必修",
            courseNature = "专业必修课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_08",
            courseNo = "GGBA1002",
            courseName = "军事理论",
            semesterName = "2025-2026-2",
            credit = 2.0,
            score = "76.2",
            courseAttribute = "必修",
            courseNature = "公共必修课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_09",
            courseNo = "GGBA1004",
            courseName = "形势与政策（2）",
            semesterName = "2025-2026-2",
            credit = 0.2,
            score = "88.3",
            courseAttribute = "必修",
            courseNature = "公共必修课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_10",
            courseNo = "GGBA6171",
            courseName = "三泰文化概论",
            semesterName = "2025-2026-2",
            credit = 1.0,
            score = "92.4",
            courseAttribute = "限选",
            courseNature = "通识选修课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_11",
            courseNo = "GGBB1020",
            courseName = "体育（2）",
            semesterName = "2025-2026-2",
            credit = 2.0,
            score = "70",
            courseAttribute = "必修",
            courseNature = "公共基础课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_12",
            courseNo = "GGBB1023",
            courseName = "习近平新时代中国特色社会主义思想概论",
            semesterName = "2025-2026-2",
            credit = 3.0,
            score = "91.4",
            courseAttribute = "必修",
            courseNature = "思想政治课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_13",
            courseNo = "GGBB1143",
            courseName = "职场通用英语（2）",
            semesterName = "2025-2026-2",
            credit = 4.0,
            score = "90",
            courseAttribute = "必修",
            courseNature = "公共基础课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_14",
            courseNo = "GGBB1170",
            courseName = "国家安全教育",
            semesterName = "2025-2026-2",
            credit = 1.0,
            score = "82",
            courseAttribute = "必修",
            courseNature = "公共基础课",
            examNature = "正常考试"
        ),
        CourseGradeItem(
            id = "mock_15",
            courseNo = "GGBC6147",
            courseName = "艺术实践",
            semesterName = "2025-2026-2",
            credit = 1.0,
            score = "87.5",
            courseAttribute = "限选",
            courseNature = "通识选修课",
            examNature = "正常考试"
        )
    )

    val mockSummary = StudentGradeSummary(
        studentId = "20250001001",
        name = "示例同学",
        earnedCredits = "64.4",
        totalGradePoint = "182.5",
        gpa = "3.85",
        averageScore = "87.6",
        semesterGpaList = listOf("3.78", "3.85"),
        achievements = mockCourses202520262
    )
}
