package com.languageapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.languageapp.core.model.Language
import com.languageapp.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    language: Language,
    onLanguageChange: (Language) -> Unit,
    onStartQuiz: (Language) -> Unit,
    onOpenPath: () -> Unit,
    onOpenWeakness: () -> Unit,
    onOpenAlarm: () -> Unit,
    alarmSummary: String,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accent = AppColors.accent(language)
    val answeredToday = if (language == Language.EN) state.answeredTodayEn else state.answeredTodayJa

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("오늘도 3분만 해볼까요?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            Chip("${state.streakDays}일 연속", AppColors.WrongTint, Color(0xFF8A3F06))
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            Language.entries.forEachIndexed { index, lang ->
                SegmentedButton(
                    selected = language == lang,
                    onClick = { onLanguageChange(lang) },
                    shape = SegmentedButtonDefaults.itemShape(index, Language.entries.size),
                ) {
                    Text(if (lang == Language.EN) "English" else "日本語")
                }
            }
        }

        // 오늘의 퀴즈 카드
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(accent)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("오늘의 퀴즈", color = Color.White, fontSize = 13.sp)
            Text(
                if (language == Language.EN) "약점 복습과 새 표현" else "일본어 레슨과 복습",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                if (answeredToday == 0) "최대 10문제 · 약 3분" else "오늘 ${answeredToday}문제 풀었어요",
                color = Color.White,
                fontSize = 14.sp,
            )
            ProgressBar(
                progress = (answeredToday / 10f),
                color = Color.White,
                track = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onStartQuiz(language) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = accent),
            ) {
                Text(if (answeredToday == 0) "시작하기" else "이어서 풀기", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }

        MenuCard(
            title = "학습 경로",
            subtitle = "일본어 레슨 ${state.completedLessons} / ${state.totalLessons} 완료",
            tint = AppColors.JapaneseTint,
            mark = "あ",
            markColor = AppColors.Japanese,
            onClick = onOpenPath,
        )
        MenuCard(
            title = "취약점 리포트",
            subtitle = "영어 약점 ${state.weaknessCount}개",
            tint = AppColors.EnglishTint,
            mark = "A",
            markColor = AppColors.English,
            onClick = onOpenWeakness,
        )
        MenuCard(
            title = "알람 설정",
            subtitle = alarmSummary,
            tint = Color(0xFFEEF0F3),
            mark = "알",
            markColor = Color(0xFF3B414C),
            onClick = onOpenAlarm,
        )
    }
}

@Composable
private fun MenuCard(
    title: String,
    subtitle: String,
    tint: Color,
    mark: String,
    markColor: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Surface)
            .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClickLabel = title, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(tint),
            contentAlignment = Alignment.Center,
        ) {
            Text(mark, color = markColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            Text(subtitle, fontSize = 13.sp, color = AppColors.Muted)
        }
        Text("›", fontSize = 22.sp, color = AppColors.Muted)
    }
}
