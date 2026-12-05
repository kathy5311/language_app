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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.languageapp.BuildConfig
import com.languageapp.core.model.Language
import com.languageapp.ui.theme.AppColors

private const val DAILY_GOAL = 10

/**
 * 학습 탭. 한 화면에 "지금 할 일"만 보여줘요.
 *  1) 언어 고르기  2) 오늘의 퀴즈(가장 큰 버튼)  3) 그다음 할 일 하나  4) 오늘 기록
 */
@Composable
fun LearnScreen(
    homeViewModel: HomeViewModel,
    weaknessViewModel: WeaknessViewModel,
    pathViewModel: PathViewModel,
    language: Language,
    onLanguageChange: (Language) -> Unit,
    onStartQuiz: (QuizFocus?) -> Unit,
    onOpenProgress: () -> Unit,
    onOpenAlarm: () -> Unit,
    nextAlarm: String?,
) {
    val state by homeViewModel.state.collectAsStateWithLifecycle()
    val weaknesses by weaknessViewModel.rows.collectAsStateWithLifecycle()
    val units by pathViewModel.units.collectAsStateWithLifecycle()
    val accent = AppColors.accent(language)
    val isEn = language == Language.EN
    val answeredToday = if (isEn) state.answeredTodayEn else state.answeredTodayJa
    val goalDone = answeredToday >= DAILY_GOAL

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (goalDone) "오늘 목표 달성!" else "오늘도 3분만 해볼까요?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.Ink,
            )
            Chip(
                if (state.streakDays > 0) "🔥 ${state.streakDays}일 연속" else "오늘 시작해요",
                AppColors.WrongTint,
                Color(0xFF8A3F06),
            )
        }

        LanguageSwitch(language, onLanguageChange)

        // 1. 오늘의 퀴즈: 화면에서 가장 크고 눈에 띄는 버튼
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(accent)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(if (isEn) "오늘의 영어 퀴즈" else "오늘의 일본어 퀴즈", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            Text(
                if (isEn) "약점 복습 + 새 표현" else "레슨 진도 + 복습",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProgressBar(
                    progress = answeredToday / DAILY_GOAL.toFloat(),
                    color = Color.White,
                    track = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.weight(1f),
                )
                Text("${minOf(answeredToday, DAILY_GOAL)} / $DAILY_GOAL", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onStartQuiz(null) },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = accent),
            ) {
                Text(
                    when {
                        answeredToday == 0 -> "시작하기 · 약 3분"
                        goalDone -> "복습 더 하기"
                        else -> "이어서 풀기"
                    },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // 2. 그다음 할 일 하나 (영어: 가장 약한 약점, 일본어: 지금 레슨)
        SectionTitle("다음 추천")
        if (isEn) {
            val weakest = weaknesses.firstOrNull()
            if (weakest == null) {
                InfoCard("아직 분석한 링글 리포트가 없어요", "리포트를 가져오면 약점별 연습이 여기에 나와요.")
            } else {
                NextCard(
                    mark = "A",
                    tint = AppColors.EnglishTint,
                    markColor = AppColors.English,
                    label = "가장 약한 표현 · 숙련도 ${(weakest.mastery * 100).toInt()}%",
                    title = weakest.weakness.title,
                    detail = weakest.weakness.right,
                    action = "이 약점만 연습",
                    accent = accent,
                    onClick = { onStartQuiz(QuizFocus(weaknessId = weakest.weakness.id)) },
                )
            }
        } else {
            val current = units.firstOrNull { it.status == UnitStatus.CURRENT }
            if (current == null) {
                InfoCard(
                    if (units.isEmpty()) "아직 레슨이 없어요" else "모든 레슨을 마쳤어요",
                    if (units.isEmpty()) "일본어 레슨 묶음이 추가되면 여기에 나와요." else "새 유닛이 추가되면 알려드릴게요.",
                )
            } else {
                NextCard(
                    mark = "${current.unit.order}",
                    tint = AppColors.JapaneseTint,
                    markColor = AppColors.Japanese,
                    label = "유닛 ${current.unit.order} · ${current.unit.title}",
                    title = current.currentLesson ?: current.unit.title,
                    detail = current.unit.sample,
                    action = "이 레슨 이어하기",
                    accent = accent,
                    progress = current.progress.toFloat(),
                    onClick = { onStartQuiz(QuizFocus(lessonId = current.currentLessonId)) },
                )
            }
        }

        // 3. 한눈에 보는 기록. 누르면 해당 탭으로 가요.
        SectionTitle("내 기록")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                value = if (isEn) "${state.weaknessCount}개" else "${state.completedLessons}/${state.totalLessons}",
                label = if (isEn) "찾은 약점" else "완료한 레슨",
                modifier = Modifier.weight(1f),
                onClick = onOpenProgress,
            )
            StatTile(
                value = nextAlarm ?: "없음",
                label = "다음 알람",
                modifier = Modifier.weight(1f),
                onClick = onOpenAlarm,
            )
        }

        Text(
            "버전 ${BuildConfig.VERSION_NAME} · 빌드 ${BuildConfig.BUILD_NUMBER}",
            fontSize = 12.sp,
            color = AppColors.Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AppColors.Muted, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun NextCard(
    mark: String,
    tint: Color,
    markColor: Color,
    label: String,
    title: String,
    detail: String,
    action: String,
    accent: Color,
    progress: Float? = null,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Surface)
            .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(tint),
                contentAlignment = Alignment.Center,
            ) {
                Text(mark, color = markColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontSize = 12.sp, color = AppColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            }
        }
        Text(detail, fontSize = 14.sp, color = Color(0xFF3B414C))
        if (progress != null) ProgressBar(progress, accent, AppColors.tint(Language.JA), Modifier.fillMaxWidth())
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
        ) { Text(action, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Surface)
            .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
        Text(body, fontSize = 13.sp, color = AppColors.Muted)
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Surface)
            .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClickLabel = label, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("$label  ›", fontSize = 12.sp, color = AppColors.Muted)
    }
}
