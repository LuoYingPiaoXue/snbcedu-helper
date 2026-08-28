package com.snbc.eduhelper.data.local

import com.snbc.eduhelper.data.model.CourseEntity
import kotlinx.coroutines.flow.Flow

/**
 * 课程数据访问接口 (CourseDao)
 */
interface CourseDao {
    fun getAllCoursesFlow(): Flow<List<CourseEntity>>
    suspend fun getAllCourses(): List<CourseEntity>
    suspend fun insertCourses(courses: List<CourseEntity>)
    suspend fun clearAllCourses()
    suspend fun updateCourse(course: CourseEntity)
}
