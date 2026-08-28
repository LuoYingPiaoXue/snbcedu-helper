package com.snbc.eduhelper.data.local

import android.content.Context
import android.content.SharedPreferences
import com.snbc.eduhelper.data.model.CourseEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 课程数据访问对象实现 (基于持久化与 StateFlow，支持并发锁保护)
 */
class LocalCourseDao(
    context: Context,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }
) : CourseDao {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("snbc_courses_db", Context.MODE_PRIVATE)

    private val writeMutex = Mutex()

    private val _coursesFlow = MutableStateFlow<List<CourseEntity>>(emptyList())

    init {
        loadPersistedCourses()
    }

    private fun loadPersistedCourses() {
        val savedJson = prefs.getString(KEY_COURSES_ENTITIES, null)
        if (!savedJson.isNullOrBlank()) {
            try {
                val list = json.decodeFromString<List<CourseEntity>>(savedJson)
                _coursesFlow.value = list
            } catch (e: Exception) {
                _coursesFlow.value = emptyList()
            }
        }
    }

    override fun getAllCoursesFlow(): Flow<List<CourseEntity>> = _coursesFlow.asStateFlow()

    override suspend fun getAllCourses(): List<CourseEntity> = withContext(Dispatchers.IO) {
        _coursesFlow.value
    }

    override suspend fun insertCourses(courses: List<CourseEntity>) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            _coursesFlow.value = courses
            saveToDisk(courses)
        }
    }

    override suspend fun clearAllCourses(): Unit = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            _coursesFlow.value = emptyList()
            prefs.edit().remove(KEY_COURSES_ENTITIES).commit()
        }
    }

    override suspend fun updateCourse(course: CourseEntity) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            val current = _coursesFlow.value.toMutableList()
            val index = current.indexOfFirst { it.id == course.id }
            if (index != -1) {
                current[index] = course
                _coursesFlow.value = current
                saveToDisk(current)
            }
        }
    }

    private fun saveToDisk(courses: List<CourseEntity>) {
        try {
            val jsonStr = json.encodeToString(courses)
            prefs.edit().putString(KEY_COURSES_ENTITIES, jsonStr).apply()
        } catch (e: Exception) {
            // Ignore serialization error
        }
    }

    companion object {
        private const val KEY_COURSES_ENTITIES = "key_courses_entities"
    }
}
