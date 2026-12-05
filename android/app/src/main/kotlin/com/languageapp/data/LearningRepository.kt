package com.languageapp.data

import android.content.res.AssetManager
import android.util.Log
import com.languageapp.core.model.Language
import com.languageapp.core.model.PackParser
import com.languageapp.core.model.QuizItem
import com.languageapp.core.model.QuizPack
import com.languageapp.core.review.DailyQuizBuilder
import com.languageapp.core.review.ReviewState
import com.languageapp.core.review.Scheduler
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * 화면(ViewModel)이 데이터에 접근하는 유일한 통로예요.
 * Room, assets, core의 규칙을 묶어서 "오늘의 퀴즈 주세요", "이 문제 맞혔어요" 같은 말로 쓸 수 있게 해요.
 */
class LearningRepository(
    private val db: AppDatabase,
    private val assets: AssetManager,
    private val today: () -> LocalDate = { LocalDate.now() },
) {
    private val packDao = db.packDao()
    private val stateDao = db.reviewStateDao()
    private val attemptDao = db.attemptDao()

    /** 첫 실행 때 묶음을 넣는 중에 퀴즈를 만들면 비어 보이므로, 넣기가 끝날 때까지 기다리게 해요. */
    private val bundledImport = CompletableDeferred<Unit>()

    fun todayEpochDay(): Long = today().toEpochDay()

    /** 앱에 들어 있는 퀴즈 묶음(assets/packs)을 DB에 넣어요. 내용이 바뀐 묶음만 갱신해요. */
    suspend fun importBundledPacks() = withContext(Dispatchers.IO) {
        try {
            importAll()
        } finally {
            bundledImport.complete(Unit)
        }
    }

    private suspend fun importAll() {
        for (lang in Language.entries) {
            val folder = "packs/${lang.code}"
            val files = assets.list(folder).orEmpty().filter { it.endsWith(".json") }
            for (file in files) {
                val text = assets.open("$folder/$file").bufferedReader().use { it.readText() }
                when (val result = PackParser.parse(text)) {
                    is PackParser.Result.Invalid -> Log.w(TAG, "$file 건너뜀: ${result.errors}")
                    is PackParser.Result.Ok -> {
                        val existing = packDao.get(result.pack.id)
                        if (existing?.json != text) {
                            packDao.upsert(PackEntity(result.pack.id, lang.code, text, System.currentTimeMillis()))
                        }
                    }
                }
            }
        }
    }

    fun observePacks(language: Language): Flow<List<QuizPack>> =
        packDao.observeByLanguage(language.code).map { list -> list.mapNotNull { parse(it.json) } }

    fun observeStates(): Flow<Map<String, ReviewState>> =
        stateDao.observeAll().map { list -> list.associate { it.itemId to it.toModel() } }

    fun observeStudyDays(): Flow<List<Long>> = attemptDao.observeStudyDays()

    fun observeAnsweredToday(language: Language): Flow<Int> =
        attemptDao.observeCountOn(language.code, todayEpochDay())

    suspend fun buildTodayQuiz(language: Language): List<QuizItem> = withContext(Dispatchers.IO) {
        bundledImport.await()
        val packs = packDao.getByLanguage(language.code).mapNotNull { parse(it.json) }
        val items = packs.flatMap { it.items }.distinctBy { it.id }
        val lessonOrder = packs.flatMap { it.units }.flatMap { it.lessons }.associate { it.id to it.order }
        val states = stateDao.getAll().associate { it.itemId to it.toModel() }
        DailyQuizBuilder.build(items, states, todayEpochDay(), lessonOrder = lessonOrder)
    }

    /** 약점 하나(영어) 또는 레슨 하나(일본어)의 문제만 모아 풀어요. */
    suspend fun buildFocusedQuiz(language: Language, weaknessId: String?, lessonId: String?): List<QuizItem> =
        withContext(Dispatchers.IO) {
            bundledImport.await()
            val items = packDao.getByLanguage(language.code).mapNotNull { parse(it.json) }
                .flatMap { it.items }
                .filter { (weaknessId == null || it.weaknessId == weaknessId) && (lessonId == null || it.lessonId == lessonId) }
            val states = stateDao.getAll().associate { it.itemId to it.toModel() }
            DailyQuizBuilder.buildFocused(items, states, todayEpochDay())
        }

    suspend fun recordAnswer(item: QuizItem, language: Language, correct: Boolean) = withContext(Dispatchers.IO) {
        val day = todayEpochDay()
        val current = stateDao.get(item.id)?.toModel() ?: ReviewState(item.id)
        val next = Scheduler.answer(current, correct, day)
        stateDao.upsert(next.toEntity())
        attemptDao.insert(
            AttemptEntity(
                itemId = item.id,
                language = language.code,
                correct = correct,
                answeredAtMillis = System.currentTimeMillis(),
                epochDay = day,
            ),
        )
    }

    private fun parse(json: String): QuizPack? = (PackParser.parse(json) as? PackParser.Result.Ok)?.pack

    companion object {
        private const val TAG = "LearningRepository"
    }
}

val Language.code: String get() = name.lowercase()

private fun ReviewStateEntity.toModel() =
    ReviewState(itemId, box, dueEpochDay, correctCount, wrongCount, lastAnsweredEpochDay)

private fun ReviewState.toEntity() =
    ReviewStateEntity(itemId, box, dueEpochDay, correctCount, wrongCount, lastAnsweredEpochDay)
