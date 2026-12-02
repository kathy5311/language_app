package com.languageapp.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.languageapp.core.model.Reminder
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * AlarmManager에 알람을 등록하고 지워요. 알람 하나당 다음 한 번만 등록하고,
 * 울리면 AlarmReceiver가 그다음 번을 다시 등록해요.
 */
class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    /** 정확한 시각 알람 권한 (Android 12+). 없으면 몇 분 오차가 있는 알람으로 대신해요. */
    fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    fun schedule(reminder: Reminder, now: LocalDateTime = LocalDateTime.now()) {
        cancel(reminder.id)
        if (!reminder.enabled) return
        val triggerAt = reminder.nextTrigger(now).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = pendingIntent(reminder.id)
        if (canScheduleExact()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
        } else {
            alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerAt, WINDOW_MILLIS, intent)
        }
    }

    fun cancel(reminderId: Int) = alarmManager.cancel(pendingIntent(reminderId))

    fun rescheduleAll(reminders: List<Reminder>) = reminders.forEach { schedule(it) }

    private fun pendingIntent(reminderId: Int): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java)
            .setAction(AlarmReceiver.ACTION_STUDY_ALARM)
            .putExtra(AlarmReceiver.EXTRA_REMINDER_ID, reminderId)
        return PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val WINDOW_MILLIS = 10 * 60 * 1000L
    }
}
