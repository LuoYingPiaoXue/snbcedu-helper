package com.snbc.eduhelper.data.network

import com.snbc.eduhelper.data.model.MobileLoginResponse
import com.snbc.eduhelper.utils.QzCryptoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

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
    }

    /**
     * 移动端教务登录接口
     * 参数通过 POST FormBody (x-www-form-urlencoded) 发送，避免凭证进入 URL 访问日志
     *
     * @param userNo 学号/工号
     * @param rawPassword 明文密码
     */
    suspend fun login(userNo: String, rawPassword: String): MobileLoginResponse = withContext(Dispatchers.IO) {
        val encryptedPwd = QzCryptoUtils.encryptPassword(rawPassword)

        val formBody = FormBody.Builder()
            .add("userNo", userNo.trim())
            .add("pwd", encryptedPwd)
            .add("encode", "1")
            .add("captchaData", "")
            .add("codeVal", "")
            .build()

        val url = "$baseUrl/login"

        val request = Request.Builder()
            .url(url)
            .post(formBody)
            .header("Accept", "application/json, text/plain, */*")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: ""
        val responseCode = response.code
        response.close()

        if (!response.isSuccessful || responseBody.isBlank()) {
            throw IOException("登录网络请求失败 (HTTP $responseCode)")
        }

        try {
            json.decodeFromString<MobileLoginResponse>(responseBody)
        } catch (e: Exception) {
            throw IOException("解析登录返回数据失败: ${e.message}", e)
        }
    }
}
