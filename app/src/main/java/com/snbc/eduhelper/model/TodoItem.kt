package com.snbc.eduhelper.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class TodoItem(
    val id: String,
    val title: String,
    val isDone: Boolean = false,
    val targetTime: String? = null, // e.g. "10:15"
    val isBetweenClasses: Boolean = false,
    val relatedCourseName: String? = null,
    val dayOfWeek: Int = 1,
    val dueDate: String? = null, // e.g. "2026-09-17" or "2026-09-17 18:00"
    val completedAt: Long? = null // Timestamp in milliseconds when marked as completed
)
