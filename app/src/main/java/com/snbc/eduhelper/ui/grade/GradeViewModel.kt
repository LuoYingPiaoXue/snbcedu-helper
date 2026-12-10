package com.snbc.eduhelper.ui.grade

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snbc.eduhelper.data.model.CourseGradeItem
import com.snbc.eduhelper.data.model.SemesterItem
import com.snbc.eduhelper.data.repository.GradeRepository
import com.snbc.eduhelper.data.repository.NotLoggedInException
import com.snbc.eduhelper.data.repository.ScheduleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class GradeUiState(
    val isLoading: Boolean = true,
    val isConnecting: Boolean = true,
    val isNotLoggedIn: Boolean = false,
    val errorMessage: String? = null,
    val studentName: String = "",
    val studentId: String = "",
    val earnedCredits: String = "0.0",
    val semesters: List<SemesterItem> = emptyList(),
    val selectedSemester: String = "", // "" 表示全部学期，或 "2025-2026-2"
    val selectedSemesterName: String = "当前学期",
    val gradeType: String = "1", // "1" 最好成绩, "0" 首次成绩, "" 全部成绩
    val gradeTypeName: String = "最好成绩",
    val courses: List<CourseGradeItem> = emptyList(),
    val isSemesterBottomSheetVisible: Boolean = false,
    val isGradeTypeMenuVisible: Boolean = false,
    val isLoginDialogVisible: Boolean = false,
    val isSyncing: Boolean = false,
    val loginErrorMessage: String? = null
)

class GradeViewModel : ViewModel() {

    private val gradeRepository = GradeRepository.getInstance()
    private val scheduleRepository = ScheduleRepository.getInstance()

    private val _uiState = MutableStateFlow(GradeUiState())
    val uiState: StateFlow<GradeUiState> = _uiState.asStateFlow()

    init {
        loadGrades()
    }

    fun loadGrades(targetSemester: String? = null, targetGradeType: String? = null) {
        val savedAccount = scheduleRepository.accountFlow.value
        val hasAccount = !savedAccount.isNullOrBlank()
        val currentGradeType = targetGradeType ?: _uiState.value.gradeType

        if (!hasAccount) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isConnecting = false,
                    isNotLoggedIn = true,
                    isLoginDialogVisible = true,
                    errorMessage = null,
                    studentName = "",
                    studentId = "",
                    courses = emptyList()
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                isConnecting = true,
                errorMessage = null,
                isNotLoggedIn = false
            )
        }

        viewModelScope.launch {
            val semesterToQuery = targetSemester ?: _uiState.value.selectedSemester.ifEmpty { null }
            val result = gradeRepository.loadGradesAuto(
                targetSemester = semesterToQuery,
                gradeType = currentGradeType
            )

            result.onSuccess { bundle ->
                val semName = if (bundle.selectedSemester.isEmpty()) {
                    "全部学期"
                } else {
                    bundle.semesters.firstOrNull { it.semesterId == bundle.selectedSemester }?.semesterName
                        ?: bundle.selectedSemester
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isConnecting = false,
                        isNotLoggedIn = false,
                        errorMessage = null,
                        studentName = bundle.studentName,
                        studentId = bundle.studentId,
                        earnedCredits = bundle.earnedCredits,
                        semesters = bundle.semesters,
                        selectedSemester = bundle.selectedSemester,
                        selectedSemesterName = semName,
                        gradeType = currentGradeType,
                        gradeTypeName = gradeTypeLabel(currentGradeType),
                        courses = bundle.grades
                    )
                }
            }.onFailure { error ->
                if (error is NotLoggedInException) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isConnecting = false,
                            isNotLoggedIn = true,
                            isLoginDialogVisible = true,
                            errorMessage = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isConnecting = false,
                            errorMessage = error.message ?: "获取成绩失败，请检查网络"
                        )
                    }
                }
            }
        }
    }

    fun switchSemester(semesterId: String) {
        hideSemesterBottomSheet()
        val displayName = if (semesterId.isEmpty()) "全部学期" else {
            _uiState.value.semesters.firstOrNull { it.semesterId == semesterId }?.semesterName ?: semesterId
        }
        _uiState.update {
            it.copy(
                selectedSemester = semesterId,
                selectedSemesterName = displayName,
                errorMessage = null,
                isLoading = true
            )
        }
        viewModelScope.launch {
            val result = gradeRepository.fetchGradeSummary(
                semester = semesterId,
                type = _uiState.value.gradeType
            )
            result.onSuccess { summary ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        courses = summary.achievements,
                        earnedCredits = summary.earnedCredits.ifEmpty { it.earnedCredits }
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "获取成绩失败"
                    )
                }
            }
        }
    }

    fun switchGradeType(type: String) {
        val typeName = gradeTypeLabel(type)
        _uiState.update {
            it.copy(
                gradeType = type,
                gradeTypeName = typeName,
                isGradeTypeMenuVisible = false,
                errorMessage = null,
                isLoading = true
            )
        }
        viewModelScope.launch {
            val result = gradeRepository.fetchGradeSummary(
                semester = _uiState.value.selectedSemester,
                type = type
            )
            result.onSuccess { summary ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        courses = summary.achievements,
                        earnedCredits = summary.earnedCredits.ifEmpty { it.earnedCredits }
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "获取成绩失败"
                    )
                }
            }
        }
    }

    private fun gradeTypeLabel(type: String): String = when (type) {
        "1" -> "最好成绩"
        "0" -> "首次成绩"
        else -> "全部"
    }

    fun showLoginDialog() {
        _uiState.update { it.copy(isLoginDialogVisible = true, loginErrorMessage = null) }
    }

    fun hideLoginDialog() {
        _uiState.update { it.copy(isLoginDialogVisible = false, loginErrorMessage = null, isSyncing = false) }
    }

    fun loginAndSync(username: String, password: String) {
        val cleanUser = username.filterNot { it.isWhitespace() }
        val cleanPwd = password.filterNot { it == '\n' || it == '\r' }
        if (cleanUser.isBlank() || cleanPwd.isBlank()) {
            _uiState.update { it.copy(loginErrorMessage = "学号和密码均不能为空") }
            return
        }
        _uiState.update { it.copy(isSyncing = true, loginErrorMessage = null) }
        viewModelScope.launch {
            val result = scheduleRepository.loginAndSync(cleanUser, cleanPwd)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        isLoginDialogVisible = false,
                        loginErrorMessage = null,
                        isNotLoggedIn = false
                    )
                }
                gradeRepository.clearSession()
                loadGrades()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        loginErrorMessage = error.message ?: "登录同步失败，请检查账号或密码"
                    )
                }
            }
        }
    }

    fun showSemesterBottomSheet() {
        _uiState.update { it.copy(isSemesterBottomSheetVisible = true) }
    }

    fun hideSemesterBottomSheet() {
        _uiState.update { it.copy(isSemesterBottomSheetVisible = false) }
    }

    fun toggleGradeTypeMenu(visible: Boolean) {
        _uiState.update { it.copy(isGradeTypeMenuVisible = visible) }
    }

    fun refresh() {
        gradeRepository.clearSession()
        loadGrades()
    }
}
