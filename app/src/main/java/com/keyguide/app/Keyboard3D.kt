package com.keyguide.app

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Center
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
    listOf("ESC", "F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12"),
    listOf("`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "BACKSPACE"),
    listOf("TAB", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\"),
    listOf("CAPS", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "ENTER"),
    listOf("SHIFT", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "SHIFT"),
    listOf("CTRL", "WIN", "ALT", "SPACE", "ALT", "WIN", "MENU", "CTRL")
)

private val KEY_W: Map<String, Float> = mapOf(
    "SPACE" to 6.0f, "SHIFT" to 2.2f, "CTRL" to 1.3f, "ALT" to 1.3f, "WIN" to 1.3f,
    "MENU" to 1.3f, "BACKSPACE" to 2.0f, "ENTER" to 2.0f, "TAB" to 1.5f, "CAPS" to 1.7f,
    "ESC" to 1.0f, "\\" to 1.5f, "=" to 1.0f, "-" to 1.0f, "[" to 1.0f, "]" to 1.0f,
    ";" to 1.0f, "'" to 1.0f, "," to 1.0f, "." to 1.0f, "/" to 1.0f, "`" to 1.0f
).withDefault { 1f }

private val KEY_LABEL: Map<String, String> = mapOf(
    "CTRL" to "Ctrl", "ALT" to "Alt", "SHIFT" to "Shift",
    "SPACE" to "Space", "ENTER" to "Enter", "WIN" to "Win",
    "TAB" to "Tab", "ESC" to "Esc", "CAPS" to "Caps", "FN" to "Fn", "NUM" to "Num",
    "BACKSPACE" to "Bksp", "MENU" to "Menu", "\\" to "\\", "`" to "`",
    "F1" to "F1", "F2" to "F2", "F3" to "F3", "F4" to "F4", "F5" to "F5",
    "F6" to "F6", "F7" to "F7", "F8" to "F8", "F9" to "F9", "F10" to "F10",
    "F11" to "F11", "F12" to "F12"
)

/** Вычисляем позиции клавиш (доля 0..1 по строке), чтобы камера могла центрироваться на нужной. */
private fun keyPositions(): Map<String, KeyPos> {
    val pos = mutableMapOf<String, KeyPos>()
    var cy = 0f
    val rowGap = 0.15f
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

/** 3D-клавиатура: обзорный вид → крупный план на нужную клавишу → подсветка последовательности → практика.
 *
 * keys      — последовательность клавиш для демонстрации
 * layout    — нужная раскладка ("Английская"/"Русская"/"Любая")
 * title     — заголовок экрана
 * onBack    — выход на предыдущий экран
 *
 * Реализовано средствами Compose (graphicsLayer), без нативных библиотек и тяжёлых ресурсов:
 * — настоящие объёмные клавиши (верхняя грань + передняя грань + боковые)
 * — анимация камеры (отдалённо → крупным планом на активную клавишу) с пружинной физикой
 * — поочерёдная подсветка и режим практики с тактильной отдачей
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
    var camRotationX by remember { mutableStateOf(18f) } // угол наклона камеры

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
        camRotationX = 18f
        if (keys.isEmpty()) {
            phase = 3
            return@LaunchedEffect
        }
        delay(800)
        var i = 0
        while (i < keys.size) {
            demoIndex = i
            activeKey = keys[i]
            pressedKey = keys[i]
            camZoom = 1f // крупным планом на текущую клавишу
            camRotationX = 28f // более крутой угол в зуме
            vibrate(context)
            delay(900)
            pressedKey = null
            camZoom = 0f // обратно обзор
            camRotationX = 18f
            activeKey = null
            delay(300)
            i++
        }
        demoIndex = keys.size
        phase = 1
    }

    // Сброс мигания при смене фазы/клавиши
    LaunchedEffect(phase, flashGood, flashBad) {
        if (phase == 1 || phase == 2) {
            delay(300)
            if (phase == 1 || phase == 2) {
                flashGood = null
                flashBad = null
            }
        }
    }

    // Пружинные анимации для плавной камеры
    val scale by animateFloatAsState(
        targetValue = if (camZoom > 0.5f) 1.15f else 0.75f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )

    val rotationX by animateFloatAsState(
        targetValue = camRotationX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMediumLow)
    )

    // Смещение камеры, чтобы активная клавиша оказалась у центра
    val offsetX by animateFloatAsState(
        targetValue = activeKey?.let { positions[it]?.cx }?.let { -(it - 0.5f) * 680f } ?: 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )
    val offsetY by animateFloatAsState(
        targetValue = activeKey?.let { positions[it]?.cy }?.let { -(it * 160f - 320f) } ?: 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )

    val cameraDistance by animateFloatAsState(
        targetValue = if (camZoom > 0.5f) 1800f else 3500f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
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
                camRotationX = 28f
                vibrate(context)
                if (practiceIndex >= keys.size) {
                    phase = 2
                    activeKey = null
                    camZoom = 0f
                    camRotationX = 18f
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
        camRotationX = 18f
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
            phase == 1 -> "Твоя очередь! Жми подсвеченную клавишу (${practiceIndex + 1} из ${keys.size})"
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

        // Сама 3D-клавиатура с настоящим объёмом
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0D0D14))
                .padding(12.dp)
                .graphicsLayer {
                    this.rotationX = rotationX
                    this.cameraDistance = cameraDistance
                    this.scaleX = scale
                    this.scaleY = scale
                    this.translationX = offsetX
                    this.translationY = offsetY
                }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                KEY_ROWS.forEach { rowKeys ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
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
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    
    val keyScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else if (active) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )

    val faceTop: Color
    val faceFront: Color
    val faceSide: Color
    val labelColor: Color
    val showGlow: Boolean
    
    when {
        good -> {
            faceTop = Color(0xFF4ADE80)
            faceFront = Color(0xFF22C55E)
            faceSide = Color(0xFF16A34A)
            labelColor = Color(0xFF052E16)
            showGlow = true
        }
        bad -> {
            faceTop = Color(0xFFF87171)
            faceFront = Color(0xFFEF4444)
            faceSide = Color(0xFFDC2626)
            labelColor = Color(0xFF450A0A)
            showGlow = false
        }
        target -> {
            faceTop = KGColors.amber
            faceFront = Color(0xFFD97706)
            faceSide = Color(0xFFB45309)
            labelColor = Color(0xFF451A03)
            showGlow = true
        }
        active -> {
            faceTop = Color(0xFFA78BFA)
            faceFront = Color(0xFF8B5CF6)
            faceSide = Color(0xFF7C3AED)
            labelColor = Color(0xFF1E1B3A)
            showGlow = true
        }
        else -> {
            faceTop = Color(0xFF3D3D4C)
            faceFront = Color(0xFF26262F)
            faceSide = Color(0xFF1A1A22)
            labelColor = KGColors.white
            showGlow = false
        }
    }
    
    val label = KEY_LABEL[keyId] ?: keyId
    val isWide = label.length > 3

    Box(
        modifier
            .scale(keyScale)
            .clip(RoundedCornerShape(10.dp))
            .background(faceSide) // боковые грани видны по краям
            .padding(bottom = 4.dp) // толщина клавиши
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, interactionSource = interaction, indication = null) { onClick() }
            .height(48.dp)
    ) {
        // Верхняя грань клавиши (с градиентом)
        Box(
            Modifier
                .fillMaxSize()
                .height(44.dp)
                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                .background(Brush.verticalGradient(
                    listOf(
                        faceTop.copy(alpha = if (showGlow) 1f else 0.95f),
                        faceTop.copy(alpha = 0.7f)
                    )
                ))
        ) {
            // Блеск при подсветке
            if (showGlow && (target || active || good)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                        .background(Brush.radialGradient(
                            center = androidx.compose.ui.graphics.Center(0.5f, 0.3f),
                            radius = 0.8f,
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        ))
                )
            }
        }
        
        // Передняя грань с надписью
        Box(
            Modifier
                .fillMaxWidth()
                .offset(y = 40.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                .background(Brush.verticalGradient(listOf(faceFront, faceSide))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                color = labelColor,
                fontSize = if (isWide) 9.sp else 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

private fun vibrate(context: Context) {
    try {
        val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(40)
        }
    } catch (t: Throwable) {
    }
}