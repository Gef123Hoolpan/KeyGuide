package com.keyguide.app.data

import androidx.room.*
import kotlinx.serialization.Serializable

/** Настройки пользователя (DataStore) */
@Serializable
data class UserPreferences(
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.8f,
    val soundProfile: String = "MECHANICAL_BLUE",
    val graphicsQuality: GraphicsQuality = GraphicsQuality.AUTO,
    val hapticsEnabled: Boolean = true,
    val showFingerHints: Boolean = true,
    val autoPlayDemo: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val keyboardLayout: KeyboardLayout = KeyboardLayout.QWERTY,
    val language: String = "ru"
)

enum class GraphicsQuality(val label: String) {
    LOW("Низкое (быстрее)"),
    MEDIUM("Среднее"),
    HIGH("Высокое (красивее)"),
    AUTO("Авто")
}

enum class ThemeMode(val label: String) {
    SYSTEM("По системе"),
    DARK("Тёмная"),
    LIGHT("Светлая")
}

enum class KeyboardLayout(val label: String) {
    QWERTY("QWERTY"),
    QWERTZ("QWERTZ"),
    AZERTY("AZERTY"),
    DVORAK("Dvorak"),
    COLEMAK("Colemak")
}

/** Прогресс пользователя по урокам */
@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val lessonId: String,
    val completed: Boolean = false,
    val starsEarned: Int = 0, // 0-3 звезды
    val bestWpm: Float = 0f,
    val bestAccuracy: Float = 0f,
    val totalAttempts: Int = 0,
    val lastAttemptTime: Long = 0,
    val completedAt: Long = 0
)

/** Статистика по упражнению */
@Entity(tableName = "exercise_stats")
data class ExerciseStats(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lessonId: String,
    val exerciseIndex: Int,
    val wpm: Float,
    val accuracy: Float,
    val errors: Int,
    val keystrokes: Int,
    val durationMs: Long,
    val completed: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

/** Ежедневная статистика */
@Entity(tableName = "daily_stats")
data class DailyStats(
    @PrimaryKey val date: String, // yyyy-MM-dd
    val totalTimeMs: Long = 0,
    val lessonsCompleted: Int = 0,
    val exercisesCompleted: Int = 0,
    val avgWpm: Float = 0f,
    val avgAccuracy: Float = 0f,
    val totalKeystrokes: Int = 0,
    val totalErrors: Int = 0
)

/** Достижения */
@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val iconRes: String,
    val unlocked: Boolean = false,
    val unlockedAt: Long = 0,
    val progress: Float = 0f, // 0-1
    val targetValue: Float = 1f
)

/** Урок обучения */
@Serializable
data class Lesson(
    val id: String,
    val title: String,
    val description: String,
    val difficulty: Difficulty,
    val order: Int,
    val exercises: List<Exercise>,
    val requiredKeys: List<String> = emptyList(),
    val unlockRequirements: List<String> = emptyList() // ID предыдущих уроков
)

/** Упражнение внутри урока */
@Serializable
data class Exercise(
    val id: String,
    val type: ExerciseType,
    val title: String,
    val description: String,
    val targetKeys: List<String>,
    val targetSequence: List<List<String>>, // Шаги: [[CTRL, C], [V]] = Ctrl+C, потом V
    val fingerHints: Map<String, Finger>, // keyId -> Finger
    val timeLimitSec: Int? = null,
    val minAccuracy: Float = 0.8f,
    val minWpm: Float = 0f,
    val starsCriteria: StarsCriteria = StarsCriteria()
)

/** Критерии получения звёзд */
@Serializable
data class StarsCriteria(
    val oneStarWpm: Float = 10f,
    val oneStarAccuracy: Float = 0.7f,
    val twoStarWpm: Float = 25f,
    val twoStarAccuracy: Float = 0.85f,
    val threeStarWpm: Float = 45f,
    val threeStarAccuracy: Float = 0.95f
)

enum class Difficulty(val label: String, val color: Int) {
    BEGINNER("Новичок", 0xFF4CC36B),
    BASIC("Базовый", 0xFF7C5CFF),
    INTERMEDIATE("Средний", 0xFFFFB84D),
    ADVANCED("Продвинутый", 0xFFFF5A6E),
    EXPERT("Эксперт", 0xFFA78BFA)
}

enum class ExerciseType(val label: String) {
    SINGLE_KEY("Одна клавиша"),
    KEY_COMBO("Комбинация клавиш"),
    WORD_TYPING("Печать слов"),
    SENTENCE_TYPING("Печать предложений"),
    TEXT_TYPING("Печать текста"),
    SPEED_TEST("Тест скорости")
}

