package com.languageapp.ui

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.languageapp.core.model.Language
import com.languageapp.ui.theme.AppColors

/**
 * 화면 이동 지도.
 * 아래 탭 3개(학습 / 내 실력 / 알람)가 기본이고, 퀴즈는 탭을 가린 채 위에 열려요.
 */
object Routes {
    const val LEARN = "learn"
    const val PROGRESS = "progress"
    const val ALARM = "alarm"
    const val QUIZ = "quiz/{lang}?weakness={weakness}&lesson={lesson}"

    fun quiz(language: Language, focus: QuizFocus? = null): String {
        val params = buildList {
            focus?.weaknessId?.let { add("weakness=${Uri.encode(it)}") }
            focus?.lessonId?.let { add("lesson=${Uri.encode(it)}") }
        }
        return "quiz/${language.name}" + if (params.isEmpty()) "" else params.joinToString("&", prefix = "?")
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.LEARN, "학습", Icons.Filled.Home),
    Tab(Routes.PROGRESS, "내 실력", Icons.Filled.Star),
    Tab(Routes.ALARM, "알람", Icons.Filled.Notifications),
)

@Composable
fun AppNavigation(
    startQuizLanguage: Language? = null,
    onStartQuizHandled: () -> Unit = {},
) {
    val nav = rememberNavController()
    val context = LocalContext.current
    val alarmViewModel: AlarmViewModel = viewModel(factory = AppViewModels.Factory)
    val reminders by alarmViewModel.reminders.collectAsStateWithLifecycle()

    // 고른 언어는 앱을 껐다 켜도 기억해요 (파이썬의 작은 설정 파일 같은 SharedPreferences)
    val prefs = remember { context.getSharedPreferences("ui", Context.MODE_PRIVATE) }
    var language by remember {
        mutableStateOf(
            startQuizLanguage
                ?: Language.entries.firstOrNull { it.name == prefs.getString("language", null) }
                ?: Language.EN,
        )
    }
    val setLanguage: (Language) -> Unit = {
        language = it
        prefs.edit().putString("language", it.name).apply()
    }

    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showTabs = currentRoute in tabs.map { it.route }
    val accent = AppColors.accent(language)

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            if (showTabs) {
                NavigationBar(containerColor = AppColors.Surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { nav.switchTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = accent,
                                selectedTextColor = accent,
                                indicatorColor = AppColors.tint(language),
                                unselectedIconColor = AppColors.Muted,
                                unselectedTextColor = AppColors.Muted,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            NavHost(navController = nav, startDestination = Routes.LEARN) {
                composable(Routes.LEARN) {
                    LearnScreen(
                        homeViewModel = viewModel(factory = AppViewModels.Factory),
                        weaknessViewModel = viewModel(factory = AppViewModels.Factory),
                        pathViewModel = viewModel(factory = AppViewModels.Factory),
                        language = language,
                        onLanguageChange = setLanguage,
                        onStartQuiz = { focus -> nav.navigate(Routes.quiz(language, focus)) },
                        onOpenProgress = { nav.switchTab(Routes.PROGRESS) },
                        onOpenAlarm = { nav.switchTab(Routes.ALARM) },
                        nextAlarm = reminders.filter { it.enabled }
                            .minByOrNull { it.hour * 60 + it.minute }
                            ?.let { "${it.daysLabel()} ${formatTime(it.hour, it.minute)}" },
                    )
                }
                composable(Routes.PROGRESS) {
                    ProgressScreen(
                        weaknessViewModel = viewModel(factory = AppViewModels.Factory),
                        pathViewModel = viewModel(factory = AppViewModels.Factory),
                        language = language,
                        onLanguageChange = setLanguage,
                        onPractice = { focus -> nav.navigate(Routes.quiz(language, focus)) },
                    )
                }
                composable(Routes.ALARM) {
                    AlarmScreen(viewModel = alarmViewModel)
                }
                composable(
                    Routes.QUIZ,
                    arguments = listOf(
                        navArgument("lang") { type = NavType.StringType },
                        navArgument("weakness") { type = NavType.StringType; nullable = true; defaultValue = null },
                        navArgument("lesson") { type = NavType.StringType; nullable = true; defaultValue = null },
                    ),
                ) { entry ->
                    val args = entry.arguments
                    val lang = Language.valueOf(args?.getString("lang") ?: Language.EN.name)
                    val weakness = args?.getString("weakness")
                    val lesson = args?.getString("lesson")
                    val focus = if (weakness == null && lesson == null) null else QuizFocus(weakness, lesson)
                    QuizScreen(
                        viewModel = viewModel(factory = AppViewModels.quizFactory(lang, focus)),
                        onClose = { nav.popBackStack() },
                    )
                }
            }
        }
    }

    // 알림을 눌러 들어온 경우: 학습 탭 위에 바로 그 언어의 퀴즈를 열어요
    LaunchedEffect(startQuizLanguage) {
        if (startQuizLanguage != null) {
            setLanguage(startQuizLanguage)
            nav.navigate(Routes.quiz(startQuizLanguage)) { popUpTo(Routes.LEARN) }
            onStartQuizHandled()
        }
    }
}

/** 탭 전환: 같은 탭을 여러 번 눌러도 화면이 쌓이지 않게 해요. */
private fun NavHostController.switchTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
