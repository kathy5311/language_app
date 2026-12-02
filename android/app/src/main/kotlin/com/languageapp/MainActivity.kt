package com.languageapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.languageapp.core.model.Language
import com.languageapp.ui.AppNavigation
import com.languageapp.ui.theme.LanguageAppTheme

class MainActivity : ComponentActivity() {
    /** 알림을 눌러 들어왔을 때 바로 열 퀴즈 언어 */
    private var pendingQuiz by mutableStateOf<Language?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) pendingQuiz = quizLanguageFrom(intent)
        setContent {
            LanguageAppTheme {
                Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                    AppNavigation(
                        startQuizLanguage = pendingQuiz,
                        onStartQuizHandled = { pendingQuiz = null },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        quizLanguageFrom(intent)?.let { pendingQuiz = it }
    }

    private fun quizLanguageFrom(intent: Intent?): Language? =
        intent?.getStringExtra(EXTRA_QUIZ_LANGUAGE)?.let { name -> Language.entries.firstOrNull { it.name == name } }

    companion object {
        const val EXTRA_QUIZ_LANGUAGE = "quiz_language"
    }
}
