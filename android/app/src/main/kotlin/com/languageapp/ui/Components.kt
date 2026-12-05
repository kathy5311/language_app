package com.languageapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.languageapp.core.model.Language
import com.languageapp.ui.theme.AppColors

@Composable
fun TopBar(title: String, subtitle: String? = null, onBack: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Surface)
            .padding(horizontal = if (onBack == null) 20.dp else 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로", tint = AppColors.Ink)
            }
        }
        Column {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = AppColors.Muted)
        }
    }
}

/**
 * 영어/일본어 전환 스위치. 고른 쪽이 그 언어 색으로 칠해져서
 * 지금 어느 언어를 공부 중인지 한눈에 보여요.
 */
@Composable
fun LanguageSwitch(language: Language, onChange: (Language) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFE9ECF1))
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Language.entries.forEach { lang ->
            val selected = lang == language
            Text(
                text = if (lang == Language.EN) "A  English" else "あ  日本語",
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) AppColors.accent(lang) else Color.Transparent)
                    .selectable(selected = selected, role = Role.Tab) { onChange(lang) }
                    .padding(vertical = 10.dp),
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else AppColors.Muted,
            )
        }
    }
}

/** 둥근 진행 막대 (0.0~1.0) */
@Composable
fun ProgressBar(progress: Float, color: Color, track: Color, modifier: Modifier = Modifier, height: Int = 8) {
    Box(
        modifier = modifier
            .height(height.dp)
            .clip(RoundedCornerShape(50))
            .background(track),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(height.dp)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
    }
}

@Composable
fun Chip(text: String, background: Color, color: Color) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = color,
    )
}

/** 오전/오후 h:mm */
fun formatTime(hour: Int, minute: Int): String {
    val ampm = if (hour < 12) "오전" else "오후"
    val h = if (hour % 12 == 0) 12 else hour % 12
    return "$ampm $h:${minute.toString().padStart(2, '0')}"
}
