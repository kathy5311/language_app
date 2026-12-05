package com.languageapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.languageapp.core.model.QuizItem
import com.languageapp.core.model.QuizType
import com.languageapp.ui.theme.AppColors

@Composable
fun QuizScreen(viewModel: QuizViewModel, onClose: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accent = AppColors.accent(viewModel.language)
    var confirmExit by remember { mutableStateOf(false) }
    // 풀던 중에 나가려 하면 한 번 물어봐요. (푼 문제는 이미 저장돼 있어요)
    val inProgress = !state.loading && !state.finished && state.items.isNotEmpty() && (state.index > 0 || state.checked)
    val requestClose: () -> Unit = { if (inProgress) { confirmExit = true } else { onClose() } }
    BackHandler(enabled = inProgress) { confirmExit = true }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("그만 풀까요?") },
            text = { Text("지금까지 푼 ${state.results.size}문제는 저장돼요. 남은 문제는 다음에 다시 나와요.") },
            confirmButton = { TextButton(onClick = { confirmExit = false; onClose() }) { Text("그만하기") } },
            dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("계속 풀기") } },
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Surface)) {
        // 상단: 닫기 + 진행 막대
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconButton(onClick = requestClose) { Icon(Icons.Filled.Close, contentDescription = "닫기", tint = AppColors.Ink) }
            val total = state.items.size.coerceAtLeast(1)
            ProgressBar(
                progress = state.index.toFloat() / total,
                color = accent,
                track = Color(0xFFE9ECF1),
                modifier = Modifier.weight(1f),
                height = 10,
            )
            Text("${minOf(state.index + 1, state.items.size)} / ${state.items.size}", fontWeight = FontWeight.Bold, color = AppColors.Ink)
            Box(modifier = Modifier.padding(end = 8.dp))
        }

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = accent) }
            state.items.isEmpty() -> EmptyQuiz(onClose)
            state.finished -> QuizResult(state, accent, onClose)
            else -> QuestionBody(state, accent, viewModel)
        }
    }
}

@Composable
private fun QuestionBody(state: QuizUiState, accent: Color, vm: QuizViewModel) {
    val item = state.current ?: return
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(typeLabel(item.type), AppColors.tint(vm.language), accent)
                if (vm.focus != null) Chip("집중 연습", Color(0xFFEEF0F3), Color(0xFF3B414C))
            }
            Text(item.prompt, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            item.sentence?.let {
                Text(
                    it,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppColors.Background)
                        .padding(20.dp),
                    fontSize = if (it.length <= 3) 48.sp else 21.sp,
                    lineHeight = if (it.length <= 3) 56.sp else 31.sp,
                    color = AppColors.Ink,
                )
            }
            if (item.type == QuizType.WRITE) {
                WriteBody(item, state, vm)
            } else {
                item.choices.forEach { choice -> ChoiceRow(choice, item, state, vm) }
            }
        }

        // 하단: 피드백과 버튼
        if (state.checked && item.type != QuizType.WRITE) {
            val right = state.isCorrect
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (right) AppColors.CorrectTint else AppColors.WrongTint)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    if (right) "정답이에요" else "정답: ${item.answer}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (right) Color(0xFF1F6B44) else Color(0xFF8A3F06),
                )
                if (item.explanation.isNotBlank()) Text(item.explanation, fontSize = 14.sp, color = Color(0xFF3B414C))
            }
        }
        Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp)) {
            when {
                item.type == QuizType.WRITE && state.checked -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { vm.selfGrade(false) },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) { Text("다시 볼래요", fontSize = 16.sp) }
                    Button(
                        onClick = { vm.selfGrade(true) },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                    ) { Text("잘 썼어요", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                }
                state.checked -> PrimaryButton("다음 문제", AppColors.Ink) { vm.next() }
                item.type == QuizType.WRITE -> PrimaryButton("모범 답안 보기", accent) { vm.check() }
                else -> PrimaryButton("확인하기", accent, enabled = state.selected != null) { vm.check() }
            }
        }
    }
}

@Composable
private fun ChoiceRow(choice: String, item: QuizItem, state: QuizUiState, vm: QuizViewModel) {
    val selected = state.selected == choice
    val (border, fill) = when {
        state.checked && choice == item.answer -> AppColors.Correct to AppColors.CorrectTint
        state.checked && selected -> AppColors.Wrong to AppColors.WrongTint
        selected -> AppColors.accent(vm.language) to AppColors.tint(vm.language)
        else -> AppColors.Border to AppColors.Surface
    }
    Text(
        choice,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(fill)
            .border(2.dp, border, RoundedCornerShape(14.dp))
            .selectable(selected = selected, enabled = !state.checked, role = Role.RadioButton) { vm.select(choice) }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        fontSize = 17.sp,
        color = AppColors.Ink,
    )
}

@Composable
private fun WriteBody(item: QuizItem, state: QuizUiState, vm: QuizViewModel) {
    OutlinedTextField(
        value = state.written,
        onValueChange = vm::write,
        modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
        label = { Text("여기에 써 보세요") },
        readOnly = state.checked,
    )
    if (state.checked) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AppColors.CorrectTint)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("모범 답안", fontWeight = FontWeight.Bold, color = Color(0xFF1F6B44))
            Text(item.modelAnswer.orEmpty(), fontSize = 17.sp, color = AppColors.Ink)
            if (item.checklist.isNotEmpty()) {
                Text("스스로 확인해 보세요", fontWeight = FontWeight.Bold, color = AppColors.Ink, modifier = Modifier.padding(top = 6.dp))
                item.checklist.forEach { Text("• $it", fontSize = 14.sp, color = Color(0xFF3B414C)) }
            }
        }
    }
}

@Composable
private fun PrimaryButton(text: String, color: Color, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
    ) { Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun QuizResult(state: QuizUiState, accent: Color, onClose: () -> Unit) {
    val results = state.results
    val correct = results.count { it }
    val wrongItems = state.items.filterIndexed { i, _ -> results.getOrNull(i) == false }
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(if (wrongItems.isEmpty()) "완벽해요!" else "수고했어요!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            Text(
                "$correct / ${results.size}",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text("문제 맞혔어요", fontSize = 15.sp, color = AppColors.Muted)
            if (wrongItems.isNotEmpty()) {
                Text(
                    "틀린 문제 다시 보기",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.Ink,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
                wrongItems.forEach { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.Background)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(item.sentence ?: item.prompt, fontSize = 15.sp, color = AppColors.Ink)
                        Text(
                            "정답: ${if (item.type == QuizType.WRITE) item.modelAnswer.orEmpty() else item.answer}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F6B44),
                        )
                        if (item.explanation.isNotBlank()) Text(item.explanation, fontSize = 13.sp, color = AppColors.Muted)
                    }
                }
                Text("틀린 문제는 내일 다시 나와요.", fontSize = 13.sp, color = AppColors.Muted, modifier = Modifier.padding(top = 4.dp))
            }
        }
        Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp)) {
            PrimaryButton("완료", accent, onClick = onClose)
        }
    }
}

@Composable
private fun EmptyQuiz(onClose: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("오늘 풀 문제가 없어요", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
        Text("복습할 문제가 생기면 다시 알려드릴게요.", fontSize = 15.sp, color = AppColors.Muted)
        PrimaryButton("홈으로", AppColors.Ink, onClick = onClose)
    }
}

private fun typeLabel(type: QuizType) = when (type) {
    QuizType.CHOICE -> "객관식"
    QuizType.FILL_BLANK -> "빈칸 채우기"
    QuizType.FIX_SENTENCE -> "틀린 문장 고치기"
    QuizType.WRITE -> "작문"
}
