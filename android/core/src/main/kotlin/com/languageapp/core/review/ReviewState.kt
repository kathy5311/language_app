package com.languageapp.core.review

/**
 * 문제 하나의 복습 상태 (라이트너 상자 방식).
 * box가 높을수록 잘 아는 문제라서 다음 복습까지의 간격이 길어져요.
 */
data class ReviewState(
    val itemId: String,
    /** 0 = 아직 안 푼 문제, 1..MAX_BOX = 복습 단계 */
    val box: Int = 0,
    /** 다음에 출제할 날짜 (1970-01-01부터 센 날 수) */
    val dueEpochDay: Long = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val lastAnsweredEpochDay: Long? = null,
) {
    val isNew: Boolean get() = box == 0

    companion object {
        const val MAX_BOX = 6
    }
}
