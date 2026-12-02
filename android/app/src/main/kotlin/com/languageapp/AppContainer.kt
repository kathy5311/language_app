package com.languageapp

import android.content.Context
import com.languageapp.alarm.AlarmScheduler
import com.languageapp.alarm.ReminderStore
import com.languageapp.data.AppDatabase
import com.languageapp.data.LearningRepository

/**
 * 수동 의존성 주입. 앱 전체에서 하나만 있어야 하는 객체(DB, 저장소)를 여기서 만들어요.
 * 나중에 Hilt로 바꾸면 이 파일이 Hilt 모듈로 바뀌어요.
 */
class AppContainer(context: Context) {
    private val database = AppDatabase.create(context)
    val repository = LearningRepository(database, context.assets)
    val reminderStore = ReminderStore(context)
    val alarmScheduler = AlarmScheduler(context)
}
