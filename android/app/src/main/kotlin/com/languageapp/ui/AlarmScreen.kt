package com.languageapp.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.languageapp.core.model.Language
import com.languageapp.core.model.Reminder
import com.languageapp.ui.theme.AppColors

@Composable
fun AlarmScreen(viewModel: AlarmViewModel, onBack: () -> Unit) {
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var editing by remember { mutableStateOf(false) }
    var exactAllowed by remember { mutableStateOf(viewModel.canScheduleExact()) }

    // Android 13+: 알림 권한을 화면에 들어올 때 한 번 요청해요
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !viewModel.canPostNotifications()) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        TopBar("학습 알람", "알림을 누르면 그 언어의 오늘의 퀴즈가 바로 열려요", onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!exactAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(AppColors.WrongTint)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("알람이 최대 10분 늦게 울릴 수 있어요", fontWeight = FontWeight.Bold, color = AppColors.Ink)
                        Text("정확한 시각에 울리게 하려면 '알람 및 리마인더'를 허용해 주세요.", fontSize = 14.sp, color = AppColors.Muted)
                        TextButton(onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")),
                            )
                            exactAllowed = viewModel.canScheduleExact()
                        }) { Text("설정 열기") }
                    }
                }
            }
            if (reminders.isEmpty()) {
                item { Text("아직 알람이 없어요. 아래에서 추가해 보세요.", color = AppColors.Muted) }
            }
            items(reminders, key = { it.id }) { r ->
                ReminderCard(
                    reminder = r,
                    onToggle = { viewModel.setEnabled(r, it) },
                    onDelete = { viewModel.delete(r) },
                )
            }
        }

        OutlinedButton(
            onClick = { editing = true },
            modifier = Modifier.fillMaxWidth().padding(20.dp).height(52.dp),
            shape = RoundedCornerShape(14.dp),
        ) { Text("+ 알람 추가", fontSize = 15.sp, fontWeight = FontWeight.Bold) }
    }

    if (editing) {
        AddReminderDialog(
            onDismiss = { editing = false },
            onSave = { hour, minute, days, lang ->
                viewModel.add(hour, minute, days, lang)
                editing = false
            },
        )
    }
}

@Composable
private fun ReminderCard(reminder: Reminder, onToggle: (Boolean) -> Unit, onDelete: () -> Unit) {
    val isEn = reminder.language == Language.EN
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Surface)
            .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f).alpha(if (reminder.enabled) 1f else 0.55f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(formatTime(reminder.hour, reminder.minute), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Chip(
                    if (isEn) "English" else "日本語",
                    AppColors.tint(reminder.language),
                    AppColors.accent(reminder.language),
                )
                Text(reminder.daysLabel(), fontSize = 13.sp, color = AppColors.Muted)
            }
        }
        IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "알람 삭제", tint = AppColors.Muted) }
        Switch(checked = reminder.enabled, onCheckedChange = onToggle)
    }
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun AddReminderDialog(
    onDismiss: () -> Unit,
    onSave: (hour: Int, minute: Int, days: Set<Int>, language: Language) -> Unit,
) {
    val time = rememberTimePickerState(initialHour = 8, initialMinute = 0, is24Hour = false)
    var days by remember { mutableStateOf(setOf<Int>()) }
    var language by remember { mutableStateOf(Language.EN) }
    val dayNames = listOf("월", "화", "수", "목", "금", "토", "일")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("알람 추가") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TimePicker(state = time)
                Text("요일 (선택 안 하면 매일)", fontSize = 13.sp, color = AppColors.Muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayNames.forEachIndexed { i, name ->
                        val d = i + 1
                        FilterChip(
                            selected = d in days,
                            onClick = { days = if (d in days) days - d else days + d },
                            label = { Text(name) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = language == Language.EN, onClick = { language = Language.EN }, label = { Text("English") })
                    FilterChip(selected = language == Language.JA, onClick = { language = Language.JA }, label = { Text("日本語") })
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(time.hour, time.minute, days, language) }) { Text("저장") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("취소") } },
    )
}

private fun formatTime(hour: Int, minute: Int): String {
    val ampm = if (hour < 12) "오전" else "오후"
    val h = if (hour % 12 == 0) 12 else hour % 12
    return "$ampm $h:${minute.toString().padStart(2, '0')}"
}
