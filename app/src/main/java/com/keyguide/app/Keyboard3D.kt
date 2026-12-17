package com.keyguide.app

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Точка клавиши на схеме (доля 0..1 по строке), для расчёта положения камеры. */
private data class KeyPos(val cx: Float, val cy: Float, val w: Float)

/** Раскладка клавиатуры (английские подписи, как на реальной ПК-клавиатуре). */
private val KEY_ROWS: List<List<String>> = listOf(
    listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
    listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
    listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
    listOf("Z", "X", "C", "V", "B", "N", "M"),
    listOf("CTRL", "ALT", "SHIFT", "SPACE", "ENTER")
)

private val KEY_W: Map<String, Float> = mapOf(
    "SPACE" to 2.5f, "SHIFT" to 1.5f, "CTRL" to 1.35f, "ENTER" to 1.35f
).withDefault { 1f }

private val KEY_LABEL: Map<String, String> = mapOf(
    "CTRL" to "Ctrl", "ALT" to "Alt", "SHIFT" to "Shift",
    "SPACE" to "Space", "ENTER" to "Enter", "WIN" to "Win",
    "TAB" to "Tab", "ESC" to "Esc", "CAPS" to "Caps", "FN" to "Fn", "NUM" to "Num"
)

/** Вычисляем позиции клавиш (доля 0..1 по строке), чтобы камера могла центрироваться на нужной. */
private fun keyPositions(): Map<String, KeyPos> {
    val pos = mutableMapOf<String, KeyPos>()
    var cy = 0f
    val rowGap = 0.22f
    for (row in KEY_ROWS) {
        var total = 0f
        for (k in row) {
            total += KEY_W[k] ?: 1f
        }
        total += (row.size - 1) * rowGap
        var cx = 0f
        for (k in row) {
            val w = KEY_W[k] ?: 1f
            pos[k] = KeyPos(cx / total, cy, w / total)
            cx += w + rowGap
        }
        cy += 1f
    }
    return pos.toMap()
}

/** 3D-клавиатура: обзорный вид → крупный план на нужную клавишу → подсветка последовательности.
 *
 * keys      — последовательность клавиш для демонстрации
 * layout    — нужная раскладка ("Английская"/"Русская"/"Любая")
 * title     — заголовок экрана
 * onBack    — выход на предыдущий экран
 *
 * Реализовано средствами Compose (graphicsLayer), без нативных библиотек и тяжёлых ресурсов:
 * — псевдо-объёмные клавиши (верхняя грань + боковая)
 * — анимация камеры (отдалённо → крупным планом на активную клавишу)
 * — поочерёдная подсветка и режим практики
 * — ресурсы освобождаются автоматически при уходе с экрана (LaunchedEffect отменяется)
 */
