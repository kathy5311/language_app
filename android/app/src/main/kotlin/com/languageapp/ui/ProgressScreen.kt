package com.languageapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.languageapp.core.model.Language
import com.languageapp.ui.theme.AppColors

/**
 * 내 실력 탭. 고른 언어에 맞는 화면 하나만 보여줘요.
 * 영어 = 링글에서 찾은 약점 목록, 일본어 = 레슨 경로.
 */
@Composable
fun ProgressScreen(
    weaknessViewModel: WeaknessViewModel,
    pathViewModel: PathViewModel,
    language: Language,
    onLanguageChange: (Language) -> Unit,
    onPractice: (QuizFocus) -> Unit,
) {
    val weaknesses by weaknessViewModel.rows.collectAsStateWithLifecycle()
    val sources by weaknessViewModel.sources.collectAsStateWithLifecycle()
    val units by pathViewModel.units.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        if (language == Language.EN) {
            TopBar("영어 약점", sources.lastOrNull()?.let { "최근 분석: $it" } ?: "링글 리포트에서 찾은 약한 표현")
        } else {
            val done = units.count { it.status == UnitStatus.DONE }
            TopBar("일본어 학습 경로", "${units.size}개 유닛 중 ${done}개 완료")
        }
        LanguageSwitch(language, onLanguageChange, Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp))
        if (language == Language.EN) {
            WeaknessContent(weaknesses, onPractice, Modifier.weight(1f))
        } else {
            PathContent(units, onPractice, Modifier.weight(1f))
        }
    }
}

/** 아직 보여줄 내용이 없을 때의 안내 */
@Composable
fun EmptyNote(title: String, body: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink, textAlign = TextAlign.Center)
        Text(body, fontSize = 14.sp, color = AppColors.Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
