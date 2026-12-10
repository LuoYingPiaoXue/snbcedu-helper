package com.snbc.eduhelper.data.repository

import com.snbc.eduhelper.data.model.CourseGradeItem
import com.snbc.eduhelper.data.model.MobileUserInfo
import com.snbc.eduhelper.data.model.SemesterItem
import com.snbc.eduhelper.data.model.StudentGradeSummary
import com.snbc.eduhelper.data.network.EducationalGradeApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

class NotLoggedInException(message: String = "未登录教务系统，请先登录") : Exception(message)

private class GradeSessionExpiredException(message: String = "登录会话已过期") : Exception(message)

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

    private val authRepository: AuthRepository
        get() = AuthRepository.getInstance()

    private val gradeApi = EducationalGradeApi()

    val isSessionActive: Boolean
        get() = authRepository.isSessionActive

    fun getCachedUserInfo(): MobileUserInfo? = authRepository.getCachedUserInfo()

    fun clearSession() {
        authRepository.clearSession()
    }

    /**
     * 移动端登录（与 AuthRepository 共享同一 JSON 登录接口与会话缓存）
     */
    suspend fun login(userNo: String, rawPassword: String): Result<MobileUserInfo> = withContext(Dispatchers.IO) {
        authRepository.login(userNo = userNo, rawPassword = rawPassword)
    }

    /**
     * 获取学期列表
     */
    suspend fun fetchSemesterList(token: String? = null): Result<List<SemesterItem>> = withContext(Dispatchers.IO) {
        withSessionRetry(token) { activeToken ->
            val response = gradeApi.getSemesterList(activeToken)
            when {
                response.isSuccess -> response.data
                response.isAuthExpired -> throw GradeSessionExpiredException(response.msg.ifBlank { "登录会话已过期" })
                else -> throw Exception(response.msg.ifBlank { "获取学期列表失败" })
            }
        }
    }

    /**
     * 获取系统当前学期
     */
    suspend fun fetchCurrentTerm(token: String? = null): Result<List<SemesterItem>> = withContext(Dispatchers.IO) {
        withSessionRetry(token) { activeToken ->
            val response = gradeApi.getCurrentTerm(activeToken)
            when {
                response.isSuccess -> response.data
                response.isAuthExpired -> throw GradeSessionExpiredException(response.msg.ifBlank { "登录会话已过期" })
                else -> throw Exception(response.msg.ifBlank { "获取当前学期失败" })
            }
        }
    }

    /**
     * 获取成绩与 GPA（支持会话过期时自动重登并重试一次）
     */
    suspend fun fetchGradeSummary(
        semester: String = "",
        type: String = "1",
        token: String? = null
    ): Result<StudentGradeSummary> = withContext(Dispatchers.IO) {
        withSessionRetry(token) { activeToken ->
            val response = gradeApi.getTermGPA(token = activeToken, semester = semester, type = type)
            when {
                response.isSuccess && response.data.isNotEmpty() -> response.data.first()
                response.isSuccess -> StudentGradeSummary()
                response.isAuthExpired -> throw GradeSessionExpiredException(response.msg.ifBlank { "登录会话已过期" })
                else -> throw Exception(response.msg.ifBlank { "获取成绩数据失败" })
            }
        }
    }

    /**
     * 自动登录并获取学期列表、当前学期与成绩明细
     */
    suspend fun loadGradesAuto(
        targetSemester: String? = null,
        gradeType: String = "1"
    ): Result<GradeDataBundle> = withContext(Dispatchers.IO) {
        val scheduleRepo = ScheduleRepository.getInstance()
        val savedAccount = scheduleRepo.accountFlow.value
        val savedPassword = scheduleRepo.getSavedPassword()

        if (savedAccount.isNullOrBlank() || savedPassword.isNullOrBlank()) {
            return@withContext Result.failure(NotLoggedInException())
        }

        try {
            val (initialToken, initialUserInfo) = ensureSession(savedAccount, savedPassword).getOrElse {
                return@withContext Result.failure(it)
            }

            coroutineScope {
                val semesterListDeferred = async { fetchSemesterList(initialToken) }
                val currentTermDeferred = async { fetchCurrentTerm(initialToken) }

                val semesterResult = semesterListDeferred.await()
                val currentTermResult = currentTermDeferred.await()

                val rawSemesters = semesterResult.getOrElse { emptyList() }
                val currentTermItems = currentTermResult.getOrElse { emptyList() }
                val currentTermIdFromApi = currentTermItems.firstOrNull { it.semesterId.isNotBlank() }?.semesterId

                val semesters = mergeSemesters(
                    rawSemesters = rawSemesters,
                    currentTermItems = currentTermItems,
                    fallbackOptions = scheduleRepo.availableSemestersFlow.value,
                    currentTermId = currentTermIdFromApi
                )

                val resolvedSemester = targetSemester
                    ?: currentTermIdFromApi
                    ?: semesters.firstOrNull { it.isCurrent }?.semesterId
                    ?: scheduleRepo.currentSemesterCodeFlow.value.takeIf { it.isNotBlank() }
                    ?: semesters.firstOrNull()?.semesterId
                    ?: ""

                val activeToken = authRepository.getCachedToken() ?: initialToken
                val gradeSummary = fetchGradeSummary(
                    semester = resolvedSemester,
                    type = gradeType,
                    token = activeToken
                ).getOrElse {
                    return@coroutineScope Result.failure(it)
                }

                val latestUserInfo = getCachedUserInfo() ?: initialUserInfo
                val bundle = GradeDataBundle(
                    studentName = gradeSummary.name.ifBlank { latestUserInfo.name },
                    studentId = gradeSummary.studentId.ifBlank { latestUserInfo.userNo.ifBlank { savedAccount } },
                    gpa = gradeSummary.gpa.ifBlank { "0" },
                    earnedCredits = gradeSummary.earnedCredits.ifBlank { "0.0" },
                    semesters = semesters,
                    selectedSemester = resolvedSemester,
                    grades = gradeSummary.achievements
                )
                Result.success(bundle)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun ensureSession(account: String, password: String): Result<Pair<String, MobileUserInfo>> {
        val existingToken = authRepository.getCachedToken()
        val existingUser = authRepository.getCachedUserInfo()
        if (!existingToken.isNullOrBlank() && existingUser != null) {
            return Result.success(existingToken to existingUser)
        }
        return login(account, password).map { it.token to it }
    }

    private suspend fun <T> withSessionRetry(
        explicitToken: String?,
        block: suspend (String) -> T
    ): Result<T> {
        val scheduleRepo = try {
            ScheduleRepository.getInstance()
        } catch (_: Exception) {
            null
        }
        val savedAccount = scheduleRepo?.accountFlow?.value
        val savedPassword = scheduleRepo?.getSavedPassword()

        var token = explicitToken ?: authRepository.getCachedToken()
        if (token.isNullOrBlank()) {
            if (savedAccount.isNullOrBlank() || savedPassword.isNullOrBlank()) {
                return Result.failure(NotLoggedInException())
            }
            val loginInfo = login(savedAccount, savedPassword).getOrElse {
                return Result.failure(it)
            }
            token = loginInfo.token
        }

        return try {
            Result.success(block(token))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val isSessionProblem = e is GradeSessionExpiredException ||
                (e.message?.let {
                    it.contains("过期") || it.contains("超时") || it.contains("未登录") || it.contains("401")
                } == true)

            if (isSessionProblem && !savedAccount.isNullOrBlank() && !savedPassword.isNullOrBlank()) {
                authRepository.clearSession()
                val refreshed = login(savedAccount, savedPassword).getOrElse { loginErr ->
                    return Result.failure(loginErr)
                }
                try {
                    Result.success(block(refreshed.token))
                } catch (retryErr: CancellationException) {
                    throw retryErr
                } catch (retryErr: Exception) {
                    Result.failure(retryErr)
                }
            } else {
                Result.failure(e)
            }
        }
    }

    private fun mergeSemesters(
        rawSemesters: List<SemesterItem>,
        currentTermItems: List<SemesterItem>,
        fallbackOptions: List<com.snbc.eduhelper.data.network.SemesterOption>,
        currentTermId: String?
    ): List<SemesterItem> {
        val base = when {
            rawSemesters.isNotEmpty() -> rawSemesters
            currentTermItems.isNotEmpty() -> currentTermItems
            fallbackOptions.isNotEmpty() -> fallbackOptions.map {
                SemesterItem(semesterId = it.value, semesterName = it.value, isCurrentTerm = if (it.isSelected) "1" else "0")
            }
            else -> emptyList()
        }
        if (currentTermId.isNullOrBlank()) return base
        val hasCurrent = base.any { it.isCurrent }
        if (hasCurrent) return base
        return base.map { item ->
            if (item.semesterId == currentTermId) item.copy(isCurrentTerm = "1") else item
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
