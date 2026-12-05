package com.languageapp.core

import com.languageapp.core.model.QuizItem
import com.languageapp.core.model.QuizType
import com.languageapp.core.review.DailyQuizBuilder
import com.languageapp.core.review.ReviewState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyQuizBuilderTest {
    private val today = 20_000L

    private fun item(id: String, weakness: String? = null, lesson: String? = null) = QuizItem(
        id = id, type = QuizType.CHOICE, prompt = "p", choices = listOf("a", "b"), answer = "a",
        weaknessId = weakness, lessonId = lesson,
    )

    @Test
    fun `복습할 문제가 먼저, 많이 틀린 순서로 나와요`() {
        val items = listOf(item("a"), item("b"), item("c"), item("new1"))
        val states = mapOf(
            "a" to ReviewState("a", box = 2, dueEpochDay = today, wrongCount = 0),
            "b" to ReviewState("b", box = 1, dueEpochDay = today - 2, wrongCount = 3),
            "c" to ReviewState("c", box = 3, dueEpochDay = today + 5), // 아직 날짜가 안 됨
        )
        val quiz = DailyQuizBuilder.build(items, states, today)
        assertEquals(listOf("b", "a", "new1"), quiz.map { it.id })
    }

    @Test
    fun `하루 문제 수와 새 문제 상한을 지켜요`() {
        val items = (1..30).map { item("n$it") }
        val quiz = DailyQuizBuilder.build(items, emptyMap(), today, DailyQuizBuilder.Config(size = 10, maxNew = 7))
        assertEquals(7, quiz.size)
    }

    @Test
    fun `복습이 많으면 10문제를 복습으로만 채워요`() {
        val items = (1..15).map { item("r$it") } + item("new")
        val states = (1..15).associate { "r$it" to ReviewState("r$it", box = 1, dueEpochDay = today) }
        val quiz = DailyQuizBuilder.build(items, states, today)
        assertEquals(10, quiz.size)
        assertTrue(quiz.none { it.id == "new" })
    }

    @Test
    fun `일본어 레슨 문제는 레슨 순서대로 나와요`() {
        val items = listOf(item("x2", lesson = "L2"), item("x1", lesson = "L1"), item("x3", lesson = "L3"))
        val quiz = DailyQuizBuilder.build(
            items, emptyMap(), today, lessonOrder = mapOf("L1" to 1, "L2" to 2, "L3" to 3),
        )
        assertEquals(listOf("x1", "x2", "x3"), quiz.map { it.id })
    }

    @Test
    fun `같은 날에는 항상 같은 문제가 골라져요`() {
        val items = (1..20).map { item("w$it", weakness = "k${it % 4}") }
        val a = DailyQuizBuilder.build(items, emptyMap(), today)
        val b = DailyQuizBuilder.build(items, emptyMap(), today)
        assertEquals(a, b)
    }

    @Test
    fun `계속 틀리는 약점의 새 문제가 더 자주 뽑혀요`() {
        // 약점 hard의 기존 문제를 많이 틀렸고, easy는 한 번도 안 틀림
        val answered = listOf(item("h0", weakness = "hard"), item("e0", weakness = "easy"))
        val fresh = (1..20).map { item("h$it", weakness = "hard") } + (1..20).map { item("e$it", weakness = "easy") }
        val states = mapOf(
            "h0" to ReviewState("h0", box = 1, dueEpochDay = today + 1, wrongCount = 9),
            "e0" to ReviewState("e0", box = 3, dueEpochDay = today + 1, wrongCount = 0),
        )
        var hard = 0
        var easy = 0
        for (day in 0 until 200) {
            val quiz = DailyQuizBuilder.build(answered + fresh, states, today + day)
            hard += quiz.count { it.weaknessId == "hard" }
            easy += quiz.count { it.weaknessId == "easy" }
        }
        assertTrue("hard=$hard, easy=$easy", hard > easy * 2)
    }

    @Test
    fun `집중 연습은 복습할 문제, 새 문제, 나머지 순서로 채워요`() {
        val items = listOf(item("later"), item("new2"), item("due"), item("new1"), item("later2"))
        val states = mapOf(
            "due" to ReviewState("due", box = 1, dueEpochDay = today - 1),
            "later" to ReviewState("later", box = 3, dueEpochDay = today + 4, wrongCount = 0),
            "later2" to ReviewState("later2", box = 2, dueEpochDay = today + 2, wrongCount = 2),
        )
        val quiz = DailyQuizBuilder.buildFocused(items, states, today)
        assertEquals(listOf("due", "new1", "new2", "later2", "later"), quiz.map { it.id })
    }

    @Test
    fun `집중 연습도 정해진 개수까지만 나와요`() {
        val items = (1..15).map { item("q%02d".format(it)) }
        assertEquals(10, DailyQuizBuilder.buildFocused(items, emptyMap(), today).size)
    }
}
