package com.snbc.eduhelper.data.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/**
 * 宽松字符串反序列化器：能容错处理 String、Int、Long、Double、Boolean、JsonNull
 */
object LenientStringSerializer : KSerializer<String> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("LenientString", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            return when (element) {
                is JsonPrimitive -> element.contentOrNull ?: ""
                is JsonNull -> ""
                else -> element.toString()
            }
        }
        return try { decoder.decodeString() } catch (e: Exception) { "" }
    }

    override fun serialize(encoder: Encoder, value: String) {
        encoder.encodeString(value)
    }
}

/**
 * 宽松整型反序列化器：能容错处理 Int、String、Double、JsonNull
 */
object LenientIntSerializer : KSerializer<Int> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("LenientInt", PrimitiveKind.INT)

    override fun deserialize(decoder: Decoder): Int {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            if (element is JsonPrimitive) {
                element.intOrNull?.let { return it }
                element.contentOrNull?.toIntOrNull()?.let { return it }
                element.contentOrNull?.toDoubleOrNull()?.toInt()?.let { return it }
                return 0
            }
            return 0
        }
        return try { decoder.decodeInt() } catch (e: Exception) { 0 }
    }

    override fun serialize(encoder: Encoder, value: Int) {
        encoder.encodeInt(value)
    }
}

/**
 * 课表数据列表容错反序列化器：支持 JsonArray、单个 JsonObject、JsonNull 或空值
 */
object CurriculumDataListSerializer : KSerializer<List<CurriculumData>> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("CurriculumDataList", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): List<CurriculumData> {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            return when (element) {
                is JsonArray -> {
                    element.mapNotNull { item ->
                        try {
                            decoder.json.decodeFromJsonElement(CurriculumData.serializer(), item)
                        } catch (e: Exception) {
                            null
                        }
                    }
                }
                is JsonObject -> {
                    try {
                        listOf(decoder.json.decodeFromJsonElement(CurriculumData.serializer(), element))
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
                else -> emptyList()
            }
        }
        return emptyList()
    }

    override fun serialize(encoder: Encoder, value: List<CurriculumData>) {
        // Serialization not used for requests
    }
}

/**
 * 课程列表容错反序列化器
 */
object MobileCourseListSerializer : KSerializer<List<MobileCourseItem>> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("MobileCourseList", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): List<MobileCourseItem> {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            if (element is JsonArray) {
                return element.mapNotNull { item ->
                    try {
                        decoder.json.decodeFromJsonElement(MobileCourseItem.serializer(), item)
                    } catch (e: Exception) {
                        null
                    }
                }
            }
        }
        return emptyList()
    }

    override fun serialize(encoder: Encoder, value: List<MobileCourseItem>) {}
}

/**
 * 周历日期列表容错反序列化器
 */
object WeekDateListSerializer : KSerializer<List<WeekDateItem>> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("WeekDateList", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): List<WeekDateItem> {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            if (element is JsonArray) {
                return element.mapNotNull { item ->
                    try {
                        decoder.json.decodeFromJsonElement(WeekDateItem.serializer(), item)
                    } catch (e: Exception) {
                        null
                    }
                }
            }
        }
        return emptyList()
    }

    override fun serialize(encoder: Encoder, value: List<WeekDateItem>) {}
}

/**
 * 教学周列表容错反序列化器
 */
object TeachingWeekListSerializer : KSerializer<List<TeachingWeekItem>> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("TeachingWeekList", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): List<TeachingWeekItem> {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            if (element is JsonArray) {
                return element.mapNotNull { item ->
                    try {
                        decoder.json.decodeFromJsonElement(TeachingWeekItem.serializer(), item)
                    } catch (e: Exception) {
                        null
                    }
                }
            }
        }
        return emptyList()
    }

    override fun serialize(encoder: Encoder, value: List<TeachingWeekItem>) {}
}

/**
 * 强智移动端课表接口顶级响应包装类 (/student/curriculum)
 */
