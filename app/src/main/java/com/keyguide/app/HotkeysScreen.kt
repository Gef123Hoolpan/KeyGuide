package com.keyguide.app

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val HKAccent = Color(0xFF7C5CFF)
private val HKOk = Color(0xFF3DDC84)
private val HKBad = Color(0xFFFF5A6E)
private val HKBg = Color(0xFF111116)
private val HKKeyEdge = Color(0xFF14141C)
private val HKDim = Color(0xFF9E9EAB)
private val HKWhite = Color(0xFFFFFFFF)

private val HKModifiers = setOf("CTRL", "SHIFT", "ALT", "WIN")

private val HKRu = mapOf(
    "Q" to "Й", "W" to "Ц", "E" to "У", "R" to "К", "T" to "Е",
    "Y" to "Н", "U" to "Г", "I" to "Ш", "O" to "Щ", "P" to "З",
    "A" to "Ф", "S" to "Ы", "D" to "В", "F" to "А", "G" to "П",
    "H" to "Р", "J" to "О", "K" to "Л", "L" to "Д", "Z" to "Я",
    "X" to "Ч", "C" to "С", "V" to "М", "B" to "И", "N" to "Т", "M" to "Ь"
)

private val HKRows = listOf(
    (1..12).map { "F$it" },
    "1234567890".map { it.toString() },
    "QWERTYUIOP".map { it.toString() },
    "ASDFGHJKL".map { it.toString() },
    "ZXCVBNM".map { it.toString() },
    listOf("ESC", "TAB", "DEL", "BACKSPACE", "ENTER", "PRTSC"),
    listOf("CTRL", "WIN", "ALT", "SPACE", "SHIFT")
)

private val HKWeights = mapOf("CTRL" to 1.15f, "SHIFT" to 1.4f, "SPACE" to 2.6f)

private data class HKBoardReq(val title: String, val steps: List<List<String>>, val aside: List<String>)

private enum class HKKeyState { Idle, Next, Held, Good, Bad }

private fun hkMapKey(raw: String): String? {
    val k = raw.trim().uppercase()
    if (k.isEmpty()) return null
    if (k.length == 1) {
        val c = k[0]
        if (c in '0'..'9') return c.toString()
        if (c in 'A'..'Z') return c.toString()
        return null
    }
    if (k.length == 2 && k[0] == 'F' && k[1] in '1'..'9') return k
    if (k.length == 3 && k[0] == 'F' && k[1] == '1' && k[2] in '0'..'2') return k
    return when (k) {
        "CTRL", "CONTROL" -> "CTRL"
        "SHIFT", "ШИФТ" -> "SHIFT"
        "ALT", "АЛЬТ", "ALTGR", "ALT GR" -> "ALT"
        "WIN", "WINDOWS", "WINKEY", "CMD", "COMMAND" -> "WIN"
        "SPACE", "ПРОБЕЛ" -> "SPACE"
        "ENTER", "ЭНТЕР", "RETURN", "INTRO" -> "ENTER"
        "TAB", "ТАБ" -> "TAB"
        "ESC", "ESCAPE" -> "ESC"
        "DEL", "DELETE", "ДЕЛ" -> "DEL"
        "BACKSPACE", "BKSP", "БЭКСПЕЙС" -> "BACKSPACE"
        "PRTSC", "PRTSCR", "PRTSCN", "PRINTSCREEN", "PRINT SCREEN", "ПРИНТСКРИН" -> "PRTSC"
        else -> null
    }
}

private fun hkBuildSteps(keys: List<String>): HKBoardReq? {
    val mapped = mutableListOf<String>()
    val aside = mutableListOf<String>()
    for (k in keys) {
        val m = hkMapKey(k)
        if (m == null) {
            if (k !in aside) aside.add(k)
        } else if (m !in mapped) {
            mapped.add(m)
        }
    }
    if (mapped.isEmpty()) return null
    val mods = mapped.filter { it in HKModifiers }
    val rest = mapped.filter { it !in HKModifiers }
    val steps = mutableListOf<List<String>>()
    if (mods.isNotEmpty()) steps.add(mods)
    if (rest.isNotEmpty()) steps.add(mods + rest)
    return HKBoardReq("Подсказка", steps, aside)
}

private fun hkLabel(id: String): String = when (id) {
    "SPACE" -> "Space"
    "ENTER" -> "Enter"
    "TAB" -> "Tab"
    "ESC" -> "Esc"
    "DEL" -> "Del"
    "BACKSPACE" -> "Bksp"
    "PRTSC" -> "PrtSc"
    "CTRL" -> "Ctrl"
    "WIN" -> "Win"
    "ALT" -> "Alt"
    "SHIFT" -> "Shift"
    else -> id
}

