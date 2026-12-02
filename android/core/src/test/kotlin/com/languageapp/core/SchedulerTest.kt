package com.languageapp.core

import com.languageapp.core.review.ReviewState
import com.languageapp.core.review.Scheduler
import org.junit.Assert.assertEquals
import org.junit.Test

class SchedulerTest {
    private val today = 20_000L

    @Test
    fun `새 문제를 맞히면 box 1, 하루 뒤 복습`() {
        val s = Scheduler.answer(ReviewState("q1"), correct = true, todayEpochDay = today)
        assertEquals(1, s.box)
        assertEquals(today + 1, s.dueEpochDay)
        assertEquals(1, s.correctCount)
    }

    @Test
    fun `연속으로 맞히면 간격이 1, 3, 7일로 늘어나요`() {
        var s = ReviewState("q1")
        val gaps = mutableListOf<Long>()
        var day = today
        repeat(3) {
            s = Scheduler.answer(s, correct = true, todayEpochDay = day)
            gaps += s.dueEpochDay - day
            day = s.dueEpochDay
        }
        assertEquals(listOf(1L, 3L, 7L), gaps)
    }

    @Test
    fun `틀리면 box 1로 내려가고 하루 뒤 다시 나와요`() {
        val strong = ReviewState("q1", box = 5, dueEpochDay = today)
        val s = Scheduler.answer(strong, correct = false, todayEpochDay = today)
        assertEquals(1, s.box)
        assertEquals(today + 1, s.dueEpochDay)
        assertEquals(1, s.wrongCount)
    }

    @Test
    fun `box는 최대값을 넘지 않아요`() {
        val top = ReviewState("q1", box = ReviewState.MAX_BOX)
        val s = Scheduler.answer(top, correct = true, todayEpochDay = today)
        assertEquals(ReviewState.MAX_BOX, s.box)
        assertEquals(today + 60, s.dueEpochDay)
    }
}
