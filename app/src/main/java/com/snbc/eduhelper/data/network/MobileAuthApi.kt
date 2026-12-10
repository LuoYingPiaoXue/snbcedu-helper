package com.snbc.eduhelper.data.network

import com.snbc.eduhelper.data.model.MobileLoginResponse
import com.snbc.eduhelper.utils.QzCryptoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

@Serializable
internal data class MobileLoginRequest(
    val userNo: String,
    val pwd: String,
    val encode: String = "1",
    val captchaData: String = "",
    val codeVal: String = ""
)

class MobileAuthApi(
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
        encodeDefaults = true
    }

    internal fun buildLoginPayloadJson(userNo: String, rawPassword: String): String {
        val encryptedPwd = QzCryptoUtils.encryptPassword(rawPassword)
        val payload = MobileLoginRequest(
            userNo = userNo.trim(),
            pwd = encryptedPwd,
            encode = "1",
            captchaData = "",
            codeVal = ""
        )
        return json.encodeToString(payload)
    }

    /**
     * 移动端教务登录接口
     * 按新版 jwydd 前端规范以 application/json 请求体 POST 提交凭证，避免凭证进入 URL 日志
     *
     * @param userNo 学号/工号
     * @param rawPassword 明文密码
     */
    suspend fun login(userNo: String, rawPassword: String): MobileLoginResponse = withContext(Dispatchers.IO) {
        val jsonBody = buildLoginPayloadJson(userNo, rawPassword)
        val requestBody = jsonBody.toRequestBody("application/json; charset=UTF-8".toMediaType())

        val url = "$baseUrl/login"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .header("Accept", "application/json, text/plain, */*")
            .header("Cache-Control", "no-cache")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: ""
        val responseCode = response.code
        response.close()

        if (!response.isSuccessful || responseBody.isBlank()) {
            throw IOException("登录网络请求失败 (HTTP $responseCode)")
        }

        if (responseBody.trim().startsWith("<")) {
            throw IOException("教务系统返回了 HTML 页面，请稍后重试")
        }

        try {
            json.decodeFromString<MobileLoginResponse>(responseBody)
        } catch (e: Exception) {
            throw IOException("解析登录返回数据失败: ${e.message}", e)
        }
    }
}
