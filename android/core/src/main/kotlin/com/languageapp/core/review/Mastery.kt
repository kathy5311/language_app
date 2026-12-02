package com.languageapp.core.review

import com.languageapp.core.model.QuizItem

/** 약점별 숙련도(0.0~1.0). 취약점 화면에서 막대로 보여줘요. */
object Mastery {
    fun byWeakness(items: List<QuizItem>, states: Map<String, ReviewState>): Map<String, Double> =
        items.filter { it.weaknessId != null }
            .groupBy { it.weaknessId!! }
            .mapValues { (_, group) ->
                group.map { (states[it.id]?.box ?: 0).toDouble() / ReviewState.MAX_BOX }.average()
            }
}
