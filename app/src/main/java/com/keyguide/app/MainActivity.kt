package com.keyguide.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.keyguide.app.data.PreferencesRepository
import com.keyguide.app.data.ProgressRepository
import com.keyguide.app.data.RepositoryFactory
import com.keyguide.app.data.UserPreferences
import com.keyguide.app.sound.SoundManager
import com.keyguide.app.ui.screens.HomeScreen
import com.keyguide.app.ui.screens.HotkeysScreen
import com.keyguide.app.ui.screens.LessonsScreen
import com.keyguide.app.ui.screens.OnboardingScreen
import com.keyguide.app.ui.screens.ScannerScreen
import com.keyguide.app.ui.screens.SettingsScreen
import com.keyguide.app.ui.screens.StatsScreen
import com.keyguide.app.ui.screens.SymbolsScreen
import com.keyguide.app.ui.screens.TrainingScreen
import com.keyguide.app.ui.theme.KeyGuideTheme
import com.keyguide.app.training.TrainingEngine

class MainActivity : ComponentActivity() {

    private val preferencesRepository: PreferencesRepository by lazy {
        RepositoryFactory.getPreferencesRepository(this)
    }

    private val progressRepository: ProgressRepository by lazy {
        RepositoryFactory.getProgressRepository(this)
    }

    private val soundManager: SoundManager by lazy {
        SoundManager(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KeyGuideTheme {
                Surface(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(
                        preferencesRepository = preferencesRepository,
                        progressRepository = progressRepository,
                        soundManager = soundManager
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.release()
    }
}

@Composable
fun AppNavHost(
    preferencesRepository: PreferencesRepository,
    progressRepository: ProgressRepository,
    soundManager: SoundManager
) {
    val navController = rememberNavController()
    val startDestination = remember { mutableStateOf<String?>(null) }

    // Check if first launch
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val isFirst = preferencesRepository.isFirstLaunch()
        startDestination.value = if (isFirst) "onboarding" else "home"
    }

    val preferences by preferencesRepository.preferencesFlow
        .map { it as UserPreferences }
        .distinctUntilChanged()
        .collectAsStateWithLifecycle()

    NavHost(navController, startDestination = startDestination.value ?: "home") {
        composable("onboarding") {
            OnboardingScreen(onFinish = {
                preferencesRepository.setFirstLaunchComplete()
                navController.navigate("home") { popUpTo("onboarding") { inclusive = true } }
            })
        }

        composable("home") {
            HomeScreen(
                onStartTraining = { navController.navigate("lessons") },
                onOpenSymbols = { navController.navigate("symbols") },
                onOpenHotkeys = { navController.navigate("hotkeys") },
                onOpenScanner = { navController.navigate("scanner") },
                onOpenSettings = { navController.navigate("settings") },
                onOpenStats = { navController.navigate("stats") },
                completedLessonsCount = 0, // TODO: get from progressRepository
                totalLessonsCount = com.keyguide.app.Lessons.getAllLessons().size,
                recentAchievements = emptyList(), // TODO: get from progressRepository
                tipOfDay = com.keyguide.app.KGRepo.tipOfDay()
            )
        }

        composable("lessons") {
            LessonsScreen(
                onBack = { navController.popBackStack() },
                onLessonClick = { lessonId ->
                    navController.navigate("training/$lessonId")
                },
                completedLessons = emptySet(), // TODO: get from progressRepository
                lessonProgress = emptyMap() // TODO: get from progressRepository
            )
        }

        composable(
            route = "training/{lessonId}",
            arguments = listOf(androidx.navigation.navArgument("lessonId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.getString()!!
            TrainingScreen(
                lessonId = lessonId,
                onBack = { navController.popBackStack() },
                onLessonComplete = { stars, wpm, accuracy ->
                    // TODO: save progress
                    navController.popBackStack()
                }
            )
        }

        composable("symbols") {
            SymbolsScreen(
                query = "",
                onQueryChange = { },
                onBack = { navController.popBackStack() }
            )
        }

        composable("hotkeys") {
            HotkeysScreen(
                query = "",
                onQueryChange = { },
                onBack = { navController.popBackStack() }
            )
        }

        composable("scanner") {
            ScannerScreen(
                onBack = { navController.popBackStack() },
                onSymbol = { symbol ->
                    // Navigate to symbol detail
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                preferences = preferences,
                onPreferencesChange = { newPrefs ->
                    preferencesRepository.updatePreferences { 
                        this.soundEnabled = newPrefs.soundEnabled
                        this.soundVolume = newPrefs.soundVolume
                        this.soundProfile = newPrefs.soundProfile
                        this.graphicsQuality = newPrefs.graphicsQuality
                        this.hapticsEnabled = newPrefs.hapticsEnabled
                        this.showFingerHints = newPrefs.showFingerHints
                        this.autoPlayDemo = newPrefs.autoPlayDemo
                        this.themeMode = newPrefs.themeMode
                        this.keyboardLayout = newPrefs.keyboardLayout
                        this.language = newPrefs.language
                    }
                    // Apply sound settings
                    soundManager.setEnabled(newPrefs.soundEnabled)
                    soundManager.setMasterVolume(newPrefs.soundVolume)
                    soundManager.setProfile(com.keyguide.app.sound.SoundManager.SoundProfile.valueOf(newPrefs.soundProfile))
                },
                soundManager = soundManager
            )
        }

        composable("stats") {
            StatsScreen(
                onBack = { navController.popBackStack() },
                totalTimeMs = 0, // TODO: get from progressRepository
                totalLessonsCompleted = 0,
                avgWpm = 0f,
                avgAccuracy = 0f,
                recentDailyStats = emptyList(),
                completedLessons = emptyList(),
                recentExercises = emptyList(),
                achievements = emptyList()
            )
        }
    }
}