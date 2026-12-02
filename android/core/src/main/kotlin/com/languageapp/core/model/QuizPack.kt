package com.languageapp.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** 학습 언어. JSON에서는 "en", "ja"로 저장돼요. */
@Serializable
enum class Language {
    @SerialName("en") EN,
    @SerialName("ja") JA,
}

/** 문제 유형 */
@Serializable
enum class QuizType {
    /** 객관식: choices 중 answer를 고르기 */
    @SerialName("choice") CHOICE,

    /** 빈칸 채우기: sentence의 ___ 자리에 들어갈 말을 choices 중에서 고르기 */
    @SerialName("fill_blank") FILL_BLANK,

    /** 틀린 문장 고치기: sentence(틀린 문장)를 바르게 고친 문장을 choices 중에서 고르기 */
    @SerialName("fix_sentence") FIX_SENTENCE,

    /** 작문: 직접 써 보고 modelAnswer와 checklist로 스스로 확인하기 (AI 채점 없음) */
    @SerialName("write") WRITE,
}

@Serializable
enum class WeaknessCategory {
    @SerialName("grammar") GRAMMAR,
    @SerialName("expression") EXPRESSION,
    @SerialName("vocabulary") VOCABULARY,
    @SerialName("pronunciation") PRONUNCIATION,
}

/**
 * 퀴즈 묶음 하나. Claude가 만들어 content/packs/{en,ja}/ 에 JSON으로 올리는 단위예요.
 * 앱은 이걸 읽어서 Room DB에 넣고, 매일 여기서 문제를 골라 출제해요.
 */
@Serializable
data class QuizPack(
    val id: String,
    val language: Language,
    val title: String,
    /** ISO 날짜 (예: 2026-12-02) */
    val createdAt: String,
    /** 이 묶음을 만든 근거 (예: "ringle-report-2026-11-28", "curriculum") */
    val source: String,
    val items: List<QuizItem>,
    val weaknesses: List<Weakness> = emptyList(),
    val units: List<CourseUnit> = emptyList(),
)

@Serializable
data class QuizItem(
    val id: String,
    val type: QuizType,
    /** 문제 지시문 (예: "빈칸에 알맞은 말을 고르세요") */
    val prompt: String,
    /** 문제 본문 문장. FILL_BLANK는 ___ 를 포함해요. */
    val sentence: String? = null,
    val choices: List<String> = emptyList(),
    /** WRITE가 아니면 choices 중 하나와 정확히 같아야 해요. */
    val answer: String = "",
    val explanation: String = "",
    /** 영어: 어떤 약점에서 나온 문제인지 */
    val weaknessId: String? = null,
    /** 일본어: 어느 레슨의 문제인지 */
    val lessonId: String? = null,
    /** WRITE 전용 */
    val modelAnswer: String? = null,
    val checklist: List<String> = emptyList(),
)

/** 링글 리포트에서 뽑은 영어 약점 */
@Serializable
data class Weakness(
    val id: String,
    val category: WeaknessCategory,
    val title: String,
    /** 내가 실제로 말한 (틀린) 문장 */
    val wrong: String,
    /** 튜터가 고쳐준 문장 */
    val right: String,
    /** 리포트에서 이 실수가 나온 횟수 */
    val count: Int = 1,
)

/** 일본어 커리큘럼의 유닛 */
@Serializable
data class CourseUnit(
    val id: String,
    val order: Int,
    val title: String,
    /** 유닛 카드에 보여줄 예시 문장 */
    val sample: String,
    val lessons: List<Lesson>,
)

@Serializable
data class Lesson(
    val id: String,
    val order: Int,
    val title: String,
)
