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

    override suspend fun getCurriculum(
        token: String,
        week: String,
        timeModeId: String
    ): CurriculumResponse = withContext(Dispatchers.IO) {
        val queryParams = mutableListOf<String>()
        if (week.isNotBlank()) {
            queryParams.add("week=" + URLEncoder.encode(week.trim(), "UTF-8"))
        }
        if (timeModeId.isNotBlank()) {
            queryParams.add("kbjcmsid=" + URLEncoder.encode(timeModeId.trim(), "UTF-8"))
        }
        val queryString = if (queryParams.isNotEmpty()) "?" + queryParams.joinToString("&") else ""
        val url = "$baseUrl/student/curriculum$queryString"

        Log.d(TAG, "--> POST $url")

        val request = Request.Builder()
            .url(url)
            .post(ByteArray(0).toRequestBody())
            .header("token", token.trim())
            .header("Accept", "application/json, text/plain, */*")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string().orEmpty()
        val code = response.code
        response.close()

        Log.d(TAG, "<-- HTTP $code ($url, length: ${responseBody.length})")

        if (!response.isSuccessful || responseBody.isBlank()) {
            throw IOException("获取课表请求失败 (HTTP $code)")
        }

        if (responseBody.trim().startsWith("<")) {
            throw IOException("教务系统返回了 HTML 页面而非 JSON，Token 可能已失效，请重新登录")
        }

        try {
            json.decodeFromString<CurriculumResponse>(responseBody)
        } catch (e: Exception) {
            Log.e(TAG, "解析课表 JSON 异常 (length: ${responseBody.length})", e)
            throw IOException("解析课表数据失败: ${e.message}", e)
        }
    }

    override suspend fun getTeachingWeeks(token: String): TeachingWeekResponse = withContext(Dispatchers.IO) {
        val url = "$baseUrl/teachingWeek"
        Log.d(TAG, "--> POST $url")

        val request = Request.Builder()
            .url(url)
            .post(ByteArray(0).toRequestBody())
            .header("token", token.trim())
            .header("Accept", "application/json, text/plain, */*")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string().orEmpty()
        val code = response.code
        response.close()

        Log.d(TAG, "<-- HTTP $code ($url, length: ${responseBody.length})")

        if (!response.isSuccessful || responseBody.isBlank()) {
            throw IOException("获取教学周列表失败 (HTTP $code)")
        }

        if (responseBody.trim().startsWith("<")) {
            throw IOException("教务系统返回了 HTML 页面而非 JSON")
        }

        try {
            json.decodeFromString<TeachingWeekResponse>(responseBody)
        } catch (e: Exception) {
            Log.e(TAG, "解析教学周 JSON 异常 (length: ${responseBody.length})", e)
            throw IOException("解析教学周数据失败: ${e.message}", e)
        }
    }

    override suspend fun getTimeModes(token: String): TimeModeResponse = withContext(Dispatchers.IO) {
        val url = "$baseUrl/Get_sjkbms"
        Log.d(TAG, "--> POST $url")

        val request = Request.Builder()
            .url(url)
            .post(ByteArray(0).toRequestBody())
            .header("token", token.trim())
            .header("Accept", "application/json, text/plain, */*")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string().orEmpty()
        val code = response.code
        response.close()

        Log.d(TAG, "<-- HTTP $code ($url, length: ${responseBody.length})")

        if (!response.isSuccessful || responseBody.isBlank()) {
            throw IOException("获取时间模式失败 (HTTP $code)")
        }

        if (responseBody.trim().startsWith("<")) {
            throw IOException("教务系统会话已过期，请重新登录")
        }

        try {
            json.decodeFromString<TimeModeResponse>(responseBody)
        } catch (e: Exception) {
            Log.e(TAG, "解析时间模式 JSON 异常 (length: ${responseBody.length})", e)
            throw IOException("解析时间模式数据失败: ${e.message}", e)
        }
    }

    override suspend fun getStudentRoster(
        token: String,
        courseTaskId: String
    ): StudentRosterResponse = withContext(Dispatchers.IO) {
        val encodedId = URLEncoder.encode(courseTaskId.trim(), "UTF-8")
        val url = "$baseUrl/kbxkrsList?jx0404id=$encodedId"
        Log.d(TAG, "--> POST $url")

        val request = Request.Builder()
            .url(url)
            .post(ByteArray(0).toRequestBody())
            .header("token", token.trim())
            .header("Accept", "application/json, text/plain, */*")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string().orEmpty()
        val code = response.code
        response.close()

        Log.d(TAG, "<-- HTTP $code ($url, length: ${responseBody.length})")

        if (!response.isSuccessful || responseBody.isBlank()) {
            throw IOException("获取课程花名册失败 (HTTP $code)")
        }

        if (responseBody.trim().startsWith("<")) {
            throw IOException("教务系统会话已过期，请重新登录")
        }

        try {
            json.decodeFromString<StudentRosterResponse>(responseBody)
        } catch (e: Exception) {
            Log.e(TAG, "解析花名册 JSON 异常 (length: ${responseBody.length})", e)
            throw IOException("解析花名册数据失败: ${e.message}", e)
        }
    }
}
