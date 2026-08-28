package com.snbc.eduhelper.model

import androidx.compose.runtime.Immutable

@Immutable
enum class TodoAutoClearDuration(val key: String, val days: Int, val displayName: String) {
    NEVER("never", 0, "从不自动清理"),
    IMMEDIATELY("immediately", -1, "完成后立即清理"),
    ONE_DAY("1_day", 1, "完成 1 天后清理"),
    THREE_DAYS("3_days", 3, "完成 3 天后清理"),
    SEVEN_DAYS("7_days", 7, "完成 7 天后清理"),
    THIRTY_DAYS("30_days", 30, "完成 30 天后清理");

    companion object {
        fun fromKey(key: String?): TodoAutoClearDuration {
            return entries.firstOrNull { it.key == key } ?: NEVER
        }
    }
}
