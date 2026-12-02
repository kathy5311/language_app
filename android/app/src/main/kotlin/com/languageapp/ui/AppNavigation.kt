package com.languageapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
    fun quiz(language: Language) = "quiz/${language.name}"
}

@Composable
fun AppNavigation(startQuizLanguage: Language? = null) {
    val nav = rememberNavController()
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
    }

    // 알림에서 바로 퀴즈로 들어온 경우 (3번째 PR에서 알림과 연결)
    if (startQuizLanguage != null) {
        androidx.compose.runtime.LaunchedEffect(startQuizLanguage) { nav.navigate(Routes.quiz(startQuizLanguage)) }
    }
}
