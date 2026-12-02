package com.languageapp.core

import com.languageapp.core.model.Language
import com.languageapp.core.model.Reminder
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class ReminderTest {
    // 2026-12-02는 수요일
    private val wedMorning = LocalDateTime.of(2026, 12, 2, 7, 0)

    private fun reminder(h: Int, m: Int, days: Set<Int> = emptySet()) =
        Reminder(id = 1, hour = h, minute = m, days = days, language = Language.EN)

    @Test fun `오늘 시각이 아직 안 지났으면 오늘`() =
        assertEquals(LocalDateTime.of(2026, 12, 2, 8, 0), reminder(8, 0).nextTrigger(wedMorning))

    @Test fun `오늘 시각이 지났으면 내일`() =
        assertEquals(LocalDateTime.of(2026, 12, 3, 6, 30), reminder(6, 30).nextTrigger(wedMorning))

    @Test fun `정각과 같은 시각이면 다음 번으로`() =
        assertEquals(LocalDateTime.of(2026, 12, 3, 7, 0), reminder(7, 0).nextTrigger(wedMorning))

    @Test fun `주말 알람은 토요일로 넘어가요`() =
        assertEquals(LocalDateTime.of(2026, 12, 5, 9, 0), reminder(9, 0, setOf(6, 7)).nextTrigger(wedMorning))

    @Test fun `수요일만 울리는 알람이 이미 지났으면 다음 주 수요일`() =
        assertEquals(LocalDateTime.of(2026, 12, 9, 6, 0), reminder(6, 0, setOf(3)).nextTrigger(wedMorning))

    @Test fun `요일 이름`() {
        assertEquals("평일", reminder(8, 0, setOf(1, 2, 3, 4, 5)).daysLabel())
        assertEquals("매일", reminder(8, 0).daysLabel())
        assertEquals("월 수 금", reminder(8, 0, setOf(5, 1, 3)).daysLabel())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `잘못된 시각은 거부해요`() { reminder(24, 0) }
}
