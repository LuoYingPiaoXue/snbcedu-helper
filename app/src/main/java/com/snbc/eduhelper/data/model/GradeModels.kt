package com.snbc.eduhelper.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 强智移动端通用 JSON 响应包装
 */
@Serializable
data class GradeApiResponse<T>(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("code")
    val code: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("Msg")
    val msg: String = "",

    @SerialName("data")
    val data: List<T> = emptyList()
) {
    val isSuccess: Boolean
        get() = code == "1" || code == "200"
}

/**
 * 移动端登录响应模型
 */
@Serializable
data class MobileLoginResponse(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("code")
    val code: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("Msg")
    val msg: String = "",

    @SerialName("data")
    val data: MobileUserInfo? = null
) {
    val isSuccess: Boolean
        get() = (code == "1" || code == "200") && data != null && data.token.isNotBlank()
}

/**
 * 移动端登录下发的用户信息
 */
@Serializable
data class MobileUserInfo(
    @SerialName("userNo")
    val userNo: String = "",

    @SerialName("name")
    val name: String = "",

    @SerialName("userType")
    val userType: String = "",

    @SerialName("academyName")
    val academyName: String = "",

    @SerialName("clsName")
    val className: String = "",

    @SerialName("entranceYear")
    val entranceYear: String = "",

    @SerialName("birthday")
    val birthday: String = "",

    @SerialName("token")
    val token: String = ""
)

/**
 * 学生成绩汇总与学分绩点
 */
@Serializable
data class StudentGradeSummary(
    @SerialName("studentID")
    val studentId: String = "",

    @SerialName("name")
    val name: String = "",

    @SerialName("yxzxf")
    val earnedCredits: String = "0.0",

    @SerialName("zxfjd")
    val totalGradePoint: String = "0",

    @SerialName("pjxfjd")
    val gpa: String = "0",

    @SerialName("pjcj")
    val averageScore: String = "",

    @SerialName("xqgpa")
    val semesterGpaList: List<String> = emptyList(),

    @SerialName("achievement")
    val achievements: List<CourseGradeItem> = emptyList()
)

/**
 * 单门课程成绩详情
 */
@Serializable
data class CourseGradeItem(
    @SerialName("cj0708id")
    val id: String = "",

    @SerialName("kcbh")
    val courseNo: String = "",

    @SerialName("courseName")
    val courseName: String = "",

    @SerialName("curSemesterName")
    val semesterName: String = "",

    @SerialName("credit")
    val credit: Double = 0.0,

    @SerialName("fraction")
    val score: String = "",

    @SerialName("curriculumAttributes")
    val courseAttribute: String = "",

    @SerialName("courseNature")
    val courseNature: String = "",

    @SerialName("examinationNature")
    val examNature: String = ""
) {
    /**
     * 判断成绩是否不及格（小于 60 分或标注不及格）
     */
    val isFailed: Boolean
        get() {
            if (score == "不及格") return true
            return score.toDoubleOrNull()?.let { it < 60.0 } ?: false
        }
}

/**
 * 学年学期实体
 */
@Serializable
data class SemesterItem(
    @SerialName("semesterId")
    val semesterId: String = "",

    @SerialName("semesterName")
    val semesterName: String = "",

    @SerialName("isdqxq")
    val isCurrentTerm: String = "0"
) {
    val isCurrent: Boolean
        get() = isCurrentTerm == "1"
}
