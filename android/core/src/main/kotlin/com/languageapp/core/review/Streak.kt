package com.languageapp.core.review

/** 연속 학습일. 오늘 아직 안 했어도 어제까지 이어졌으면 끊긴 걸로 보지 않아요. */
object Streak {
    fun compute(studyDays: Collection<Long>, todayEpochDay: Long): Int {
        val days = studyDays.toSet()
        var day = if (todayEpochDay in days) todayEpochDay else todayEpochDay - 1
        var count = 0
        while (day in days) {
            count++
            day--
        }
        return count
    }
}
