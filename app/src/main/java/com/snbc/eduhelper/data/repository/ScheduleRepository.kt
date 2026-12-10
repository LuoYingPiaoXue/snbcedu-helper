package com.snbc.eduhelper.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.snbc.eduhelper.data.AcademicTermManager
import com.snbc.eduhelper.data.MockDataProvider
import com.snbc.eduhelper.data.TermStatus
import com.snbc.eduhelper.data.local.CourseDao
import com.snbc.eduhelper.data.local.LocalCourseDao
import com.snbc.eduhelper.data.local.LocalTodoDao
import com.snbc.eduhelper.data.local.TodoDao
import com.snbc.eduhelper.data.model.CourseEntity
import com.snbc.eduhelper.data.model.CurriculumTopInfo
import com.snbc.eduhelper.data.model.MobileCourseItem
import com.snbc.eduhelper.data.model.MobileUserInfo
import com.snbc.eduhelper.data.network.MobileScheduleApi
import com.snbc.eduhelper.data.network.SemesterOption
import com.snbc.eduhelper.data.security.SecureCredentialStorage
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.EventType
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.model.StudentProfile
import com.snbc.eduhelper.model.ThemeMode
import com.snbc.eduhelper.model.TimeSection
import com.snbc.eduhelper.model.TodoAutoClearDuration
import com.snbc.eduhelper.model.TodoItem
import com.snbc.eduhelper.model.WeekType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID

/**
 * 课表与日程核心仓库 (ScheduleRepository)
 * 全面基于强智移动端 RESTful JSON 接口与统一数据访问对象构建
 */
