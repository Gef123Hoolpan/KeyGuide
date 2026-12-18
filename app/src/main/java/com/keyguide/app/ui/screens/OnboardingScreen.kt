package com.keyguide.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import com.keyguide.app.ui.components.*
import com.keyguide.app.ui.theme.KGColors

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit
) {
    var currentPage by remember { mutableStateOf(0) }
    val pages = listOf(
        OnboardingPage(
            icon = "⌨️",
            title = "Добро пожаловать в КлавиГид!",
            description = "Приложение научит тебя печатать быстро и без ошибок — даже если ты никогда не учился.",
            buttonText = "Далее"
        ),
        OnboardingPage(
            icon = "👆",
            title = "Слепой десятипальцевый метод",
            description = "Каждому пальцу — свои клавиши. Большие пальцы — пробел. Мы покажем, какой палец где нажимает.",
            buttonText = "Далее"
        ),
        OnboardingPage(
            icon = "🎮",
            title = "Интерактивная 3D-клавиатура",
            description = "Полноценная объёмная клавиатура в 3D. Крути, приближай, нажимай — клавиши двигаются реалистично с звуком и вибрацией.",
            buttonText = "Далее"
        ),
        OnboardingPage(
            icon = "📚",
            title = "Пошаговые уроки",
            description = "От простых клавиш к сложным комбинациям: Ctrl+C, Win+D, Alt+Tab, символы @ № ₽ и многое другое. Каждый урок — 2-5 минут.",
            buttonText = "Далее"
        ),
        OnboardingPage(
            icon = "🏆",
            title = "Прогресс и достижения",
            description = "Отслеживай скорость (WPM), точность, получай звёзды за уроки и разблокируй достижения. Твой прогресс сохраняется автоматически.",
            buttonText = "Начать обучение"
        )
    )

    val page = pages[currentPage]

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .statusBarsPadding()
    ) {
        // Skip button
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (currentPage < pages.lastIndex) {
                Text("Пропустить", color = KGColors.dim, fontSize = 14.sp, modifier = Modifier
                    .fillMaxWidth()
                    .clickable { currentPage = pages.lastIndex }
                    .padding(16.dp)
                    .align(Alignment.CenterHorizontally)
                )
            }
        }

        // Page indicator
        Row(
            modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            pages.indices.forEach { index ->
                Box(
                    modifier = Modifier
                        .size(if (index == currentPage) 24.dp else 8.dp, 8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (index == currentPage) KGColors.accent else KGColors.cardLight)
                        .animateContentSize()
                )
            }
        }

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(page.icon, fontSize = 80.sp)
            Spacer(Modifier.height(32.dp))
            Text(page.title, color = KGColors.white, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Text(page.description, color = KGColors.dim, fontSize = 16.sp, textAlign = TextAlign.Center, lineHeight = 24.sp)
        }

        // Button
        PressCard(
            onClick = {
                if (currentPage < pages.lastIndex) {
                    currentPage++
                } else {
                    onFinish()
                }
            },
            modifier = Modifier.padding(horizontal = 24.dp, bottom = 32.dp).fillMaxWidth(),
            color = KGColors.accent
        ) {
            Text(page.buttonText, color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).align(Alignment.CenterHorizontally))
        }
    }
}

private data class OnboardingPage(
    val icon: String,
    val title: String,
    val description: String,
    val buttonText: String
)