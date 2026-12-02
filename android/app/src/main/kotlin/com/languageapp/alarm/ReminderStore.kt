package com.languageapp.alarm

import android.content.Context
import com.languageapp.core.model.Reminder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * 알람 목록 저장소. 몇 개 안 되는 설정값이라 DB 대신 SharedPreferences에 JSON으로 둬요.
 * (DB 구조를 바꾸지 않아도 되니 기존 학습 기록이 안전해요)
 */
class ReminderStore(context: Context) {
    private val prefs = context.getSharedPreferences("reminders", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(Reminder.serializer())

    private val _reminders = MutableStateFlow(load())
    val reminders: StateFlow<List<Reminder>> = _reminders.asStateFlow()

    fun get(id: Int): Reminder? = _reminders.value.firstOrNull { it.id == id }

    fun upsert(reminder: Reminder) = save(_reminders.value.filterNot { it.id == reminder.id } + reminder)

    fun delete(id: Int) = save(_reminders.value.filterNot { it.id == id })

    fun nextId(): Int = (_reminders.value.maxOfOrNull { it.id } ?: 0) + 1

    private fun load(): List<Reminder> = prefs.getString(KEY, null)
        ?.let { runCatching { json.decodeFromString(serializer, it) }.getOrNull() }
        ?.sortedBy { it.hour * 60 + it.minute }
        ?: emptyList()

    private fun save(list: List<Reminder>) {
        val sorted = list.sortedBy { it.hour * 60 + it.minute }
        prefs.edit().putString(KEY, json.encodeToString(serializer, sorted)).apply()
        _reminders.value = sorted
    }

    private companion object {
        const val KEY = "list"
    }
}
