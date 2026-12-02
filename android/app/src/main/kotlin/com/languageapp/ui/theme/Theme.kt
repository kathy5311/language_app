package com.languageapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.languageapp.core.model.Language

/** 디자인 시안의 색 (영어 파랑, 일본어 빨강) */
object AppColors {
    val Background = Color(0xFFF6F7F9)
    val Surface = Color(0xFFFFFFFF)
    val Border = Color(0xFFE3E6EB)
    val Ink = Color(0xFF16181D)
    val Muted = Color(0xFF5B616E)
    val English = Color(0xFF2459D6)
    val EnglishTint = Color(0xFFE8EEFC)
    val Japanese = Color(0xFFC2303A)
    val JapaneseTint = Color(0xFFFBEAEB)
    val Correct = Color(0xFF1F7A4D)
    val CorrectTint = Color(0xFFE6F4EC)
    val Wrong = Color(0xFFB4540B)
    val WrongTint = Color(0xFFFDF0E4)

    fun accent(language: Language) = if (language == Language.EN) English else Japanese
    fun tint(language: Language) = if (language == Language.EN) EnglishTint else JapaneseTint
}

@Composable
fun LanguageAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AppColors.English,
            background = AppColors.Background,
            surface = AppColors.Surface,
            onBackground = AppColors.Ink,
            onSurface = AppColors.Ink,
            outline = AppColors.Border,
        ),
        content = content,
    )
}
