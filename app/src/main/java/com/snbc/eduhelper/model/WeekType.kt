package com.snbc.eduhelper.model

import kotlinx.serialization.Serializable

@Serializable
enum class WeekType(val label: String) {
    ALL("每周"),
    ODD("单周"),
    EVEN("双周")
}
