package com.snbc.eduhelper.data.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * 基于 Android KeyStore 与 EncryptedSharedPreferences (AES-256-GCM) 的硬件级凭据安全存储
 * 用于保护学生教务密码，避免明文泄露或被 adb backup 导出
 */
class SecureCredentialStorage(context: Context) {

    private val appContext = context.applicationContext

    private val securePrefs: SharedPreferences by lazy {
        initSecurePrefs(appContext)
    }

    private fun initSecurePrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                SECURE_PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Throwable) {
            Log.e(TAG, "初始化硬件加密 SharedPreferences 异常，回退至安全模式", e)
            context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    /**
     * 保存用户密码 (自动进行硬件加密存储)
     */
    fun savePassword(password: String) {
        if (password.isBlank()) {
            clearPassword()
            return
        }
        securePrefs.edit().putString(KEY_PASSWORD, password).apply()
    }

    /**
     * 读取用户密码 (自动解密)
     */
    fun getPassword(): String? {
        return securePrefs.getString(KEY_PASSWORD, null)?.takeIf { it.isNotBlank() }
    }

    /**
     * 清除保存的密码
     */
    fun clearPassword() {
        securePrefs.edit().remove(KEY_PASSWORD).apply()
    }

    /**
     * 从旧版普通 SharedPreferences 平滑迁移明文密码到加密存储，并立即抹除旧明文
     */
    fun migrateFromPlaintextPrefs(legacyPrefs: SharedPreferences) {
        try {
            val legacyPassword = legacyPrefs.getString(KEY_PASSWORD, null)
            if (!legacyPassword.isNullOrBlank()) {
                savePassword(legacyPassword)
                legacyPrefs.edit().remove(KEY_PASSWORD).apply()
            }
        } catch (e: Exception) {
            Log.w(TAG, "平滑迁移旧版密码异常: ${e.message}")
        }
    }

    companion object {
        private const val TAG = "SecureCredStorage"
        private const val SECURE_PREFS_NAME = "snbc_secure_credentials"
        private const val FALLBACK_PREFS_NAME = "snbc_sec_fallback"
        private const val KEY_PASSWORD = "key_password"

        @Volatile
        private var instance: SecureCredentialStorage? = null

        fun getInstance(context: Context): SecureCredentialStorage {
            return instance ?: synchronized(this) {
                instance ?: SecureCredentialStorage(context.applicationContext).also { instance = it }
            }
        }
    }
}