@Serializable
data class CurriculumResponse(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("code")
    val rawCode: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("Msg")
    val msgUpper: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("msg")
    val msgLower: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("needClassName")
    val needClassName: String = "0",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("needClassRoomNub")
    val needClassRoomNub: String = "0",

    @Serializable(with = CurriculumDataListSerializer::class)
    @SerialName("data")
    val data: List<CurriculumData> = emptyList()
) {
    val code: String
        get() = rawCode

    val msg: String
        get() = msgUpper.ifBlank { msgLower }

    val isSuccess: Boolean
        get() = code == "1" || code == "200" || msg.contains("success", ignoreCase = true)
}

/**
 * 课表数据载荷
 */
@Serializable
data class CurriculumData(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("week")
    val week: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("nodes")
    val nodes: String = "12",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("weekday")
    val weekday: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("bz")
    val bz: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("topInfo")
    val topInfo: String = "",

    @Serializable(with = WeekDateListSerializer::class)
    @SerialName("date")
    val date: List<WeekDateItem> = emptyList(),

    @Serializable(with = MobileCourseListSerializer::class)
    @SerialName("courses")
    val courses: List<MobileCourseItem> = emptyList()
)

/**
 * 公历周历映射项
 */
@Serializable
data class WeekDateItem(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("xqmc")
    val xqmc: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("mxrq")
    val mxrq: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("zc")
    val zc: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("xqid")
    val xqid: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("rq")
    val rq: String = ""
)

/**
 * 移动端核心课程明细项 (全字段容错)
 */
@Serializable
data class MobileCourseItem(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("courseName")
    val courseName: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("teacherName")
    val teacherName: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("location")
    val location: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("classroomName")
    val classroomName: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("classroomNub")
    val classroomNub: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("buildingName")
    val buildingName: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("classWeek")
    val classWeek: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("classWeekDetails")
    val classWeekDetails: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("weekDay")
    val weekDay: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("classTime")
    val classTime: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("weekNoteDetail")
    val weekNoteDetail: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("startTime")
    val startTime: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("endTIme")
    val rawEndTIme: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("endTime")
    val rawEndTime: String = "",

    @Serializable(with = LenientIntSerializer::class)
    @SerialName("coursesNote")
    val coursesNoteRaw: Int = 2,

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("ktmc")
    val ktmc: String = "",

    @Serializable(with = LenientIntSerializer::class)
    @SerialName("xkrs")
    val xkrs: Int = 0,

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("khfs")
    val khfs: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("fzmc")
    val fzmc: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("jx0404id")
    val jx0404id: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("jx0408id")
    val jx0408id: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("isRepeatCode")
    val isRepeatCode: String = "0",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("buttonCode")
    val buttonCode: String = "0"
) {
    /** 兼顾 endTIme 与 endTime 两种大小写格式 */
    val endTIme: String
        get() = rawEndTIme.ifBlank { rawEndTime }

    /** 连上节数 */
    val coursesNote: Int
        get() = if (coursesNoteRaw > 0) coursesNoteRaw else 2

    /** 有效教室位置 */
    val effectiveLocation: String
        get() = location.ifBlank { classroomName }.ifBlank { "待定地点" }

    /** 有效教师姓名 */
    val effectiveTeacher: String
        get() = teacherName.ifBlank { "任课教师" }

    companion object {
        const val MAX_SUPPORTED_WEEKS = 40
    }

    /**
     * 解析全量开课周次列表
     */
    fun parseActiveWeeks(): List<Int> {
        if (classWeekDetails.isNotBlank()) {
            val list = classWeekDetails.trim(',')
                .split(',', '，')
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it in 1..MAX_SUPPORTED_WEEKS }
                .distinct()
                .sorted()
            if (list.isNotEmpty()) return list
        }

        // 回退解析 classWeek (如 "1-16", "1-8,10-18", 位串 "1111111100000000")
        if (classWeek.isNotBlank()) {
            val trimmedAll = classWeek.trim()
            if (trimmedAll.length in 8..MAX_SUPPORTED_WEEKS && trimmedAll.all { it == '0' || it == '1' }) {
                val bitWeeks = trimmedAll.mapIndexedNotNull { index, ch ->
                    if (ch == '1') index + 1 else null
                }
                if (bitWeeks.isNotEmpty()) return bitWeeks
            }

            val weeks = mutableSetOf<Int>()
            for (segment in classWeek.split(",", "，")) {
                val raw = segment.trim()
                if (raw.isBlank()) continue

                val bitCandidate = raw.replace("周", "").replace("(", "").replace(")", "").replace("（", "").replace("）", "").trim()
                if (bitCandidate.length in 8..MAX_SUPPORTED_WEEKS && bitCandidate.all { it == '0' || it == '1' }) {
                    bitCandidate.forEachIndexed { idx, ch ->
                        if (ch == '1') weeks.add(idx + 1)
                    }
                    continue
                }

                val isOdd = raw.contains("单")
                val isEven = raw.contains("双")
                val p = raw.replace("周", "").replace("(", "").replace(")", "").replace("（", "").replace("）", "")
                    .replace("单", "").replace("双", "").trim()

                if (p.contains("-")) {
                    val parts = p.split("-")
                    if (parts.size == 2) {
                        val s = parts[0].trim().toIntOrNull()
                        val e = parts[1].trim().toIntOrNull()
                        if (s != null && e != null) {
                            val startClamped = s.coerceIn(1, MAX_SUPPORTED_WEEKS)
                            val endClamped = e.coerceIn(1, MAX_SUPPORTED_WEEKS)
                            if (startClamped <= endClamped) {
                                for (w in startClamped..endClamped) {
                                    if (isOdd && w % 2 == 0) continue
                                    if (isEven && w % 2 != 0) continue
                                    weeks.add(w)
                                }
                            }
                        }
                    }
                } else {
                    p.toIntOrNull()?.let {
                        if (it in 1..MAX_SUPPORTED_WEEKS) weeks.add(it)
                    }
                }
            }
            if (weeks.isNotEmpty()) return weeks.sorted()
        }

        return (1..16).toList()
    }
}

