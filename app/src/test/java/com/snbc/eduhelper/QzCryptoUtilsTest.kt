package com.snbc.eduhelper

import com.snbc.eduhelper.data.model.CourseGradeItem
import com.snbc.eduhelper.data.model.GradeApiResponse
import com.snbc.eduhelper.data.model.MobileLoginResponse
import com.snbc.eduhelper.data.model.SemesterItem
import com.snbc.eduhelper.data.model.StudentGradeSummary
import com.snbc.eduhelper.utils.QzCryptoUtils
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.StandardCharsets
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class QzCryptoUtilsTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Test
    fun testPasswordEncryptionAndDecryption() {
        val rawPassword = "MySecretPassword123"
        val encryptedDoubleBase64 = QzCryptoUtils.encryptPassword(rawPassword)

        // 1. Output must not be blank
        assertTrue(encryptedDoubleBase64.isNotBlank())

        // 2. Decode outer Base64
        val firstBase64Bytes = Base64.getDecoder().decode(encryptedDoubleBase64)
        val firstBase64String = String(firstBase64Bytes, StandardCharsets.UTF_8)

        // 3. Decode inner Base64 to get raw AES encrypted bytes
        val cipherBytes = Base64.getDecoder().decode(firstBase64String)

        // 4. Decrypt with AES-128-ECB to verify correctness
        val keyBytes = "qzkj1kjghd=876&*".toByteArray(StandardCharsets.UTF_8)
        val secretKey = SecretKeySpec(keyBytes, "AES")
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey)
        val decryptedBytes = cipher.doFinal(cipherBytes)
        val decryptedString = String(decryptedBytes, StandardCharsets.UTF_8)

        // 5. Must match the wrapped password format "\"$password\""
        assertEquals("\"$rawPassword\"", decryptedString)
    }

    @Test
    fun testCourseGradeItemFailLogic() {
        val passItem = CourseGradeItem(courseName = "高等数学", score = "71")
        assertFalse(passItem.isFailed)

        val passItem2 = CourseGradeItem(courseName = "计算机网络", score = "90.2")
        assertFalse(passItem2.isFailed)

        val passItemBoundary = CourseGradeItem(courseName = "体育", score = "60")
        assertFalse(passItemBoundary.isFailed)

        val failItemScore = CourseGradeItem(courseName = "大学物理", score = "59.5")
        assertTrue(failItemScore.isFailed)

        val failItemText = CourseGradeItem(courseName = "程序设计实训", score = "不及格")
        assertTrue(failItemText.isFailed)
    }

    @Test
    fun testLoginResponseParsing() {
        val sampleJson = """
            {
              "code": "1",
              "Msg": "登录成功！",
              "data": {
                "userNo": "20250001001",
                "name": "示例同学",
                "userType": "2",
                "academyName": "示例学院",
                "clsName": "示例专业(25)01",
                "entranceYear": "2025",
                "birthday": "20060101",
                "token": "eyJhbGciOiJIUzUxMiJ9.sample_token"
              }
            }
        """.trimIndent()

        val response = json.decodeFromString<MobileLoginResponse>(sampleJson)
        assertTrue(response.isSuccess)
        assertEquals("1", response.code)
        assertNotNull(response.data)
        assertEquals("示例同学", response.data?.name)
        assertEquals("20250001001", response.data?.userNo)
        assertEquals("eyJhbGciOiJIUzUxMiJ9.sample_token", response.data?.token)
    }

    @Test
    fun testGradeSummaryResponseParsing() {
        val sampleJson = """
            {
              "Msg": "success",
              "code": "1",
              "data": [
                {
                  "studentID": "20250001001",
                  "name": "示例同学",
                  "yxzxf": "64.4",
                  "zxfjd": "0",
                  "pjxfjd": "3.85",
                  "pjcj": "88",
                  "xqgpa": [],
                  "achievement": [
                    {
                      "cj0708id": "48503961234105E9E0630100007FCFE8",
                      "kcbh": "G25A2065",
                      "courseName": "高等数学",
                      "curSemesterName": "2025-2026-1",
                      "credit": 4.0,
                      "fraction": "71",
                      "curriculumAttributes": "必修",
                      "courseNature": "专业必修课",
                      "examinationNature": "正常考试"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val response = json.decodeFromString<GradeApiResponse<StudentGradeSummary>>(sampleJson)
        assertTrue(response.isSuccess)
        assertEquals(1, response.data.size)
        val summary = response.data.first()
        assertEquals("示例同学", summary.name)
        assertEquals("3.85", summary.gpa)
        assertEquals(1, summary.achievements.size)
        assertEquals("高等数学", summary.achievements.first().courseName)
        assertEquals("71", summary.achievements.first().score)
        assertEquals(4.0, summary.achievements.first().credit, 0.001)
    }
}
