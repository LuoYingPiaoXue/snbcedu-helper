package com.snbc.eduhelper.data.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull

/**
 * 宽松浮点反序列化器：容错处理 Double、Int、String、JsonNull
 */
object LenientDoubleSerializer : KSerializer<Double> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("LenientDouble", PrimitiveKind.DOUBLE)

    override fun deserialize(decoder: Decoder): Double {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            if (element is JsonPrimitive) {
                return element.doubleOrNull ?: element.contentOrNull?.toDoubleOrNull() ?: 0.0
            }
            return 0.0
        }
        return try { decoder.decodeDouble() } catch (_: Exception) { 0.0 }
    }

    override fun serialize(encoder: Encoder, value: Double) {
        encoder.encodeDouble(value)
    }
}

/**
 * 强智接口通用容错列表反序列化器：支持 JsonArray、单个 JsonObject、""、JsonNull 等异常 data 字段
 */
class LenientListSerializer<T>(
    private val elementSerializer: KSerializer<T>
) : KSerializer<List<T>> {
    override val descriptor: SerialDescriptor = ListSerializer(elementSerializer).descriptor

    override fun deserialize(decoder: Decoder): List<T> {
        if (decoder is JsonDecoder) {
            return when (val element = decoder.decodeJsonElement()) {
                is JsonArray -> element.mapNotNull { item ->
                    try {
                        decoder.json.decodeFromJsonElement(elementSerializer, item)
                    } catch (_: Exception) {
                        null
                    }
                }
                is JsonObject -> {
                    try {
                        listOf(decoder.json.decodeFromJsonElement(elementSerializer, element))
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
                else -> emptyList()
            }
        }
        return emptyList()
    }

    override fun serialize(encoder: Encoder, value: List<T>) {
        ListSerializer(elementSerializer).serialize(encoder, value)
    }
}

/**
 * 容错反序列化登录响应的 data 字段（登录失败时服务端可能返回 {}、""、[] 或 null）
 */
object NullableMobileUserInfoSerializer : KSerializer<MobileUserInfo?> {
    override val descriptor: SerialDescriptor = MobileUserInfo.serializer().descriptor

    override fun deserialize(decoder: Decoder): MobileUserInfo? {
        if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            if (element is JsonObject && element.isNotEmpty()) {
                return try {
                    decoder.json.decodeFromJsonElement(MobileUserInfo.serializer(), element)
                } catch (_: Exception) {
                    null
                }
            }
            return null
        }
        return null
    }

    override fun serialize(encoder: Encoder, value: MobileUserInfo?) {
        if (value == null) {
            if (encoder is JsonEncoder) {
                encoder.encodeJsonElement(JsonNull)
            }
        } else {
            MobileUserInfo.serializer().serialize(encoder, value)
        }
    }
}

/**
 * 强智移动端通用 JSON 响应包装
 */
@Serializable
data class GradeApiResponse<T>(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("code")
    val code: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("Msg")
    val msgUpper: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("msg")
    val msgLower: String = "",

    @Serializable(with = LenientListSerializer::class)
    @SerialName("data")
    val data: List<T> = emptyList()
) {
    val msg: String
        get() = msgUpper.ifBlank { msgLower }

    val isSuccess: Boolean
        get() = code == "1" || code == "200"

    val isAuthExpired: Boolean
        get() = code == "401" ||
            msg.contains("超时") ||
            msg.contains("未登录") ||
            msg.contains("token", ignoreCase = true) ||
            msg.contains("非法")
}

/**
 * 移动端登录响应模型
 */
@Serializable
data class MobileLoginResponse(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("code")
    val code: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("Msg")
    val msgUpper: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("msg")
    val msgLower: String = "",

    @Serializable(with = NullableMobileUserInfoSerializer::class)
    @SerialName("data")
    val data: MobileUserInfo? = null
) {
    val msg: String
        get() = msgUpper.ifBlank { msgLower }

    val isSuccess: Boolean
        get() = (code == "1" || code == "200") && data != null && data.token.isNotBlank()
}

/**
 * 移动端登录下发的用户信息
 */
@Serializable
data class MobileUserInfo(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("userNo")
    val userNo: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("name")
    val name: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("userType")
    val userType: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("academyName")
    val academyName: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("clsName")
    val className: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("entranceYear")
    val entranceYear: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("birthday")
    val birthday: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("token")
    val token: String = ""
)

/**
 * 学生成绩汇总与学分绩点
 */
@Serializable
data class StudentGradeSummary(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("studentID")
    val studentId: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("name")
    val name: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("yxzxf")
    val earnedCredits: String = "0.0",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("zxfjd")
    val totalGradePoint: String = "0",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("pjxfjd")
    val gpa: String = "0",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("pjcj")
    val averageScore: String = "",

    @Serializable(with = LenientListSerializer::class)
    @SerialName("xqgpa")
    val semesterGpaList: List<String> = emptyList(),

    @Serializable(with = LenientListSerializer::class)
    @SerialName("achievement")
    val achievements: List<CourseGradeItem> = emptyList()
)

/**
 * 单门课程成绩详情
 */
@Serializable
data class CourseGradeItem(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("cj0708id")
    val id: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("kcbh")
    val courseNo: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("courseName")
    val courseName: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("curSemesterName")
    val semesterName: String = "",

    @Serializable(with = LenientDoubleSerializer::class)
    @SerialName("credit")
    val credit: Double = 0.0,

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("fraction")
    val score: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("curriculumAttributes")
    val courseAttribute: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("courseNature")
    val courseNature: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("examinationNature")
    val examNature: String = ""
) {
    /**
     * 判断成绩是否不及格（小于 60 分或标注不及格）
     */
    val isFailed: Boolean
        get() {
            if (score == "不及格") return true
            return score.toDoubleOrNull()?.let { it < 60.0 } ?: false
        }
}

/**
 * 学年学期实体
 */
@Serializable
data class SemesterItem(
    @Serializable(with = LenientStringSerializer::class)
    @SerialName("semesterId")
    val semesterId: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("semesterName")
    val semesterName: String = "",

    @Serializable(with = LenientStringSerializer::class)
    @SerialName("isdqxq")
    val isCurrentTerm: String = "0"
) {
    val isCurrent: Boolean
        get() = isCurrentTerm == "1"
}
