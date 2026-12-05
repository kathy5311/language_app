package com.languageapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.languageapp.core.model.WeaknessCategory
import com.languageapp.ui.theme.AppColors

/** 영어 취약점 목록 (링글 리포트에서 뽑은 것, 약한 순서) */
@Composable
fun WeaknessContent(rows: List<WeaknessRow>, onPractice: (QuizFocus) -> Unit, modifier: Modifier = Modifier) {
    var filter by rememberSaveable { mutableStateOf<WeaknessCategory?>(null) }
    val shown = rows.filter { filter == null || it.weakness.category == filter }

    if (rows.isEmpty()) {
        EmptyNote("아직 찾은 약점이 없어요", "링글 리포트를 분석하면 여기에 약한 표현이 쌓여요.", modifier)
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("전체 ${rows.size}") })
            listOf(
                WeaknessCategory.GRAMMAR to "문법",
                WeaknessCategory.EXPRESSION to "표현",
                WeaknessCategory.VOCABULARY to "어휘",
            ).forEach { (cat, label) ->
                val n = rows.count { it.weakness.category == cat }
                if (n > 0) FilterChip(selected = filter == cat, onClick = { filter = cat }, label = { Text("$label $n") })
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(shown, key = { it.weakness.id }) { row ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppColors.Surface)
                        .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(row.weakness.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink, modifier = Modifier.weight(1f))
                        Chip(categoryLabel(row.weakness.category), Color(0xFFEEF0F3), Color(0xFF3B414C))
                    }
                    Text("✗ ${row.weakness.wrong}", fontSize = 14.sp, color = Color(0xFF8A3F06), textDecoration = TextDecoration.LineThrough)
                    Text("✓ ${row.weakness.right}", fontSize = 14.sp, color = Color(0xFF1F6B44), fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProgressBar(row.mastery.toFloat(), AppColors.English, Color(0xFFE9ECF1), Modifier.weight(1f), height = 6)
                        Text("숙련도 ${(row.mastery * 100).toInt()}%", fontSize = 12.sp, color = AppColors.Muted)
                        TextButton(onClick = { onPractice(QuizFocus(weaknessId = row.weakness.id)) }) {
                            Text("연습", fontWeight = FontWeight.Bold, color = AppColors.English)
                        }
                    }
                }
            }
        }
    }
}

private fun categoryLabel(c: WeaknessCategory) = when (c) {
    WeaknessCategory.GRAMMAR -> "문법"
    WeaknessCategory.EXPRESSION -> "표현"
    WeaknessCategory.VOCABULARY -> "어휘"
    WeaknessCategory.PRONUNCIATION -> "발음"
}
