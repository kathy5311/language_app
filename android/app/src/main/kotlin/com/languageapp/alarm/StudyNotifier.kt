package com.languageapp.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.languageapp.MainActivity
import com.languageapp.R
import com.languageapp.core.model.Language

/** 학습 알림을 만들어 보여줘요. 누르면 그 언어의 오늘의 퀴즈가 바로 열려요. */
object StudyNotifier {
    private const val CHANNEL_ID = "study_reminders"

    fun ensureChannel(context: Context) {
        val channel = NotificationChannel(CHANNEL_ID, "학습 알람", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "정해둔 시각에 오늘의 퀴즈를 알려줘요"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun show(context: Context, reminderId: Int, language: Language) {
        if (!canPost(context)) return
        ensureChannel(context)
        val open = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(MainActivity.EXTRA_QUIZ_LANGUAGE, language.name)
        val contentIntent = PendingIntent.getActivity(
            context, reminderId, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val title = if (language == Language.EN) "영어 퀴즈 시간이에요" else "일본어 퀴즈 시간이에요"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText("오늘의 퀴즈 10문제, 3분이면 끝나요.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()
        @Suppress("MissingPermission") // canPost에서 확인했어요
        NotificationManagerCompat.from(context).notify(reminderId, notification)
    }
}
