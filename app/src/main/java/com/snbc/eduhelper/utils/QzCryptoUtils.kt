package com.snbc.eduhelper.utils

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.charset.StandardCharsets
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object QzCryptoUtils {

    /**
     * 此密钥为强智移动端服务端协议约定的混淆密钥，仅用于满足服务端接口规范，
     * 硬编码于强智前端与移动端客户端中，不构成端到端传输机密性边界。
     */
    private const val AES_KEY = "qzkj1kjghd=876&*"

    /**
     * 强智移动端教务密码加密算法
     * 1. 包装为 JSON 字符串格式: JSON.stringify(password)
     * 2. AES-128-ECB 加密 (PKCS5Padding)
     * 3. 对 AES 密文进行二次 Base64 编码 (模拟 window.btoa)
     */
    fun encryptPassword(password: String): String {
        val jsonPassword = Json.encodeToString(password)
        val keyBytes = AES_KEY.toByteArray(StandardCharsets.UTF_8)
        val secretKey = SecretKeySpec(keyBytes, "AES")

        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)

        val encryptedBytes = cipher.doFinal(jsonPassword.toByteArray(StandardCharsets.UTF_8))
        // 第一次 Base64 (AES 密文字符串)
        val firstBase64 = Base64.getEncoder().encodeToString(encryptedBytes)
        // 第二次 Base64 (对应前端 window.btoa)
        return Base64.getEncoder().encodeToString(firstBase64.toByteArray(StandardCharsets.UTF_8))
    }
}
