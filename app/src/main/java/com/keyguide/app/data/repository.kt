package com.keyguide.app.data

import android.content.Context
import androidx.datastore.preferences.core.mutations
import androidx.datastore.preferences.preferencesKey
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import androidx.datastore.rxjava3.RxDataStore
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

// DataStore keys
private val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
private val SOUND_VOLUME = floatPreferencesKey("sound_volume")
private val SOUND_PROFILE = stringPreferencesKey("sound_profile")
private val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
private val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
private val SHOW_FINGER_HINTS = booleanPreferencesKey("show_finger_hints")
private val AUTO_PLAY_DEMO = booleanPreferencesKey("auto_play_demo")
private val THEME_MODE = stringPreferencesKey("theme_mode")
private val KEYBOARD_LAYOUT = stringPreferencesKey("keyboard_layout")
private val LANGUAGE = stringPreferencesKey("language")
private val FIRST_LAUNCH = booleanPreferencesKey("first_launch")
private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

/** Репозиторий настроек (DataStore) */
class PreferencesRepository(private val dataStore: RxDataStore<Preferences>) {

    val preferencesFlow: Flowable<UserPreferences> = dataStore.data
        .map { prefs ->
            UserPreferences(
                soundEnabled = prefs[SOUND_ENABLED] ?: true,
                soundVolume = prefs[SOUND_VOLUME] ?: 0.8f,
                soundProfile = prefs[SOUND_PROFILE] ?: "MECHANICAL_BLUE",
                graphicsQuality = GraphicsQuality.valueOf(prefs[GRAPHICS_QUALITY] ?: "AUTO"),
                hapticsEnabled = prefs[HAPTICS_ENABLED] ?: true,
                showFingerHints = prefs[SHOW_FINGER_HINTS] ?: true,
                autoPlayDemo = prefs[AUTO_PLAY_DEMO] ?: true,
                themeMode = ThemeMode.valueOf(prefs[THEME_MODE] ?: "SYSTEM"),
                keyboardLayout = KeyboardLayout.valueOf(prefs[KEYBOARD_LAYOUT] ?: "QWERTY"),
                language = prefs[LANGUAGE] ?: "ru"
            )
        }

    suspend fun updatePreferences(block: UserPreferences.() -> Unit) {
        val current = dataStore.data.firstOrNull()?.let { prefs ->
            UserPreferences(
                soundEnabled = prefs[SOUND_ENABLED] ?: true,
                soundVolume = prefs[SOUND_VOLUME] ?: 0.8f,
                soundProfile = prefs[SOUND_PROFILE] ?: "MECHANICAL_BLUE",
                graphicsQuality = GraphicsQuality.valueOf(prefs[GRAPHICS_QUALITY] ?: "AUTO"),
                hapticsEnabled = prefs[HAPTICS_ENABLED] ?: true,
                showFingerHints = prefs[SHOW_FINGER_HINTS] ?: true,
                autoPlayDemo = prefs[AUTO_PLAY_DEMO] ?: true,
                themeMode = ThemeMode.valueOf(prefs[THEME_MODE] ?: "SYSTEM"),
                keyboardLayout = KeyboardLayout.valueOf(prefs[KEYBOARD_LAYOUT] ?: "QWERTY"),
                language = prefs[LANGUAGE] ?: "ru"
            )
        } ?: UserPreferences()

        val updated = current.copy().also(block)

        dataStore.updateDataAsync { prefs ->
            prefs.mutations()
                .apply { put(SOUND_ENABLED, updated.soundEnabled) }
                .apply { put(SOUND_VOLUME, updated.soundVolume) }
                .apply { put(SOUND_PROFILE, updated.soundProfile) }
                .apply { put(GRAPHICS_QUALITY, updated.graphicsQuality.name) }
                .apply { put(HAPTICS_ENABLED, updated.hapticsEnabled) }
                .apply { put(SHOW_FINGER_HINTS, updated.showFingerHints) }
                .apply { put(AUTO_PLAY_DEMO, updated.autoPlayDemo) }
                .apply { put(THEME_MODE, updated.themeMode.name) }
                .apply { put(KEYBOARD_LAYOUT, updated.keyboardLayout.name) }
                .apply { put(LANGUAGE, updated.language) }
        }.await()
    }

