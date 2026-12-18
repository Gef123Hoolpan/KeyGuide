package com.keyguide.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keyguide.app.Lessons
import com.keyguide.app.data.Difficulty
import com.keyguide.app.data.UserProgress
import com.keyguide.app.ui.components.*
import com.keyguide.app.ui.theme.KGColors

@Composable
fun LessonsScreen(
    onBack: () -> Unit,
    onLessonClick: (String) -> Unit,
    completedLessons: Set<String>,
    lessonProgress: Map<String, UserProgress>
) {
    val lessons = Lessons.getAllLessons()
    val availableLessons = Lessons.getAvailableLessons(completedLessons)

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .statusBarsPadding()
    ) {
        // Header
        Column(Modifier.padding(16.dp)) {
            Appear(0) { TopRow("Уроки", onBack) }
            Appear(1) {
                ProgressBar(
                    progress = completedLessons.size.toFloat() / lessons.size,
                    modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
                    height = 8.dp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Пройдено ${completedLessons.size} из ${lessons.size} уроков",
                    color = KGColors.dim,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Lessons list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(lessons) { lesson ->
                val isCompleted = lesson.id in completedLessons
                val isAvailable = lesson.id in availableLessons
                val progress = lessonProgress[lesson.id]
                val stars = progress?.starsEarned ?: 0

                val lessonColor = when (lesson.difficulty) {
                    Difficulty.BEGINNER -> KGColors.success
                    Difficulty.BASIC -> KGColors.accent
                    Difficulty.INTERMEDIATE -> KGColors.amber
                    Difficulty.ADVANCED -> KGColors.error
                    Difficulty.EXPERT -> Color(0xFFA78BFA)
                }

                val cardColor = if (isAvailable) KGColors.card else KGColors.cardLight.copy(alpha = 0.5f)

                PressCard(
                    onClick = if (isAvailable) { onLessonClick(lesson.id) } else null,
                    modifier = Modifier.fillMaxWidth(),
                    color = cardColor
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Difficulty indicator
                                    Box(
                                        Modifier
                                            .size(10.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(lessonColor)
                                    )
                                    Text(
                                        lesson.difficulty.label,
                                        color = lessonColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text("Урок ${lesson.order}", color = KGColors.dim, fontSize = 12.sp)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(lesson.title, color = if (isAvailable) KGColors.white else KGColors.dim, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(lesson.description, color = KGColors.dim, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                            // Stars
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                (1..3).forEach { star ->
                                    Text(
                                        if (star <= stars) "★" else "☆",
                                        color = if (star <= stars) KGColors.amber else KGColors.dim.copy(alpha = 0.3f),
                                        fontSize = 16.sp
                                    )
                                }
                                if (isCompleted) {
                                    Spacer(Modifier.width(8.dp))
                                    Text("✓", color = KGColors.success, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                } else if (!isAvailable) {
                                    Text("🔒", fontSize = 18.sp)
                                }
                            }
                        }
                        if (isAvailable && !isCompleted) {
                            Spacer(Modifier.height(8.dp))
                            Text("Нажми, чтобы начать", color = lessonColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}