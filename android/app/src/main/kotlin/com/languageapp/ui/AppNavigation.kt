package com.languageapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.languageapp.core.model.Language

/** 화면 이동 지도. 화면 흐름도(설계 문서)와 같아요. */
object Routes {
    const val HOME = "home"
    const val QUIZ = "quiz/{lang}"
    const val PATH = "path"
    const val WEAKNESS = "weakness"
    const val ALARM = "alarm"
    fun quiz(language: Language) = "quiz/${language.name}"
}

@Composable
fun AppNavigation(
    startQuizLanguage: Language? = null,
    onStartQuizHandled: () -> Unit = {},
) {
    val nav = rememberNavController()
    val alarmViewModel: AlarmViewModel = viewModel(factory = AppViewModels.Factory)
    val reminders by alarmViewModel.reminders.collectAsStateWithLifecycle()
    val alarmSummary = reminders.filter { it.enabled }.let { on ->
        if (on.isEmpty()) "켜진 알람이 없어요" else on.joinToString(", ") { "${it.daysLabel()} ${it.hour}:${it.minute.toString().padStart(2, '0')}" }
    }
    var language by rememberSaveable { mutableStateOf(startQuizLanguage ?: Language.EN) }

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel(factory = AppViewModels.Factory),
                language = language,
                onLanguageChange = { language = it },
                onStartQuiz = { nav.navigate(Routes.quiz(it)) },
                onOpenPath = { nav.navigate(Routes.PATH) },
                onOpenWeakness = { nav.navigate(Routes.WEAKNESS) },
                onOpenAlarm = { nav.navigate(Routes.ALARM) },
                alarmSummary = alarmSummary,
            )
        }
        composable(
            Routes.QUIZ,
            arguments = listOf(navArgument("lang") { type = NavType.StringType }),
        ) { entry ->
            val lang = Language.valueOf(entry.arguments?.getString("lang") ?: Language.EN.name)
            QuizScreen(
                viewModel = viewModel(factory = AppViewModels.quizFactory(lang)),
                onClose = { nav.popBackStack() },
            )
        }
        composable(Routes.PATH) {
            PathScreen(
                viewModel = viewModel(factory = AppViewModels.Factory),
                onBack = { nav.popBackStack() },
                onContinue = { language = Language.JA; nav.navigate(Routes.quiz(Language.JA)) },
            )
        }
        composable(Routes.WEAKNESS) {
            WeaknessScreen(
                viewModel = viewModel(factory = AppViewModels.Factory),
                onBack = { nav.popBackStack() },
                onPractice = { language = Language.EN; nav.navigate(Routes.quiz(Language.EN)) },
            )
        }
        composable(Routes.ALARM) {
            AlarmScreen(viewModel = alarmViewModel, onBack = { nav.popBackStack() })
        }
    }

    // 알림을 눌러 들어온 경우: 홈 위에 바로 그 언어의 퀴즈를 열어요
    LaunchedEffect(startQuizLanguage) {
        if (startQuizLanguage != null) {
            language = startQuizLanguage
            nav.navigate(Routes.quiz(startQuizLanguage)) { popUpTo(Routes.HOME) }
            onStartQuizHandled()
        }
    }
}
