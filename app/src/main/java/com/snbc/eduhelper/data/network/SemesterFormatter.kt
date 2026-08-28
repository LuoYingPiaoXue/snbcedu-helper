package com.snbc.eduhelper.data.network

import kotlinx.serialization.Serializable

@Serializable
data class SemesterOption(
    val value: String,
    val text: String,
    val isSelected: Boolean = false
)

object SemesterFormatter {

    private val semesterPattern = Regex("""^(\d{4}-\d{4})-(\d+)$""")

    fun formatSemesterName(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val match = semesterPattern.find(trimmed)
        if (match != null) {
            val academicYear = match.groupValues[1]
            val termNum = match.groupValues[2]
            val termCn = when (termNum) {
                "1" -> "第一学期"
                "2" -> "第二学期"
                "3" -> "第三学期"
                else -> "第${termNum}学期"
            }
            return "${academicYear}学年 $termCn"
        }
        return trimmed
    }
}