private fun hkSub(id: String): String? = when (id) {
    "SPACE" -> "Пробел"
    "ENTER" -> "Энтер"
    "TAB" -> "Таб"
    else -> if (id.length == 1 && id[0] in 'A'..'Z') HKRu[id] else null
}

private fun hkStepMsg(req: HKBoardReq, s: Int): String {
    val step = req.steps[s]
    val mods = step.filter { it in HKModifiers }
    val rest = step.filter { it !in HKModifiers }
    return if (rest.isEmpty()) {
        "Удерживай: " + mods.joinToString(" + ") { hkLabel(it) }
    } else {
        val base = "Нажми: " + rest.joinToString(" + ") { hkLabel(it) }
        if (mods.isNotEmpty()) "$base (не отпуская " + mods.joinToString(" + ") { hkLabel(it) } + ")" else base
    }
}

@Composable
private fun HKKey3D(
    label: String,
    sub: String?,
    small: Boolean,
    state: HKKeyState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(7.dp)
    var pressed by remember { mutableStateOf(false) }
    val pressedDown = pressed || state == HKKeyState.Held
    val trans = rememberInfiniteTransition(label = "kp")
    val pulse by trans.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing)),
        label = "pp"
    )
    val currentOnClick by rememberUpdatedState(onClick)

    val faceTop: Color
    val faceBottom: Color
    when (state) {
        HKKeyState.Idle -> { faceTop = Color(0xFF3A3A4A); faceBottom = Color(0xFF24242E) }
        HKKeyState.Next -> { faceTop = HKAccent; faceBottom = HKAccent.copy(alpha = 0.6f) }
        HKKeyState.Held, HKKeyState.Good -> { faceTop = HKOk; faceBottom = Color(0xFF1F9E5C) }
        HKKeyState.Bad -> { faceTop = HKBad; faceBottom = Color(0xFFB3273A) }
    }

    val borderMod = if (state == HKKeyState.Next) {
        Modifier.border(2.dp, HKWhite.copy(alpha = 0.3f + 0.4f * pulse), shape)
    } else Modifier

    Box(
        modifier
            .then(borderMod)
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    pressed = true
                    try {
                        awaitRelease()
                    } finally {
                        pressed = false
                    }
                    currentOnClick()
                })
            }
    ) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(shape)
                .background(HKKeyEdge)
        )
        Box(
            Modifier
                .matchParentSize()
                .offset(y = if (pressedDown) 1.dp else 0.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(faceTop, faceBottom)))
        )
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                label,
                color = HKWhite,
                fontSize = if (small) 8.sp else 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            if (sub != null) {
                Text(sub, color = HKWhite.copy(alpha = 0.6f), fontSize = 7.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HKTrainer(req: HKBoardReq, onClose: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    var phase by remember { mutableStateOf(0) }
    var animStep by remember { mutableStateOf(0) }
    var animKey by remember { mutableStateOf(-1) }
    var trainStep by remember { mutableStateOf(0) }
    var trainPressed by remember { mutableStateOf(setOf<String>()) }
    var mistakes by remember { mutableStateOf(0) }
    var lastWrong by remember { mutableStateOf<String?>(null) }
    var wrongTick by remember { mutableStateOf(0) }
    var wrongFlash by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var runTick by remember { mutableStateOf(0) }

    val posMap = remember(req) {
        buildMap {
            req.steps.forEachIndexed { s, step ->
                step.forEachIndexed { k, id -> put(id, s to k) }
            }
        }
    }

    LaunchedEffect(req, runTick) {
        phase = 0
        animStep = 0
        animKey = -1
        trainStep = 0
        trainPressed = emptySet()
        mistakes = 0
        lastWrong = null
        for (s in req.steps.indices) {
            animStep = s
            for (k in req.steps[s].indices) {
                animKey = k
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(620)
            }
            delay(420)
        }
        phase = 1
    }

    LaunchedEffect(wrongTick) {
        if (wrongTick > 0) {
            wrongFlash = true
            delay(380)
            wrongFlash = false
            lastWrong = null
        }
    }

    fun press(id: String) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        if (phase != 1) return
        val step = req.steps[trainStep]
        if (id in step && id !in trainPressed) {
            trainPressed = trainPressed + id
            if (step.all { it in trainPressed }) {
                if (trainStep == req.steps.size - 1) phase = 2
                else {
                    trainStep += 1
                    trainPressed = emptySet()
                }
            }
        } else if (id !in step) {
            mistakes += 1
            lastWrong = id
            wrongTick += 1
        }
    }

    fun stateOf(id: String): HKKeyState {
        val pos = posMap[id] ?: return HKKeyState.Idle
        if (phase == 0) {
            return when {
                pos.first < animStep -> HKKeyState.Held
                pos.first == animStep -> when {
                    pos.second < animKey -> HKKeyState.Held
                    pos.second == animKey -> HKKeyState.Good
                    else -> HKKeyState.Idle
                }
                else -> HKKeyState.Idle
            }
        }
        if (phase == 1) {
            val step = req.steps[trainStep]
            return when {
                id in step && id in trainPressed -> HKKeyState.Good
                id in step -> HKKeyState.Next
                id == lastWrong -> HKKeyState.Bad
                else -> HKKeyState.Idle
            }
        }
        return HKKeyState.Idle
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(HKBg)
            .statusBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onClose) { Text("К списку", color = HKAccent) }
            Spacer(Modifier.width(8.dp))
            Text("3D-клавиатура", fontSize = 20.sp, color = HKWhite)
        }

        Text(
            when (phase) {
                0 -> "Анимация · шаг ${animStep + 1} из ${req.steps.size} · ${hkStepMsg(req, animStep)}"
                1 -> "Тренировка · шаг ${trainStep + 1} из ${req.steps.size} · промахов: $mistakes · ${hkStepMsg(req, trainStep)}"
                else -> "Готово! Повтори на настоящей клавиатуре"
            },
            color = if (phase == 2) HKOk else HKDim,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Column(
                Modifier
                    .padding(10.dp)
                    .graphicsLayer {
                        rotationX = 16f
                        cameraDistance = 2000f
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0D0D13))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                HKRows.forEach { row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        row.forEach { id ->
                            val isF = id.length > 1 && id[0] == 'F'
                            HKKey3D(
                                label = hkLabel(id),
                                sub = hkSub(id),
                                small = isF,
                                state = stateOf(id),
                                modifier = Modifier
                                    .weight(HKWeights[id] ?: 1f)
                                    .height(if (isF) 22.dp else 34.dp),
                                onClick = { press(id) }
                            )
                        }
                    }
                }
            }
        }

        if (req.aside.isNotEmpty()) {
            Text(
                "Также задействовано: ${req.aside.joinToString(", ")}",
                color = HKDim,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(6.dp))
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { runTick++ }, modifier = Modifier.weight(1f)) { Text("Заново") }
            OutlinedButton(onClick = { showHelp = true }, modifier = Modifier.weight(1f)) { Text("Не получилось?") }
            Button(onClick = onClose, modifier = Modifier.weight(1f)) { Text("Готово") }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text("Не набирается?") },
            text = {
                Column {
                    listOf(
                        "Проверь раскладку: должен быть английский (EN), иначе выйдут русские буквы.",
                        "Модификаторы (Ctrl, Shift, Alt) держи зажатыми до нажатия последней клавиши.",
                        "Цифры справа не работают? Включи NumLock.",
                        "На ноутбуке F-клавиши иногда требуют Fn — зажми Fn вместе с ними.",
                        "Если символ не появляется, его перехватывает программа: попробуй набрать в Блокноте."
                    ).forEachIndexed { i, t ->
                        Text("${i + 1}. $t", fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) { Text("Понятно") }
            }
        )
    }
}

