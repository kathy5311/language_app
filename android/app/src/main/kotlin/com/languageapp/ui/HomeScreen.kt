package com.languageapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.languageapp.core.model.Language
import com.languageapp.ui.theme.AppColors
import com.languageapp.ui.theme.LanguageAppTheme

/**
 * 1차 뼈대용 홈 화면. 언어 전환과 오늘의 퀴즈 카드만 있어요.
 * 다음 PR에서 실제 퀴즈 데이터와 다른 화면들을 연결해요.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    var language by rememberSaveable { mutableStateOf(Language.EN) }
    val accent = AppColors.accent(language)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("오늘도 3분만 해볼까요?", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            Language.entries.forEachIndexed { index, lang ->
                SegmentedButton(
                    selected = language == lang,
                    onClick = { language = lang },
                    shape = SegmentedButtonDefaults.itemShape(index, Language.entries.size),
                ) {
                    Text(if (lang == Language.EN) "English" else "日本語")
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(accent, RoundedCornerShape(20.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("오늘의 퀴즈", color = Color.White, fontSize = 13.sp)
            Text(
                if (language == Language.EN) "링글 약점 복습" else "일본어 레슨",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Text("10문제 · 약 3분", color = Color.White, fontSize = 14.sp)
            Row {
                Button(
                    onClick = { /* 다음 PR에서 퀴즈 화면으로 연결 */ },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = accent),
                ) {
                    Text("시작하기", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeScreenPreview() {
    LanguageAppTheme { HomeScreen() }
}
