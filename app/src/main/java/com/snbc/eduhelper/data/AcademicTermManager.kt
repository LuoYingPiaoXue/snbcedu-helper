package com.snbc.eduhelper.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

sealed interface TermStatus {
    data class BeforeTerm(val daysLeft: Int) : TermStatus
    data class InTerm(val currentWeek: Int) : TermStatus
    data class InFinalWeek(val currentWeek: Int) : TermStatus
    data class AfterTerm(val daysPassed: Int) : TermStatus
}

private val Context.academicDataStore: DataStore<Preferences> by preferencesDataStore(name = "academic_term_prefs")

class AcademicTermManager private constructor(context: Context) {

    private val dataStore = context.applicationContext.academicDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val startDateMillisFlow: Flow<Long> = dataStore.data.map { preferences ->
        preferences[KEY_START_DATE_MILLIS] ?: DEFAULT_START_DATE_MILLIS
    }

    val startDateFlow: Flow<LocalDate> = startDateMillisFlow.map { millis ->
        millisToLocalDate(millis)
    }

    val totalWeeksFlow: Flow<Int> = dataStore.data.map { preferences ->
        preferences[KEY_TOTAL_WEEKS] ?: DEFAULT_TOTAL_WEEKS
    }

    // 跨天/跨周时 DataStore 不会有任何写入, 学期状态必须由时间本身驱动重算;
    // Doze 下协程 delay 可能被推迟, 由 App 回前台时的 refreshTermState() 兜底
    private val dateTickerFlow: Flow<LocalDate> = flow {
        while (true) {
            emit(LocalDate.now())
            delay(DATE_TICK_INTERVAL_MILLIS)
        }
    }

    val termStatusFlow: Flow<TermStatus> = combine(
        dateTickerFlow,
        startDateFlow,
        totalWeeksFlow
    ) { today, startDate, totalWeeks ->
        getTermStatus(today = today, startDate = startDate, totalWeeks = totalWeeks)
    }

    private val _currentTermStatus = MutableStateFlow<TermStatus>(
        getTermStatus(
            today = LocalDate.now(),
            startDate = millisToLocalDate(DEFAULT_START_DATE_MILLIS),
            totalWeeks = DEFAULT_TOTAL_WEEKS
        )
    )
    val currentTermStatus: StateFlow<TermStatus> = _currentTermStatus.asStateFlow()

    init {
        scope.launch {
            termStatusFlow.collect { status ->
                _currentTermStatus.value = status
            }
        }
    }

    suspend fun setStartDate(startDate: LocalDate) {
        val millis = localDateToMillis(startDate)
        setStartDateMillis(millis)
    }

    suspend fun setStartDateMillis(millis: Long) {
        dataStore.edit { preferences ->
            preferences[KEY_START_DATE_MILLIS] = millis
        }
    }

    suspend fun setTotalWeeks(totalWeeks: Int) {
        val clamped = totalWeeks.coerceIn(1, 40)
        dataStore.edit { preferences ->
            preferences[KEY_TOTAL_WEEKS] = clamped
        }
    }

    suspend fun setSemesterStartDateStr(dateStr: String) {
        try {
            val date = LocalDate.parse(dateStr)
            setStartDate(date)
        } catch (e: Exception) {
            // Ignore parse errors
        }
    }

    companion object {
        val KEY_START_DATE_MILLIS = longPreferencesKey("start_date_millis")
        val KEY_TOTAL_WEEKS = intPreferencesKey("total_weeks")

        const val DEFAULT_TOTAL_WEEKS: Int = 20

        private const val DATE_TICK_INTERVAL_MILLIS = 60_000L

        // Default: 2026-09-01 (Fall semester 2026)
        val DEFAULT_START_DATE: LocalDate = LocalDate.of(2026, 9, 1)
        val DEFAULT_START_DATE_MILLIS: Long = localDateToMillis(DEFAULT_START_DATE)

        @Volatile
        private var instance: AcademicTermManager? = null

        fun init(context: Context): AcademicTermManager {
            return instance ?: synchronized(this) {
                instance ?: AcademicTermManager(context.applicationContext).also { instance = it }
            }
        }

        fun getInstance(): AcademicTermManager {
            return instance ?: error("AcademicTermManager is not initialized. Call init(context) first.")
        }

        fun localDateToMillis(date: LocalDate): Long {
            return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }

        fun millisToLocalDate(millis: Long): LocalDate {
            return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        }

        fun normalizeToMonday(d: LocalDate): LocalDate =
            d.minusDays((d.dayOfWeek.value - 1).toLong())

        fun getTermStatus(today: LocalDate, startDate: LocalDate, totalWeeks: Int = 20): TermStatus {
            val normToday = normalizeToMonday(today)
            val normStart = normalizeToMonday(startDate)
            return if (normToday.isBefore(normStart)) {
                val daysLeft = ChronoUnit.DAYS.between(today, startDate).toInt().coerceAtLeast(1)
                TermStatus.BeforeTerm(daysLeft = daysLeft)
            } else {
                val daysSinceStart = ChronoUnit.DAYS.between(normStart, normToday)
                val currentWeek = (daysSinceStart / 7 + 1).toInt()
                when {
                    currentWeek < totalWeeks -> TermStatus.InTerm(currentWeek = currentWeek.coerceAtLeast(1))
                    currentWeek == totalWeeks -> TermStatus.InFinalWeek(currentWeek = currentWeek)
                    else -> {
                        val termEndDate = normStart.plusWeeks(totalWeeks.toLong())
                        val daysPassed = ChronoUnit.DAYS.between(termEndDate, today).toInt() + 1
                        TermStatus.AfterTerm(daysPassed = daysPassed.coerceAtLeast(1))
                    }
                }
            }
        }

        fun calculateCurrentWeek(today: LocalDate, startDate: LocalDate, totalWeeks: Int = 20): Int {
            val normToday = normalizeToMonday(today)
            val normStart = normalizeToMonday(startDate)
            if (normToday.isBefore(normStart)) return 1
            val days = ChronoUnit.DAYS.between(normStart, normToday)
            return (days / 7 + 1).toInt().coerceIn(1, totalWeeks)
        }
    }
}