@Composable
fun HotkeysScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    initialHotkey: HotkeyItem? = null
) {
    var category by remember { mutableStateOf("Все") }
    var showKeyboard by remember { mutableStateOf<HotkeyItem?>(initialHotkey) }
    
    LaunchedEffect(initialHotkey) {
        showKeyboard = initialHotkey
    }

    showKeyboard?.let { hk ->
        Keyboard3D(
            keys = hk.keys,
            layout = hk.layout,
            title = hk.title,
            onBack = { showKeyboard = null }
        )
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .statusBarsPadding()
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Appear(0) { TopRow("Горячие клавиши", onBack) }
            Appear(1) {
                SearchBar(
                    value = query,
                    onValueChange = onQueryChange,
                    hint = "Например: скриншот",
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            Appear(2) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KGRepo.categories.forEach { c ->
                        Chip(text = c, selected = c == category, onClick = { category = c })
                    }
                }
            }
        }

        val list = KGRepo.searchHotkeys(query, category)
        if (list.isEmpty()) {
            Column(Modifier.padding(16.dp)) {
                Text("Ничего не нашлось", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Попробуй другое слово: «скриншот», «копировать», «папка»",
                    color = KGColors.dim,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(list) { hk ->
                    PressCard(onClick = { showKeyboard = hk }) {
                        Column(Modifier.padding(14.dp)) {
                            KeyCombo(hk.keys)
                            Text(
                                hk.title,
                                color = KGColors.white,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                            Text(
                                hk.desc,
                                color = KGColors.dim,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            if (hk.keywords.isNotEmpty()) {
                                Text(
                                    hk.keywords.joinToString(" · "),
                                    color = KGColors.dim,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            Text(
                                "Раскладка: ${hk.layout}",
                                color = when (hk.layout) {
                                    "Английская" -> KGColors.accent
                                    "Русская" -> KGColors.amber
                                    else -> KGColors.dim
                                },
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            Text(
                                "Нажми — покажу на 3D-клавиатуре",
                                color = HKAccent,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
