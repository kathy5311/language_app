package com.languageapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.languageapp.core.model.WeaknessCategory
import com.languageapp.ui.theme.AppColors

@Composable
fun WeaknessScreen(viewModel: WeaknessViewModel, onBack: () -> Unit, onPractice: () -> Unit) {
    val rows by viewModel.rows.collectAsStateWithLifecycle()
    val sources by viewModel.sources.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf<WeaknessCategory?>(null) }
    val shown = rows.filter { filter == null || it.weakness.category == filter }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        TopBar("영어 취약점", sources.joinToString(", ").ifEmpty { "아직 분석한 리포트가 없어요" }, onBack)

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("전체") })
            listOf(
                WeaknessCategory.GRAMMAR to "문법",
                WeaknessCategory.EXPRESSION to "표현",
                WeaknessCategory.VOCABULARY to "어휘",
            ).forEach { (cat, label) ->
                FilterChip(selected = filter == cat, onClick = { filter = cat }, label = { Text(label) })
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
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
                    Text(row.weakness.wrong, fontSize = 14.sp, color = Color(0xFF8A3F06), textDecoration = TextDecoration.LineThrough)
                    Text(row.weakness.right, fontSize = 14.sp, color = Color(0xFF1F6B44), fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProgressBar(row.mastery.toFloat(), AppColors.English, Color(0xFFE9ECF1), Modifier.weight(1f), height = 6)
                        Text("숙련도 ${(row.mastery * 100).toInt()}%", fontSize = 12.sp, color = AppColors.Muted)
                    }
                }
            }
        }

        Button(
            onClick = onPractice,
            modifier = Modifier.fillMaxWidth().padding(20.dp).height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.English),
        ) { Text("약점 연습하기", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
    }
}

private fun categoryLabel(c: WeaknessCategory) = when (c) {
    WeaknessCategory.GRAMMAR -> "문법"
    WeaknessCategory.EXPRESSION -> "표현"
    WeaknessCategory.VOCABULARY -> "어휘"
    WeaknessCategory.PRONUNCIATION -> "발음"
}
