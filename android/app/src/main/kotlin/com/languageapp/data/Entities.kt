package com.languageapp.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** 퀴즈 묶음 원본 JSON을 그대로 보관해요. 개인용이라 데이터가 작아서 이 방식이 가장 단순해요. */
@Entity(tableName = "packs")
data class PackEntity(
    @PrimaryKey val id: String,
    val language: String,
    val json: String,
    val importedAtMillis: Long,
)

/** 문제별 복습 상태 (core의 ReviewState와 1:1) */
@Entity(tableName = "review_states")
data class ReviewStateEntity(
    @PrimaryKey val itemId: String,
    val box: Int,
    val dueEpochDay: Long,
    val correctCount: Int,
    val wrongCount: Int,
    val lastAnsweredEpochDay: Long?,
)

/** 문제를 푼 기록. 연속 학습일과 통계에 써요. */
@Entity(tableName = "attempts", indices = [Index("epochDay")])
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: String,
    val language: String,
    val correct: Boolean,
    val answeredAtMillis: Long,
    val epochDay: Long,
)