/**
 * 教学周次列表响应 (/teachingWeek)
 */
@Serializable
data class TeachingWeekResponse(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("code")
    val rawCode: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("Msg")
    val msgUpper: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("msg")
    val msgLower: String = "",

    @Serializable(with = TeachingWeekListSerializer::class)
    @SerialName("data")
    val data: List<TeachingWeekItem> = emptyList()
) {
    val code: String get() = rawCode
    val msg: String get() = msgUpper.ifBlank { msgLower }
    val isSuccess: Boolean get() = code == "1" || code == "200" || msg.contains("success", ignoreCase = true)
}

/**
 * 教学周次项
 */
@Serializable
data class TeachingWeekItem(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("week")
    val week: String = ""
) {
    val weekNumber: Int
        get() = week.toIntOrNull() ?: -1
}

/**
 * 课表时间模式响应 (/Get_sjkbms)
 */
@Serializable
data class TimeModeResponse(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("code")
    val rawCode: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("msg")
    val msg: String = "",

    @SerialName("data")
    val data: List<TimeModeItem> = emptyList()
) {
    val isSuccess: Boolean
        get() = rawCode == "1" || rawCode == "200" || msg.contains("success", ignoreCase = true)
}

@Serializable
data class TimeModeItem(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("mrms")
    val isDefault: String = "0",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("kbjcmsid")
    val modeId: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("kbjcmsmc")
    val modeName: String = ""
)

/**
 * 课程选课花名册响应 (/kbxkrsList)
 */
@Serializable
data class StudentRosterResponse(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("code")
    val rawCode: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("Msg")
    val msg: String = "",

    @SerialName("data")
    val data: List<StudentRosterItem> = emptyList()
) {
    val isSuccess: Boolean
        get() = rawCode == "1" || rawCode == "200"
}

@Serializable
data class StudentRosterItem(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("xh")
    val studentId: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("xm")
    val studentName: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("bj")
    val className: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("jx0404id")
    val courseTaskId: String = ""
)
