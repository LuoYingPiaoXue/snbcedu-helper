package com.snbc.eduhelper.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class CourseItem(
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
    val isCustomModified: Boolean = false
) {
    val endSection: Int get() = startSection + sectionCount - 1

    fun isActiveInWeek(week: Int): Boolean {
        if (weeksList.isNotEmpty()) {
            return weeksList.contains(week)
        }
        if (week < startWeek || week > endWeek) return false
        return when (weekType) {
            WeekType.ALL -> true
            WeekType.ODD -> week % 2 != 0
            WeekType.EVEN -> week % 2 == 0
        }
    }

    val weekRangeDescription: String
        get() {
            if (weeksList.isNotEmpty()) {
                val sorted = weeksList.distinct().sorted()
                if (sorted.isEmpty()) return "${startWeek}-${endWeek}周 (${weekType.label})"

                val isAllOdd = sorted.size > 1 && sorted.all { it % 2 != 0 } && sorted == (sorted.first()..sorted.last() step 2).toList()
                val isAllEven = sorted.size > 1 && sorted.all { it % 2 == 0 } && sorted == (sorted.first()..sorted.last() step 2).toList()

                if (isAllOdd) {
                    return "${sorted.first()}-${sorted.last()}周 (单)"
                }
                if (isAllEven) {
                    return "${sorted.first()}-${sorted.last()}周 (双)"
                }

                // 合并连续区间
                val ranges = mutableListOf<Pair<Int, Int>>()
                var rangeStart = sorted[0]
                var rangeEnd = sorted[0]

                for (i in 1 until sorted.size) {
                    val w = sorted[i]
                    if (w == rangeEnd + 1) {
                        rangeEnd = w
                    } else {
                        ranges.add(Pair(rangeStart, rangeEnd))
                        rangeStart = w
                        rangeEnd = w
                    }
                }
                ranges.add(Pair(rangeStart, rangeEnd))

                val rangeText = ranges.joinToString(", ") { (s, e) ->
                    if (s == e) "$s" else "$s-$e"
                }
                return "${rangeText}周"
            }
            return "${startWeek}-${endWeek}周 (${weekType.label})"
        }

    val sectionRangeDescription: String
        get() = "第${startSection}-${endSection}节 (${sectionCount}节连上)"

    fun getEffectiveWeeks(totalWeeks: Int = 40): Set<Int> {
        if (weeksList.isNotEmpty()) {
            return weeksList.toSet()
        }
        return (startWeek..endWeek).filter { isActiveInWeek(it) }.toSet()
    }

    fun sharesAnyActiveWeekWith(other: CourseItem): Boolean {
        if (weeksList.isNotEmpty() && other.weeksList.isNotEmpty()) {
            return weeksList.any { other.weeksList.contains(it) }
        }
        val myWeeks = getEffectiveWeeks()
        val otherWeeks = other.getEffectiveWeeks()
        return (myWeeks intersect otherWeeks).isNotEmpty()
    }

    fun hasSectionOverlapWith(other: CourseItem): Boolean {
        return !(other.endSection < startSection || other.startSection > endSection)
    }

    fun hasConflictWith(other: CourseItem): Boolean {
        return dayOfWeek == other.dayOfWeek &&
                hasSectionOverlapWith(other) &&
                sharesAnyActiveWeekWith(other)
    }
}
