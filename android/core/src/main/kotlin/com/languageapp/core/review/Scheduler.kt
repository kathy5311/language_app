package com.languageapp.core.review

/**
 * 정답/오답에 따라 다음 복습 날짜를 정해요.
 *
 * - 틀리면: box 1로 내려가고 1일 뒤 다시 출제
 * - 맞히면: box가 하나 올라가고, box에 맞는 간격 뒤 출제
 *   box 1 -> 1일, 2 -> 3일, 3 -> 7일, 4 -> 14일, 5 -> 30일, 6 -> 60일
 */
object Scheduler {
    private val intervalDays = intArrayOf(0, 1, 3, 7, 14, 30, 60)

    fun intervalFor(box: Int): Int = intervalDays[box.coerceIn(0, ReviewState.MAX_BOX)]

    fun answer(state: ReviewState, correct: Boolean, todayEpochDay: Long): ReviewState {
        return if (correct) {
            val nextBox = (state.box + 1).coerceAtMost(ReviewState.MAX_BOX)
            state.copy(
                box = nextBox,
                dueEpochDay = todayEpochDay + intervalFor(nextBox),
                correctCount = state.correctCount + 1,
                lastAnsweredEpochDay = todayEpochDay,
            )
        } else {
            state.copy(
                box = 1,
                dueEpochDay = todayEpochDay + intervalFor(1),
                wrongCount = state.wrongCount + 1,
                lastAnsweredEpochDay = todayEpochDay,
            )
        }
    }
}
