package com.snbc.eduhelper.data.model

import androidx.compose.runtime.Immutable
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.WeekType
import kotlinx.serialization.Serializable

/**
 * 课程持久化与领域实体模型 (CourseEntity)
 */
@Immutable
@Serializable
data class CourseEntity(
    val id: String,
    val name: String,
    val room: String,
    val teacher: String,
    val dayOfWeek: Int, // 1 (Mon) .. 7 (Sun)
    val startSection: Int,
    val sectionCount: Int,
    val startWeek: Int,
    val endWeek: Int,
    val weekType: WeekType = WeekType.ALL,
    val weeksList: List<Int> = emptyList(),
    val colorIndex: Int = 0,
    val note: String? = null,
    val isCustomModified: Boolean = false,
    val jx0404id: String = ""
) {
    val endSection: Int
        get() = startSection + sectionCount - 1

    /**
     * 转换为 UI 层消费的 CourseItem 模型
     */
    fun toCourseItem(): CourseItem {
        return CourseItem(
            id = id,
            name = name,
            room = room,
            teacher = teacher,
            dayOfWeek = dayOfWeek,
            startSection = startSection,
            sectionCount = sectionCount,
            startWeek = startWeek,
            endWeek = endWeek,
            weekType = weekType,
            weeksList = weeksList,
            colorIndex = colorIndex,
            note = note,
            isCustomModified = isCustomModified
        )
    }

    companion object {
        fun fromCourseItem(item: CourseItem, jx0404id: String = ""): CourseEntity {
            return CourseEntity(
                id = item.id,
                name = item.name,
                room = item.room,
                teacher = item.teacher,
                dayOfWeek = item.dayOfWeek,
                startSection = item.startSection,
                sectionCount = item.sectionCount,
                startWeek = item.startWeek,
                endWeek = item.endWeek,
                weekType = item.weekType,
                weeksList = item.weeksList,
                colorIndex = item.colorIndex,
                note = item.note,
                isCustomModified = item.isCustomModified,
                jx0404id = jx0404id
            )
        }
    }
}
