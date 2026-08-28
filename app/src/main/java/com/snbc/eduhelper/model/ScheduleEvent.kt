package com.snbc.eduhelper.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

@Serializable
enum class EventType(val displayName: String, val colorHex: Long) {
    MEETING("会议", 0xFF2196F3),     // Blue
    EXAM("考试", 0xFFE91E63),        // Pink / Red
    ACTIVITY("活动", 0xFF4CAF50),    // Green
    LECTURE("讲座", 0xFFFF9800),     // Orange
    CUSTOM("日程", 0xFF9C27B0);      // Purple

    val color: Color get() = Color(colorHex)
}

@Immutable
@Serializable
data class ScheduleEvent(
    val id: String,
    val title: String,
    val location: String = "",
    val time: String, // e.g. "14:30"
    val durationMinutes: Int = 60,
    val eventType: EventType = EventType.MEETING,
    val dayOfWeek: Int = 1,
    val week: Int = 1,
    val note: String? = null,
    val date: String? = null
)

typealias ScheduleEventEntity = ScheduleEvent

