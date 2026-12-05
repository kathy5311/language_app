package com.languageapp.core.review

import com.languageapp.core.model.QuizItem
import kotlin.random.Random

/**
 * 오늘의 퀴즈(기본 10문제)를 고르는 규칙이에요.
 *
 * 1. 복습할 날이 된 문제를 먼저 넣어요. 많이 틀린 문제, 오래 밀린 문제가 앞에 와요.
 * 2. 남는 자리는 새 문제로 채워요.
 *    - 약점(weaknessId)이 있는 문제는 그 약점을 계속 틀릴수록 더 잘 뽑혀요.
 *    - 레슨(lessonId)이 있는 문제는 레슨 순서를 지켜요.
 * 3. 같은 날에는 같은 결과가 나오도록 날짜를 난수 시드로 써요.
 */
object DailyQuizBuilder {

    data class Config(
        val size: Int = 10,
        /** 하루에 새로 배우는 문제의 최대 개수 */
        val maxNew: Int = 7,
    )

    fun build(
        items: List<QuizItem>,
        states: Map<String, ReviewState>,
        todayEpochDay: Long,
        config: Config = Config(),
        lessonOrder: Map<String, Int> = emptyMap(),
    ): List<QuizItem> {
        val stateOf = { item: QuizItem -> states[item.id] ?: ReviewState(item.id) }

        val due = items
            .filter { val s = stateOf(it); !s.isNew && s.dueEpochDay <= todayEpochDay }
            .sortedWith(
                compareByDescending<QuizItem> { stateOf(it).wrongCount }
                    .thenBy { stateOf(it).dueEpochDay }
                    .thenBy { it.id },
            )
            .take(config.size)

        val newSlots = (config.size - due.size).coerceAtMost(config.maxNew).coerceAtLeast(0)
        val newItems = pickNew(
            candidates = items.filter { stateOf(it).isNew },
            count = newSlots,
            weaknessWeight = weaknessWeights(items, states),
            lessonOrder = lessonOrder,
            random = Random(todayEpochDay),
        )
        return due + newItems
    }

    /**
     * 집중 연습: 약점 하나나 레슨 하나의 문제만 골라 풀 때 써요.
     * 복습할 날이 된 문제 → 아직 안 푼 문제(id 순) → 날짜가 안 된 문제(많이 틀린 순) 순서로 채워요.
     * 오늘의 퀴즈와 달리 날짜가 안 된 문제도 넣어서, 버튼을 누르면 언제나 풀 문제가 있어요.
     */
    fun buildFocused(
        items: List<QuizItem>,
        states: Map<String, ReviewState>,
        todayEpochDay: Long,
        size: Int = Config().size,
    ): List<QuizItem> {
        val stateOf = { item: QuizItem -> states[item.id] ?: ReviewState(item.id) }
        val (fresh, seen) = items.distinctBy { it.id }.partition { stateOf(it).isNew }
        val (due, later) = seen.partition { stateOf(it).dueEpochDay <= todayEpochDay }
        val byWrong = compareByDescending<QuizItem> { stateOf(it).wrongCount }.thenBy { stateOf(it).dueEpochDay }.thenBy { it.id }
        return (due.sortedWith(byWrong) + fresh.sortedBy { it.id } + later.sortedWith(byWrong)).take(size)
    }

    /**
     * 약점별 가중치: 그 약점에 속한 문제들을 틀린 횟수가 많을수록 커져요. (최소 1)
     */
    fun weaknessWeights(items: List<QuizItem>, states: Map<String, ReviewState>): Map<String, Int> =
        items.filter { it.weaknessId != null }
            .groupBy { it.weaknessId!! }
            .mapValues { (_, group) -> 1 + group.sumOf { states[it.id]?.wrongCount ?: 0 } }

    private fun pickNew(
        candidates: List<QuizItem>,
        count: Int,
        weaknessWeight: Map<String, Int>,
        lessonOrder: Map<String, Int>,
        random: Random,
    ): List<QuizItem> {
        if (count <= 0 || candidates.isEmpty()) return emptyList()

        // 레슨이 있는 문제(일본어)는 레슨 순서, 그 안에서는 id 순서대로
        val (lessonItems, others) = candidates.partition { it.lessonId != null }
        val orderedLessonItems = lessonItems.sortedWith(
            compareBy<QuizItem> { lessonOrder[it.lessonId] ?: Int.MAX_VALUE }.thenBy { it.id },
        )

        // 나머지(영어 약점 문제 등)는 가중치 추첨
        val pool = others.sortedBy { it.id }.toMutableList()
        val drawn = mutableListOf<QuizItem>()
        while (pool.isNotEmpty() && drawn.size < count) {
            val weights = pool.map { item -> item.weaknessId?.let { weaknessWeight[it] } ?: 1 }
            var r = random.nextInt(weights.sum())
            val index = weights.indexOfFirst { w -> (r < w).also { r -= w } }
            drawn += pool.removeAt(index)
        }

        return (orderedLessonItems + drawn).take(count)
    }
}
