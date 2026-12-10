package com.snbc.eduhelper

import com.snbc.eduhelper.data.model.CurriculumResponse
import com.snbc.eduhelper.data.model.GradeApiResponse
import com.snbc.eduhelper.data.model.MobileLoginResponse
import com.snbc.eduhelper.data.model.SemesterItem
import com.snbc.eduhelper.data.model.StudentGradeSummary
import com.snbc.eduhelper.data.network.EducationalGradeApi
import com.snbc.eduhelper.data.network.MobileAuthApi
import com.snbc.eduhelper.data.network.OkHttpMobileScheduleApi
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.utils.QzCryptoUtils
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.BufferedInputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class JwyddProtocolAdaptTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private data class CapturedHttpRequest(
        val requestLine: String,
        val headers: Map<String, String>,
        val body: String
    )

    private fun withLocalHttpServer(
        responseJson: String,
        block: (baseUrl: String, lastRequest: () -> CapturedHttpRequest?) -> Unit
    ) {
        val server = ServerSocket(0, 5, InetAddress.getByName("127.0.0.1"))
        val executor = Executors.newSingleThreadExecutor()
        val captured = AtomicReference<CapturedHttpRequest?>(null)

        val future = executor.submit {
            server.accept().use { socket ->
                val input = BufferedInputStream(socket.getInputStream())
                val headerBytes = ArrayList<Byte>()
                var prev3 = 0
                var prev2 = 0
                var prev1 = 0
                while (true) {
                    val b = input.read()
                    if (b == -1) break
                    headerBytes.add(b.toByte())
                    if (prev3 == '\r'.code && prev2 == '\n'.code && prev1 == '\r'.code && b == '\n'.code) {
                        break
                    }
                    prev3 = prev2
                    prev2 = prev1
                    prev1 = b
                }
                val rawHeader = String(headerBytes.toByteArray(), StandardCharsets.UTF_8)
                val lines = rawHeader.split("\r\n").filter { it.isNotEmpty() }
                val requestLine = lines.firstOrNull().orEmpty()
                val headers = mutableMapOf<String, String>()
                lines.drop(1).forEach { line ->
                    val idx = line.indexOf(':')
                    if (idx > 0) {
                        headers[line.substring(0, idx).trim().lowercase()] = line.substring(idx + 1).trim()
                    }
                }
                val contentLength = headers["content-length"]?.toIntOrNull() ?: 0
                val bodyBytes = ByteArray(contentLength)
                var readTotal = 0
                while (readTotal < contentLength) {
                    val n = input.read(bodyBytes, readTotal, contentLength - readTotal)
                    if (n <= 0) break
                    readTotal += n
                }
                captured.set(
                    CapturedHttpRequest(
                        requestLine = requestLine,
                        headers = headers,
                        body = String(bodyBytes, 0, readTotal, StandardCharsets.UTF_8)
                    )
                )

                val payload = responseJson.toByteArray(StandardCharsets.UTF_8)
                val response = buildString {
                    append("HTTP/1.1 200 OK\r\n")
                    append("Content-Type: application/json; charset=UTF-8\r\n")
                    append("Content-Length: ${payload.size}\r\n")
                    append("Connection: close\r\n\r\n")
                }.toByteArray(StandardCharsets.UTF_8)
                socket.getOutputStream().apply {
                    write(response)
                    write(payload)
                    flush()
                }
            }
        }

        try {
            block("http://127.0.0.1:${server.localPort}/njwhd") { captured.get() }
            future.get()
        } finally {
            server.close()
            executor.shutdownNow()
        }
    }

    @Test
    fun `test login payload uses JSON format matching jwydd userLoginApi`() {
        val respJson = """
            {
              "code": "1",
              "Msg": "登录成功！",
              "data": {
                "userNo": "202600000000",
                "name": "张三",
                "userType": "2",
                "academyName": "示例学院",
                "clsName": "示例专业2501班",
                "entranceYear": "2025",
                "birthday": "20060101",
                "token": "sample_jwt_token"
              }
            }
        """.trimIndent()

        var capturedReq: CapturedHttpRequest? = null
        withLocalHttpServer(respJson) { baseUrl, getReq ->
            val response = runBlocking {
                MobileAuthApi(baseUrl = baseUrl).login("202600000000", "Pass\"123\\abc")
            }
            assertTrue(response.isSuccess)
            assertEquals("sample_jwt_token", response.data?.token)
            capturedReq = getReq()
        }

        val req = requireNotNull(capturedReq)
        assertTrue(req.requestLine.startsWith("POST /njwhd/login "))
        val contentType = req.headers["content-type"].orEmpty().lowercase()
        assertTrue(contentType.contains("application/json"))

        val reqJson = json.parseToJsonElement(req.body).jsonObject
        assertEquals("202600000000", reqJson["userNo"]?.jsonPrimitive?.content)
        assertEquals("1", reqJson["encode"]?.jsonPrimitive?.content)
        assertEquals("", reqJson["captchaData"]?.jsonPrimitive?.content)
        assertEquals("", reqJson["codeVal"]?.jsonPrimitive?.content)

        // Verify password matches JSON.stringify -> AES-128-ECB -> double Base64
        val pwdEncrypted = reqJson["pwd"]?.jsonPrimitive?.content.orEmpty()
        assertEquals(QzCryptoUtils.encryptPassword("Pass\"123\\abc"), pwdEncrypted)
        val innerB64 = String(Base64.getDecoder().decode(pwdEncrypted), StandardCharsets.UTF_8)
        val cipherBytes = Base64.getDecoder().decode(innerB64)
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec("qzkj1kjghd=876&*".toByteArray(StandardCharsets.UTF_8), "AES"))
        val decrypted = String(cipher.doFinal(cipherBytes), StandardCharsets.UTF_8)
        assertEquals("\"Pass\\\"123\\\\abc\"", decrypted)
    }

    @Test
    fun `test login failure response with empty object or string data does not throw`() {
        val emptyObjJson = """{"code":"0","Msg":"登录失败！","data":{}}"""
        val emptyStrJson = """{"code":"401","Msg":"非法访问：/","data":""}"""
        val emptyArrJson = """{"code":"0","msg":"密码错误","data":[]}"""

        val r1 = json.decodeFromString<MobileLoginResponse>(emptyObjJson)
        assertFalse(r1.isSuccess)
        assertEquals("登录失败！", r1.msg)

        val r2 = json.decodeFromString<MobileLoginResponse>(emptyStrJson)
        assertFalse(r2.isSuccess)
        assertEquals("非法访问：/", r2.msg)

        val r3 = json.decodeFromString<MobileLoginResponse>(emptyArrJson)
        assertFalse(r3.isSuccess)
        assertEquals("密码错误", r3.msg)
    }

    @Test
    fun `test curriculum response with jwydd 2026 schema parses nodesLst topInfo and 4-period classTime`() {
        val liveLikeJson = """
            {
              "code": "1",
              "Msg": "success",
              "needClassName": "1",
              "needClassRoomNub": "1",
              "data": [
                {
                  "week": 15,
                  "weekday": "四",
                  "bz": "",
                  "nodes": {"sw":["01","02","03","04"],"zw":[],"xw":["05","06","07","08","09","10"],"ws":["11","12"]},
                  "nodesLst": [
                    {"nodeName":"第一节","nodeNumber":"01"},
                    {"nodeName":"第十二节","nodeNumber":"12"}
                  ],
                  "topInfo": [
                    {"semesterId":"2026-2027-1","week":"15","today":"2026-12-10","weekday":"星期四","maxWeek":"20"}
                  ],
                  "date": [
                    {"xqmc":"一","mxrq":"","zc":"all","xqid":"1","rq":""}
                  ],
                  "courses": [
                    {
                      "classWeek": "18",
                      "teacherName": "示例教师",
                      "weekNoteDetail": "101,102,103,104",
                      "buttonCode": "0",
                      "xkrs": 52,
                      "ktmc": "示例专业2501班",
                      "classTime": "101020304",
                      "classroomNub": "01148",
                      "jx0408id": "A0000000000000000000000000000001",
                      "buildingName": "第一教学楼",
                      "courseName": "示例实训课程",
                      "isRepeatCode": "0",
                      "jx0404id": "202620271000001",
                      "weekDay": "1",
                      "classroomName": "实训楼303",
                      "khfs": "考查",
                      "startTime": "08:30",
                      "endTIme": "12:00",
                      "location": "实训楼303",
                      "fzmc": "",
                      "classWeekDetails": ",18,",
                      "coursesNote": 4
                    }
                  ],
                  "item": [[],[],[],[],[],[],[]]
                }
              ]
            }
        """.trimIndent()

        val resp = json.decodeFromString<CurriculumResponse>(liveLikeJson)
        assertTrue(resp.isSuccess)
        val data = resp.data.first()
        assertEquals(12, data.effectiveTotalNodes)
        assertEquals(1, data.topInfo.size)
        assertEquals("2026-2027-1", data.topInfo.first().semesterId)
        assertEquals(1, data.effectiveCourses.size)

        val course = data.effectiveCourses.first()
        val (startSection, sectionCount) = ScheduleRepository.parseStartAndCount(
            course.classTime,
            course.weekNoteDetail,
            course.coursesNote
        )
        assertEquals(1, startSection)
        assertEquals(4, sectionCount)

        val deducedStart = ScheduleRepository.deduceStartDateFromTopInfo(data.topInfo)
        assertEquals("2026-08-31", deducedStart)

        val (semName, semCode) = ScheduleRepository.deduceSemesterNameAndCode(
            data.effectiveCourses,
            deducedStart,
            data.topInfo.firstOrNull()?.semesterId
        )
        assertEquals("2026-2027学年 第一学期", semName)
        assertEquals("2026-2027-1", semCode)
    }

    @Test
    fun `test curriculum falls back to nested item array when courses is empty`() {
        val itemOnlyJson = """
            {
              "code": "1",
              "Msg": "success",
              "data": [
                {
                  "week": "all",
                  "courses": [],
                  "item": [
                    [
                      [
                        {
                          "courseName": "嵌套课表课程",
                          "teacherName": "示例教师",
                          "location": "教学楼101",
                          "weekDay": "1",
                          "classTime": "10102",
                          "classWeekDetails": ",1,2,3,",
                          "jx0404id": "202620271000100"
                        }
                      ]
                    ],
                    [],[],[],[],[],[]
                  ]
                }
              ]
            }
        """.trimIndent()

        val resp = json.decodeFromString<CurriculumResponse>(itemOnlyJson)
        assertTrue(resp.isSuccess)
        val courses = resp.data.first().effectiveCourses
        assertEquals(1, courses.size)
        assertEquals("嵌套课表课程", courses.first().courseName)
    }

    @Test
    fun `test EducationalGradeApi omits blank xs0101id and handles live response schemas`() {
        val respJson = """
            {
              "Msg": "success",
              "code": "1",
              "data": [
                {
                  "studentID": "202600000000",
                  "xqgpa": [],
                  "pjcj": "",
                  "achievement": [
                    {
                      "curriculumAttributes": "必修",
                      "courseName": "示例专业课程",
                      "curSemesterName": "2025-2026-2",
                      "courseNature": "专业必修课",
                      "examinationNature": "正常考试",
                      "kcbh": "G25B0001",
                      "credit": 3,
                      "cj0708id": "B0000000000000000000000000000001",
                      "fraction": "90.2"
                    }
                  ],
                  "name": "张三",
                  "yxzxf": "64.4",
                  "zxfjd": "0",
                  "pjxfjd": "0"
                }
              ]
            }
        """.trimIndent()

        var capturedReq: CapturedHttpRequest? = null
        withLocalHttpServer(respJson) { baseUrl, getReq ->
            val resp = runBlocking {
                EducationalGradeApi(baseUrl = baseUrl).getTermGPA(
                    token = "sample_token",
                    semester = "2025-2026-2",
                    type = "1"
                )
            }
            assertTrue(resp.isSuccess)
            val summary = resp.data.first()
            assertEquals("张三", summary.name)
            assertEquals("202600000000", summary.studentId)
            assertEquals(1, summary.achievements.size)
            assertEquals(3.0, summary.achievements.first().credit, 0.001)
            capturedReq = getReq()
        }

        val req = requireNotNull(capturedReq)
        assertFalse(req.requestLine.contains("xs0101id"))
        assertTrue(req.requestLine.contains("semester=2025-2026-2"))
        assertTrue(req.requestLine.contains("type=1"))
        assertEquals("sample_token", req.headers["token"])
    }

    @Test
    fun `test GradeApiResponse handles string data on 401 auth expired`() {
        val authExpiredJson = """{"code":"401","Msg":"非法访问：/","data":""}"""
        val resp = json.decodeFromString<GradeApiResponse<StudentGradeSummary>>(authExpiredJson)
        assertFalse(resp.isSuccess)
        assertTrue(resp.isAuthExpired)
        assertTrue(resp.data.isEmpty())

        val currentTermJson = """{"code":"1","Msg":"success","data":[{"semesterId":"2026-2027-1","semesterName":"2026-2027-1"}]}"""
        val termResp = json.decodeFromString<GradeApiResponse<SemesterItem>>(currentTermJson)
        assertTrue(termResp.isSuccess)
        assertEquals("2026-2027-1", termResp.data.first().semesterId)
    }

    @Test
    fun `test OkHttpMobileScheduleApi parses time mode with numeric code and lowercase msg`() {
        val respJson = """
            {
              "msg": "success",
              "code": 1,
              "data": [
                {
                  "mrms": "1",
                  "kbjcmsid": "C0000000000000000000000000000001",
                  "kbjcmsmc": "所有时间模式"
                }
              ]
            }
        """.trimIndent()

        withLocalHttpServer(respJson) { baseUrl, getReq ->
            val resp = runBlocking {
                OkHttpMobileScheduleApi(baseUrl = baseUrl).getTimeModes(token = "sample_token")
            }
            assertTrue(resp.isSuccess)
            assertEquals("C0000000000000000000000000000001", resp.data.first().modeId)
            assertEquals("sample_token", getReq()?.headers?.get("token"))
        }
    }
}