class ScheduleRepository private constructor(
    context: Context,
    private val courseDao: CourseDao = LocalCourseDao(context),
    private val todoDao: TodoDao = LocalTodoDao(context),
    private val authRepository: AuthRepository = AuthRepository.getInstance(),
    private val scheduleApi: MobileScheduleApi = MobileScheduleApi.create()
) {

    private val appContext: Context = context.applicationContext
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val termManager = AcademicTermManager.init(context)
    private val credentialStorage: SecureCredentialStorage = SecureCredentialStorage.getInstance(context)

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("snbc_edu_prefs", Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val _accountFlow = MutableStateFlow<String?>(null)
    val accountFlow: StateFlow<String?> = _accountFlow.asStateFlow()

    private val _studentProfileFlow = MutableStateFlow<StudentProfile?>(null)
    val studentProfileFlow: StateFlow<StudentProfile?> = _studentProfileFlow.asStateFlow()

    private val _lastSyncTimeFlow = MutableStateFlow<Long>(0L)
    val lastSyncTimeFlow: StateFlow<Long> = _lastSyncTimeFlow.asStateFlow()

    private val _coursesFlow = MutableStateFlow<List<CourseItem>>(emptyList())
    val coursesFlow: StateFlow<List<CourseItem>> = _coursesFlow.asStateFlow()

    private val _todosFlow = MutableStateFlow<List<TodoItem>>(emptyList())
    val todosFlow: StateFlow<List<TodoItem>> = _todosFlow.asStateFlow()

    private val _todoAutoClearDurationFlow = MutableStateFlow(TodoAutoClearDuration.NEVER)
    val todoAutoClearDurationFlow: StateFlow<TodoAutoClearDuration> = _todoAutoClearDurationFlow.asStateFlow()

    private val _eventsFlow = MutableStateFlow<List<ScheduleEvent>>(emptyList())
    val eventsFlow: StateFlow<List<ScheduleEvent>> = _eventsFlow.asStateFlow()

    private val _themeModeFlow = MutableStateFlow(ThemeMode.FOLLOW_SYSTEM)
    val themeModeFlow: StateFlow<ThemeMode> = _themeModeFlow.asStateFlow()

    private val _dynamicColorEnabledFlow = MutableStateFlow(true)
    val dynamicColorEnabledFlow: StateFlow<Boolean> = _dynamicColorEnabledFlow.asStateFlow()

    private val _showNonCurrentWeekCoursesFlow = MutableStateFlow(false)
    val showNonCurrentWeekCoursesFlow: StateFlow<Boolean> = _showNonCurrentWeekCoursesFlow.asStateFlow()
    val showNonCurrentWeekCourses: Flow<Boolean> get() = showNonCurrentWeekCoursesFlow

    private val _hasCustomBackgroundFlow = MutableStateFlow(false)
    val hasCustomBackgroundFlow: StateFlow<Boolean> = _hasCustomBackgroundFlow.asStateFlow()

    private val _backgroundDimAlphaFlow = MutableStateFlow(0.35f)
    val backgroundDimAlphaFlow: StateFlow<Float> = _backgroundDimAlphaFlow.asStateFlow()

    private val _backgroundBlurRadiusFlow = MutableStateFlow(0f)
    val backgroundBlurRadiusFlow: StateFlow<Float> = _backgroundBlurRadiusFlow.asStateFlow()

    private val _backgroundTimestampFlow = MutableStateFlow(System.currentTimeMillis())
    val backgroundTimestampFlow: StateFlow<Long> = _backgroundTimestampFlow.asStateFlow()

    private val _semesterNameFlow = MutableStateFlow("2026-2027学年 秋季学期")
    val semesterNameFlow: StateFlow<String> = _semesterNameFlow.asStateFlow()

    private val _currentSemesterCodeFlow = MutableStateFlow("2026-2027-1")
    val currentSemesterCodeFlow: StateFlow<String> = _currentSemesterCodeFlow.asStateFlow()

    private val _availableSemestersFlow = MutableStateFlow<List<SemesterOption>>(emptyList())
    val availableSemestersFlow: StateFlow<List<SemesterOption>> = _availableSemestersFlow.asStateFlow()

    private val _semesterStartDateFlow = MutableStateFlow("2026-09-01")
    val semesterStartDateFlow: StateFlow<String> = _semesterStartDateFlow.asStateFlow()

    private val _totalWeeksFlow = MutableStateFlow(20)
    val totalWeeksFlow: StateFlow<Int> = _totalWeeksFlow.asStateFlow()

    private val _currentWeekFlow = MutableStateFlow(1)
    val currentWeekFlow: StateFlow<Int> = _currentWeekFlow.asStateFlow()

    private val _termStatusFlow = MutableStateFlow<TermStatus>(TermStatus.InTerm(1))
    val termStatusFlow: StateFlow<TermStatus> = _termStatusFlow.asStateFlow()

    private val _totalSectionsPerDayFlow = MutableStateFlow(12)
    val totalSectionsPerDayFlow: StateFlow<Int> = _totalSectionsPerDayFlow.asStateFlow()

    private val _defaultCourseDurationFlow = MutableStateFlow(50)
    val defaultCourseDurationFlow: StateFlow<Int> = _defaultCourseDurationFlow.asStateFlow()

    private val _timeSectionsFlow = MutableStateFlow<List<TimeSection>>(MockDataProvider.defaultTimeSections)
    val timeSectionsFlow: StateFlow<List<TimeSection>> = _timeSectionsFlow.asStateFlow()

    fun isMockDisabled(): Boolean {
        return prefs.getBoolean(KEY_MOCK_DISABLED, false) ||
                !_accountFlow.value.isNullOrBlank() ||
                !prefs.getString(KEY_ACCOUNT, null).isNullOrBlank()
    }

    init {
        credentialStorage.migrateFromPlaintextPrefs(prefs)
        loadPersistedData()
        repositoryScope.launch {
            termManager.currentTermStatus.collect { status ->
                publishTermStatus(status)
            }
        }
        repositoryScope.launch {
            courseDao.getAllCoursesFlow().collect { entities ->
                val mockDisabled = isMockDisabled()
                val items = entities.map { it.toCourseItem() }
                if (mockDisabled) {
                    val realItems = items.filterNot { MockDataProvider.isMockCourse(it) }
                    if (realItems.isNotEmpty() || _coursesFlow.value.any { MockDataProvider.isMockCourse(it) }) {
                        _coursesFlow.value = realItems
                    }
                } else if (items.isNotEmpty()) {
                    _coursesFlow.value = items
                }
            }
        }
        repositoryScope.launch {
            todoDao.getAllTodosFlow().collect { todos ->
                val mockDisabled = isMockDisabled()
                val finalTodos = if (mockDisabled) todos.filterNot { MockDataProvider.isMockTodo(it) } else todos
                if (_todosFlow.value != finalTodos) {
                    _todosFlow.value = finalTodos
                }
            }
        }
    }

    /**
     * 将学期状态发布到 UI 流, 并从同一状态推导当前周次, 保证两条流的取值始终同源一致。
     * 映射关系与 AcademicTermManager.calculateCurrentWeek 完全等价:
     * BeforeTerm -> 1, InTerm/InFinalWeek -> 状态携带的周次, AfterTerm -> totalWeeks。
     */
    private fun publishTermStatus(status: TermStatus) {
        _termStatusFlow.value = status
        _currentWeekFlow.value = when (status) {
            is TermStatus.InTerm -> status.currentWeek
            is TermStatus.InFinalWeek -> status.currentWeek
            is TermStatus.BeforeTerm -> 1
            is TermStatus.AfterTerm -> _totalWeeksFlow.value
        }
    }

    /**
     * 立即按当前系统日期重算学期状态与周次。
     * 供 App 回到前台时调用, 覆盖心跳协程在 Doze 下被推迟的窗口。
     */
    fun refreshTermState() {
        val startDate = try {
            LocalDate.parse(_semesterStartDateFlow.value)
        } catch (e: Exception) {
            return
        }
        publishTermStatus(AcademicTermManager.getTermStatus(LocalDate.now(), startDate, _totalWeeksFlow.value))
    }

    private fun loadPersistedData() {
        val savedTheme = prefs.getString(KEY_THEME_MODE, null)
        _themeModeFlow.value = ThemeMode.fromName(savedTheme)
        _dynamicColorEnabledFlow.value = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)

        _showNonCurrentWeekCoursesFlow.value = prefs.getBoolean(KEY_SHOW_NON_CURRENT_WEEK_COURSES, false)

        val savedSemesterName = prefs.getString(KEY_SEMESTER_NAME, "2026-2027学年 秋季学期") ?: "2026-2027学年 秋季学期"
        _semesterNameFlow.value = savedSemesterName

        val savedSemesterCode = prefs.getString(KEY_CURRENT_SEMESTER_CODE, "2026-2027-1") ?: "2026-2027-1"
        _currentSemesterCodeFlow.value = savedSemesterCode

        val savedSemestersJson = prefs.getString(KEY_AVAILABLE_SEMESTERS_JSON, null)
        if (!savedSemestersJson.isNullOrBlank()) {
            try {
                val list = json.decodeFromString<List<SemesterOption>>(savedSemestersJson)
                _availableSemestersFlow.value = list
            } catch (e: Exception) {
                _availableSemestersFlow.value = emptyList()
            }
        }

        val savedStartDate = prefs.getString(KEY_SEMESTER_START_DATE, "2026-09-01") ?: "2026-09-01"
        _semesterStartDateFlow.value = savedStartDate

        val savedTotalWeeks = prefs.getInt(KEY_TOTAL_WEEKS, 20)
        _totalWeeksFlow.value = savedTotalWeeks

        val parsedDate = try { LocalDate.parse(savedStartDate) } catch (e: Exception) { LocalDate.of(2026, 9, 1) }
        _currentWeekFlow.value = calculateCurrentWeek(savedStartDate, savedTotalWeeks)
        _termStatusFlow.value = AcademicTermManager.getTermStatus(LocalDate.now(), parsedDate, savedTotalWeeks)

        val savedTotalSections = prefs.getInt(KEY_TOTAL_SECTIONS, 12)
        _totalSectionsPerDayFlow.value = savedTotalSections

        val savedCourseDuration = prefs.getInt(KEY_COURSE_DURATION, 50)
        _defaultCourseDurationFlow.value = savedCourseDuration

        val savedTimeSectionsJson = prefs.getString(KEY_TIME_SECTIONS_JSON, null)
        if (!savedTimeSectionsJson.isNullOrBlank()) {
            try {
                val list = json.decodeFromString<List<TimeSection>>(savedTimeSectionsJson)
                _timeSectionsFlow.value = list
            } catch (e: Exception) {
                _timeSectionsFlow.value = MockDataProvider.defaultTimeSections
            }
        } else {
            _timeSectionsFlow.value = MockDataProvider.defaultTimeSections
        }

        val savedAccount = prefs.getString(KEY_ACCOUNT, null)
        _accountFlow.value = savedAccount

        val savedProfileJson = prefs.getString(KEY_STUDENT_PROFILE_JSON, null)
        if (!savedProfileJson.isNullOrBlank()) {
            try {
                val profile = json.decodeFromString<StudentProfile>(savedProfileJson)
                _studentProfileFlow.value = profile
            } catch (e: Exception) {
                _studentProfileFlow.value = null
            }
        } else {
            _studentProfileFlow.value = null
        }

        val savedLastSync = prefs.getLong(KEY_LAST_SYNC_TIME, 0L)
        _lastSyncTimeFlow.value = savedLastSync

        val isMockPermanentlyDisabled = isMockDisabled()

        // 课程与待办由 DAO 单一数据源负责流式加载，启动时清理旧版本 snbc_edu_prefs 中的冗余 key
        if (prefs.contains(KEY_COURSES_JSON)) {
            prefs.edit().remove(KEY_COURSES_JSON).apply()
        }
        if (prefs.contains(KEY_TODOS_JSON)) {
            prefs.edit().remove(KEY_TODOS_JSON).apply()
        }

        val savedEventsJson = prefs.getString(KEY_EVENTS_JSON, null)
        if (!savedEventsJson.isNullOrBlank()) {
            try {
                val list = json.decodeFromString<List<ScheduleEvent>>(savedEventsJson)
                _eventsFlow.value = if (isMockPermanentlyDisabled) list.filterNot { MockDataProvider.isMockEvent(it) } else list
            } catch (e: Exception) {
                android.util.Log.w(TAG, "解析日程事件异常，重置为空列表: ${e.message}")
                _eventsFlow.value = emptyList()
            }
        } else {
            _eventsFlow.value = if (isMockPermanentlyDisabled) emptyList() else MockDataProvider.mockEvents
        }

        val hasCustomBg = prefs.getBoolean(KEY_HAS_CUSTOM_BACKGROUND, false) && com.snbc.eduhelper.utils.WallpaperManager.hasWallpaper(appContext)
        _hasCustomBackgroundFlow.value = hasCustomBg
        _backgroundDimAlphaFlow.value = prefs.getFloat(KEY_BACKGROUND_DIM_ALPHA, 0.35f).coerceIn(0.0f, 0.80f)
        _backgroundBlurRadiusFlow.value = prefs.getFloat(KEY_BACKGROUND_BLUR_RADIUS, 0f).coerceIn(0.0f, 30.0f)
        _backgroundTimestampFlow.value = System.currentTimeMillis()

        val savedAutoClearKey = prefs.getString(KEY_TODO_AUTO_CLEAR_DURATION, null)
        _todoAutoClearDurationFlow.value = TodoAutoClearDuration.fromKey(savedAutoClearKey)
        cleanExpiredTodos()
    }

    /**
     * 核心流程：移动端登录并全量同步全学期课表
     *
     * 1. 使用 AuthRepository.login() 执行 AES-128-ECB + 双重 Base64 登录，获取 JWT Token 与用户信息
     * 2. 调用 MobileScheduleApi.getCurriculum(week = "all") 获取全学期课表数据
     * 3. 提取 data[0].date 中第一周周一 (xqid == "1" 且 zc == "1") 的公历日期，更新开学基准日期
     * 4. 彻底清理历史与 Mock 课程及待办 (clearAllCourses & clearMockTodos)
     * 5. 将 MobileCourseItem 映射为本地 CourseEntity 实体，解析周次数组与大节区间，分配稳定主题色
     * 6. 批量持久化并同步更新 DataStore 与 StateFlow 响应流
     */
    suspend fun loginAndSync(username: String, password: String): Result<List<CourseItem>> = withContext(Dispatchers.IO) {
        val userNo = username.filterNot { it.isWhitespace() }
        val rawPassword = password.filterNot { it == '\n' || it == '\r' }
        if (userNo.isBlank() || rawPassword.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("学号和密码均不能为空"))
        }

        try {
            // 1. 移动端登录认证
            val loginResult = authRepository.login(userNo, rawPassword)
            if (loginResult.isFailure) {
                return@withContext Result.failure(loginResult.exceptionOrNull() ?: Exception("教务登录认证失败"))
            }
            val userInfo = loginResult.getOrThrow()
            val token = userInfo.token
            if (token.isBlank()) {
                return@withContext Result.failure(Exception("登录失败：服务端下发的凭证为空"))
            }

            // 2. 并行拉取全学期排课、当前周历日期、教学周与时间模式
            coroutineScope {
                val allWeeksDeferred = async {
                    try {
                        scheduleApi.getCurriculum(token = token, week = "all")
                    } catch (e: Exception) {
                        android.util.Log.w("ScheduleRepo", "week=all failed: ${e.message}")
                        null
                    }
                }
                val currentWeekDeferred = async {
                    try {
                        scheduleApi.getCurriculum(token = token, week = "")
                    } catch (e: Exception) {
                        android.util.Log.w("ScheduleRepo", "week='' failed: ${e.message}")
                        null
                    }
                }
                val teachingWeeksDeferred = async {
                    try {
                        scheduleApi.getTeachingWeeks(token = token)
                    } catch (e: Exception) {
                        null
                    }
                }
                val timeModesDeferred = async {
                    try {
                        scheduleApi.getTimeModes(token = token)
                    } catch (e: Exception) {
                        null
                    }
                }

                val allWeeksResp = allWeeksDeferred.await()
                val currentWeekResp = currentWeekDeferred.await()
                val teachingWeeksResponse = teachingWeeksDeferred.await()
                val timeModesResponse = timeModesDeferred.await()

                val validCurriculumList = listOfNotNull(allWeeksResp, currentWeekResp).filter { it.isSuccess && it.data.isNotEmpty() }.toMutableList()
                if (validCurriculumList.isEmpty()) {
                    val msg = allWeeksResp?.msg?.ifBlank { currentWeekResp?.msg } ?: "教务系统未返回有效的课表数据"
                    return@coroutineScope Result.failure(Exception(msg))
                }

                // 若默认空时间模式未返回课程但存在默认时间模式 ID，回退带 kbjcmsid 重拉一次
                if (validCurriculumList.flatMap { it.data }.flatMap { it.effectiveCourses }.isEmpty()) {
                    val defaultModeId = timeModesResponse?.data?.firstOrNull { it.isDefault == "1" }?.modeId.orEmpty()
                    if (defaultModeId.isNotBlank()) {
                        val retryResp = try {
                            scheduleApi.getCurriculum(token = token, week = "all", timeModeId = defaultModeId)
                        } catch (e: Exception) {
                            Log.w(TAG, "retry with default kbjcmsid failed: ${e.message}")
                            null
                        }
                        if (retryResp != null && retryResp.isSuccess && retryResp.data.isNotEmpty()) {
                            validCurriculumList.add(retryResp)
                        }
                    }
                }

                val allCurriculumData = validCurriculumList.flatMap { it.data }
                val mobileCourses = allCurriculumData.flatMap { it.effectiveCourses }.distinctBy {
                    "${it.courseName}_${it.weekDay}_${it.classTime}_${it.startTime}_${it.jx0404id}_${it.classWeekDetails}_${it.effectiveLocation}"
                }

                if (mobileCourses.isEmpty()) {
                    return@coroutineScope Result.failure(Exception("教务系统当前学期暂无排课数据"))
                }

                // 提取含有效公历日期的 date 映射及新版 topInfo 元数据
                val allDates = allCurriculumData.flatMap { it.date }.filter { it.mxrq.isNotBlank() }
                val allTopInfo = allCurriculumData.flatMap { it.topInfo }

                // =========================================================================
                // 1. 【学期与周次】自动推导与自适应
                // =========================================================================
                // (1) 精准反推开学基准日期 (第 1 周周一)
                val deducedStartDate = deduceSemesterStartDate(allDates)
                    ?: deduceStartDateFromTopInfo(allTopInfo)
                    ?: deduceFallbackStartDate()
                setSemesterStartDate(deducedStartDate)

                // (2) 自动推导并更新本学期总周数
                val calculatedTotalWeeks = deduceTotalWeeks(teachingWeeksResponse, mobileCourses, allDates, allTopInfo)
                setTotalWeeks(calculatedTotalWeeks)

                // (3) 自动推导学年学期名称与代码（优先采信服务端 topInfo.semesterId）
                val topSemesterId = allTopInfo.firstOrNull { it.semesterId.isNotBlank() }?.semesterId
                val (deducedSemName, deducedSemCode) = deduceSemesterNameAndCode(mobileCourses, deducedStartDate, topSemesterId)
                setSemesterName(deducedSemName)
                setSemesterCode(deducedSemCode)

                // (4) 自动生成可选学期列表
                val semOptions = generateSemesterOptions(deducedSemName, deducedSemCode)
                setAvailableSemesters(semOptions)

                // =========================================================================
                // 2. 【作息与节次】自动推导与自适应
                // =========================================================================
                val nodesCount = allCurriculumData.maxOfOrNull { it.effectiveTotalNodes } ?: 12
                autoAdjustTimeSectionsAndNodes(
                    curriculumNodesStr = nodesCount.toString(),
                    mobileCourses = mobileCourses
                )

                // =========================================================================
                // 3. 清理旧历史与 Mock 数据
                // =========================================================================
                prefs.edit().putBoolean(KEY_MOCK_DISABLED, true).apply()
                clearAllCourses()
                clearMockTodos()
                clearMockEvents()

                // =========================================================================
                // 4. 实体转换：MobileCourseItem -> CourseEntity -> CourseItem
                // =========================================================================
                val distinctColorMap = mutableMapOf<String, Int>()
                var nextColorIndex = 0
                val seenCourseIds = mutableSetOf<String>()

                val courseEntities = mobileCourses.mapIndexed { index, mobileCourse ->
                    val activeWeeks = mobileCourse.parseActiveWeeks()
                    val minWeek = activeWeeks.minOrNull() ?: 1
                    val maxWeek = activeWeeks.maxOrNull() ?: calculatedTotalWeeks

                    val weekType = when {
                        activeWeeks.size > 1 && activeWeeks.all { it % 2 != 0 } -> WeekType.ODD
                        activeWeeks.size > 1 && activeWeeks.all { it % 2 == 0 } -> WeekType.EVEN
                        else -> WeekType.ALL
                    }

                    val dayOfWeek = mobileCourse.weekDay.toIntOrNull()?.coerceIn(1, 7) ?: 1

                    // 解析节次起止与跨度
                    val (startSection, sectionCount) = parseStartAndCount(
                        mobileCourse.classTime,
                        mobileCourse.weekNoteDetail,
                        mobileCourse.coursesNote
                    )

                    // 为课程名称分配稳定的主题色
                    val colorIndex = distinctColorMap.getOrPut(mobileCourse.courseName) {
                        val c = nextColorIndex % 8
                        nextColorIndex++
                        c
                    }

                    val baseId = if (mobileCourse.jx0404id.isNotBlank()) {
                        "${mobileCourse.jx0404id}_${dayOfWeek}_${startSection}"
                    } else {
                        "${mobileCourse.courseName}_${dayOfWeek}_${startSection}_$index"
                    }
                    val courseId = if (seenCourseIds.add(baseId)) baseId else "${baseId}_$index"

                    val room = mobileCourse.effectiveLocation
                    val teacher = mobileCourse.effectiveTeacher

                    val note = buildString {
                        if (mobileCourse.ktmc.isNotBlank()) append("班级: ${mobileCourse.ktmc}\n")
                        if (mobileCourse.khfs.isNotBlank()) append("考核: ${mobileCourse.khfs}\n")
                        if (mobileCourse.fzmc.isNotBlank()) append("分组: ${mobileCourse.fzmc}\n")
                        if (mobileCourse.xkrs > 0) append("选课人数: ${mobileCourse.xkrs}")
                    }.trim().ifEmpty { null }

                    CourseEntity(
                        id = courseId,
                        name = mobileCourse.courseName,
                        room = room,
                        teacher = teacher,
                        dayOfWeek = dayOfWeek,
                        startSection = startSection,
                        sectionCount = sectionCount,
                        startWeek = minWeek,
                        endWeek = maxWeek,
                        weekType = weekType,
                        weeksList = activeWeeks,
                        colorIndex = colorIndex,
                        note = note,
                        isCustomModified = false,
                        jx0404id = mobileCourse.jx0404id
                    )
                }

                // 批量持久化到本地数据库 / DAO (唯一数据源)
                courseDao.insertCourses(courseEntities)
                val finalCourseItems = courseEntities.map { it.toCourseItem() }
                _coursesFlow.value = finalCourseItems

                // 6. 更新学生信息与持久化
                val profile = StudentProfile(
                    studentId = userInfo.userNo,
                    name = userInfo.name,
                    department = userInfo.academyName,
                    major = "",
                    className = userInfo.className,
                    gender = "",
                    birthday = userInfo.birthday,
                    ethnicity = ""
                )
                _studentProfileFlow.value = profile

                val syncTime = System.currentTimeMillis()
                val profileJson = json.encodeToString(profile)

                credentialStorage.savePassword(rawPassword)

                prefs.edit()
                    .putString(KEY_ACCOUNT, userNo)
                    .putLong(KEY_LAST_SYNC_TIME, syncTime)
                    .putString(KEY_STUDENT_PROFILE_JSON, profileJson)
                    .remove(KEY_PASSWORD)
                    .apply()

                _accountFlow.value = userNo
                _lastSyncTimeFlow.value = syncTime

                Result.success(finalCourseItems)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun setBackgroundDimAlpha(alpha: Float) {
        val clamped = alpha.coerceIn(0.0f, 0.80f)
        _backgroundDimAlphaFlow.value = clamped
        prefs.edit().putFloat(KEY_BACKGROUND_DIM_ALPHA, clamped).apply()
    }

    fun setBackgroundBlurRadius(radius: Float) {
        val clamped = radius.coerceIn(0.0f, 30.0f)
        _backgroundBlurRadiusFlow.value = clamped
        prefs.edit().putFloat(KEY_BACKGROUND_BLUR_RADIUS, clamped).apply()
    }

    fun notifyCustomBackgroundSaved() {
        _hasCustomBackgroundFlow.value = true
        _backgroundTimestampFlow.value = System.currentTimeMillis()
        prefs.edit().putBoolean(KEY_HAS_CUSTOM_BACKGROUND, true).apply()
    }

    fun clearCustomBackground() {
        _hasCustomBackgroundFlow.value = false
        _backgroundDimAlphaFlow.value = 0.35f
        _backgroundBlurRadiusFlow.value = 0f
        _backgroundTimestampFlow.value = System.currentTimeMillis()
        prefs.edit()
            .putBoolean(KEY_HAS_CUSTOM_BACKGROUND, false)
            .putFloat(KEY_BACKGROUND_DIM_ALPHA, 0.35f)
            .putFloat(KEY_BACKGROUND_BLUR_RADIUS, 0f)
            .apply()
        repositoryScope.launch {
            com.snbc.eduhelper.utils.WallpaperManager.clearWallpaper(appContext)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeModeFlow.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        _dynamicColorEnabledFlow.value = enabled
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    fun setShowNonCurrentWeekCourses(show: Boolean) {
        _showNonCurrentWeekCoursesFlow.value = show
        prefs.edit().putBoolean(KEY_SHOW_NON_CURRENT_WEEK_COURSES, show).apply()
    }

    fun setSemesterName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        _semesterNameFlow.value = trimmed
        prefs.edit().putString(KEY_SEMESTER_NAME, trimmed).apply()
    }

    fun setSemesterCode(code: String) {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) return
        _currentSemesterCodeFlow.value = trimmed
        prefs.edit().putString(KEY_CURRENT_SEMESTER_CODE, trimmed).apply()
    }

    fun setAvailableSemesters(semesters: List<SemesterOption>) {
        _availableSemestersFlow.value = semesters
        saveAvailableSemesters(semesters)
    }

    private fun saveAvailableSemesters(semesters: List<SemesterOption>) {
        repositoryScope.launch {
            try {
                val jsonStr = json.encodeToString(semesters)
                prefs.edit().putString(KEY_AVAILABLE_SEMESTERS_JSON, jsonStr).apply()
            } catch (e: Exception) {
                // Ignore serialization error
            }
        }
    }

    fun setSemesterStartDate(dateStr: String) {
        _semesterStartDateFlow.value = dateStr
        prefs.edit().putString(KEY_SEMESTER_START_DATE, dateStr).apply()
        val parsed = try { LocalDate.parse(dateStr) } catch (e: Exception) { LocalDate.of(2026, 3, 2) }
        val totalWeeks = _totalWeeksFlow.value
        _currentWeekFlow.value = AcademicTermManager.calculateCurrentWeek(LocalDate.now(), parsed, totalWeeks)
        _termStatusFlow.value = AcademicTermManager.getTermStatus(LocalDate.now(), parsed, totalWeeks)
        repositoryScope.launch {
            termManager.setStartDate(parsed)
        }
    }

    fun setTotalWeeks(weeks: Int) {
        val clamped = weeks.coerceIn(1, 40)
        _totalWeeksFlow.value = clamped
        prefs.edit().putInt(KEY_TOTAL_WEEKS, clamped).apply()
        val parsed = try { LocalDate.parse(_semesterStartDateFlow.value) } catch (e: Exception) { LocalDate.of(2026, 3, 2) }
        _currentWeekFlow.value = AcademicTermManager.calculateCurrentWeek(LocalDate.now(), parsed, clamped)
        _termStatusFlow.value = AcademicTermManager.getTermStatus(LocalDate.now(), parsed, clamped)
        repositoryScope.launch {
            termManager.setTotalWeeks(clamped)
        }
    }

    fun setTotalSectionsPerDay(count: Int) {
        val clamped = count.coerceIn(8, 16)
        _totalSectionsPerDayFlow.value = clamped
        prefs.edit().putInt(KEY_TOTAL_SECTIONS, clamped).apply()

        val currentList = _timeSectionsFlow.value
        val newList = if (clamped <= currentList.size) {
            currentList.take(clamped)
        } else {
            val extended = currentList.toMutableList()
            for (i in (currentList.size + 1)..clamped) {
                val defaultSlot = MockDataProvider.SINGLE_TIME_SLOTS[i]
                if (defaultSlot != null) {
                    extended.add(TimeSection(i, "第${i}节", defaultSlot.first, defaultSlot.second))
                } else {
                    val lastEnd = extended.lastOrNull()?.endTime ?: "21:10"
                    val parsedHour = lastEnd.substringBefore(":").toIntOrNull() ?: 21
                    val parsedMin = lastEnd.substringAfter(":").toIntOrNull() ?: 10
                    val nextStartMin = parsedMin + 10
                    val startH = parsedHour + nextStartMin / 60
                    val startM = nextStartMin % 60
                    val endTotalMin = startH * 60 + startM + _defaultCourseDurationFlow.value
                    val endH = (endTotalMin / 60) % 24
                    val endM = endTotalMin % 60
                    val startStr = "%02d:%02d".format(startH, startM)
                    val endStr = "%02d:%02d".format(endH, endM)
                    extended.add(TimeSection(i, "第${i}节", startStr, endStr))
                }
            }
            extended
        }
        _timeSectionsFlow.value = newList
        saveTimeSections(newList)
    }

    fun setDefaultCourseDuration(duration: Int) {
        val clamped = duration.coerceIn(30, 90)
        _defaultCourseDurationFlow.value = clamped
        prefs.edit().putInt(KEY_COURSE_DURATION, clamped).apply()
    }

    fun updateTimeSection(section: Int, startTime: String, endTime: String): Boolean {
        val startSec = com.snbc.eduhelper.model.parseTimeToSeconds(startTime)
        val endSec = com.snbc.eduhelper.model.parseTimeToSeconds(endTime)
        if (endSec <= startSec) {
            Log.w(TAG, "updateTimeSection 拒绝非法时段: $startTime - $endTime (结束早于或等于开始)")
            return false
        }
        val current = _timeSectionsFlow.value.toMutableList()
        val index = current.indexOfFirst { it.section == section }
        if (index != -1) {
            current[index] = current[index].copy(startTime = startTime.trim(), endTime = endTime.trim())
            _timeSectionsFlow.value = current
            saveTimeSections(current)
            return true
        }
        return false
    }

    fun resetTimeSectionsToDefault() {
        val totalSections = _totalSectionsPerDayFlow.value
        val defaultList = if (totalSections <= MockDataProvider.defaultTimeSections.size) {
            MockDataProvider.defaultTimeSections.take(totalSections)
        } else {
            MockDataProvider.defaultTimeSections
        }
        _timeSectionsFlow.value = defaultList
        saveTimeSections(defaultList)
    }

    private fun saveTimeSections(sections: List<TimeSection>) {
        repositoryScope.launch {
            try {
                val jsonStr = json.encodeToString(sections)
                prefs.edit().putString(KEY_TIME_SECTIONS_JSON, jsonStr).apply()
            } catch (e: Exception) {
                Log.e(TAG, "saveTimeSections 序列化异常", e)
            }
        }
    }

    fun calibrateCurrentWeek(targetWeek: Int) {
        try {
            val today = LocalDate.now()
            val dayOfWeekValue = today.dayOfWeek.value
            val thisWeekMonday = today.minusDays((dayOfWeekValue - 1).toLong())
            val newStartDate = thisWeekMonday.minusWeeks((targetWeek - 1).toLong())
            setSemesterStartDate(newStartDate.toString())
        } catch (e: Exception) {
            _currentWeekFlow.value = targetWeek.coerceIn(1, _totalWeeksFlow.value)
        }
    }

    private fun calculateCurrentWeek(startDateStr: String, totalWeeks: Int): Int {
        return try {
            val startDate = LocalDate.parse(startDateStr)
            AcademicTermManager.calculateCurrentWeek(LocalDate.now(), startDate, totalWeeks)
        } catch (e: Exception) {
            1
        }
    }

    suspend fun clearAllCourses() = withContext(Dispatchers.IO) {
        _coursesFlow.value = emptyList()
        courseDao.clearAllCourses()
        prefs.edit().remove(KEY_COURSES_JSON).commit()
    }

    suspend fun clearMockTodos() = withContext(Dispatchers.IO) {
        prefs.edit().putBoolean(KEY_MOCK_DISABLED, true).apply()
        val currentTodos = _todosFlow.value
        val realTodos = currentTodos.filterNot { MockDataProvider.isMockTodo(it) }
        _todosFlow.value = realTodos
        todoDao.clearMockTodos()
    }

    suspend fun clearAllTodos() = withContext(Dispatchers.IO) {
        prefs.edit().putBoolean(KEY_MOCK_DISABLED, true).apply()
        _todosFlow.value = emptyList()
        todoDao.clearAllTodos()
        prefs.edit().remove(KEY_TODOS_JSON).commit()
    }

    fun getSavedPassword(): String? = credentialStorage.getPassword()

    suspend fun switchSemester(semesterCode: String): Result<List<CourseItem>> = withContext(Dispatchers.IO) {
        val account = _accountFlow.value
        val savedPassword = getSavedPassword()
        val oldSemesterName = _semesterNameFlow.value
        val oldSemesterCode = _currentSemesterCodeFlow.value
        val displayName = formatSemesterDisplayName(semesterCode)
        setSemesterName(displayName)
        setSemesterCode(semesterCode)

        if (!account.isNullOrBlank() && !savedPassword.isNullOrBlank()) {
            val syncResult = loginAndSync(account, savedPassword)
            if (syncResult.isFailure) {
                // 失败回滚学期名称与代码，防止界面数据与课表错位
                setSemesterName(oldSemesterName)
                setSemesterCode(oldSemesterCode)
            }
            syncResult
        } else {
            Result.success(emptyList())
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        clearAllCourses()
        clearMockTodos()
        clearMockEvents()
        authRepository.clearSession()
        credentialStorage.clearPassword()

        prefs.edit()
            .remove(KEY_ACCOUNT)
            .remove(KEY_PASSWORD)
            .remove(KEY_LAST_SYNC_TIME)
            .remove(KEY_COURSES_JSON)
            .remove(KEY_STUDENT_PROFILE_JSON)
            .putBoolean(KEY_MOCK_DISABLED, true)
            .apply()

        _accountFlow.value = null
        _studentProfileFlow.value = null
        _lastSyncTimeFlow.value = 0L
    }

    fun updateCourseSchedule(courseId: String, newDayOfWeek: Int, newStartSection: Int) {
        val currentList = _coursesFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == courseId }
        if (index != -1) {
            val oldCourse = currentList[index]
            val updatedCourse = oldCourse.copy(
                dayOfWeek = newDayOfWeek.coerceIn(1, 7),
                startSection = newStartSection.coerceAtLeast(1),
                isCustomModified = true
            )
            currentList[index] = updatedCourse
            _coursesFlow.value = currentList
            repositoryScope.launch {
                courseDao.updateCourse(CourseEntity.fromCourseItem(updatedCourse))
            }
        }
    }

    fun setTodoAutoClearDuration(duration: TodoAutoClearDuration) {
        _todoAutoClearDurationFlow.value = duration
        prefs.edit().putString(KEY_TODO_AUTO_CLEAR_DURATION, duration.key).apply()
        cleanExpiredTodos()
    }

    fun cleanExpiredTodos() {
        val duration = _todoAutoClearDurationFlow.value
        if (duration == TodoAutoClearDuration.NEVER) return
        val now = System.currentTimeMillis()
        val currentTodos = _todosFlow.value
        val thresholdMs = when (duration) {
            TodoAutoClearDuration.IMMEDIATELY -> 0L
            TodoAutoClearDuration.ONE_DAY -> 1L * 24 * 60 * 60 * 1000
            TodoAutoClearDuration.THREE_DAYS -> 3L * 24 * 60 * 60 * 1000
            TodoAutoClearDuration.SEVEN_DAYS -> 7L * 24 * 60 * 60 * 1000
            TodoAutoClearDuration.THIRTY_DAYS -> 30L * 24 * 60 * 60 * 1000
            TodoAutoClearDuration.NEVER -> return
        }
        val expiredTodos = currentTodos.filter { todo ->
            if (!todo.isDone) return@filter false
            val completedAt = todo.completedAt ?: now
            (now - completedAt) >= thresholdMs
        }
        if (expiredTodos.isNotEmpty()) {
            val expiredIds = expiredTodos.map { it.id }.toSet()
            val remaining = currentTodos.filterNot { it.id in expiredIds }
            _todosFlow.value = remaining
            repositoryScope.launch {
                expiredIds.forEach { todoDao.deleteTodo(it) }
            }
        }
    }

    fun toggleTodo(todoId: String) {
        val currentList = _todosFlow.value
        val target = currentList.firstOrNull { it.id == todoId }
        if (target != null) {
            val isNowDone = !target.isDone
            val autoClear = _todoAutoClearDurationFlow.value
            if (isNowDone && autoClear == TodoAutoClearDuration.IMMEDIATELY) {
                deleteTodo(todoId)
                return
            }
            val updated = target.copy(
                isDone = isNowDone,
                completedAt = if (isNowDone) System.currentTimeMillis() else null
            )
            val newList = currentList.map { if (it.id == todoId) updated else it }
            _todosFlow.value = newList
            repositoryScope.launch {
                todoDao.updateTodo(updated)
            }
        }
    }

    fun addTodo(
        title: String,
        targetTime: String? = null,
        isBetweenClasses: Boolean = false,
        relatedCourseName: String? = null,
        dayOfWeek: Int = 1,
        dueDate: String? = null
    ): TodoItem? {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return null
        val currentList = _todosFlow.value
        val newTodo = TodoItem(
            id = UUID.randomUUID().toString(),
            title = trimmed,
            isDone = false,
            targetTime = targetTime?.trim()?.ifEmpty { null } ?: "今日待办",
            isBetweenClasses = isBetweenClasses,
            relatedCourseName = relatedCourseName?.trim()?.ifEmpty { null },
            dayOfWeek = dayOfWeek,
            dueDate = dueDate?.trim()?.ifEmpty { null }
        )
        val updated = currentList + newTodo
        _todosFlow.value = updated
        repositoryScope.launch {
            todoDao.insertTodo(newTodo)
        }
        return newTodo
    }

    fun updateTodo(todo: TodoItem) {
        val currentList = _todosFlow.value
        val updated = currentList.map {
            if (it.id == todo.id) todo else it
        }
        _todosFlow.value = updated
        repositoryScope.launch {
            todoDao.updateTodo(todo)
        }
    }

    fun deleteTodo(todoId: String) {
        val currentList = _todosFlow.value
        val updated = currentList.filter { it.id != todoId }
        _todosFlow.value = updated
        repositoryScope.launch {
            todoDao.deleteTodo(todoId)
        }
    }

    fun addQuickTodo(title: String) {
        addTodo(title = title)
    }

    fun addEvent(
        title: String,
        location: String = "",
        time: String,
        durationMinutes: Int = 60,
        eventType: EventType = EventType.MEETING,
        dayOfWeek: Int = 1,
        week: Int = 1,
        note: String? = null,
        date: String? = null
    ): ScheduleEvent? {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return null
        val currentList = _eventsFlow.value
        val newEvent = ScheduleEvent(
            id = UUID.randomUUID().toString(),
            title = trimmed,
            location = location.trim(),
            time = time.trim(),
            durationMinutes = durationMinutes,
            eventType = eventType,
            dayOfWeek = dayOfWeek,
            week = week,
            note = note?.trim()?.ifEmpty { null },
            date = date?.trim()?.ifEmpty { null }
        )
        val updated = currentList + newEvent
        _eventsFlow.value = updated
        saveEvents(updated)
        return newEvent
    }

    fun updateEvent(event: ScheduleEvent) {
        val currentList = _eventsFlow.value
        val updated = currentList.map {
            if (it.id == event.id) event else it
        }
        _eventsFlow.value = updated
        saveEvents(updated)
    }

    fun deleteEvent(eventId: String) {
        val currentList = _eventsFlow.value
        val updated = currentList.filter { it.id != eventId }
        _eventsFlow.value = updated
        saveEvents(updated)
    }

    suspend fun clearMockEvents() = withContext(Dispatchers.IO) {
        prefs.edit().putBoolean(KEY_MOCK_DISABLED, true).apply()
        val currentEvents = _eventsFlow.value
        val realEvents = currentEvents.filterNot { MockDataProvider.isMockEvent(it) }
        _eventsFlow.value = realEvents
        saveEvents(realEvents)
    }

    suspend fun clearAllEvents() = withContext(Dispatchers.IO) {
        _eventsFlow.value = emptyList()
        prefs.edit().remove(KEY_EVENTS_JSON).commit()
    }

    private fun saveEvents(events: List<ScheduleEvent>) {
        repositoryScope.launch {
            try {
                val eventsJson = json.encodeToString(events)
                prefs.edit().putString(KEY_EVENTS_JSON, eventsJson).apply()
            } catch (e: Exception) {
                // Ignore serialization errors
            }
        }
    }

    fun deduceSemesterStartDate(allDates: List<com.snbc.eduhelper.data.model.WeekDateItem>): String? {
        if (allDates.isEmpty()) return null

        // 优先寻找 zc == 1 且 xqid == 1 的周一
        val exactWeek1Monday = allDates.firstOrNull {
            (it.zc == "1" || it.zc.toIntOrNull() == 1) && (it.xqid == "1" || it.xqmc.contains("一")) && it.mxrq.isNotBlank()
        }
        if (exactWeek1Monday != null) {
            val parsed = try { LocalDate.parse(exactWeek1Monday.mxrq.trim()) } catch (e: Exception) { null }
            if (parsed != null) return parsed.toString()
        }

        // 否则遍历所有 date 项，根据 mxrq, zc, xqid 精准数学反推第 1 周周一
        for (item in allDates) {
            if (item.mxrq.isBlank()) continue
            val date = try { LocalDate.parse(item.mxrq.trim()) } catch (e: Exception) { null } ?: continue
            val zc = item.zc.toIntOrNull() ?: 1
            val xqid = when (item.xqid.trim()) {
                "1" -> 1
                "2" -> 2
                "3" -> 3
                "4" -> 4
                "5" -> 5
                "6" -> 6
                "0", "7" -> 7
                else -> when (item.xqmc.trim()) {
                    "一" -> 1
                    "二" -> 2
                    "三" -> 3
                    "四" -> 4
                    "五" -> 5
                    "六" -> 6
                    "日", "天" -> 7
                    else -> date.dayOfWeek.value
                }
            }
            val mondayOfThisWeek = date.minusDays((xqid - 1).toLong())
            val week1Monday = mondayOfThisWeek.minusWeeks((zc - 1).coerceAtLeast(0).toLong())
            return week1Monday.toString()
        }
        return null
    }

    fun deduceFallbackStartDate(): String {
        val today = LocalDate.now()
        val year = today.year
        val month = today.monthValue
        val targetDate = if (month in 2..7) {
            LocalDate.of(year, 3, 1)
        } else {
            LocalDate.of(year, 9, 1)
        }
        val dayOfWeek = targetDate.dayOfWeek.value
        val monday = targetDate.minusDays((dayOfWeek - 1).toLong())
        return monday.toString()
    }

    fun deduceTotalWeeks(
        teachingWeeksResponse: com.snbc.eduhelper.data.model.TeachingWeekResponse?,
        mobileCourses: List<com.snbc.eduhelper.data.model.MobileCourseItem>,
        allDates: List<com.snbc.eduhelper.data.model.WeekDateItem>,
        allTopInfo: List<CurriculumTopInfo> = emptyList()
    ): Int = Companion.deduceTotalWeeks(teachingWeeksResponse, mobileCourses, allDates, allTopInfo)

    fun deduceSemesterNameAndCode(
        mobileCourses: List<com.snbc.eduhelper.data.model.MobileCourseItem>,
        startDateStr: String?,
        topInfoSemesterId: String? = null
    ): Pair<String, String> = Companion.deduceSemesterNameAndCode(mobileCourses, startDateStr, topInfoSemesterId)

    fun generateSemesterOptions(currentName: String, currentCode: String): List<SemesterOption> {
        val list = mutableListOf<SemesterOption>()
        list.add(SemesterOption(text = currentName, value = currentCode, isSelected = true))

        val baseYear = currentCode.substringBefore("-").toIntOrNull() ?: LocalDate.now().year
        for (y in (baseYear - 2)..baseYear) {
            for (s in 1..2) {
                val code = "$y-${y + 1}-$s"
                val name = "$y-${y + 1}学年 第${if (s == 1) "一" else "二"}学期"
                if (code != currentCode) {
                    list.add(SemesterOption(text = name, value = code, isSelected = false))
                }
            }
        }
        return list.distinctBy { it.value }
    }

    fun autoAdjustTimeSectionsAndNodes(
        curriculumNodesStr: String,
        mobileCourses: List<com.snbc.eduhelper.data.model.MobileCourseItem>
    ) {
        val parsedNodes = curriculumNodesStr.toIntOrNull() ?: 12
        val maxCourseSection = mobileCourses.maxOfOrNull { c ->
            val (s, count) = parseStartAndCount(c.classTime, c.weekNoteDetail, c.coursesNote)
            s + count - 1
        } ?: 12
        val autoTotalSections = maxOf(parsedNodes, maxCourseSection, 12).coerceIn(8, 16)
        setTotalSectionsPerDay(autoTotalSections)

        val sectionTimeMap = mutableMapOf<Int, Pair<String, String>>()

        for (c in mobileCourses) {
            val sTime = c.startTime.trim()
            val eTime = c.endTIme.trim()
            if (sTime.isBlank() || eTime.isBlank() || !sTime.contains(":") || !eTime.contains(":")) continue

            val (startSec, count) = parseStartAndCount(c.classTime, c.weekNoteDetail, c.coursesNote)
            if (startSec < 1) continue

            val startMin = timeToMinutes(sTime)
            val endMin = timeToMinutes(eTime)
            if (endMin <= startMin) continue

            val totalInterval = endMin - startMin

            if (count == 2) {
                val singleLen = if (totalInterval in 80..130) (totalInterval - 10) / 2 else 45
                val sec1Start = startMin
                val sec1End = sec1Start + singleLen
                val sec2Start = sec1End + 10
                val sec2End = endMin

                sectionTimeMap.putIfAbsent(startSec, minutesToTime(sec1Start) to minutesToTime(sec1End))
                sectionTimeMap.putIfAbsent(startSec + 1, minutesToTime(sec2Start) to minutesToTime(sec2End))
            } else if (count == 1) {
                sectionTimeMap.putIfAbsent(startSec, sTime to eTime)
            } else if (count > 2) {
                val breakMin = 10
                val singleLen = (totalInterval - (count - 1) * breakMin) / count
                for (i in 0 until count) {
                    val secNum = startSec + i
                    val curStart = startMin + i * (singleLen + breakMin)
                    val curEnd = curStart + singleLen
                    sectionTimeMap.putIfAbsent(secNum, minutesToTime(curStart) to minutesToTime(curEnd))
                }
            }
        }

        val detectedDurations = sectionTimeMap.values.map { (s, e) ->
            timeToMinutes(e) - timeToMinutes(s)
        }.filter { it in 30..90 }

        if (detectedDurations.isNotEmpty()) {
            val avgDuration = (detectedDurations.average().toInt()).coerceIn(35, 60)
            setDefaultCourseDuration(avgDuration)
        }

        val defaultSlots = MockDataProvider.SINGLE_TIME_SLOTS
        val newTimeSections = (1..autoTotalSections).map { sec ->
            val realSlot = sectionTimeMap[sec]
            val defaultSlot = defaultSlots[sec]
            val (start, end) = when {
                realSlot != null -> realSlot
                defaultSlot != null -> defaultSlot
                else -> {
                    val prevSlot = sectionTimeMap[sec - 1] ?: defaultSlots[sec - 1]
                    val prevEndMin = if (prevSlot != null) timeToMinutes(prevSlot.second) else (20 * 60 + 20)
                    val curStartMin = prevEndMin + 10
                    val curEndMin = curStartMin + _defaultCourseDurationFlow.value
                    minutesToTime(curStartMin) to minutesToTime(curEndMin)
                }
            }
            TimeSection(
                section = sec,
                name = "第${sec}节",
                startTime = start,
                endTime = end
            )
        }

        _timeSectionsFlow.value = newTimeSections
        saveTimeSections(newTimeSections)
    }

    fun parseStartAndCount(classTime: String, weekNoteDetail: String, coursesNote: Int): Pair<Int, Int> {
        return Companion.parseStartAndCount(classTime, weekNoteDetail, coursesNote)
    }

    private fun timeToMinutes(timeStr: String): Int {
        return try {
            val parts = timeStr.trim().split(":")
            parts[0].toInt() * 60 + parts[1].toInt()
        } catch (e: Exception) {
            0
        }
    }

    private fun minutesToTime(totalMinutes: Int): String {
        val h = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        return "%02d:%02d".format(h, m)
    }

    fun formatSemesterDisplayName(rawCode: String): String {
        val trimmed = rawCode.trim()
        val regex = Regex("""^(\d{4}-\d{4})-(\d+)$""")
        val match = regex.find(trimmed)
        if (match != null) {
            val year = match.groupValues[1]
            val term = match.groupValues[2]
            val termName = when (term) {
                "1" -> "第一学期"
                "2" -> "第二学期"
                "3" -> "第三学期"
                else -> "第${term}学期"
            }
            return "${year}学年 $termName"
        }
        return trimmed
    }

    companion object {
        private const val KEY_THEME_MODE = "key_theme_mode"
        private const val KEY_DYNAMIC_COLOR = "key_dynamic_color"
        private const val TAG = "ScheduleRepository"
        private const val KEY_SHOW_NON_CURRENT_WEEK_COURSES = "key_show_non_current_week_courses"
        private const val KEY_HAS_CUSTOM_BACKGROUND = "key_has_custom_background"
        private const val KEY_BACKGROUND_DIM_ALPHA = "key_background_dim_alpha"
        private const val KEY_BACKGROUND_BLUR_RADIUS = "key_background_blur_radius"
        private const val KEY_SEMESTER_NAME = "key_semester_name"
        private const val KEY_CURRENT_SEMESTER_CODE = "key_current_semester_code"
        private const val KEY_AVAILABLE_SEMESTERS_JSON = "key_available_semesters_json"
        private const val KEY_SEMESTER_START_DATE = "key_semester_start_date"
        private const val KEY_TOTAL_WEEKS = "key_total_weeks"
        private const val KEY_TOTAL_SECTIONS = "key_total_sections"
        private const val KEY_COURSE_DURATION = "key_course_duration"
        private const val KEY_TIME_SECTIONS_JSON = "key_time_sections_json"
        private const val KEY_ACCOUNT = "key_account"
        private const val KEY_PASSWORD = "key_password"
        private const val KEY_STUDENT_PROFILE_JSON = "key_student_profile_json"
        private const val KEY_LAST_SYNC_TIME = "key_last_sync_time"
        private const val KEY_COURSES_JSON = "key_courses_json"
        private const val KEY_TODOS_JSON = "key_todos_json"
        private const val KEY_EVENTS_JSON = "key_events_json"
        private const val KEY_MOCK_DISABLED = "key_mock_disabled"
        private const val KEY_TODO_AUTO_CLEAR_DURATION = "key_todo_auto_clear_duration"

        @Volatile
        private var instance: ScheduleRepository? = null

        private const val DEFAULT_SEMESTER_CODE = "2026-2027-1"

        fun init(context: Context): ScheduleRepository {
            return instance ?: synchronized(this) {
                instance ?: ScheduleRepository(context.applicationContext).also { instance = it }
            }
        }

        fun getInstance(): ScheduleRepository {
            return instance ?: error("ScheduleRepository is not initialized. Call init(context) first.")
        }

        fun deduceStartDateFromTopInfo(allTopInfo: List<CurriculumTopInfo>): String? {
            for (info in allTopInfo) {
                val todayStr = info.today.trim()
                val weekNum = info.week.trim().toIntOrNull() ?: continue
                if (todayStr.isBlank() || weekNum < 1) continue
                val todayDate = try { LocalDate.parse(todayStr) } catch (_: Exception) { null } ?: continue
                val dayOfWeek = todayDate.dayOfWeek.value
                val mondayOfThisWeek = todayDate.minusDays((dayOfWeek - 1).toLong())
                val week1Monday = mondayOfThisWeek.minusWeeks((weekNum - 1).toLong())
                return week1Monday.toString()
            }
            return null
        }

        fun deduceTotalWeeks(
            teachingWeeksResponse: com.snbc.eduhelper.data.model.TeachingWeekResponse?,
            mobileCourses: List<com.snbc.eduhelper.data.model.MobileCourseItem>,
            allDates: List<com.snbc.eduhelper.data.model.WeekDateItem>,
            allTopInfo: List<CurriculumTopInfo> = emptyList()
        ): Int {
            val fromApi = teachingWeeksResponse?.data?.mapNotNull { it.week.toIntOrNull() }?.maxOrNull()
            val fromCourses = mobileCourses.flatMap { it.parseActiveWeeks() }.maxOrNull()
            val fromDates = allDates.mapNotNull { it.zc.toIntOrNull() }.maxOrNull()
            val fromTopInfo = allTopInfo.mapNotNull { it.maxWeek.trim().toIntOrNull() }.maxOrNull()

            val candidates = listOfNotNull(fromApi, fromCourses, fromDates, fromTopInfo).filter { it > 0 }
            return (candidates.maxOrNull() ?: 20).coerceIn(1, 40)
        }

        /**
         * 解析 classTime（如 "10102"、"101020304"、"0304"）或 weekNoteDetail（如 "101,102,103,104"）为 (起始节次, 连续节数)
         */
        fun parseStartAndCount(classTime: String, weekNoteDetail: String, coursesNote: Int): Pair<Int, Int> {
            val startSection = 1
            val sectionCount = coursesNote.coerceAtLeast(1)
            val trimmedTime = classTime.trim()

            if (trimmedTime.length >= 5 && (trimmedTime.length - 1) % 2 == 0) {
                val sections = trimmedTime.substring(1)
                    .chunked(2)
                    .mapNotNull { it.toIntOrNull() }
                    .filter { it in 1..20 }
                if (sections.isNotEmpty()) {
                    val sSec = sections.first()
                    val eSec = sections.last()
                    if (eSec >= sSec) {
                        return Pair(sSec, eSec - sSec + 1)
                    }
                }
            } else if (trimmedTime.length == 4) {
                val sSec = trimmedTime.substring(0, 2).toIntOrNull()
                val eSec = trimmedTime.substring(2, 4).toIntOrNull()
                if (sSec != null && eSec != null && eSec >= sSec) {
                    return Pair(sSec, eSec - sSec + 1)
                }
            }

            if (weekNoteDetail.isNotBlank()) {
                val nodes = weekNoteDetail.split(",").mapNotNull {
                    val raw = it.trim()
                    if (raw.length >= 3) raw.substring(1).toIntOrNull()
                    else raw.toIntOrNull()
                }.sorted()
                if (nodes.isNotEmpty()) {
                    return Pair(nodes.first(), (nodes.last() - nodes.first() + 1).coerceAtLeast(1))
                }
            }

            return Pair(startSection, sectionCount)
        }

        /**
         * 学期名称与代码由全部课程共同裁决, 不能只取第一条可解析的 jx0404id:
         * 接口返回的课程顺序与子集并不稳定 (week=all 失败时会退化成仅本周课表),
         * 沿用旧学期教学任务 ID 的课程 (如重修) 一旦排到首位, 单条取样就会把学期误判为上学期。
         *
         * - 若服务端 topInfo 已明确下发 semesterId (如 "2026-2027-1"), 直接采用
         * - 课程 ID 全部一致: 直接采用
         * - 课程 ID 存在分歧: 优先取与开学日期所属学期一致者, 否则取票数最多者
         * - 无任何课程 ID 可解析: 按开学日期所属学年学期推导
         */
        fun deduceSemesterNameAndCode(
            mobileCourses: List<com.snbc.eduhelper.data.model.MobileCourseItem>,
            startDateStr: String?,
            topInfoSemesterId: String? = null
        ): Pair<String, String> {
            val normalizedTopSem = topInfoSemesterId?.trim()?.takeIf {
                Regex("""^\d{4}-\d{4}-\d+$""").matches(it)
            }
            if (normalizedTopSem != null) {
                return semesterDisplayName(normalizedTopSem) to normalizedTopSem
            }

            val semesterVotes = mobileCourses.mapNotNull { parseSemesterCode(it.jx0404id) }
            val semesterOfStartDate = startDateStr?.let { deduceSemesterCodeFromStartDate(it) }

            val electedCode = when {
                semesterVotes.isEmpty() -> semesterOfStartDate ?: DEFAULT_SEMESTER_CODE
                semesterVotes.any { it != semesterVotes.first() } ->
                    resolveSplitVotes(semesterVotes, semesterOfStartDate)
                else -> semesterVotes.first()
            }
            return semesterDisplayName(electedCode) to electedCode
        }

        /** 从排课计划 ID 前 9 位解析学期代码: 202620271000730 -> 2026-2027-1 */
        private fun parseSemesterCode(rawId: String): String? {
            val id = rawId.trim()
            if (id.length < 9 || !id.take(8).all { it.isDigit() }) return null
            return "${id.substring(0, 4)}-${id.substring(4, 8)}-${id.substring(8, 9)}"
        }

        /** 按开学日期归属学年学期: 8~12 月及 1 月开学为第一学期, 2~7 月开学为第二学期 */
        private fun deduceSemesterCodeFromStartDate(startDateStr: String): String? {
            return try {
                val date = LocalDate.parse(startDateStr)
                if (date.monthValue >= 8 || date.monthValue == 1) {
                    "${date.year}-${date.year + 1}-1"
                } else {
                    "${date.year - 1}-${date.year}-2"
                }
            } catch (e: Exception) {
                null
            }
        }

        /**
         * 课程 ID 之间存在分歧时的裁决: 优先取与开学日期所属学期一致者, 否则取票数最多者。
         * 票数相同时保留先出现者, 与旧的"取首条"取向一致。
         */
        private fun resolveSplitVotes(semesterVotes: List<String>, semesterOfStartDate: String?): String {
            if (semesterOfStartDate != null && semesterOfStartDate in semesterVotes) return semesterOfStartDate
            val votesByCode = semesterVotes.groupingBy { it }.eachCount()
            return semesterVotes.maxBy { votesByCode[it] ?: 0 }
        }

        /** 2026-2027-1 -> 2026-2027学年 第一学期 */
        private fun semesterDisplayName(code: String): String {
            val termText = when (val term = code.substringAfterLast('-')) {
                "1" -> "第一学期"
                "2" -> "第二学期"
                "3" -> "第三学期"
                else -> "第${term}学期"
            }
            return "${code.substringBeforeLast('-')}学年 $termText"
        }
    }
}
