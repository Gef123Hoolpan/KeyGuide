package com.keyguide.app

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

// --- Разбор шагов подсказки в последовательность клавиш ---

private val RUS_TO_LAT: Map<String, String> = mapOf(
    "й" to "Q", "ц" to "W", "у" to "E", "к" to "R", "е" to "T", "н" to "Y",
    "г" to "U", "ш" to "I", "щ" to "O", "з" to "P",
    "ф" to "A", "ы" to "S", "в" to "D", "а" to "F", "п" to "G",
    "р" to "H", "о" to "J", "л" to "K", "д" to "L",
    "я" to "Z", "ч" to "X", "с" to "C", "м" to "V", "и" to "B", "т" to "N", "ь" to "M"
)

private val LAT_TO_RUS: Map<String, String> = RUS_TO_LAT.entries.associate { (k, v) -> v to k }

private val WORD_KEYS: Map<String, String> = mapOf(
    "ctrl" to "CTRL", "control" to "CTRL", "контрл" to "CTRL",
    "alt" to "ALT", "альт" to "ALT",
    "shift" to "SHIFT", "шифт" to "SHIFT",
    "win" to "WIN", "вин" to "WIN",
    "space" to "SPACE", "пробел" to "SPACE",
    "enter" to "ENTER", "ентер" to "ENTER",
    "tab" to "TAB", "таб" to "TAB",
    "esc" to "ESC", "эск" to "ESC",
    "caps" to "CAPS", "capslock" to "CAPS", "капс" to "CAPS",
    "fn" to "FN", "num" to "NUM",
    "backspace" to "BACKSPACE", "delete" to "DELETE", "del" to "DELETE",
    "insert" to "INSERT", "home" to "HOME", "end" to "END",
    "pageup" to "PAGEUP", "pagedown" to "PAGEDOWN",
    "вверх" to "UP", "вниз" to "DOWN", "влево" to "LEFT", "вправо" to "RIGHT"
)

private val KEY_LABELS: Map<String, String> = mapOf(
    "CTRL" to "Ctrl", "ALT" to "Alt", "SHIFT" to "Shift",
    "SPACE" to "Space", "ENTER" to "Enter", "WIN" to "Win",
    "TAB" to "Tab", "ESC" to "Esc", "CAPS" to "Caps", "FN" to "Fn", "NUM" to "NumLock",
    "BACKSPACE" to "Bksp", "DELETE" to "Del", "INSERT" to "Ins",
    "HOME" to "Home", "END" to "End", "PAGEUP" to "PgUp", "PAGEDOWN" to "PgDn",
    "PRTSC" to "PrtSc", "SCROLL" to "ScrLk", "PAUSE" to "Pause",
    "NUMDIV" to "/", "NUMMUL" to "*", "NUMSUB" to "-", "NUMADD" to "+",
    "NUMENTER" to "Enter", "NUMDOT" to ".", "ALTGR" to "AltGr", "MENU" to "Menu",
    "SHIFT_R" to "Shift", "CTRL_R" to "Ctrl", "UP" to "↑", "DOWN" to "↓",
    "LEFT" to "←", "RIGHT" to "→",
    "NUM7" to "7", "NUM8" to "8", "NUM9" to "9", "NUM4" to "4",
    "NUM5" to "5", "NUM6" to "6", "NUM1" to "1", "NUM2" to "2", "NUM3" to "3", "NUM0" to "0"
)

