package com.snbc.eduhelper.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class ScheduleConfig(
    val semesterName: String = "2026-2027学年 秋季学期",
    val semesterStartDate: String = "2026-09-01",
    val totalWeeks: Int = 20,
    val currentWeek: Int = 5,
    val totalSectionsPerDay: Int = 12,
    val defaultCourseDurationMinutes: Int = 45,
    val timeSections: List<TimeSection> = emptyList()
)
