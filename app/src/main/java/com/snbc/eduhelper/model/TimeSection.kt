package com.snbc.eduhelper.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class TimeSection(
    val section: Int,
    val name: String,
    val startTime: String,
    val endTime: String
) {
    val displayRange: String get() = "$startTime - $endTime"
}
