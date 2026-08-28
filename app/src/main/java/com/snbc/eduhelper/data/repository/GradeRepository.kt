package com.snbc.eduhelper.data.repository

import com.snbc.eduhelper.data.mock.GradeMockData
import com.snbc.eduhelper.data.model.CourseGradeItem
import com.snbc.eduhelper.data.model.MobileUserInfo
import com.snbc.eduhelper.data.model.SemesterItem
import com.snbc.eduhelper.data.model.StudentGradeSummary
import com.snbc.eduhelper.data.network.EducationalGradeApi
import com.snbc.eduhelper.data.network.MobileAuthApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

class NotLoggedInException(message: String = "未登录教务系统，请先登录") : Exception(message)

data class GradeDataBundle(
    val studentName: String,
    val studentId: String,
    val gpa: String,
    val earnedCredits: String,
    val semesters: List<SemesterItem>,
    val selectedSemester: String,
    val grades: List<CourseGradeItem>
)

class GradeRepository private constructor() {

    private val authApi = MobileAuthApi()
    private val gradeApi = EducationalGradeApi()

    private var cachedToken: String? = null
    private var cachedUserInfo: MobileUserInfo? = null

    val isSessionActive: Boolean
        get() = !cachedToken.isNullOrBlank()

    fun getCachedUserInfo(): MobileUserInfo? = cachedUserInfo

    fun clearSession() {
        cachedToken = null
        cachedUserInfo = null
    }

    /**
     * 移动端登录
     */
    suspend fun login(userNo: String, rawPassword: String): Result<MobileUserInfo> = withContext(Dispatchers.IO) {
        try {
            val response = authApi.login(userNo = userNo.trim(), rawPassword = rawPassword)
            if (response.isSuccess && response.data != null) {
                cachedToken = response.data.token
                cachedUserInfo = response.data
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.msg.ifEmpty { "教务登录失败，请检查账号密码" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取学期列表
     */
    suspend fun fetchSemesterList(token: String? = cachedToken): Result<List<SemesterItem>> = withContext(Dispatchers.IO) {
        val currentToken = token ?: cachedToken
        if (currentToken.isNullOrBlank()) {
            return@withContext Result.failure(Exception("登录会话已过期，请重新登录"))
        }

        try {
            val response = gradeApi.getSemesterList(currentToken)
            if (response.isSuccess) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.msg.ifEmpty { "获取学期列表失败" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取成绩与 GPA
     */
    suspend fun fetchGradeSummary(
        semester: String = "",
        type: String = "1",
        token: String? = cachedToken
    ): Result<StudentGradeSummary> = withContext(Dispatchers.IO) {
        val currentToken = token ?: cachedToken
        if (currentToken.isNullOrBlank()) {
            return@withContext Result.failure(Exception("登录会话已过期，请重新登录"))
        }

        try {
            val response = gradeApi.getTermGPA(token = currentToken, semester = semester, type = type)
            if (response.isSuccess && response.data.isNotEmpty()) {
                Result.success(response.data.first())
            } else if (response.isSuccess) {
                Result.success(StudentGradeSummary())
            } else {
                Result.failure(Exception(response.msg.ifEmpty { "获取成绩数据失败" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 自动登录并并行获取学期列表与成绩数据
     */
    suspend fun loadGradesAuto(
        targetSemester: String? = null,
        gradeType: String = "1"
    ): Result<GradeDataBundle> = withContext(Dispatchers.IO) {
        val scheduleRepo = ScheduleRepository.getInstance()
        val savedAccount = scheduleRepo.accountFlow.value
        val savedPassword = scheduleRepo.getSavedPassword()

        // 1. 如果没有保存账号，直接返回未登录错误
        if (savedAccount.isNullOrBlank() || savedPassword.isNullOrBlank()) {
            return@withContext Result.failure(NotLoggedInException())
        }

        try {
            // 2. 如果 Token 为空，优先从 AuthRepository 获取或执行移动端登录
            var token = cachedToken ?: AuthRepository.getInstance().getCachedToken()
            var userInfo = cachedUserInfo ?: AuthRepository.getInstance().getCachedUserInfo()
            if (token.isNullOrBlank() || userInfo == null) {
                val loginResult = login(savedAccount, savedPassword)
                if (loginResult.isFailure) {
                    return@withContext Result.failure(loginResult.exceptionOrNull() ?: Exception("教务登录失败"))
                }
                val info = loginResult.getOrThrow()
                token = info.token
                userInfo = info
            }

            // 3. 并行获取学期列表和成绩明细
            val currentToken = token
            coroutineScope {
                val semesterListDeferred = async { fetchSemesterList(currentToken) }
                val resolvedSemester = targetSemester ?: scheduleRepo.currentSemesterCodeFlow.value
                val gradeSummaryDeferred = async { fetchGradeSummary(semester = resolvedSemester, type = gradeType, token = currentToken) }

                val semesterResult = semesterListDeferred.await()
                val gradeResult = gradeSummaryDeferred.await()

                val semesters = semesterResult.getOrDefault(GradeMockData.mockSemesters)
                val gradeSummary = gradeResult.getOrElse {
                    StudentGradeSummary(
                        studentId = userInfo.userNo,
                        name = userInfo.name
                    )
                }

                val finalSemester = targetSemester ?: semesters.firstOrNull { it.isCurrent }?.semesterId
                    ?: semesters.firstOrNull()?.semesterId
                    ?: resolvedSemester

                val bundle = GradeDataBundle(
                    studentName = gradeSummary.name.ifEmpty { userInfo.name },
                    studentId = gradeSummary.studentId.ifEmpty { userInfo.userNo },
                    gpa = gradeSummary.gpa.ifEmpty { "0" },
                    earnedCredits = gradeSummary.earnedCredits.ifEmpty { "0.0" },
                    semesters = semesters,
                    selectedSemester = finalSemester,
                    grades = gradeSummary.achievements
                )
                Result.success(bundle)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        @Volatile
        private var instance: GradeRepository? = null

        fun getInstance(): GradeRepository {
            return instance ?: synchronized(this) {
                instance ?: GradeRepository().also { instance = it }
            }
        }
    }
}
