package com.keyguide.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keyguide.app.Lessons
import com.keyguide.app.data.ExerciseType
import com.keyguide.app.keyboard3d.FilamentKeyboard
import com.keyguide.app.keyboard3d.FilamentKeyboardView
import com.keyguide.app.training.TrainingEngine
import com.keyguide.app.training.TrainingFormat
import com.keyguide.app.training.TrainingPhase
import com.keyguide.app.ui.components.*
import com.keyguide.app.ui.theme.KGColors

@Composable
fun TrainingScreen(
    lessonId: String,
    onBack: () -> Unit,
    onLessonComplete: (Int, Float, Float) -> Unit // stars, wpm, accuracy
) {
    val lesson = Lessons.getLesson(lessonId)!!
    var currentExerciseIndex by remember { mutableStateOf(0) }
    val exercise = lesson.exercises[currentExerciseIndex]

    val engine = remember { TrainingEngine() }

    // Start lesson when screen opens
    androidx.compose.runtime.LaunchedEffect(lessonId) {
        engine.startLesson(lesson)
    }

    // Start exercise after demo
    val state = engine.state.value
    androidx.compose.runtime.LaunchedEffect(state.phase, exercise.id) {
        if (state.phase == TrainingPhase.DEMO && state.currentExercise?.id == exercise.id) {
            // Wait for demo to complete
            // The engine handles this internally
        }
        if (state.phase == TrainingPhase.PRACTICE && state.currentExercise?.id == exercise.id) {
            // Exercise started
        }
    }

    val showHelp by remember { mutableStateOf(false) }
    val showCompleteDialog by remember { mutableStateOf(false) }

    // Check for exercise completion
    if (state.phase == TrainingPhase.COMPLETE && state.currentExercise?.id == exercise.id) {
        val stars = engine.getStarsEarned()
        val stats = engine.getExerciseStats()

        // Auto-advance or show complete
        if (currentExerciseIndex < lesson.exercises.size - 1) {
            // Show completion and advance
            androidx.compose.runtime.LaunchedEffect(Unit) {
                androidx.coroutines.delay(1500)
                currentExerciseIndex++
                engine.startLesson(lesson) // Restart engine for next exercise
                engine.startExercise()
            }
        } else {
            // Lesson complete
            showCompleteDialog = true
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .statusBarsPadding()
    ) {
        // Top bar
        Column(Modifier.padding(16.dp)) {
            TopRow("${lesson.title} · Упражнение ${currentExerciseIndex + 1}/${lesson.exercises.size}", onBack)

            // Progress
            ProgressBar(
                progress = (currentExerciseIndex.toFloat() + (if (state.phase == TrainingPhase.COMPLETE) 1f else 0f)) / lesson.exercises.size,
                modifier = Modifier.padding(top = 8.dp).fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Упражнение ${currentExerciseIndex + 1} из ${lesson.exercises.size}: ${exercise.title}",
                color = KGColors.dim,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Exercise description
        Appear(0) {
            PressCard(
                onClick = null,
                modifier = Modifier.padding(horizontal = 16.dp, top = 8.dp).fillMaxWidth(),
                color = KGColors.card
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(exercise.description, color = KGColors.white, fontSize = 14.sp)
                    if (exercise.type == ExerciseType.SPEED_TEST) {
                        Spacer(Modifier.height(8.dp))
                        Text("Время: 1 минута. Печатай максимально быстро и точно.", color = KGColors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Finger hints
        if (exercise.fingerHints.isNotEmpty()) {
            Appear(1) {
                PressCard(
                    onClick = null,
                    modifier = Modifier.padding(horizontal = 16.dp, top = 8.dp).fillMaxWidth(),
                    color = KGColors.accentSoft
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Какие пальцы использовать:", color = KGColors.amber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            exercise.fingerHints.entries.forEach { (key, finger) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(finger.color)
                                    ) {
                                        Text(key, color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
                                    }
                                    Text(finger.label, color = KGColors.dim, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.width(56.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3D Keyboard - use FilamentKeyboard for both DEMO and PRACTICE
        Appear(2) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .weight(1f)
            ) {
                val demoKeys = exercise.targetSequence.flatten()
                val highlightedKeys = mutableSetOf<String>()
                if (state.phase == TrainingPhase.PRACTICE) {
                    exercise.targetSequence.getOrNull(state.stepIndex)?.forEach { highlightedKeys.add(it) }
                }

                FilamentKeyboard(
                    modifier = Modifier.fillMaxSize(),
                    keys = exercise.targetKeys,
                    highlightedKeys = highlightedKeys,
                    onKeyPress = { keyId ->
                        when (engine.onKeyPressed(keyId)) {
                            com.keyguide.app.training.KeyPressResult.CORRECT -> true
                            com.keyguide.app.training.KeyPressResult.EXERCISE_COMPLETE -> true
                            com.keyguide.app.training.KeyPressResult.ERROR -> false
                            else -> false
                        }
                    },
                    onKeyRelease = { keyId ->
                        engine.onKeyReleased(keyId)
                    },
                    showDemo = (state.phase == TrainingPhase.DEMO),
                    demoKeys = demoKeys,
                    practiceMode = (state.phase == TrainingPhase.PRACTICE),
                    practiceIndex = state.stepIndex,
                    graphicsQuality = FilamentKeyboardView.GraphicsQuality.AUTO
                )
            }
        }

        // Stats during practice
        if (state.phase == TrainingPhase.PRACTICE) {
            Appear(3) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, top = 8.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("WPM", TrainingFormat.formatWpm(state.wpm), "", KGColors.accent)
                    StatCard("Точность", TrainingFormat.formatAccuracy(state.accuracy), "", KGColors.success)
                    StatCard("Ошибки", "${state.errors}", "", if (state.errors > 0) KGColors.error else KGColors.dim)
                }
            }
        }

        // Help button
        Appear(4) {
            PressCard(
                onClick = { /* showHelp = true */ },
                modifier = Modifier.padding(horizontal = 16.dp, top = 8.dp, bottom = 16.dp).fillMaxWidth(),
                color = KGColors.card
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("❓", fontSize = 20.sp)
                    Column {
                        Text("Не получается?", color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Показать подсказки по раскладке и модификаторам", color = KGColors.dim, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    // Lesson complete dialog
    if (showCompleteDialog) {
        val totalStars = (0 until lesson.exercises.size).sumOf { i ->
            // In real app, we'd track stars per exercise
            1
        }
        AlertDialog(
            onDismissRequest = { /* showCompleteDialog = false */ },
            title = { Text("Урок пройден! 🎉", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Ты завершил урок «${lesson.title}»", fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
                    Text("Звёзд получено: $totalStars из ${lesson.exercises.size * 3}", fontSize = 14.sp, color = KGColors.amber, modifier = Modifier.padding(bottom = 8.dp))
                    Text("Средняя скорость: ${TrainingFormat.formatWpm(state.wpm)}", fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
                    Text("Точность: ${TrainingFormat.formatAccuracy(state.accuracy)}", fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
                }
            },
            confirmButton = {
                Button(onClick = { onLessonComplete(totalStars, state.wpm, state.accuracy) }) {
                    Text("К списку уроков", color = KGColors.white)
                }
            }
        )
    }
}