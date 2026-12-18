package com.keyguide.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keyguide.app.data.Achievement
import com.keyguide.app.data.DailyStats
import com.keyguide.app.data.ExerciseStats
import com.keyguide.app.data.UserProgress
import com.keyguide.app.training.TrainingFormat
import com.keyguide.app.ui.components.*
import com.keyguide.app.ui.theme.KGColors

@Composable
fun StatsScreen(
    onBack: () -> Unit,
    totalTimeMs: Long,
    totalLessonsCompleted: Int,
    avgWpm: Float,
    avgAccuracy: Float,
    recentDailyStats: List<DailyStats>,
    completedLessons: List<UserProgress>,
    recentExercises: List<ExerciseStats>,
    achievements: List<Achievement>
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(bottom = 100.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            TopRow("Статистика", onBack)

            // Main stats
            Appear(0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("Время", TrainingFormat.formatDuration(totalTimeMs), "⏱", KGColors.accent)
                    StatCard("Уроков", "$totalLessonsCompleted", "📚", KGColors.success)
                }
            }

            Appear(1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("Средний WPM", TrainingFormat.formatWpm(avgWpm), "⚡", KGColors.amber)
                    StatCard("Точность", TrainingFormat.formatAccuracy(avgAccuracy), "🎯", KGColors.success)
                }
            }

            // Daily activity
            if (recentDailyStats.isNotEmpty()) {
                Appear(2) {
                    SectionHeader("Активность за последние дни")
                }
                Appear(3) {
                    PressCard(onClick = null, color = KGColors.card) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            androidx.compose.foundation.layout.Row(
                                modifier = Modifier.fillMaxWidth().height(120.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                val maxTime = recentDailyStats.maxByOrNull { it.totalTimeMs }?.totalTimeMs ?: 1
                                recentDailyStats.take(7).reversed().forEach { day ->
                                    val height = (day.totalTimeMs.toFloat() / maxTime * 100).coerceIn(4f, 100f).dp
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(height)
                                            .background(KGColors.accent)
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom
                                    ) {
                                        Text(
                                            TrainingFormat.formatDuration(day.totalTimeMs),
                                            color = KGColors.white,
                                            fontSize = 8.sp,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                recentDailyStats.take(7).reversed().forEach { day ->
                                    Text(
                                        day.date.substring(5), // MM-dd
                                        color = KGColors.dim,
                                        fontSize = 10.sp,
                                        modifier = Modifier.weight(1f).align(Alignment.CenterHorizontally)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Completed lessons
            if (completedLessons.isNotEmpty()) {
                Appear(4) { SectionHeader("Пройденные уроки") }
                Appear(5) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(completedLessons.take(10)) { progress ->
                            PressCard(onClick = null, color = KGColors.card) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Урок ${progress.lessonId}", color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "WPM: ${TrainingFormat.formatWpm(progress.bestWpm)} · Точность: ${TrainingFormat.formatAccuracy(progress.bestAccuracy)}",
                                            color = KGColors.dim,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        (1..3).forEach { star ->
                                            Text(
                                                if (star <= progress.starsEarned) "★" else "☆",
                                                color = if (star <= progress.starsEarned) KGColors.amber else KGColors.dim.copy(alpha = 0.3f),
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent exercises
            if (recentExercises.isNotEmpty()) {
                Appear(6) { SectionHeader("Последние упражнения") }
                Appear(7) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recentExercises.take(10)) { stat ->
                            PressCard(onClick = null, color = KGColors.card) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Упражнение ${stat.exerciseIndex + 1}", color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${TrainingFormat.formatWpm(stat.wpm)} · ${TrainingFormat.formatAccuracy(stat.accuracy)} · Ошибки: ${stat.errors}",
                                            color = KGColors.dim,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Text(
                                        if (stat.completed) "✓" else "✗",
                                        color = if (stat.completed) KGColors.success else KGColors.error,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Achievements
            if (achievements.isNotEmpty()) {
                Appear(8) { SectionHeader("Достижения (${achievements.count { it.unlocked }}/${achievements.size})") }
                Appear(9) {
                    PressCard(onClick = null, color = KGColors.card) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(0.dp, 0.dp, 16.dp, 0.dp)
                            ) {
                                androidx.compose.foundation.lazy.items(achievements) { achievement ->
                                    Column(
                                        modifier = Modifier.width(100.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        AchievementIcon(unlocked = achievement.unlocked, iconRes = achievement.iconRes)
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            achievement.title,
                                            color = if (achievement.unlocked) KGColors.white else KGColors.dim,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                        if (!achievement.unlocked) {
                                            ProgressBar(
                                                progress = achievement.progress,
                                                modifier = Modifier.padding(top = 4.dp).width(80.dp),
                                                height = 3.dp,
                                                color = KGColors.accent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}