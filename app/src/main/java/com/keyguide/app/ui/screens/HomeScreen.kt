package com.keyguide.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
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
import com.keyguide.app.KeyData
import com.keyguide.app.Lessons
import com.keyguide.app.data.Achievement
import com.keyguide.app.data.FingerMapping
import com.keyguide.app.training.TrainingEngine
import com.keyguide.app.ui.components.*
import com.keyguide.app.ui.theme.KGColors

@Composable
fun HomeScreen(
    onStartTraining: () -> Unit,
    onOpenSymbols: () -> Unit,
    onOpenHotkeys: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    recentAchievements: List<Achievement>,
    tipOfDay: String
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        // Header
        Appear(0) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("КлавиГид", color = KGColors.white, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Научись печатать быстро и без ошибок",
                    color = KGColors.dim,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Main CTA - Start Training
        Appear(1) {
            PressCard(
                onClick = onStartTraining,
                modifier = Modifier.padding(top = 24.dp).fillMaxWidth(),
                color = KGColors.accent
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("▶", fontSize = 28.sp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Начать обучение", color = KGColors.white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Урок ${completedLessonsCount + 1} из $totalLessonsCount",
                                color = KGColors.white.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Quick stats
        Appear(2) {
            Row(
                modifier = Modifier.padding(top = 20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("Уроков пройдено", "$completedLessonsCount", "📚", KGColors.accent)
                StatCard("Достижений", "${recentAchievements.count { it.unlocked }}", "🏆", KGColors.amber)
            }
        }

        // Quick access cards
        Appear(3) {
            Column(modifier = Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader("Быстрый доступ")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PressCard(onClick = onOpenSymbols, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("✦", color = KGColors.accent, fontSize = 24.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Символы", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("@ № ₽ ° и др.", color = KGColors.dim, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    PressCard(onClick = onOpenHotkeys, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("⚡", color = KGColors.amber, fontSize = 24.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Горячие клавиши", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Ctrl+C, Win+D...", color = KGColors.dim, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PressCard(onClick = onOpenScanner, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📷", fontSize = 24.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Сканер", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Фото → символ", color = KGColors.dim, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    PressCard(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("⚙", color = KGColors.accent, fontSize = 24.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Настройки", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Звук, графика, тема", color = KGColors.dim, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }

        // Recent achievements
        if (recentAchievements.isNotEmpty()) {
            Appear(4) {
                Column(modifier = Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Недавно получено", color = KGColors.white, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Всего ${recentAchievements.count { it.unlocked }}", color = KGColors.dim, fontSize = 13.sp)
                    }
                    androidx.compose.foundation.lazy.LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(0.dp, 0.dp, 16.dp, 0.dp)
                    ) {
                        androidx.compose.foundation.lazy.items(recentAchievements.filter { it.unlocked }.take(5)) { achievement ->
                            Column(
                                modifier = Modifier.width(100.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AchievementIcon(unlocked = true, iconRes = achievement.iconRes)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    achievement.title,
                                    color = KGColors.white,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tip of the day
        Appear(5) {
            PressCard(
                onClick = null,
                modifier = Modifier.padding(top = 20.dp),
                color = KGColors.accentSoft
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("💡", fontSize = 18.sp)
                        Text("Совет дня", color = KGColors.amber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        tipOfDay,
                        color = KGColors.white,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        // Finger position reminder
        Appear(6) {
            Column(modifier = Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader("Положение пальцев")
                Text(
                    "Левая рука: А С Д Ф (мизинец → указательный) | Правая: J K L ; (указательный → мизинец)",
                    color = KGColors.dim,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                PressCard(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth(), color = KGColors.card) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👆", fontSize = 20.sp)
                            Column {
                                Text("Посмотреть подсказки по пальцам", color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("Включить в настройках обучения", color = KGColors.dim, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}