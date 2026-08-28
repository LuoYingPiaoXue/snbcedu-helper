package com.snbc.eduhelper.data.repository

import com.snbc.eduhelper.data.model.MobileUserInfo
import com.snbc.eduhelper.data.network.MobileAuthApi
import com.snbc.eduhelper.utils.QzCryptoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 强智移动端教务系统统一认证仓库
 */
class AuthRepository(
    private val authApi: MobileAuthApi = MobileAuthApi()
) {
    @Volatile
    private var cachedToken: String? = null
    @Volatile
    private var cachedUserInfo: MobileUserInfo? = null

    val isSessionActive: Boolean
        get() = !cachedToken.isNullOrBlank()

    fun getCachedToken(): String? = cachedToken

    fun getCachedUserInfo(): MobileUserInfo? = cachedUserInfo

    fun setSession(userInfo: MobileUserInfo) {
        cachedToken = userInfo.token
        cachedUserInfo = userInfo
    }

    fun clearSession() {
        cachedToken = null
        cachedUserInfo = null
    }

    /**
     * 移动端教务登录
     * 1. 使用 QzCryptoUtils.encryptPassword 执行 AES-128-ECB + 双重 Base64 编码
     * 2. 调用 /login 端点下发 JWT Token 与学生身份元数据
     */
    suspend fun login(userNo: String, rawPassword: String): Result<MobileUserInfo> = withContext(Dispatchers.IO) {
        val trimmedUserNo = userNo.filterNot { it.isWhitespace() }
        val cleanPassword = rawPassword.filterNot { it == '\n' || it == '\r' }
        if (trimmedUserNo.isBlank() || cleanPassword.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("学号与密码均不能为空"))
        }

        try {
            val response = authApi.login(userNo = trimmedUserNo, rawPassword = cleanPassword)
            if (response.isSuccess && response.data != null && response.data.token.isNotBlank()) {
                val userInfo = response.data
                cachedToken = userInfo.token
                cachedUserInfo = userInfo
                Result.success(userInfo)
            } else {
                val errMsg = response.msg.ifBlank { "教务系统登录失败，请检查账号密码" }
                Result.failure(Exception(errMsg))
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        @Volatile
        private var instance: AuthRepository? = null

        fun getInstance(): AuthRepository {
            return instance ?: synchronized(this) {
                instance ?: AuthRepository().also { instance = it }
            }
        }
    }
}
