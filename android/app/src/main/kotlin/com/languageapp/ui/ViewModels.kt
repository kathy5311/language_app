package com.languageapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.languageapp.LanguageApplication
import com.languageapp.core.model.CourseUnit
import com.languageapp.core.model.Language
import com.languageapp.core.model.QuizItem
import com.languageapp.core.model.QuizType
import com.languageapp.core.model.Weakness
import com.languageapp.core.review.Mastery
import com.languageapp.core.review.Streak
import com.languageapp.data.LearningRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel을 만들 때 AppContainer의 저장소를 꺼내 주는 공장 */
object AppViewModels {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(repo()) }
        initializer { PathViewModel(repo()) }
        initializer { WeaknessViewModel(repo()) }
        initializer {
            val app = this[APPLICATION_KEY] as LanguageApplication
            AlarmViewModel(app.container.reminderStore, app.container.alarmScheduler, app)
        }
    }

    fun quizFactory(language: Language, focus: QuizFocus? = null) = viewModelFactory {
        initializer { QuizViewModel(repo(), language, focus) }
    }

    private fun androidx.lifecycle.viewmodel.CreationExtras.repo(): LearningRepository =
        (this[APPLICATION_KEY] as LanguageApplication).container.repository
}

// ---------------- 홈 ----------------

data class HomeUiState(
    val streakDays: Int = 0,
    val answeredTodayEn: Int = 0,
    val answeredTodayJa: Int = 0,
    val weaknessCount: Int = 0,
    val completedLessons: Int = 0,
    val totalLessons: Int = 0,
)

class HomeViewModel(repo: LearningRepository) : ViewModel() {
    val state: StateFlow<HomeUiState> = combine(
        repo.observeStudyDays(),
        repo.observeAnsweredToday(Language.EN),
        repo.observeAnsweredToday(Language.JA),
        repo.observePacks(Language.EN),
        combine(repo.observePacks(Language.JA), repo.observeStates()) { ja, states -> ja to states },
    ) { days, en, ja, enPacks, (jaPacks, states) ->
        val units = jaPacks.flatMap { it.units }
        val jaItems = jaPacks.flatMap { it.items }
        HomeUiState(
            streakDays = Streak.compute(days, repo.todayEpochDay()),
            answeredTodayEn = en,
            answeredTodayJa = ja,
            weaknessCount = enPacks.flatMap { it.weaknesses }.distinctBy { it.id }.size,
            completedLessons = units.flatMap { it.lessons }.count { lessonProgress(it.id, jaItems, states) >= 1.0 },
            totalLessons = units.sumOf { it.lessons.size },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}

/** 레슨의 문제 중 한 번이라도 맞힌(box>=1이 된) 비율 */
fun lessonProgress(
    lessonId: String,
    items: List<QuizItem>,
    states: Map<String, com.languageapp.core.review.ReviewState>,
): Double {
    val lessonItems = items.filter { it.lessonId == lessonId }
    if (lessonItems.isEmpty()) return 0.0
    return lessonItems.count { (states[it.id]?.correctCount ?: 0) > 0 }.toDouble() / lessonItems.size
}

// ---------------- 퀴즈 ----------------

/** 오늘의 퀴즈 대신 약점 하나(영어)나 레슨 하나(일본어)만 연습할 때 */
data class QuizFocus(val weaknessId: String? = null, val lessonId: String? = null)

data class QuizUiState(
    val loading: Boolean = true,
    val items: List<QuizItem> = emptyList(),
    val index: Int = 0,
    val selected: String? = null,
    val written: String = "",
    val checked: Boolean = false,
    val results: List<Boolean> = emptyList(),
) {
    val current: QuizItem? get() = items.getOrNull(index)
    val finished: Boolean get() = !loading && index >= items.size
    val isCorrect: Boolean get() = current?.let { selected == it.answer } ?: false
}

class QuizViewModel(
    private val repo: LearningRepository,
    val language: Language,
    val focus: QuizFocus? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val items = if (focus == null) {
                repo.buildTodayQuiz(language)
            } else {
                repo.buildFocusedQuiz(language, focus.weaknessId, focus.lessonId)
            }
            _state.value = QuizUiState(loading = false, items = items)
        }
    }

    fun select(choice: String) = _state.update { if (it.checked) it else it.copy(selected = choice) }

