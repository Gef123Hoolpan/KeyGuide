package com.keyguide.app.training

import com.keyguide.app.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.concurrent.TimeUnit

/** Состояние тренировки */
data class TrainingState(
    val lesson: Lesson? = null,
    val currentExercise: Exercise? = null,
    val phase: TrainingPhase = TrainingPhase.IDLE,
    val stepIndex: Int = 0,
    val keyIndex: Int = 0,
    val pressedKeys: Set<String> = emptySet(),
    val correctKeys: Set<String> = emptySet(),
    val errors: Int = 0,
    val totalKeystrokes: Int = 0,
    val startTimeMs: Long = 0,
    val lastKeystrokeTime: Long = 0,
    val wpm: Float = 0f,
    val accuracy: Float = 0f,
    val isComplete: Boolean = false,
    val showHelp: Boolean = false,
    val errorMessage: String? = null
)

enum class TrainingPhase {
    IDLE,           // Ожидание начала
    DEMO,           // Демонстрация (показ на 3D клавиатуре)
    PRACTICE,       // Пользователь нажимает
    COMPLETE,       // Упражнение завершено
    LESSON_COMPLETE // Урок завершён
}

/** Движок обучения: управляет состоянием, валидирует нажатия, считает статистику */
class TrainingEngine {

    private val _state = MutableStateFlow(TrainingState())
    val state = _state.asStateFlow().distinctUntilChanged()

    private var lessonStartTime = 0L
    private var exerciseStartTime = 0L

    /** Начать урок */
    fun startLesson(lesson: Lesson) {
        lessonStartTime = System.currentTimeMillis()
        _state.value = TrainingState(
            lesson = lesson,
            currentExercise = lesson.exercises.firstOrNull(),
            phase = TrainingPhase.DEMO,
            startTimeMs = lessonStartTime
        )
    }

    /** Начать текущее упражнение (после демо) */
    fun startExercise() {
        val currentState = _state.value
        val exercise = currentState.currentExercise
        if (exercise == null) return

        exerciseStartTime = System.currentTimeMillis()
        _state.value = currentState.copy(
            phase = TrainingPhase.PRACTICE,
            stepIndex = 0,
            keyIndex = 0,
            pressedKeys = emptySet(),
            correctKeys = emptySet(),
            errors = 0,
            totalKeystrokes = 0,
            startTimeMs = exerciseStartTime
        )
    }

    /** Обработать нажатие клавиши */
    fun onKeyPressed(keyId: String): KeyPressResult {
        val currentState = _state.value
        val exercise = currentState.currentExercise
        if (exercise == null || currentState.phase != TrainingPhase.PRACTICE) {
            return KeyPressResult.IGNORED
        }

        val now = System.currentTimeMillis()
        val targetStep = getCurrentTargetStep(exercise, currentState.stepIndex)
        if (targetStep == null) {
            return KeyPressResult.EXERCISE_COMPLETE
        }

        val isCorrect = keyId in targetStep
        val newTotalKeystrokes = currentState.totalKeystrokes + 1
        val newPressedKeys = currentState.pressedKeys + keyId
        val newCorrectKeys = if (isCorrect) currentState.correctKeys + keyId else currentState.correctKeys
        val newErrors = if (!isCorrect) currentState.errors + 1 else currentState.errors

        // Проверяем, завершён ли текущий шаг (все клавиши шага нажаты)
        val stepComplete = targetStep.all { it in newPressedKeys }

        var newStepIndex = currentState.stepIndex
        var newKeyIndex = currentState.keyIndex
        var newPhase = currentState.phase
        var isExerciseComplete = false

        if (stepComplete) {
            // Переход к следующему шагу
            newStepIndex++
            newKeyIndex = 0
            if (newStepIndex >= exercise.targetSequence.size) {
                // Упражнение завершено
                isExerciseComplete = true
                newPhase = TrainingPhase.COMPLETE
            }
        }

        val newState = currentState.copy(
            stepIndex = newStepIndex,
            keyIndex = newKeyIndex,
            pressedKeys = newPressedKeys,
            correctKeys = newCorrectKeys,
            errors = newErrors,
            totalKeystrokes = newTotalKeystrokes,
            lastKeystrokeTime = now,
            wpm = calculateWpm(newTotalKeystrokes, now),
            accuracy = calculateAccuracy(newCorrectKeys.size, newTotalKeystrokes),
            isComplete = isExerciseComplete,
            errorMessage = if (!isCorrect) "Не та клавиша: $keyId. Попробуй ещё раз." else null
        )

        _state.value = newState

        return if (isCorrect) {
            if (isExerciseComplete) KeyPressResult.EXERCISE_COMPLETE else KeyPressResult.CORRECT
        } else {
            KeyPressResult.ERROR
        }
    }

    /** Обработать отпускание клавиши */
    fun onKeyReleased(keyId: String) {
        val currentState = _state.value
        if (currentState.phase != TrainingPhase.PRACTICE) return

        val newPressedKeys = currentState.pressedKeys - keyId
        _state.value = currentState.copy(pressedKeys = newPressedKeys)
    }

    /** Получить текущий целевой шаг */
    private fun getCurrentTargetStep(exercise: Exercise, stepIndex: Int): List<String>? {
        return if (stepIndex < exercise.targetSequence.size) {
            exercise.targetSequence[stepIndex]
        } else null
    }

