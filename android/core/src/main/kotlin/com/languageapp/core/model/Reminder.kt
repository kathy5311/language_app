package com.languageapp.core.model

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/** 학습 알람 하나 */
@Serializable
data class Reminder(
    val id: Int,
    val hour: Int,
    val minute: Int,
    /** 울릴 요일 (1=월 ... 7=일). 비어 있으면 매일 */
    val days: Set<Int> = emptySet(),
    val language: Language,
    val enabled: Boolean = true,
) {
    init {
        require(hour in 0..23 && minute in 0..59) { "시각이 올바르지 않아요: $hour:$minute" }
        require(days.all { it in 1..7 }) { "요일은 1~7이어야 해요: $days" }
    }

    val time: LocalTime get() = LocalTime.of(hour, minute)

    fun ringsOn(day: DayOfWeek): Boolean = days.isEmpty() || day.value in days

    /**
     * now 이후(now와 같은 시각은 제외) 처음 울릴 시각.
     * 오늘 시각이 이미 지났거나 오늘이 해당 요일이 아니면 다음 요일로 넘어가요.
     */
    fun nextTrigger(now: LocalDateTime): LocalDateTime {
        var candidate = now.toLocalDate().atTime(time)
        repeat(8) {
            if (candidate.isAfter(now) && ringsOn(candidate.dayOfWeek)) return candidate
            candidate = candidate.plusDays(1)
        }
        error("다음 알람 시각을 찾지 못했어요") // 요일이 하나라도 있으면 8일 안에 반드시 찾아요
    }

    /** 화면에 보여줄 요일 설명 */
    fun daysLabel(): String {
        val names = listOf("월", "화", "수", "목", "금", "토", "일")
        return when {
            days.isEmpty() || days.size == 7 -> "매일"
            days == setOf(1, 2, 3, 4, 5) -> "평일"
            days == setOf(6, 7) -> "주말"
            else -> days.sorted().joinToString(" ") { names[it - 1] }
        }
    }
}
