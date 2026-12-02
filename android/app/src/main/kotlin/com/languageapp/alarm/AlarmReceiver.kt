package com.languageapp.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.languageapp.LanguageApplication

/** 알람이 울리면 알림을 띄우고, 같은 알람의 다음 번을 다시 등록해요. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_STUDY_ALARM) return
        val container = (context.applicationContext as LanguageApplication).container
        val id = intent.getIntExtra(EXTRA_REMINDER_ID, -1)
        val reminder = container.reminderStore.get(id) ?: return
        if (!reminder.enabled) return
        StudyNotifier.show(context, reminder.id, reminder.language)
        container.alarmScheduler.schedule(reminder)
    }

    companion object {
        const val ACTION_STUDY_ALARM = "com.languageapp.action.STUDY_ALARM"
        const val EXTRA_REMINDER_ID = "reminder_id"
    }
}

/** 폰을 껐다 켜거나 시간대가 바뀌면 등록된 알람이 사라지므로 다시 등록해요. */
class RescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> {
                val container = (context.applicationContext as LanguageApplication).container
                container.alarmScheduler.rescheduleAll(container.reminderStore.reminders.value)
            }
        }
    }
}