    fun write(text: String) = _state.update { it.copy(written = text) }

    /** 객관식: 정답 확인 후 바로 기록. 작문: 모범 답안만 보여주고 스스로 채점을 기다려요. */
    fun check() {
        val s = _state.value
        val item = s.current ?: return
        if (s.checked) return
        if (item.type == QuizType.WRITE) {
            _state.value = s.copy(checked = true)
            return
        }
        if (s.selected == null) return
        _state.value = s.copy(checked = true)
        viewModelScope.launch { repo.recordAnswer(item, language, s.selected == item.answer) }
    }

    /** 작문 문제 스스로 채점 */
    fun selfGrade(correct: Boolean) {
        val s = _state.value
        val item = s.current ?: return
        viewModelScope.launch { repo.recordAnswer(item, language, correct) }
        advance(correct)
    }

    fun next() {
        val s = _state.value
        if (!s.checked) return
        advance(s.isCorrect)
    }

    private fun advance(correct: Boolean) = _state.update {
        it.copy(index = it.index + 1, selected = null, written = "", checked = false, results = it.results + correct)
    }
}

// ---------------- 학습 경로 (일본어) ----------------

enum class UnitStatus { DONE, CURRENT, LOCKED }

data class UnitRow(
    val unit: CourseUnit,
    val status: UnitStatus,
    val progress: Double,
    val currentLesson: String?,
    val currentLessonId: String?,
)

class PathViewModel(repo: LearningRepository) : ViewModel() {
    val units: StateFlow<List<UnitRow>> = combine(repo.observePacks(Language.JA), repo.observeStates()) { packs, states ->
        val items = packs.flatMap { it.items }
        var foundCurrent = false
        packs.flatMap { it.units }.sortedBy { it.order }.map { unit ->
            val perLesson = unit.lessons.sortedBy { it.order }.map { it to lessonProgress(it.id, items, states) }
            val progress = if (perLesson.isEmpty()) 0.0 else perLesson.map { it.second }.average()
            val status = when {
                progress >= 1.0 -> UnitStatus.DONE
                !foundCurrent -> UnitStatus.CURRENT.also { foundCurrent = true }
                else -> UnitStatus.LOCKED
            }
            val next = perLesson.firstOrNull { it.second < 1.0 }?.first
            UnitRow(unit, status, progress, next?.title, next?.id)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

// ---------------- 취약점 (영어) ----------------

data class WeaknessRow(val weakness: Weakness, val mastery: Double)

class WeaknessViewModel(repo: LearningRepository) : ViewModel() {
    val rows: StateFlow<List<WeaknessRow>> = combine(repo.observePacks(Language.EN), repo.observeStates()) { packs, states ->
        val items = packs.flatMap { it.items }
        val mastery = Mastery.byWeakness(items, states)
        packs.flatMap { it.weaknesses }.distinctBy { it.id }
            .map { WeaknessRow(it, mastery[it.id] ?: 0.0) }
            .sortedBy { it.mastery } // 약한 것부터
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val sources: StateFlow<List<String>> = repo.observePacks(Language.EN)
        .combine(repo.observeStates()) { packs, _ -> packs.map { it.title } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

// ---------------- 알람 ----------------

class AlarmViewModel(
    private val store: com.languageapp.alarm.ReminderStore,
    private val scheduler: com.languageapp.alarm.AlarmScheduler,
    private val app: android.app.Application,
) : ViewModel() {
    val reminders = store.reminders

    fun canScheduleExact() = scheduler.canScheduleExact()

    fun canPostNotifications() = com.languageapp.alarm.StudyNotifier.canPost(app)

    fun add(hour: Int, minute: Int, days: Set<Int>, language: Language) {
        val reminder = com.languageapp.core.model.Reminder(store.nextId(), hour, minute, days, language)
        store.upsert(reminder)
        scheduler.schedule(reminder)
    }

    fun setEnabled(reminder: com.languageapp.core.model.Reminder, enabled: Boolean) {
        val updated = reminder.copy(enabled = enabled)
        store.upsert(updated)
        scheduler.schedule(updated) // enabled=false면 취소만 돼요
    }

    fun delete(reminder: com.languageapp.core.model.Reminder) {
        scheduler.cancel(reminder.id)
        store.delete(reminder.id)
    }
}