// Полная раскладка: F-ряд, основной блок, навигация, стрелки и NumPad.
private val KEY_ROWS: List<List<String>> = listOf(
    listOf("ESC", "F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12", "PRTSC", "SCROLL", "PAUSE"),
    listOf("`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "BACKSPACE", "GAP", "INSERT", "HOME", "PAGEUP", "GAP", "NUM", "NUMDIV", "NUMMUL", "NUMSUB"),
    listOf("TAB", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\", "GAP", "DELETE", "END", "PAGEDOWN", "GAP", "NUM7", "NUM8", "NUM9", "NUMADD"),
    listOf("CAPS", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "ENTER", "GAP", "NUM4", "NUM5", "NUM6", "NUMADD"),
    listOf("SHIFT", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "SHIFT_R", "GAP", "UP", "GAP", "NUM1", "NUM2", "NUM3", "NUMENTER"),
    listOf("CTRL", "WIN", "ALT", "SPACE", "ALTGR", "MENU", "CTRL_R", "GAP", "LEFT", "DOWN", "RIGHT", "GAP", "NUM0", "NUMDOT")
)

private val TROUBLE: List<String> = listOf(
    "Раскладка должна быть английской (EN). Проверь индикатор языка возле часов.",
    "Для кодов вроде 0169 нужен включённый NumLock и правый цифровой блок клавиатуры.",
    "На ноутбуке цифровой блок часто спрятан под Fn: зажми Fn и клавиши J K L.",
    "Модификаторы (Ctrl, Alt, Shift) зажимай первыми, а последнюю клавишу нажимай последней.",
    "Если символ не появляется — попробуй в другом приложении: кое-где сочетания перехватываются.",
    "Проверь, что не зажат Caps Lock и что ничто не мешает другим клавишам на клавиатуре."
)

fun extractKeySequence(steps: List<KeyStep>): List<String> {
    val result = mutableListOf<String>()
    for (step in steps) {
        val label = step.label.trim()
        // Alt-коды и Unicode-коды Word вводятся посимвольно.
        if (Regex("[0-9A-Fa-f]{4}").matches(label)) {
            label.forEach { result.add(it.toString().uppercase(Locale.ROOT)) }
            continue
        }
        val key = when (label.lowercase(Locale.ROOT)) {
            "num", "numlock" -> "NUM"
            "alt" -> "ALT"
            "shift" -> "SHIFT"
            "ctrl", "control" -> "CTRL"
            "x" -> "X"
            "space", "пробел" -> "SPACE"
            "enter" -> "ENTER"
            else -> label.uppercase(Locale.ROOT)
        }
        result.add(key)
    }
    // Не удаляем повторы: например, Alt+0017 требует нажать обе единицы.
    return result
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

@Composable
fun Keyboard3D(keys: List<String>, onBack: () -> Unit) {
    val context = LocalContext.current
    var phase by remember { mutableStateOf(0) }
    var demoIndex by remember { mutableStateOf(0) }
    var practiceIndex by remember { mutableStateOf(0) }
    var pressedKey by remember { mutableStateOf<String?>(null) }
    var flashGreen by remember { mutableStateOf<String?>(null) }
    var flashRed by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(phase) {
        if (phase == 0) {
            if (keys.isEmpty()) {
                phase = 3
                return@LaunchedEffect
            }
            delay(700)
            var i = 0
            while (i < keys.size) {
                demoIndex = i
                pressedKey = keys[i]
                vibrate(context)
                delay(650)
                pressedKey = null
                delay(180)
                i++
            }
            demoIndex = keys.size
            phase = 1
        }
    }

    LaunchedEffect(flashGreen, flashRed, pressedKey, phase) {
        if (phase == 1) {
            delay(160)
            flashGreen = null
            flashRed = null
            pressedKey = null
        }
    }

    val onKey: (String) -> Unit = { k ->
        if (phase == 1) {
            pressedKey = k
            val expected = if (practiceIndex < keys.size) keys[practiceIndex] else null
            if (expected != null && k == expected) {
                flashGreen = k
                practiceIndex++
                vibrate(context)
                if (practiceIndex >= keys.size) phase = 2
            } else {
                flashRed = k
            }
        }
    }

    val restart: () -> Unit = {
        demoIndex = 0
        practiceIndex = 0
        flashGreen = null
        flashRed = null
        pressedKey = null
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
        TopRow("3D-клавиатура", onBack)

        val stepText = when {
            phase == 0 -> if (keys.isEmpty()) "Клавиши не распознаны" else "Смотри: показываю, что нажимать (" + (demoIndex + 1) + " из " + keys.size + ")"
            phase == 1 -> "Твоя очередь! Жми по подсветке (" + practiceIndex + " из " + keys.size + ")"
            phase == 2 -> "Готово! Теперь повтори на настоящей клавиатуре"
            else -> "Возможные причины неудачи"
        }

        Text(
            stepText,
            color = if (phase == 2) Color(0xFF4CC36B) else KGColors.white,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 14.dp)
        )

        if (keys == listOf("SHIFT", "2")) {
            Text(
                "Сначала включи английский язык: нажми Win + Пробел и выбери ENG. Потом зажми Shift и нажми 2.",
                color = KGColors.amber,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (flashRed != null) {
            Text(
                "Не та клавиша — жди синюю подсветку и жми её",
                color = KGColors.amber,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(14.dp))

        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF202A37), Color(0xFF101720))))
                .padding(8.dp)
        ) {
            // Масштабируем всю клавиатуру целиком под ширину телефона, не обрезая блоки.
            val keyboardScale = (maxWidth / 1120.dp).coerceAtMost(1f)
            Box(
                Modifier
                    .width(1120.dp * keyboardScale)
                    .height(306.dp * keyboardScale)
            ) {
                Column(
                    Modifier
                        .width(1120.dp)
                        .graphicsLayer(
                            scaleX = keyboardScale,
                            scaleY = keyboardScale,
                            transformOrigin = TransformOrigin(0f, 0f)
                        ),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                KEY_ROWS.forEach { rowKeys ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowKeys.forEach { k ->
                            val w = when (k) {
                                "SPACE" -> 4.0f
                                "SHIFT", "SHIFT_R" -> 1.7f
                                "CTRL", "CTRL_R", "ENTER", "BACKSPACE", "DELETE" -> 1.35f
                                "TAB", "CAPS" -> 1.5f
                                "GAP" -> 0.35f
                                else -> 1f
                            }
                            if (k == "GAP") {
                                Spacer(Modifier.weight(w).height(45.dp))
                            } else {
                                val target = (phase == 0 && demoIndex < keys.size && keys[demoIndex] == k) ||
                                    (phase == 1 && practiceIndex < keys.size && keys[practiceIndex] == k)
                                Key3D(
                                    modifier = Modifier.weight(w),
                                    keyId = k,
                                    highlight = target,
                                    pressed = pressedKey == k,
                                    green = flashGreen == k,
                                    red = flashRed == k,
                                    enabled = phase == 1,
                                    onClick = { onKey(k) }
                                )
                            }
                        }
                    }
                }
            }
            }
        }

        if (keys.isEmpty()) {
            Text(
                "Не удалось распознать клавиши в шагах — но клавиатура перед тобой, а ниже подсказки.",
                color = KGColors.dim,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        if (phase == 3) {
            Column(
                Modifier.padding(top = 14.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TROUBLE.forEachIndexed { i, t ->
                    PressCard(onClick = null) {
                        Row(Modifier.padding(14.dp)) {
                            Text(
                                (i + 1).toString() + ".",
                                color = KGColors.amber,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                t,
                                color = KGColors.white,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(start = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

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

@Composable
private fun Key3D(
    modifier: Modifier,
    keyId: String,
    highlight: Boolean,
    pressed: Boolean,
    green: Boolean,
    red: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, tween(90))
    val face = when {
        green -> Color(0xFF46B450)
        red -> Color(0xFFC7483F)
        highlight -> KGColors.amber
        else -> Color(0xFF2B303B)
    }
    val label = KEY_LABELS[keyId] ?: keyId
    val sub = LAT_TO_RUS[keyId]
    Box(
        modifier
            .scale(scale)
            .shadow(if (pressed) 2.dp else 7.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(face.copy(alpha = 0.85f), face)))
            .clickable(enabled = enabled) { onClick() }
            .height(46.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                label,
                color = if (green || red || highlight) Color(0xFF14161C) else KGColors.white,
                fontSize = if (label.length > 2) 10.sp else 15.sp,
                fontWeight = FontWeight.Bold
            )
            if (sub != null) {
                Text(
                    sub,
                    color = if (green || red || highlight) Color(0xFF14161C).copy(alpha = 0.7f) else KGColors.dim,
                    fontSize = 9.sp
                )
            }
        }
    }
}