    suspend fun setFirstLaunchComplete() {
        dataStore.updateDataAsync { prefs ->
            prefs.mutations().apply { put(FIRST_LAUNCH, false) }.apply { put(ONBOARDING_COMPLETED, true) }
        }.await()
    }

    suspend fun isFirstLaunch(): Boolean {
        return dataStore.data.firstOrNull()?.get(FIRST_LAUNCH) ?: true
    }

    suspend fun isOnboardingCompleted(): Boolean {
        return dataStore.data.firstOrNull()?.get(ONBOARDING_COMPLETED) ?: false
    }

    suspend fun setOnboardingCompleted() {
        dataStore.updateDataAsync { prefs ->
            prefs.mutations().apply { put(ONBOARDING_COMPLETED, true) }
        }.await()
    }
}

/** Репозиторий прогресса обучения (Room) */
class ProgressRepository(
    private val progressDao: UserProgressDao,
    private val statsDao: ExerciseStatsDao,
    private val dailyDao: DailyStatsDao,
    private val achievementDao: AchievementDao
) {

    suspend fun getLessonProgress(lessonId: String): UserProgress? = progressDao.getProgress(lessonId)

    suspend fun getAllProgress(): List<UserProgress> = progressDao.getAllProgress()

    suspend fun getCompletedLessons(): List<UserProgress> = progressDao.getCompletedLessons()

    suspend fun getCompletedCount(): Int = progressDao.getCompletedCount()

    suspend fun updateLessonProgress(
        lessonId: String,
        completed: Boolean,
        wpm: Float,
        accuracy: Float,
        errors: Int,
        attempts: Int = 1
    ) {
        val existing = progressDao.getProgress(lessonId) ?: UserProgress(lessonId = lessonId)
        val stars = calculateStars(wpm, accuracy)
        val updated = existing.copy(
            completed = completed || existing.completed,
            starsEarned = maxOf(existing.starsEarned, stars),
            bestWpm = maxOf(existing.bestWpm, wpm),
            bestAccuracy = maxOf(existing.bestAccuracy, accuracy),
            totalAttempts = existing.totalAttempts + attempts,
            lastAttemptTime = System.currentTimeMillis(),
            completedAt = if (completed && !existing.completed) System.currentTimeMillis() else existing.completedAt
        )
        progressDao.insertProgress(updated)
    }

    private fun calculateStars(wpm: Float, accuracy: Float): Int {
        return when {
            wpm >= 45f && accuracy >= 0.95f -> 3
            wpm >= 25f && accuracy >= 0.85f -> 2
            wpm >= 10f && accuracy >= 0.7f -> 1
            else -> 0
        }
    }

    suspend fun saveExerciseStat(stat: ExerciseStats) {
        statsDao.insertStat(stat)
        // Update daily stats
        val today = java.time.LocalDate.now().toString()
        dailyDao.incrementDailyStats(today, stat.durationMs, stat.keystrokes, stat.errors)
        if (stat.completed) {
            dailyDao.updateLessonCompletion(today, stat.wpm, stat.accuracy)
        }
    }

    suspend fun getExerciseStats(lessonId: String, limit: Int = 10): List<ExerciseStats> =
        statsDao.getStatsForLesson(lessonId, limit)

    suspend fun getLatestStat(lessonId: String, exerciseIndex: Int): ExerciseStats? =
        statsDao.getLatestStat(lessonId, exerciseIndex)

    suspend fun getAverageWpm(lessonId: String): Float = statsDao.getAverageWpm(lessonId) ?: 0f

    suspend fun getAverageAccuracy(lessonId: String): Float = statsDao.getAverageAccuracy(lessonId) ?: 0f

    suspend fun getRecentDailyStats(days: Int = 30): List<DailyStats> = dailyDao.getRecentStats(days)

    suspend fun getTotalTimeMs(): Long = dailyDao.getTotalTimeMs() ?: 0L

    suspend fun getTotalLessonsCompleted(): Int = dailyDao.getTotalLessonsCompleted() ?: 0

    // Achievements
    suspend fun getAllAchievements(): List<Achievement> = achievementDao.getAllAchievements()

    suspend fun getUnlockedAchievements(): List<Achievement> = achievementDao.getUnlockedAchievements()

    suspend fun unlockAchievement(id: String) {
        achievementDao.unlockAchievement(id, System.currentTimeMillis())
    }

    suspend fun updateAchievementProgress(id: String, progress: Float) {
        achievementDao.updateProgress(id, progress.coerceIn(0f, 1f))
    }

    suspend fun initializeAchievements() {
        val achievements = createDefaultAchievements()
        achievements.forEach { achievementDao.insertAchievement(it) }
    }

    private fun createDefaultAchievements(): List<Achievement> = listOf(
        Achievement("first_lesson", "Первый шаг", "Завершите первый урок", "ic_first_lesson", targetValue = 1f),
        Achievement("five_lessons", "Начало пути", "Завершите 5 уроков", "ic_five_lessons", targetValue = 5f),
        Achievement("ten_lessons", "Уверенный старт", "Завершите 10 уроков", "ic_ten_lessons", targetValue = 10f),
        Achievement("all_beginner", "Новичок мастер", "Пройдите все уроки новичка", "ic_beginner_master", targetValue = 1f),
        Achievement("speed_30", "Скорость 30", "Достигните 30 WPM на любом уроке", "ic_speed_30", targetValue = 30f),
        Achievement("speed_50", "Скорость 50", "Достигните 50 WPM на любом уроке", "ic_speed_50", targetValue = 50f),
        Achievement("speed_80", "Скорость 80", "Достигните 80 WPM на любом уроке", "ic_speed_80", targetValue = 80f),
        Achievement("accuracy_95", "Точность 95%", "Достигните 95% точности", "ic_accuracy_95", targetValue = 0.95f),
        Achievement("accuracy_99", "Точность 99%", "Достигните 99% точности", "ic_accuracy_99", targetValue = 0.99f),
        Achievement("week_streak", "Неделя подряд", "Занимайтесь 7 дней подряд", "ic_week_streak", targetValue = 7f),
        Achievement("month_streak", "Месяц подряд", "Занимайтесь 30 дней подряд", "ic_month_streak", targetValue = 30f),
        Achievement("night_owl", "Сова", "Занятие после полуночи", "ic_night_owl", targetValue = 1f),
        Achievement("early_bird", "Жаворонок", "Занятие до 7 утра", "ic_early_bird", targetValue = 1f),
        Achievement("hundred_exercises", "Сотня", "Выполните 100 упражнений", "ic_hundred_exercises", targetValue = 100f),
        Achievement("perfect_lesson", "Идеальный урок", "Пройдите урок без ошибок", "ic_perfect_lesson", targetValue = 1f)
    )
}

/** Фабрика для создания репозиториев */
object RepositoryFactory {
    @Volatile private var preferencesRepo: PreferencesRepository? = null
    @Volatile private var progressRepo: ProgressRepository? = null

    fun getPreferencesRepository(context: Context): PreferencesRepository {
        return preferencesRepo ?: synchronized(this) {
            val dataStore = RxPreferenceDataStoreBuilder(context, "settings").build()
            PreferencesRepository(dataStore).also { preferencesRepo = it }
        }
    }

    fun getProgressRepository(context: Context): ProgressRepository {
        return progressRepo ?: synchronized(this) {
            val db = AppDatabase.getInstance(context)
            ProgressRepository(
                db.userProgressDao(),
                db.exerciseStatsDao(),
                db.dailyStatsDao(),
                db.achievementDao()
            ).also { progressRepo = it }
        }
    }
}