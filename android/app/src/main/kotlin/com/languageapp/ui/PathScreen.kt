package com.languageapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.languageapp.ui.theme.AppColors

@Composable
fun PathScreen(viewModel: PathViewModel, onBack: () -> Unit, onContinue: () -> Unit) {
    val units by viewModel.units.collectAsStateWithLifecycle()
    val done = units.count { it.status == UnitStatus.DONE }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        TopBar("일본어 학습 경로", "${units.size}개 유닛 중 ${done}개 완료", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(units, key = { it.unit.id }) { row -> UnitCard(row, onContinue) }
        }
    }
}

@Composable
private fun UnitCard(row: UnitRow, onContinue: () -> Unit) {
    val red = AppColors.Japanese
    val style = when (row.status) {
        UnitStatus.DONE -> UnitStyle(AppColors.Correct, Color.White, "완료", AppColors.Correct)
        UnitStatus.CURRENT -> UnitStyle(red, Color.White, "진행 중", red)
        UnitStatus.LOCKED -> UnitStyle(AppColors.Surface, AppColors.Muted, "잠김", AppColors.Muted)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(style.dotFill)
                .border(2.dp, if (row.status == UnitStatus.LOCKED) Color(0xFFC9CED6) else style.dotFill, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("${row.unit.order}", fontWeight = FontWeight.Bold, color = style.dotText)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .alpha(if (row.status == UnitStatus.LOCKED) 0.7f else 1f)
                .clip(RoundedCornerShape(16.dp))
                .background(AppColors.Surface)
                .border(
                    if (row.status == UnitStatus.CURRENT) 2.dp else 1.dp,
                    if (row.status == UnitStatus.CURRENT) red else AppColors.Border,
                    RoundedCornerShape(16.dp),
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(row.unit.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
                Text(style.statusText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = style.statusColor)
            }
            Text(row.unit.sample, fontSize = 14.sp, color = Color(0xFF3B414C))
            if (row.status == UnitStatus.CURRENT) {
                ProgressBar(row.progress.toFloat(), red, AppColors.JapaneseTint, Modifier.fillMaxWidth().padding(top = 4.dp))
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = red),
                ) { Text(row.currentLesson?.let { "$it 이어하기" } ?: "이어하기", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

private data class UnitStyle(val dotFill: Color, val dotText: Color, val statusText: String, val statusColor: Color)
