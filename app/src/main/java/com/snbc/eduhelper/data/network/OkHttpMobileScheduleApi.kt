package com.snbc.eduhelper.data.network

import android.util.Log
import com.snbc.eduhelper.data.model.CurriculumResponse
import com.snbc.eduhelper.data.model.StudentRosterResponse
import com.snbc.eduhelper.data.model.TeachingWeekResponse
import com.snbc.eduhelper.data.model.TimeModeResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * 基于 OkHttp + Kotlinx Serialization 实现的 MobileScheduleApi 客户端
 */
class OkHttpMobileScheduleApi(
    private val baseUrl: String = "http://jwgl.snouedu.cn/njwhd"
) : MobileScheduleApi {

    companion object {
        private const val TAG = "MobileScheduleApi"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private suspend inline fun <reified T> executePost(
        pathWithQuery: String,
        token: String,
        failureLabel: String
    ): T = withContext(Dispatchers.IO) {
        val url = "$baseUrl/$pathWithQuery"
        val request = Request.Builder()
            .url(url)
            .post(ByteArray(0).toRequestBody())
            .header("token", token.trim())
            .header("Accept", "application/json, text/plain, */*")
            .header("Cache-Control", "no-cache")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val responseBody: String
        val code: Int
        val isSuccessful: Boolean
        client.newCall(request).execute().use { response ->
            responseBody = response.body?.string().orEmpty()
            code = response.code
            isSuccessful = response.isSuccessful
        }

        if (!isSuccessful || responseBody.isBlank()) {
            throw IOException("$failureLabel (HTTP $code)")
        }

        if (responseBody.trim().startsWith("<")) {
            throw IOException("教务系统会话已过期，请重新登录")
        }

        try {
            json.decodeFromString<T>(responseBody)
        } catch (e: Exception) {
            Log.e(TAG, "解析${failureLabel} JSON 异常 (length: ${responseBody.length})", e)
            throw IOException("解析${failureLabel}数据失败: ${e.message}", e)
        }
    }

    override suspend fun getCurriculum(
        token: String,
        week: String,
        timeModeId: String
    ): CurriculumResponse {
        val queryParams = mutableListOf<String>()
        if (week.isNotBlank()) {
            queryParams.add("week=" + URLEncoder.encode(week.trim(), "UTF-8"))
        }
        if (timeModeId.isNotBlank()) {
            queryParams.add("kbjcmsid=" + URLEncoder.encode(timeModeId.trim(), "UTF-8"))
        }
        val queryString = if (queryParams.isNotEmpty()) "?" + queryParams.joinToString("&") else ""
        return executePost("student/curriculum$queryString", token, "获取课表")
    }

    override suspend fun getTeachingWeeks(token: String): TeachingWeekResponse {
        return executePost("teachingWeek", token, "获取教学周列表")
    }

    override suspend fun getTimeModes(token: String): TimeModeResponse {
        return executePost("Get_sjkbms", token, "获取时间模式")
    }

    override suspend fun getStudentRoster(
        token: String,
        courseTaskId: String
    ): StudentRosterResponse {
        val encodedId = URLEncoder.encode(courseTaskId.trim(), "UTF-8")
        return executePost("kbxkrsList?jx0404id=$encodedId", token, "获取课程花名册")
    }
}
