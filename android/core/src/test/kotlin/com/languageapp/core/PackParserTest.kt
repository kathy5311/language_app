package com.languageapp.core

import com.languageapp.core.model.Language
import com.languageapp.core.model.PackParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PackParserTest {
    private val valid = """
        {
          "id": "en-sample", "language": "en", "title": "샘플", "createdAt": "2026-12-02", "source": "sample",
          "weaknesses": [
            { "id": "w1", "category": "grammar", "title": "look forward to + -ing",
              "wrong": "I'm looking forward to meet you.", "right": "I'm looking forward to meeting you.", "count": 2 }
          ],
          "items": [
            { "id": "q1", "type": "fill_blank", "prompt": "빈칸에 알맞은 말을 고르세요",
              "sentence": "I'm looking forward to ___ you.", "choices": ["meet", "meeting"], "answer": "meeting",
              "weaknessId": "w1", "unknownFieldFromFuture": true },
            { "id": "q2", "type": "write", "prompt": "영어로 써 보세요", "sentence": "다음 주 회의가 기대돼요.",
              "modelAnswer": "I'm looking forward to the meeting next week.", "checklist": ["look forward to 뒤에 명사/-ing"] }
          ]
        }
    """.trimIndent()

    @Test
    fun `올바른 묶음을 읽어요`() {
        val result = PackParser.parse(valid)
        assertTrue(result.toString(), result is PackParser.Result.Ok)
        val pack = (result as PackParser.Result.Ok).pack
        assertEquals(Language.EN, pack.language)
        assertEquals(2, pack.items.size)
    }

    @Test
    fun `정답이 보기에 없으면 거부해요`() {
        val broken = valid.replace("\"answer\": \"meeting\"", "\"answer\": \"meets\"")
        val result = PackParser.parse(broken)
        assertTrue(result is PackParser.Result.Invalid)
        assertTrue((result as PackParser.Result.Invalid).errors.any { "정답이 보기에 없어요" in it })
    }

    @Test
    fun `없는 약점을 가리키면 거부해요`() {
        val broken = valid.replace("\"weaknessId\": \"w1\"", "\"weaknessId\": \"w9\"")
        val result = PackParser.parse(broken) as PackParser.Result.Invalid
        assertTrue(result.errors.any { "없는 약점" in it })
    }

    @Test
    fun `깨진 JSON은 예외 대신 오류로 알려줘요`() {
        val result = PackParser.parse("{ not json")
        assertTrue(result is PackParser.Result.Invalid)
    }
}
