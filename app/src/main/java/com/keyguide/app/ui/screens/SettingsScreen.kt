package com.keyguide.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keyguide.app.data.GraphicsQuality
import com.keyguide.app.data.KeyboardLayout
import com.keyguide.app.data.SoundManager
import com.keyguide.app.data.ThemeMode
import com.keyguide.app.data.UserPreferences
import com.keyguide.app.sound.SoundManager
import com.keyguide.app.ui.components.*
import com.keyguide.app.ui.theme.KGColors

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    preferences: UserPreferences,
    onPreferencesChange: (UserPreferences) -> Unit,
    soundManager: SoundManager
) {
    var soundVolume by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(preferences.soundVolume) }
    var soundEnabled by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(preferences.soundEnabled) }
    var hapticsEnabled by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(preferences.hapticsEnabled) }
    var showFingerHints by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(preferences.showFingerHints) }
    var autoPlayDemo by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(preferences.autoPlayDemo) }
    var selectedProfile by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(preferences.soundProfile) }
    var selectedQuality by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(preferences.graphicsQuality) }
    var selectedTheme by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(preferences.themeMode) }
    var selectedLayout by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(preferences.keyboardLayout) }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(bottom = 100.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            TopRow("Настройки", onBack)

            // Sound section
            Appear(0) { SectionHeader("Звук", "Настройки звука нажатий клавиш") }

            Appear(1) {
                PressCard(onClick = null, color = KGColors.card) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Звук клавиш", color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("Механический клик при нажатии", color = KGColors.dim, fontSize = 12.sp)
                            }
                            Switch(
                                checked = soundEnabled,
                                onCheckedChange = { soundEnabled = it },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    checkedThumbColor = KGColors.accent,
                                    checkedTrackColor = KGColors.accent.copy(alpha = 0.3f),
                                    uncheckedThumbColor = KGColors.dim,
                                    uncheckedTrackColor = KGColors.cardLight
                                )
                            )
                        }
                    }
                }
            }

            if (soundEnabled) {
                Appear(2) {
                    PressCard(onClick = null, color = KGColors.card) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Громкость: ${(soundVolume * 100).toInt()}%", color = KGColors.white, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp).fillMaxWidth())
                            androidx.compose.material3.Slider(
                                value = soundVolume,
                                onValueChange = { soundVolume = it },
                                modifier = Modifier.fillMaxWidth(),
                                colors = androidx.compose.material3.SliderDefaults.colors(
                                    activeTrackColor = KGColors.accent,
                                    activeTickColor = KGColors.accent,
                                    inactiveTrackColor = KGColors.cardLight,
                                    inactiveTickColor = KGColors.dim.copy(alpha = 0.3f),
                                    thumbColor = KGColors.accent
                                )
                            )
                        }
                    }
                }

                Appear(3) {
                    PressCard(onClick = null, color = KGColors.card) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Профиль звука", color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SoundManager.SoundProfile.values().forEach { profile ->
                                    val isSelected = selectedProfile == profile.name
                                    PressCard(
                                        onClick = { selectedProfile = profile.name },
                                        color = if (isSelected) KGColors.accentSoft else KGColors.cardLight,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(profile.name, color = if (isSelected) KGColors.accent else KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                                Text(profile.description, color = KGColors.dim, fontSize = 12.sp)
                                            }
                                            if (isSelected) {
                                                Text("✓", color = KGColors.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Appear(4) {
                    PressCard(onClick = { soundManager.playKeyClick() }, color = KGColors.accent) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🔊", fontSize = 20.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("Послушать текущий звук", color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Haptics
            Appear(5) {
                SectionHeader("Вибрация", "Тактильная отдача при нажатиях")
            }
            Appear(6) {
                PressCard(onClick = null, color = KGColors.card) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Вибрация при нажатии", color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("Лёгкая отдача для реализма", color = KGColors.dim, fontSize = 12.sp)
                            }
                            Switch(
                                checked = hapticsEnabled,
                                onCheckedChange = { hapticsEnabled = it },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    checkedThumbColor = KGColors.accent,
                                    checkedTrackColor = KGColors.accent.copy(alpha = 0.3f),
                                    uncheckedThumbColor = KGColors.dim,
                                    uncheckedTrackColor = KGColors.cardLight
                                )
                            )
                        }
                    }
                }
            }

            // Training section
            Appear(7) { SectionHeader("Обучение", "Настройки процесса обучения") }

            Appear(8) {
                PressCard(onClick = null, color = KGColors.card) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Подсказки по пальцам", color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("Показывать, какой палец нажимает клавишу", color = KGColors.dim, fontSize = 12.sp)
                            }
                            Switch(
                                checked = showFingerHints,
                                onCheckedChange = { showFingerHints = it },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    checkedThumbColor = KGColors.accent,
                                    checkedTrackColor = KGColors.accent.copy(alpha = 0.3f),
                                    uncheckedThumbColor = KGColors.dim,
                                    uncheckedTrackColor = KGColors.cardLight
                                )
                            )
                        }
                    }
                }
            }

            Appear(9) {
                PressCard(onClick = null, color = KGColors.card) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Авто-демонстрация", color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("Показывать 3D-демо перед каждым упражнением", color = KGColors.dim, fontSize = 12.sp)
                            }
                            Switch(
                                checked = autoPlayDemo,
                                onCheckedChange = { autoPlayDemo = it },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    checkedThumbColor = KGColors.accent,
                                    checkedTrackColor = KGColors.accent.copy(alpha = 0.3f),
                                    uncheckedThumbColor = KGColors.dim,
                                    uncheckedTrackColor = KGColors.cardLight
                                )
                            )
                        }
                    }
                }
            }

            // Graphics section
            Appear(10) { SectionHeader("Графика", "Качество 3D-рендеринга") }

            Appear(11) {
                PressCard(onClick = null, color = KGColors.card) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Качество графики", color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GraphicsQuality.values().forEach { quality ->
                                val isSelected = selectedQuality == quality
                                PressCard(
                                    onClick = { selectedQuality = quality },
                                    color = if (isSelected) KGColors.accentSoft else KGColors.cardLight,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(quality.label, color = if (isSelected) KGColors.accent else KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                when (quality) {
                                                    GraphicsQuality.LOW -> "Максимальная производительность"
                                                    GraphicsQuality.MEDIUM -> "Баланс качества и скорости"
                                                    GraphicsQuality.HIGH -> "Лучшее качество (требует мощный GPU)"
                                                    GraphicsQuality.AUTO -> "Автоматически под устройство"
                                                },
                                                color = KGColors.dim, fontSize = 12.sp
                                            )
                                        }
                                        if (isSelected) Text("✓", color = KGColors.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Theme section
            Appear(12) { SectionHeader("Внешний вид", "Тема и раскладка") }

            Appear(13) {
                PressCard(onClick = null, color = KGColors.card) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Тема", color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.values().forEach { theme ->
                                val isSelected = selectedTheme == theme
                                PressCard(
                                    onClick = { selectedTheme = theme },
                                    color = if (isSelected) KGColors.accentSoft else KGColors.cardLight,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(theme.label, color = if (isSelected) KGColors.accent else KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        if (isSelected) Text("✓", color = KGColors.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Appear(14) {
                PressCard(onClick = null, color = KGColors.card) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Раскладка клавиатуры", color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeyboardLayout.values().forEach { layout ->
                                val isSelected = selectedLayout == layout
                                PressCard(
                                    onClick = { selectedLayout = layout },
                                    color = if (isSelected) KGColors.accentSoft else KGColors.cardLight,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(layout.label, color = if (isSelected) KGColors.accent else KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        if (isSelected) Text("✓", color = KGColors.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Save button
            Appear(15) {
                PressCard(
                    onClick = {
                        onPreferencesChange(preferences.copy(
                            soundEnabled = soundEnabled,
                            soundVolume = soundVolume,
                            soundProfile = selectedProfile,
                            graphicsQuality = selectedQuality,
                            hapticsEnabled = hapticsEnabled,
                            showFingerHints = showFingerHints,
                            autoPlayDemo = autoPlayDemo,
                            themeMode = selectedTheme,
                            keyboardLayout = selectedLayout
                        ))
                    },
                    modifier = Modifier.padding(top = 24.dp).fillMaxWidth(),
                    color = KGColors.accent
                ) {
                    Text("Сохранить настройки", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).align(Alignment.CenterHorizontally))
                }
            }

            // Danger zone
            Appear(16) {
                Column(modifier = Modifier.padding(top = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader("Опасная зона")
                    PressCard(onClick = { /* reset progress */ }, color = KGColors.error.copy(alpha = 0.2f)) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Сбросить прогресс", color = KGColors.error, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("Удалить все пройденные уроки и статистику", color = KGColors.dim, fontSize = 12.sp)
                            }
                            Text("🗑", fontSize = 20.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}