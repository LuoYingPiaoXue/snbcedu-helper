package com.snbc.eduhelper

import com.snbc.eduhelper.data.AcademicTermManager
import com.snbc.eduhelper.data.TermStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AcademicTermManagerTest {

    private val startDate = LocalDate.of(2026, 9, 7) // Monday
    private val totalWeeks = 20

    @Test
    fun testBeforeTermDaysLeftCalculation() {
        // 14 days before start date
        val today14DaysBefore = LocalDate.of(2026, 8, 24)
        val status14 = AcademicTermManager.getTermStatus(today14DaysBefore, startDate, totalWeeks)
        assertTrue(status14 is TermStatus.BeforeTerm)
        assertEquals(14, (status14 as TermStatus.BeforeTerm).daysLeft)

        // 1 day before start date (Sunday before Monday)
        val today1DayBefore = LocalDate.of(2026, 9, 6)
        val status1 = AcademicTermManager.getTermStatus(today1DayBefore, startDate, totalWeeks)
        assertTrue(status1 is TermStatus.BeforeTerm)
        assertEquals(1, (status1 as TermStatus.BeforeTerm).daysLeft)

        // Before term calculateCurrentWeek should be 1
        assertEquals(1, AcademicTermManager.calculateCurrentWeek(today14DaysBefore, startDate, totalWeeks))
        assertEquals(1, AcademicTermManager.calculateCurrentWeek(today1DayBefore, startDate, totalWeeks))
    }

    @Test
    fun testInTermWeekCalculation() {
        // Day 1 (Monday of Week 1)
        val day1 = startDate
        val statusDay1 = AcademicTermManager.getTermStatus(day1, startDate, totalWeeks)
        assertTrue(statusDay1 is TermStatus.InTerm)
        assertEquals(1, (statusDay1 as TermStatus.InTerm).currentWeek)
        assertEquals(1, AcademicTermManager.calculateCurrentWeek(day1, startDate, totalWeeks))

        // Sunday of Week 1 (Day 7)
        val sundayWeek1 = LocalDate.of(2026, 9, 13)
        val statusSunday1 = AcademicTermManager.getTermStatus(sundayWeek1, startDate, totalWeeks)
        assertTrue(statusSunday1 is TermStatus.InTerm)
        assertEquals(1, (statusSunday1 as TermStatus.InTerm).currentWeek)

        // Monday of Week 2 (Day 8)
        val mondayWeek2 = LocalDate.of(2026, 9, 14)
        val statusMonday2 = AcademicTermManager.getTermStatus(mondayWeek2, startDate, totalWeeks)
        assertTrue(statusMonday2 is TermStatus.InTerm)
        assertEquals(2, (statusMonday2 as TermStatus.InTerm).currentWeek)

        // Monday of Week 19
        val mondayWeek19 = startDate.plusWeeks(18)
        val statusWeek19 = AcademicTermManager.getTermStatus(mondayWeek19, startDate, totalWeeks)
        assertTrue(statusWeek19 is TermStatus.InTerm)
        assertEquals(19, (statusWeek19 as TermStatus.InTerm).currentWeek)
    }

    @Test
    fun testInFinalWeekCalculation() {
        // Monday of Week 20 (Final Week Start)
        val mondayWeek20 = startDate.plusWeeks(19)
        val statusWeek20 = AcademicTermManager.getTermStatus(mondayWeek20, startDate, totalWeeks)
        assertTrue(statusWeek20 is TermStatus.InFinalWeek)
        assertEquals(20, (statusWeek20 as TermStatus.InFinalWeek).currentWeek)
        assertEquals(20, AcademicTermManager.calculateCurrentWeek(mondayWeek20, startDate, totalWeeks))

        // Sunday of Week 20 (last day of semester)
        val sundayWeek20 = startDate.plusWeeks(20).minusDays(1)
        val statusSunday20 = AcademicTermManager.getTermStatus(sundayWeek20, startDate, totalWeeks)
        assertTrue(statusSunday20 is TermStatus.InFinalWeek)
        assertEquals(20, (statusSunday20 as TermStatus.InFinalWeek).currentWeek)
        assertEquals(20, AcademicTermManager.calculateCurrentWeek(sundayWeek20, startDate, totalWeeks))
    }

    @Test
    fun testAfterTermDaysPassedCalculation() {
        // Monday after Week 20 ends (Day 1 of vacation / after term)
        val mondayAfterWeek20 = startDate.plusWeeks(20)
        val statusAfter1 = AcademicTermManager.getTermStatus(mondayAfterWeek20, startDate, totalWeeks)
        assertTrue(statusAfter1 is TermStatus.AfterTerm)
        assertEquals(1, (statusAfter1 as TermStatus.AfterTerm).daysPassed)

        // 10 days after term ends
        val tenDaysAfter = mondayAfterWeek20.plusDays(9)
        val statusAfter10 = AcademicTermManager.getTermStatus(tenDaysAfter, startDate, totalWeeks)
        assertTrue(statusAfter10 is TermStatus.AfterTerm)
        assertEquals(10, (statusAfter10 as TermStatus.AfterTerm).daysPassed)
    }

    @Test
    fun testDateMillisRoundtripConversion() {
        val testDate = LocalDate.of(2026, 9, 1)
        val millis = AcademicTermManager.localDateToMillis(testDate)
        val convertedDate = AcademicTermManager.millisToLocalDate(millis)
        assertEquals(testDate, convertedDate)
    }
}