    /** Получить следующий ожидаемый ключ для подсветки */
    fun getNextExpectedKey(): String? {
        val state = _state.value
        val exercise = state.currentExercise
        if (exercise == null || state.phase != TrainingPhase.PRACTICE) return null

        val targetStep = getCurrentTargetStep(exercise, state.stepIndex)
        return targetStep?.firstOrNull { it !in state.pressedKeys }
    }

    /** Получить все ключи текущего шага */
    fun getCurrentStepKeys(): List<String> {
        val state = _state.value
        val exercise = state.currentExercise
        if (exercise == null) return emptyList()
        return getCurrentTargetStep(exercise, state.stepIndex) ?: emptyList()
    }

    /** Получить палец для клавиши */
    fun getFingerForKey(keyId: String): Finger? {
        val exercise = _state.value.currentExercise
        return exercise?.fingerHints[keyId] ?: FingerMapping.getFinger(keyId)
    }

    /** Перейти к следующему упражнению */
    fun nextExercise(): Boolean {
        val currentState = _state.value
        val lesson = currentState.lesson
        if (lesson == null) return false

        val currentIndex = lesson.exercises.indexOfFirst { it.id == currentState.currentExercise?.id }
        val nextIndex = currentIndex + 1

        if (nextIndex < lesson.exercises.size) {
            val nextExercise = lesson.exercises[nextIndex]
            _state.value = currentState.copy(
                currentExercise = nextExercise,
                phase = TrainingPhase.DEMO,
                stepIndex = 0,
                keyIndex = 0,
                pressedKeys = emptySet(),
                correctKeys = emptySet(),
                errors = 0,
                totalKeystrokes = 0,
                isComplete = false,
                errorMessage = null
            )
            return true
        } else {
            // Урок завершён
            _state.value = currentState.copy(
                phase = TrainingPhase.LESSON_COMPLETE,
                isComplete = true
            )
            return false
        }
    }

    /** Повторить текущее упражнение */
    fun repeatExercise() {
        val currentState = _state.value
        val exercise = currentState.currentExercise
        if (exercise == null) return

        _state.value = currentState.copy(
            phase = TrainingPhase.DEMO,
            stepIndex = 0,
            keyIndex = 0,
            pressedKeys = emptySet(),
            correctKeys = emptySet(),
            errors = 0,
            totalKeystrokes = 0,
            isComplete = false,
            errorMessage = null
        )
    }

    /** Показать справку */
    fun toggleHelp() {
        _state.value = _state.value.copy(showHelp = !_state.value.showHelp)
    }

    /** Рассчитать WPM (words per minute) */
    private fun calculateWpm(keystrokes: Int, now: Long): Float {
        val state = _state.value
        val elapsedMinutes = (now - state.startTimeMs) / 60000f
        if (elapsedMinutes <= 0) return 0f
        // Стандарт: 5 нажатий = 1 слово
        val words = keystrokes / 5f
        return words / elapsedMinutes
    }

    /** Рассчитать точность */
    private fun calculateAccuracy(correct: Int, total: Int): Float {
        if (total == 0) return 1f
        return correct.toFloat() / total
    }

    /** Получить статистику упражнения */
    fun getExerciseStats(): ExerciseStats? {
        val state = _state.value
        val exercise = state.currentExercise
        val lesson = state.lesson
        if (exercise == null || lesson == null) return null

        val exerciseIndex = lesson.exercises.indexOf(exercise)
        val duration = System.currentTimeMillis() - state.startTimeMs

        return ExerciseStats(
            lessonId = lesson.id,
            exerciseIndex = exerciseIndex,
            wpm = state.wpm,
            accuracy = state.accuracy,
            errors = state.errors,
            keystrokes = state.totalKeystrokes,
            durationMs = duration,
            completed = state.phase == TrainingPhase.COMPLETE || state.phase == TrainingPhase.LESSON_COMPLETE
        )
    }

    /** Получить звёзды за упражнение */
    fun getStarsEarned(): Int {
        val state = _state.value
        val exercise = state.currentExercise
        if (exercise == null) return 0

        val criteria = exercise.starsCriteria
        return when {
            state.wpm >= criteria.threeStarWpm && state.accuracy >= criteria.threeStarAccuracy -> 3
            state.wpm >= criteria.twoStarWpm && state.accuracy >= criteria.twoStarAccuracy -> 2
            state.wpm >= criteria.oneStarWpm && state.accuracy >= criteria.oneStarAccuracy -> 1
            else -> 0
        }
    }

    /** Сбросить движок */
    fun reset() {
        _state.value = TrainingState()
    }
}

/** Результат нажатия клавиши */
enum class KeyPressResult {
    CORRECT,      // Правильная клавиша
    ERROR,        // Неправильная клавиша
    EXERCISE_COMPLETE, // Упражнение завершено
    IGNORED       // Игнорировано (не в фазе практики)
}

/** Вспомогательные функции для форматирования */
object TrainingFormat {
    fun formatWpm(wpm: Float): String = "%.0f WPM".format(wpm)
    fun formatAccuracy(accuracy: Float): String = "%.1f%%".format(accuracy * 100)
    fun formatTime(ms: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(ms)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
        return "%d:%02d".format(minutes, seconds)
    }
    fun formatDuration(ms: Long): String {
        if (ms < 1000) return "${ms}мс"
        val seconds = ms / 1000
        if (seconds < 60) return "${seconds}с"
        val minutes = seconds / 60
        val secs = seconds % 60
        return "${minutes}м ${secs}с"
    }
}