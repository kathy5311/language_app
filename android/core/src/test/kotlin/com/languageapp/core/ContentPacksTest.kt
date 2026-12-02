package com.languageapp.core

import com.languageapp.core.model.PackParser
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * 저장소의 content/packs/ 에 있는 모든 퀴즈 묶음이 올바른지 검사해요.
 * Claude가 새 묶음을 PR로 올리면 CI가 이 테스트로 먼저 걸러줘요.
 */
class ContentPacksTest {
    private val packsDir = File("../../content/packs")

    @Test
    fun `모든 퀴즈 묶음이 검증을 통과해요`() {
        assertTrue("content/packs 폴더를 찾을 수 없어요: ${packsDir.absolutePath}", packsDir.isDirectory)
        val files = packsDir.walkTopDown().filter { it.isFile && it.extension == "json" }.toList()
        assertTrue("퀴즈 묶음이 하나도 없어요", files.isNotEmpty())

        val problems = mutableListOf<String>()
        val packIds = mutableSetOf<String>()
        for (file in files) {
            when (val result = PackParser.parse(file.readText())) {
                is PackParser.Result.Invalid -> problems += "${file.name}: ${result.errors.joinToString("; ")}"
                is PackParser.Result.Ok -> {
                    val pack = result.pack
                    if (!packIds.add(pack.id)) problems += "${file.name}: 묶음 id 중복 (${pack.id})"
                    val folder = file.parentFile.name
                    if (folder != pack.language.name.lowercase()) {
                        problems += "${file.name}: ${folder}/ 폴더에 있지만 language가 ${pack.language}예요"
                    }
                }
            }
        }
        if (problems.isNotEmpty()) fail(problems.joinToString("\n"))
    }
}
