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
    listOf("ESC", "F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12"),
    listOf("`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "BACKSPACE"),
    listOf("TAB", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\"),
    listOf("CAPS", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "ENTER"),
    listOf("SHIFT", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "SHIFT_R"),
    listOf("CTRL", "WIN", "ALT", "SPACE", "ALTGR", "MENU", "CTRL_R")
)

private val NAV_ROWS: List<List<String>> = listOf(
    listOf("PRTSC", "SCROLL", "PAUSE"),
    listOf("INSERT", "HOME", "PAGEUP"),
    listOf("DELETE", "END", "PAGEDOWN"),
    listOf("UP"),
    listOf("LEFT", "DOWN", "RIGHT")
)

private val NUM_ROWS: List<List<String>> = listOf(
    listOf("NUM", "NUMDIV", "NUMMUL", "NUMSUB"),
    listOf("NUM7", "NUM8", "NUM9", "NUMADD"),
    listOf("NUM4", "NUM5", "NUM6"),
    listOf("NUM1", "NUM2", "NUM3", "NUMENTER"),
    listOf("NUM0", "NUMDOT")
)

@Composable
private fun BoardKey(
    key: String,
    actions: List<KeyStep>,
    phase: Int,
    demoIndex: Int,
    practiceIndex: Int,
    pressedKeys: Set<String>,
    heldKeys: Set<String>,
    flashGreen: String?,
    flashRed: String?,
    onKey: (String) -> Unit,
    modifier: Modifier
) {
    val target = (phase == 0 && demoIndex < actions.size && actions[demoIndex].label == key) ||
        (phase == 1 && practiceIndex < actions.size && actions[practiceIndex].label == key)
    Key3D(
        modifier = modifier,
        keyId = key,
        highlight = target,
        pressed = key in pressedKeys,
        held = key in heldKeys,
        green = flashGreen == key,
        red = flashRed == key,
        enabled = phase == 1,
        onClick = { onKey(key) }
    )
}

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
fun Keyboard3D(steps: List<KeyStep>, onBack: () -> Unit) {
    val context = LocalContext.current
    val actions = remember(steps) {
        steps.flatMap { step ->
            val label = step.label.trim()
            if (Regex("[0-9A-Fa-f]{4}").matches(label)) {
                label.map { KeyStep(it.toString().uppercase(Locale.ROOT)) }
            } else {
                val id = when (label.lowercase(Locale.ROOT)) {
                    "num", "numlock" -> "NUM"
                    "alt" -> "ALT"
                    "shift" -> "SHIFT"
                    "ctrl", "control" -> "CTRL"
                    "space", "пробел" -> "SPACE"
                    "enter" -> "ENTER"
                    "delete", "del" -> "DELETE"
                    "page up", "pgup", "pageup" -> "PAGEUP"
                    "page down", "pgdn", "pagedown" -> "PAGEDOWN"
                    "home" -> "HOME"
                    "end" -> "END"
                    "insert", "ins" -> "INSERT"
                    "print screen", "prtsc", "prtscr" -> "PRTSC"
                    "scroll lock", "scroll" -> "SCROLL"
                    "pause", "break" -> "PAUSE"
                    "left" -> "LEFT"
                    "right" -> "RIGHT"
                    "up", "arrowup", "arrow up" -> "UP"
                    "down", "arrowdown", "arrow down" -> "DOWN"
                    "arrowleft", "arrow left" -> "LEFT"
                    "arrowright", "arrow right" -> "RIGHT"
                    else -> label.uppercase(Locale.ROOT)
                }
                listOf(step.copy(label = id))
            }
        }
    }
    val keys = actions.map { it.label }
    var phase by remember { mutableStateOf(0) }
    var demoIndex by remember { mutableStateOf(0) }
    var practiceIndex by remember { mutableStateOf(0) }
    var pressedKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var heldKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var flashGreen by remember { mutableStateOf<String?>(null) }
    var flashRed by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(phase, actions) {
        if (phase == 0) {
            if (actions.isEmpty()) {
                phase = 3
                return@LaunchedEffect
            }
            delay(650)
            val held = mutableSetOf<String>()
            actions.forEachIndexed { index, action ->
                demoIndex = index
                if (action.hold) {
                    held.add(action.label)
                    pressedKeys = held.toSet()
                    vibrate(context)
                    delay(520)
                } else {
                    pressedKeys = held + action.label
                    vibrate(context)
                    delay(620)
                    pressedKeys = held.toSet()
                    delay(180)
                }
            }
            pressedKeys = emptySet()
            demoIndex = actions.size
            phase = 1
        }
    }

    LaunchedEffect(flashGreen, flashRed, phase) {
        if (phase == 1 && (flashGreen != null || flashRed != null)) {
            delay(260)
            flashGreen = null
            flashRed = null
            pressedKeys = heldKeys
        }
    }

    val onKey: (String) -> Unit = { key ->
        if (phase == 1) {
            val expected = actions.getOrNull(practiceIndex)
            if (expected != null && key == expected.label) {
                flashGreen = key
                practiceIndex++
                vibrate(context)
                if (expected.hold) {
                    heldKeys = heldKeys + key
                    pressedKeys = heldKeys
                } else {
                    pressedKeys = heldKeys + key
                    heldKeys = emptySet()
                }
                if (practiceIndex >= actions.size) {
                    heldKeys = emptySet()
                    phase = 2
                }
            } else {
                flashRed = key
            }
        }
    }

    val restart: () -> Unit = {
        demoIndex = 0
        practiceIndex = 0
        flashGreen = null
        flashRed = null
        pressedKeys = emptySet()
        heldKeys = emptySet()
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
            phase == 0 -> if (actions.isEmpty()) "Клавиши не распознаны" else "Смотри: показываю, что нажимать (" + (demoIndex + 1) + " из " + actions.size + ")"
            phase == 1 -> "Твоя очередь! Жми по подсветке (" + practiceIndex + " из " + actions.size + ")"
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
        val currentAction = when (phase) {
            0 -> actions.getOrNull(demoIndex)
            1 -> actions.getOrNull(practiceIndex)
            else -> null
        }
        currentAction?.let { action ->
            val shownKey = KEY_LABELS[action.label] ?: action.label
            Text(
                if (action.hold) "Зажми и держи: $shownKey" else "Следующее нажатие: $shownKey",
                color = KGColors.accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 5.dp)
            )
        }

        val needsEnglish = steps.any { it.note.contains("английской", ignoreCase = true) }
        val needsRussian = steps.any { it.note.contains("русской", ignoreCase = true) }
        PressCard(
            onClick = null,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            color = KGColors.accentSoft
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    when {
                        needsEnglish -> "НУЖЕН АНГЛИЙСКИЙ ЯЗЫК · EN"
                        needsRussian -> "НУЖЕН РУССКИЙ ЯЗЫК · RU"
                        else -> "ПЕРЕКЛЮЧЕНИЕ ЯЗЫКА · RU / EN"
                    },
                    color = KGColors.white,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "На компьютере нажми Win + Пробел и выбери EN или RU. Подписи на клавишах показывают оба варианта.",
                    color = KGColors.amber,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        if (flashRed != null) {
            Text(
                "Не та клавиша. Посмотри на подсветку и попробуй ещё раз.",
                color = KGColors.amber,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
        }
        Spacer(Modifier.height(14.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF202A37), Color(0xFF101720))))
                .padding(7.dp)
                .graphicsLayer {
                    rotationX = 7f
                    cameraDistance = 1800f
                },
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KEY_ROWS.forEach { rowKeys ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowKeys.forEach { key ->
                        val weight = when (key) {
                            "SPACE" -> 3.2f
                            "BACKSPACE", "ENTER" -> 1.7f
                            "SHIFT", "SHIFT_R" -> 1.6f
                            "TAB", "CAPS" -> 1.35f
                            "CTRL", "CTRL_R", "ALT", "ALTGR" -> 1.15f
                            else -> 1f
                        }
                        BoardKey(
                            key, actions, phase, demoIndex, practiceIndex,
                            pressedKeys, heldKeys, flashGreen, flashRed, onKey,
                            Modifier.weight(weight).height(36.dp)
                        )
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Column(Modifier.weight(3f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    NAV_ROWS.forEach { rowKeys ->
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                            repeat(3) { index ->
                                val key = rowKeys.getOrNull(index)
                                if (key == null) {
                                    Spacer(Modifier.weight(1f).height(36.dp))
                                } else {
                                    BoardKey(
                                        key, actions, phase, demoIndex, practiceIndex,
                                        pressedKeys, heldKeys, flashGreen, flashRed, onKey,
                                        Modifier.weight(1f).height(36.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Column(Modifier.weight(4f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    NUM_ROWS.forEach { rowKeys ->
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                            repeat(4) { index ->
                                val key = rowKeys.getOrNull(index)
                                if (key == null) {
                                    Spacer(Modifier.weight(1f).height(36.dp))
                                } else {
                                    BoardKey(
                                        key, actions, phase, demoIndex, practiceIndex,
                                        pressedKeys, heldKeys, flashGreen, flashRed, onKey,
                                        Modifier.weight(1f).height(36.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (actions.isEmpty()) {
            Text(
                "Не удалось распознать клавиши в шагах. Проверь описание способа ввода.",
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
                TROUBLE.forEachIndexed { index, message ->
                    PressCard(onClick = null) {
                        Row(Modifier.padding(14.dp)) {
                            Text(
                                (index + 1).toString() + ".",
                                color = KGColors.amber,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                message,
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
    held: Boolean,
    green: Boolean,
    red: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(if (pressed) 0.91f else 1f, tween(110))
    val face = when {
        green -> Color(0xFF63D477)
        red -> Color(0xFFE36A62)
        held -> Color(0xFF8CCBFF)
        highlight -> Color(0xFFC1B7FF)
        else -> Color(0xFF526176)
    }
    val label = KEY_LABELS[keyId] ?: keyId
    val sub = LAT_TO_RUS[keyId]
    Column(
        modifier
            .scale(scale)
            .shadow(if (pressed) 1.dp else 10.dp, RoundedCornerShape(9.dp))
            .graphicsLayer {
                translationY = if (pressed) 4.dp.toPx() else 0f
                cameraDistance = 1400f
            }
            .clip(RoundedCornerShape(9.dp))
            .background(if (held) Color(0xFF345D82) else Color(0xFF171E29))
            .clickable(enabled = enabled) { onClick() }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(7.dp)
                .background(if (pressed) face.copy(alpha = 0.75f) else Color(0xFF1A2330))
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(Brush.verticalGradient(listOf(face.copy(alpha = 0.98f), face))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    label,
                    color = if (green || red || highlight || held) Color(0xFF111722) else KGColors.white,
                    fontSize = if (label.length > 2) 10.sp else 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (sub != null) {
                    Text(
                        sub,
                        color = if (green || red || highlight || held) Color(0xFF111722).copy(alpha = 0.7f) else KGColors.dim,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}
