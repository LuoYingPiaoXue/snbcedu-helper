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

    /**
     * 查询学期成绩及绩点
     *
     * @param token 鉴权 JWT Token
     * @param semester 学期代码，如 "2025-2026-2"，传空字符串 "" 查询历年全部成绩
     * @param type 成绩筛选类型："1" (最好成绩)、"0" (首次成绩)、"" (全部历史成绩)
     * @param studentId 学生主键ID（默认留空）
     */
    suspend fun getTermGPA(
        token: String,
        semester: String = "",
        type: String = "1",
        studentId: String = ""
    ): GradeApiResponse<StudentGradeSummary> = withContext(Dispatchers.IO) {
        val encodedSemester = URLEncoder.encode(semester.trim(), "UTF-8")
        val encodedType = URLEncoder.encode(type.trim(), "UTF-8")
        val encodedStudentId = URLEncoder.encode(studentId.trim(), "UTF-8")

        val url = "$baseUrl/student/termGPA?semester=$encodedSemester&type=$encodedType&xs0101id=$encodedStudentId"

        val request = Request.Builder()
            .url(url)
            .post(ByteArray(0).toRequestBody())
            .header("token", token)
            .header("Accept", "application/json, text/plain, */*")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: ""
        val responseCode = response.code
        response.close()

        if (!response.isSuccessful || responseBody.isBlank()) {
            throw IOException("查询成绩请求失败 (HTTP $responseCode)")
        }

        try {
            json.decodeFromString<GradeApiResponse<StudentGradeSummary>>(responseBody)
        } catch (e: Exception) {
            throw IOException("解析成绩数据失败: ${e.message}", e)
        }
    }

    /**
     * 获取学期列表
     *
     * @param token 鉴权 JWT Token
     */
    suspend fun getSemesterList(token: String): GradeApiResponse<SemesterItem> = withContext(Dispatchers.IO) {
        val url = "$baseUrl/semesterList"

        val request = Request.Builder()
            .url(url)
            .post(ByteArray(0).toRequestBody())
            .header("token", token)
            .header("Accept", "application/json, text/plain, */*")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: ""
        val responseCode = response.code
        response.close()

        if (!response.isSuccessful || responseBody.isBlank()) {
            throw IOException("获取学期列表失败 (HTTP $responseCode)")
        }

        try {
            json.decodeFromString<GradeApiResponse<SemesterItem>>(responseBody)
        } catch (e: Exception) {
            throw IOException("解析学期列表数据失败: ${e.message}", e)
        }
    }

    /**
     * 获取系统当前学期
     */
    suspend fun getCurrentTerm(token: String): GradeApiResponse<SemesterItem> = withContext(Dispatchers.IO) {
        val url = "$baseUrl/currentTerm"

        val request = Request.Builder()
            .url(url)
            .post(ByteArray(0).toRequestBody())
            .header("token", token)
            .header("Accept", "application/json, text/plain, */*")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: ""
        val responseCode = response.code
        response.close()

        if (!response.isSuccessful || responseBody.isBlank()) {
            throw IOException("获取当前学期失败 (HTTP $responseCode)")
        }

        try {
            json.decodeFromString<GradeApiResponse<SemesterItem>>(responseBody)
        } catch (e: Exception) {
            throw IOException("解析当前学期失败: ${e.message}", e)
        }
    }
}
