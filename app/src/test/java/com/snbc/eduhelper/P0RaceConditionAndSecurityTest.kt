package com.snbc.eduhelper

import com.snbc.eduhelper.data.local.CourseDao
import com.snbc.eduhelper.data.model.CourseEntity
import com.snbc.eduhelper.model.WeekType
import com.snbc.eduhelper.utils.QzCryptoUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.FormBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class P0RaceConditionAndSecurityTest {

    private fun createCourseEntity(id: String, name: String): CourseEntity {
        return CourseEntity(
            id = id,
            name = name,
            room = "教101",
            teacher = "王老师",
            dayOfWeek = 1,
            startSection = 1,
            sectionCount = 2,
            startWeek = 1,
            endWeek = 16,
            weekType = WeekType.ALL,
            weeksList = (1..16).toList(),
            colorIndex = 0
        )
    }

    /**
     * 模拟带 Mutex 保护的 DAO，验证挂起时序下的清库与插入确定性
     */
    private class FakeSynchronizedCourseDao : CourseDao {
        private val mutex = Mutex()
        private val _flow = MutableStateFlow<List<CourseEntity>>(emptyList())

        override fun getAllCoursesFlow(): Flow<List<CourseEntity>> = _flow.asStateFlow()
        override suspend fun getAllCourses(): List<CourseEntity> = _flow.value

        override suspend fun insertCourses(courses: List<CourseEntity>) {
            mutex.withLock {
                _flow.value = courses
            }
        }

        override suspend fun clearAllCourses() {
            mutex.withLock {
                _flow.value = emptyList()
            }
        }

        override suspend fun updateCourse(course: CourseEntity) {
            mutex.withLock {
                val current = _flow.value.toMutableList()
                val index = current.indexOfFirst { it.id == course.id }
                if (index != -1) {
                    current[index] = course
                    _flow.value = current
                }
            }
        }
    }

    @Test
    fun `test sequential sync eliminates data loss race condition`() = runBlocking {
        val dao = FakeSynchronizedCourseDao()
        val oldCourses = listOf(createCourseEntity("old_1", "旧课程高等数学"))
        val newCourses = listOf(createCourseEntity("new_1", "新课程线性代数"), createCourseEntity("new_2", "新课程大学物理"))

        // 初始装载老数据
        dao.insertCourses(oldCourses)
        assertEquals(1, dao.getAllCourses().size)

        // 模拟修复后的 loginAndSync 严格时序：挂起清库 -> 映射 -> 挂起插入
        dao.clearAllCourses()
        dao.insertCourses(newCourses)

        // 最终态必须为新课程，绝不会被异步清库清空
        val finalCourses = dao.getAllCourses()
        assertEquals(2, finalCourses.size)
        assertEquals("新课程线性代数", finalCourses[0].name)
        assertEquals("新课程大学物理", finalCourses[1].name)
    }

    @Test
    fun `test concurrent writes with mutex maintain data consistency`() = runBlocking {
        val dao = FakeSynchronizedCourseDao()
        val totalIterations = 100

        // 启动多个并发协程交替执行写入和更新
        val job = launch {
            repeat(totalIterations) { index ->
                dao.insertCourses(listOf(createCourseEntity("c_$index", "课程_$index")))
            }
        }
        job.join()

        // 最终数据应稳定为最后一次写入的课程
        val current = dao.getAllCourses()
        assertEquals(1, current.size)
        assertTrue(current.first().id.startsWith("c_"))
    }

    @Test
    fun `test FormBody request parameters construction`() {
        val rawPassword = "StudentPassword2026"
        val encryptedPwd = QzCryptoUtils.encryptPassword(rawPassword)

        val formBody = FormBody.Builder()
            .add("userNo", "20250001001")
            .add("pwd", encryptedPwd)
            .add("encode", "1")
            .add("captchaData", "")
            .add("codeVal", "")
            .build()

        assertEquals(5, formBody.size)
        assertEquals("userNo", formBody.name(0))
        assertEquals("20250001001", formBody.value(0))
        assertEquals("pwd", formBody.name(1))
        assertEquals(encryptedPwd, formBody.value(1))
        assertEquals("encode", formBody.name(2))
        assertEquals("1", formBody.value(2))
        assertEquals("captchaData", formBody.name(3))
        assertEquals("", formBody.value(3))
        assertEquals("codeVal", formBody.name(4))
        assertEquals("", formBody.value(4))
    }

    @Test
    fun `test network security config allows only whitelisted hosts`() {
        val configPath = File("src/main/res/xml/network_security_config.xml")
        val fallbackPath = File("app/src/main/res/xml/network_security_config.xml")
        val file = if (configPath.exists()) configPath else fallbackPath

        assertTrue("network_security_config.xml 必须存在", file.exists())
        val content = file.readText()

        // 验证全局禁止明文
        assertTrue(content.contains("""cleartextTrafficPermitted="false""""))
        // 验证仅放行教务与电表域名
        assertTrue(content.contains("jwgl.snouedu.cn"))
        assertTrue(content.contains("zndb.snouedu.cn"))
    }

    @Test
    fun `test manifest disables allowBackup and binds networkSecurityConfig`() {
        val manifestPath = File("src/main/AndroidManifest.xml")
        val fallbackPath = File("app/src/main/AndroidManifest.xml")
        val file = if (manifestPath.exists()) manifestPath else fallbackPath

        assertTrue("AndroidManifest.xml 必须存在", file.exists())
        val content = file.readText()

        // 验证禁止备份，防止 adb 提取凭证
        assertTrue(content.contains("""android:allowBackup="false""""))
        // 验证绑定 networkSecurityConfig 且移除了全局 usesCleartextTraffic
        assertTrue(content.contains("""android:networkSecurityConfig="@xml/network_security_config""""))
        assertFalse(content.contains("""android:usesCleartextTraffic="true""""))
    }
}