@Composable
fun Keyboard3D(
    keys: List<String>,
    layout: String,
    title: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val positions = remember { keyPositions() }

    // Фазы: 0 — показ (камера+подсветка), 1 — практика пользователя, 2 — готово, 3 — нет клавиш
    var phase by remember { mutableStateOf(0) }
    var demoIndex by remember { mutableStateOf(0) }
    var practiceIndex by remember { mutableStateOf(0) }
    var pressedKey by remember { mutableStateOf<String?>(null) }
    var flashGood by remember { mutableStateOf<String?>(null) }
    var flashBad by remember { mutableStateOf<String?>(null) }
    var activeKey by remember { mutableStateOf<String?>(null) }
    var camZoom by remember { mutableStateOf(0f) } // 0 = обзор, 1 = крупный план

    // Анимация демонстрации: обзор → крупно на клавишу → обзор, по очереди
    LaunchedEffect(keys) {
        phase = 0
        demoIndex = 0
        practiceIndex = 0
        pressedKey = null
        flashGood = null
        flashBad = null
        activeKey = null
        camZoom = 0f
        if (keys.isEmpty()) {
            phase = 3
            return@LaunchedEffect
        }
        delay(700)
        var i = 0
        while (i < keys.size) {
            demoIndex = i
            activeKey = keys[i]
            pressedKey = keys[i]
            camZoom = 1f // крупным планом на текущую клавишу
            vibrate(context)
            delay(750)
            pressedKey = null
            camZoom = 0f // обратно обзор
            activeKey = null
            delay(220)
            i++
        }
        demoIndex = keys.size
        phase = 1
    }

    // Сброс мигания при смене фазы/клавиши
    LaunchedEffect(phase, flashGood, flashBad) {
        if (phase == 1 || phase == 2) {
            delay(250)
            if (phase == 1 || phase == 2) {
                flashGood = null
                flashBad = null
            }
        }
    }

    val scale by animateFloatAsState(if (camZoom > 0.5f) 1.05f else 0.82f, tween(350))

    // Смещение камеры, чтобы активная клавиша оказалась у центра
    val offsetX by animateFloatAsState(
        activeKey?.let { positions[it]?.cx }?.let { -(it - 0.5f) * 560f } ?: 0f,
        tween(350)
    )
    val offsetY by animateFloatAsState(
        activeKey?.let { positions[it]?.cy }?.let { -(it * 130f - 260f) } ?: 0f,
        tween(350)
    )

    val onKey: (String) -> Unit = { k ->
        if (phase == 1) {
            pressedKey = k
            val expected = if (practiceIndex < keys.size) keys[practiceIndex] else null
            if (expected != null && k == expected) {
                flashGood = k
                practiceIndex++
                activeKey = k
                camZoom = 1f
                vibrate(context)
                if (practiceIndex >= keys.size) {
                    phase = 2
                    activeKey = null
                    camZoom = 0f
                }
            } else {
                flashBad = k
            }
        }
    }

    val restart: () -> Unit = {
        demoIndex = 0
        practiceIndex = 0
        flashGood = null
        flashBad = null
        pressedKey = null
        activeKey = null
        camZoom = 0f
        phase = 0
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TopRow(title, onBack)

        // Подсказка раскладки (кликабельна — перезапускает ту же 3D-демонстрацию)
        LayoutHintChip(
            layout = layout,
            onClick = { restart() }
        )

        val stepText = when {
            phase == 0 -> if (keys.isEmpty()) "Клавиши не распознаны"
                else "Смотри: показываю, что нажимать (${demoIndex + 1} из ${keys.size})"
            phase == 1 -> "Твоя очередь! Жми подсвеченную клавишу (${practiceIndex} из ${keys.size})"
            phase == 2 -> "Готово! Повтори на настоящей клавиатуре"
            else -> "Клавиши не распознаны — используй клавиатуру ниже как подсказку"
        }

        Text(
            stepText,
            color = if (phase == 2) Color(0xFF4CC36B) else KGColors.white,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 10.dp)
        )

        if (flashBad != null) {
            Text(
                "Не та клавиша — дождись синей подсветки и нажми её",
                color = KGColors.amber,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Сама 3D-клавиатура
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF151820))
                .padding(10.dp)
                .graphicsLayer {
                    rotationX = 18f
                    cameraDistance = 3200f
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                    translationY = offsetY
                }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                KEY_ROWS.forEach { rowKeys ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowKeys.forEach { k ->
                            val w = KEY_W[k] ?: 1f
                            val isActive = activeKey == k || pressedKey == k
                            val target = (phase == 0 && demoIndex < keys.size && keys[demoIndex] == k) ||
                                (phase == 1 && practiceIndex < keys.size && keys[practiceIndex] == k)
                            Key3DTile(
                                modifier = Modifier.weight(w),
                                keyId = k,
                                active = isActive,
                                target = target,
                                good = flashGood == k,
                                bad = flashBad == k,
                                enabled = phase == 1,
                                onClick = { onKey(k) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Справка по модификаторам (не перегружает, показана кратко)
        if (phase == 0 || phase == 1) {
            Text(
                "Модификаторы (Ctrl, Alt, Shift) зажимай первыми, последнюю клавишу — последней.",
                color = KGColors.dim,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp, end = 8.dp)
            )
        }

        if (keys.isEmpty() && phase == 3) {
            Text(
                "Не удалось распознать клавиши — клавиатура ниже показывает, где какие клавиши.",
                color = KGColors.dim,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            PressCard(onClick = restart, modifier = Modifier.weight(1f)) {
                Text(
                    "Заново",
                    color = KGColors.white,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                )
            }
            if (phase != 3) {
                PressCard(onClick = { phase = 3 }, modifier = Modifier.weight(1f)) {
                    Text(
                        "Не получилось?",
                        color = KGColors.amber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                    )
                }
            } else {
                PressCard(onClick = { phase = 1 }, modifier = Modifier.weight(1f)) {
                    Text(
                        "К практике",
                        color = KGColors.white,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

/** Подсказка раскладки: текст + клик (запускает 3D-демонстрацию этой раскладки). */
@Composable
fun LayoutHintChip(layout: String, onClick: () -> Unit) {
    val label = when (layout) {
        "Английская" -> "Раскладка: английская (EN)"
        "Русская" -> "Раскладка: русская (RU)"
        else -> "Раскладка: любая"
    }
    val color = when (layout) {
        "Английская" -> KGColors.accent
        "Русская" -> KGColors.amber
        else -> KGColors.dim
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 8.dp, end = 4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            label,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (layout != "Любая") {
            Spacer(Modifier.width(6.dp))
            Text(
                "(показать на клавиатуре)",
                color = color.copy(alpha = 0.7f),
                fontSize = 11.sp,
                modifier = Modifier.clickable(onClick = onClick)
                    .padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun Key3DTile(
    modifier: Modifier,
    keyId: String,
    active: Boolean,
    target: Boolean,
    good: Boolean,
    bad: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(if (active) 1.08f else 1f, tween(100))
    val face = when {
        good -> Color(0xFF46B450)
        bad -> Color(0xFFC7483F)
        target -> KGColors.amber
        active -> Color(0xFF7C5CFF)
        else -> Color(0xFF2B303B)
    }
    val label = KEY_LABEL[keyId] ?: keyId

    Box(
        modifier
            .scale(scale)
            .clip(RoundedCornerShape(9.dp))
            .background(Brush.verticalGradient(listOf(face.copy(alpha = 0.9f), face)))
            .shadow(if (active) 3.dp else 6.dp, RoundedCornerShape(9.dp))
            .clickable(enabled = enabled) { onClick() }
            .height(44.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                label,
                color = if (good || bad || target || active) Color(0xFF12141A) else KGColors.white,
                fontSize = if (label.length > 2) 10.sp else 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun vibrate(context: Context) {
    try {
        val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(35)
        }
    } catch (t: Throwable) {
    }
}