/** Палец для нажатия клавиши */
enum class Finger(val label: String, val color: Int, val hand: Hand) {
    LEFT_PINKY("Левый мизинец", 0xFF7C5CFF, Hand.LEFT),
    LEFT_RING("Левый безымянный", 0xFF7C5CFF, Hand.LEFT),
    LEFT_MIDDLE("Левый средний", 0xFF7C5CFF, Hand.LEFT),
    LEFT_INDEX("Левый указательный", 0xFF7C5CFF, Hand.LEFT),
    LEFT_THUMB("Левый большой", 0xFF7C5CFF, Hand.LEFT),
    RIGHT_PINKY("Правый мизинец", 0xFFFFB84D, Hand.RIGHT),
    RIGHT_RING("Правый безымянный", 0xFFFFB84D, Hand.RIGHT),
    RIGHT_MIDDLE("Правый средний", 0xFFFFB84D, Hand.RIGHT),
    RIGHT_INDEX("Правый указательный", 0xFFFFB84D, Hand.RIGHT),
    RIGHT_THUMB("Правый большой", 0xFFFFB84D, Hand.RIGHT)
}

enum class Hand { LEFT, RIGHT }

/** Маппинг клавиш на пальцы (стандартная раскладка) */
object FingerMapping {
    private val map = mapOf<String, Finger>(
        // Левый мизинец
        "ESC" to Finger.LEFT_PINKY, "F1" to Finger.LEFT_PINKY, "F2" to Finger.LEFT_PINKY, "F3" to Finger.LEFT_PINKY, "F4" to Finger.LEFT_PINKY,
        "`" to Finger.LEFT_PINKY, "1" to Finger.LEFT_PINKY, "Q" to Finger.LEFT_PINKY, "A" to Finger.LEFT_PINKY, "Z" to Finger.LEFT_PINKY,
        "TAB" to Finger.LEFT_PINKY, "CAPS" to Finger.LEFT_PINKY, "SHIFT" to Finger.LEFT_PINKY, "CTRL" to Finger.LEFT_PINKY,
        // Левый безымянный
        "F5" to Finger.LEFT_RING, "F6" to Finger.LEFT_RING, "F7" to Finger.LEFT_RING, "F8" to Finger.LEFT_RING,
        "2" to Finger.LEFT_RING, "W" to Finger.LEFT_RING, "S" to Finger.LEFT_RING, "X" to Finger.LEFT_RING,
        // Левый средний
        "F9" to Finger.LEFT_MIDDLE, "F10" to Finger.LEFT_MIDDLE, "F11" to Finger.LEFT_MIDDLE, "F12" to Finger.LEFT_MIDDLE,
        "3" to Finger.LEFT_MIDDLE, "E" to Finger.LEFT_MIDDLE, "D" to Finger.LEFT_MIDDLE, "C" to Finger.LEFT_MIDDLE,
        // Левый указательный (много клавиш)
        "4" to Finger.LEFT_INDEX, "5" to Finger.LEFT_INDEX, "R" to Finger.LEFT_INDEX, "T" to Finger.LEFT_INDEX,
        "F" to Finger.LEFT_INDEX, "G" to Finger.LEFT_INDEX, "V" to Finger.LEFT_INDEX, "B" to Finger.LEFT_INDEX,
        // Левый большой
        "SPACE" to Finger.LEFT_THUMB, "ALT" to Finger.LEFT_THUMB, "WIN" to Finger.LEFT_THUMB,
        // Правый большой
        "SPACE" to Finger.RIGHT_THUMB, "ALT" to Finger.RIGHT_THUMB, "WIN" to Finger.RIGHT_THUMB, "MENU" to Finger.RIGHT_THUMB,
        // Правый указательный
        "6" to Finger.RIGHT_INDEX, "7" to Finger.RIGHT_INDEX, "Y" to Finger.RIGHT_INDEX, "U" to Finger.RIGHT_INDEX,
        "H" to Finger.RIGHT_INDEX, "J" to Finger.RIGHT_INDEX, "N" to Finger.RIGHT_INDEX, "M" to Finger.RIGHT_INDEX,
        // Правый средний
        "8" to Finger.RIGHT_MIDDLE, "I" to Finger.RIGHT_MIDDLE, "K" to Finger.RIGHT_MIDDLE, "," to Finger.RIGHT_MIDDLE,
        // Правый безымянный
        "9" to Finger.RIGHT_RING, "O" to Finger.RIGHT_RING, "L" to Finger.RIGHT_RING, "." to Finger.RIGHT_RING,
        // Правый мизинец
        "0" to Finger.RIGHT_PINKY, "-" to Finger.RIGHT_PINKY, "=" to Finger.RIGHT_PINKY,
        "P" to Finger.RIGHT_PINKY, "[" to Finger.RIGHT_PINKY, "]" to Finger.RIGHT_PINKY, "\\" to Finger.RIGHT_PINKY,
        ";" to Finger.RIGHT_PINKY, "'" to Finger.RIGHT_PINKY, "ENTER" to Finger.RIGHT_PINKY,
        "/" to Finger.RIGHT_PINKY, "BACKSPACE" to Finger.RIGHT_PINKY, "SHIFT" to Finger.RIGHT_PINKY,
        "CTRL" to Finger.RIGHT_PINKY
    )

    fun getFinger(keyId: String): Finger? = map[keyId.uppercase()]

    fun getAllMappings(): Map<String, Finger> = map
}