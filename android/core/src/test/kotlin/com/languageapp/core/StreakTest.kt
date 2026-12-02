package com.languageapp.core

import com.languageapp.core.review.Streak
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakTest {
    private val today = 100L

    @Test fun `기록이 없으면 0일`() = assertEquals(0, Streak.compute(emptyList(), today))

    @Test fun `오늘까지 3일 연속`() = assertEquals(3, Streak.compute(listOf(98L, 99L, 100L), today))

    @Test fun `오늘 아직 안 했어도 어제까지 이어지면 유지`() = assertEquals(2, Streak.compute(listOf(98L, 99L), today))

    @Test fun `하루 빠지면 끊겨요`() = assertEquals(1, Streak.compute(listOf(97L, 98L, 100L), today))
}
