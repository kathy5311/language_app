package com.languageapp.core.model

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * 퀴즈 묶음 JSON을 읽고 내용이 올바른지 검사해요.
 * 외부에서 들어온 데이터는 항상 검증한 뒤에 쓴다는 습관을 여기서부터 들여요.
 */
object PackParser {
    private val json = Json {
        ignoreUnknownKeys = true // 나중에 필드가 늘어나도 옛 앱이 깨지지 않게
    }

    sealed interface Result {
        data class Ok(val pack: QuizPack) : Result
        data class Invalid(val errors: List<String>) : Result
    }

    fun parse(text: String): Result {
        val pack = try {
            json.decodeFromString(QuizPack.serializer(), text)
        } catch (e: SerializationException) {
            return Result.Invalid(listOf("JSON 형식 오류: ${e.message}"))
        } catch (e: IllegalArgumentException) {
            return Result.Invalid(listOf("JSON 형식 오류: ${e.message}"))
        }
        val errors = validate(pack)
        return if (errors.isEmpty()) Result.Ok(pack) else Result.Invalid(errors)
    }

    fun validate(pack: QuizPack): List<String> {
        val errors = mutableListOf<String>()
        if (pack.id.isBlank()) errors += "묶음 id가 비어 있어요"

        val duplicateIds = pack.items.groupBy { it.id }.filterValues { it.size > 1 }.keys
        duplicateIds.forEach { errors += "문제 id가 중복돼요: $it" }

        val weaknessIds = pack.weaknesses.map { it.id }.toSet()
        val lessonIds = pack.units.flatMap { u -> u.lessons.map { it.id } }.toSet()

        for (item in pack.items) {
            val where = "문제 ${item.id}"
            when (item.type) {
                QuizType.WRITE -> {
                    if (item.modelAnswer.isNullOrBlank()) errors += "$where: 작문 문제에 모범 답안이 없어요"
                }
                else -> {
                    if (item.choices.size < 2) errors += "$where: 보기가 2개 이상이어야 해요"
                    if (item.answer !in item.choices) errors += "$where: 정답이 보기에 없어요"
                    if (item.choices.toSet().size != item.choices.size) errors += "$where: 보기가 중복돼요"
                }
            }
            if (item.type == QuizType.FILL_BLANK && item.sentence?.contains("___") != true) {
                errors += "$where: 빈칸 문제 문장에 ___ 가 없어요"
            }
            if (item.type == QuizType.FIX_SENTENCE && item.sentence.isNullOrBlank()) {
                errors += "$where: 고칠 문장이 없어요"
            }
            item.weaknessId?.let { if (it !in weaknessIds) errors += "$where: 없는 약점을 가리켜요 ($it)" }
            item.lessonId?.let { if (lessonIds.isNotEmpty() && it !in lessonIds) errors += "$where: 없는 레슨을 가리켜요 ($it)" }
        }
        return errors
    }
}
