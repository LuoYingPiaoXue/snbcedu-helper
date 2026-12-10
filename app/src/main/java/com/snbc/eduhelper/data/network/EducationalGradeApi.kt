package com.snbc.eduhelper.data.network

import com.snbc.eduhelper.data.model.GradeApiResponse
import com.snbc.eduhelper.data.model.SemesterItem
import com.snbc.eduhelper.data.model.StudentGradeSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class EducationalGradeApi(
    private val baseUrl: String = "http://jwgl.snouedu.cn/njwhd"
) {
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
        val responseCode: Int
        val isSuccessful: Boolean
        client.newCall(request).execute().use { response ->
            responseBody = response.body?.string().orEmpty()
            responseCode = response.code
            isSuccessful = response.isSuccessful
        }

        if (!isSuccessful || responseBody.isBlank()) {
            throw IOException("${failureLabel}失败 (HTTP $responseCode)")
        }

        if (responseBody.trim().startsWith("<")) {
            throw IOException("教务系统会话已过期，请重新登录")
        }

        try {
            json.decodeFromString<T>(responseBody)
        } catch (e: Exception) {
            throw IOException("解析${failureLabel}数据失败: ${e.message}", e)
        }
    }

    /**
     * 查询学期成绩及绩点
     *
     * @param token 鉴权 JWT Token
     * @param semester 学期代码，如 "2025-2026-2"，传空字符串 "" 查询历年全部成绩
     * @param type 成绩筛选类型："1" (最好成绩)、"0" (首次成绩)、"" (全部历史成绩)
     * @param studentId 学生主键ID（学生端查询本人成绩时留空不传）
     */
    suspend fun getTermGPA(
        token: String,
        semester: String = "",
        type: String = "1",
        studentId: String = ""
    ): GradeApiResponse<StudentGradeSummary> {
        val encodedSemester = URLEncoder.encode(semester.trim(), "UTF-8")
        val encodedType = URLEncoder.encode(type.trim(), "UTF-8")
        val query = buildString {
            append("student/termGPA?semester=").append(encodedSemester)
            append("&type=").append(encodedType)
            if (studentId.isNotBlank()) {
                append("&xs0101id=").append(URLEncoder.encode(studentId.trim(), "UTF-8"))
            }
        }
        return executePost(query, token, "查询成绩请求")
    }

    /**
     * 获取学期列表
     *
     * @param token 鉴权 JWT Token
     */
    suspend fun getSemesterList(token: String): GradeApiResponse<SemesterItem> {
        return executePost("semesterList", token, "获取学期列表")
    }

    /**
     * 获取系统当前学期
     */
    suspend fun getCurrentTerm(token: String): GradeApiResponse<SemesterItem> {
        return executePost("currentTerm", token, "获取当前学期")
    }
}
