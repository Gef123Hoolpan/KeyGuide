package com.keyguide.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun HotkeysScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit
) {
    var category by remember { mutableStateOf("Все") }
    var showCombo by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize()) {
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
                        PressCard(onClick = { showCombo = hk.keys }) {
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
                                    "Нажми — покажу на клавиатуре",
                                    color = Color(0xFF7C5CFF),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        showCombo?.let { keys ->
            HkCombo3D(keys = keys, onDismiss = { showCombo = null })
        }
    }
}

// ---------- 3D-клавиатура для горячих клавиш (самодостаточная, конфликтов нет) ----------

private data class HkStep(val action: String, val key: String?)

private data class HkCap(val label: String, val w: Float = 1f)

private val HkAccent = Color(0xFF7C5CFF)
private val HkOk = Color(0xFF4CD97B)
private val HkBad = Color(0xFFFF5A6E)
private val HkKeyTop = Color(0xFF2E2E3A)
private val HkKeyBottom = Color(0xFF1E1E28)
private val HkKeySide = Color(0xFF14141C)
private val HkTextDim = Color(0xFF9E9EAB)

private val HkRu = mapOf(
    "Q" to "Й", "W" to "Ц", "E" to "У", "R" to "К", "T" to "Е", "Y" to "Н",
    "U" to "Г", "I" to "Ш", "O" to "Щ", "P" to "З", "A" to "Ф", "S" to "Ы",
    "D" to "В", "F" to "А", "G" to "П", "H" to "Р", "J" to "О", "K" to "Л",
    "L" to "Д", "Z" to "Я", "X" to "Ч", "C" to "С", "V" to "М", "B" to "И",
    "N" to "Т", "M" to "Ь"
)

private val HkRows: List<List<HkCap>> = listOf(
    listOf(
        HkCap("Esc", 1.4f),
        HkCap("F1"), HkCap("F2"), HkCap("F3"), HkCap("F4"),
        HkCap("F5"), HkCap("F6"), HkCap("F7"), HkCap("F8"),
        HkCap("F9"), HkCap("F10"), HkCap("F11"), HkCap("F12")
    ),
    listOf(
        HkCap("`"), HkCap("1"), HkCap("2"), HkCap("3"), HkCap("4"), HkCap("5"),
        HkCap("6"), HkCap("7"), HkCap("8"), HkCap("9"), HkCap("0"),
        HkCap("-"), HkCap("="), HkCap("Backspace", 2.2f)
    ),
    listOf(
        HkCap("Tab", 1.6f),
        HkCap("Q"), HkCap("W"), HkCap("E"), HkCap("R"), HkCap("T"), HkCap("Y"),
        HkCap("U"), HkCap("I"), HkCap("O"), HkCap("P"),
        HkCap("["), HkCap("]"), HkCap("\\", 1.6f)
    ),
    listOf(
        HkCap("Caps", 1.9f),
        HkCap("A"), HkCap("S"), HkCap("D"), HkCap("F"), HkCap("G"), HkCap("H"),
        HkCap("J"), HkCap("K"), HkCap("L"),
        HkCap(";"), HkCap("'"), HkCap("Enter", 2.0f)
    ),
    listOf(
        HkCap("Shift", 2.4f),
        HkCap("Z"), HkCap("X"), HkCap("C"), HkCap("V"), HkCap("B"), HkCap("N"),
        HkCap("M"), HkCap(","), HkCap("."), HkCap("/"),
        HkCap("Shift", 2.4f)
    ),
    listOf(
        HkCap("Ctrl", 1.5f), HkCap("Win", 1.3f), HkCap("Alt", 1.3f),
        HkCap("Space", 6.4f),
        HkCap("Alt", 1.3f), HkCap("Ctrl", 1.5f)
    )
)

private fun hkNormalize(raw: String): String {
    val s = raw.trim()
    if (s.isEmpty()) return ""
    return when (s.lowercase()) {
        "ctrl", "control" -> "Ctrl"
        "alt", "option" -> "Alt"
        "shift" -> "Shift"
        "win", "windows", "meta", "вин" -> "Win"
        "fn" -> "Fn"
        "пробел", "space", "spacebar", "space bar" -> "Space"
        "enter", "return", "энтер" -> "Enter"
        "tab", "таб" -> "Tab"
        "esc", "escape", "эскейп", "эск" -> "Esc"
        "caps", "capslock", "caps lock", "капс" -> "Caps"
        "backspace", "бэкспейс" -> "Backspace"
        "delete", "del" -> "Delete"
        "prtsc", "prt scr", "printscreen", "print screen", "принтскрин" -> "PrtSc"
        else -> if (s.length == 1) s.uppercase() else s
    }
}

private fun hkParseSteps(keys: String): List<HkStep> {
    val tokens = keys.split("+").map { hkNormalize(it) }.filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return emptyList()
    return tokens.mapIndexed { i, t ->
        HkStep(if (i < tokens.size - 1) "Удерживай" else "Нажми", t)
    }
}

private fun hkMatch(cap: String, target: String): Boolean = cap.equals(target, ignoreCase = true)

private fun hkOnLayout(key: String?): Boolean {
    if (key == null) return false
    return HkRows.any { row -> row.any { hkMatch(it.label, key) } }
}

private val HkHelpText = """
    • Проверь раскладку — должна быть английская (EN).
    • Зажимай Ctrl / Alt / Shift раньше основной клавиши и не отпускай до конца.
    • На ноутбуке, если буквы не работают, зажми вместе с ними Fn.
    • Для цифр справа включи NumLock.
    • Закрой программы, которые перехватывают клавиши (игры, Zoom, запись экрана).
    • Проверь саму клавишу: набери её текстом в заметке.
""".trimIndent()

@Composable
private fun HkCombo3D(keys: String, onDismiss: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val allSteps = remember(keys) { hkParseSteps(keys) }
    val steps = allSteps.filter { hkOnLayout(it.key) }
    val extraSteps = allSteps.filter { !hkOnLayout(it.key) }

    var replay by remember { mutableStateOf(0) }
    var animIdx by remember { mutableStateOf(-1) }
    var held by remember { mutableStateOf(setOf<String>()) }
    var practice by remember { mutableStateOf(false) }
    var practiceIdx by remember { mutableStateOf(0) }
    var done by remember { mutableStateOf(false) }
    var mistakes by remember { mutableStateOf(0) }
    var flashOk by remember { mutableStateOf<String?>(null) }
    var flashBad by remember { mutableStateOf<String?>(null) }
    var showHelp by remember { mutableStateOf(false) }
    var pressedKey by remember { mutableStateOf<String?>(null) }
    var pressTick by remember { mutableStateOf(0) }

    LaunchedEffect(replay, steps) {
        practice = false
        done = false
        practiceIdx = 0
        mistakes = 0
        held = emptySet()
        animIdx = -1
        if (steps.isEmpty()) return@LaunchedEffect
        delay(500)
        for (i in steps.indices) {
            animIdx = i
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(800)
            held = held + (steps[i].key ?: "")
        }
        delay(350)
        animIdx = -1
        practice = true
    }

    LaunchedEffect(flashOk, flashBad) {
        if (flashOk != null || flashBad != null) {
            delay(320)
            flashOk = null
            flashBad = null
        }
    }

    LaunchedEffect(pressedKey, pressTick) {
        if (pressedKey != null) {
            delay(140)
            pressedKey = null
        }
    }

    val onTap: (String) -> Unit = { label ->
        pressedKey = label
        pressTick++
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (practice && !done) {
            val step = steps.getOrNull(practiceIdx)
            if (step != null && step.key != null && hkMatch(label, step.key)) {
                flashOk = label
                practiceIdx++
                if (practiceIdx >= steps.size) {
                    practice = false
                    done = true
                }
            } else {
                flashBad = label
                mistakes++
            }
        }
    }

    val cur = if (practice) steps.getOrNull(practiceIdx) else steps.getOrNull(animIdx)

    val statusText = when {
        steps.isEmpty() && extraSteps.isEmpty() -> "Не удалось разобрать комбинацию: $keys"
        done -> "Готово! Повтори на настоящей клавиатуре" + if (mistakes > 0) " · промахов: $mistakes" else ""
        practice && cur != null -> "Твой ход: ${cur.action} «${cur.key}» — шаг ${practiceIdx + 1} из ${steps.size}"
        !practice && cur != null -> "${cur.action} «${cur.key}» — шаг ${animIdx + 1} из ${steps.size}"
        else -> "Смотри: сейчас покажу, какие клавиши жать"
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xE8111116))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Как набрать", color = HkTextDim, fontSize = 12.sp)
                    Text(keys, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDismiss) { Text("Закрыть", color = HkAccent) }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                statusText,
                color = if (done) HkOk else Color.White,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (extraSteps.isNotEmpty()) {
                Text(
                    "Также задействовано: " + extraSteps.joinToString(" · ") { it.key ?: "?" },
                    color = HkTextDim,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            rotationX = -9f
                            cameraDistance = 30 * density
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF17171F))
                        .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(18.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HkRows.forEach { row ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            row.forEach { cap ->
                                val target = cur?.key
                                val hot = !done && target != null && hkMatch(cap.label, target)
                                HkCapView(
                                    cap = cap,
                                    hot = hot,
                                    held = held.any { hkMatch(cap.label, it) },
                                    ok = flashOk == cap.label,
                                    bad = flashBad == cap.label,
                                    pressed = pressedKey == cap.label,
                                    onTap = { onTap(cap.label) }
                                )
                            }
                        }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = { replay++ }, modifier = Modifier.weight(1f)) {
                    Text("Заново")
                }
                OutlinedButton(onClick = { showHelp = true }, modifier = Modifier.weight(1f)) {
                    Text("Не получилось?")
                }
                Button(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Готово")
                }
            }
        }
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text("Если не получилось", color = Color.White) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(HkHelpText, color = Color(0xFFC9C9D4), fontSize = 14.sp, lineHeight = 20.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) { Text("Понятно", color = HkAccent) }
            },
            containerColor = Color(0xFF1C1C24)
        )
    }
}

@Composable
private fun RowScope.HkCapView(
    cap: HkCap,
    hot: Boolean,
    held: Boolean,
    ok: Boolean,
    bad: Boolean,
    pressed: Boolean,
    onTap: () -> Unit
) {
    val dip by animateFloatAsState(
        targetValue = if (pressed) 2.5f else 0f,
        animationSpec = tween(90),
        label = "dip"
    )
    val sideColor = when {
        ok -> Color(0xFF1F7A44)
        bad -> Color(0xFF8A2333)
        hot -> Color(0xFF3A2A80)
        held -> Color(0xFF2A2350)
        else -> HkKeySide
    }
    val topColor = when {
        ok -> Color(0xFF3FBF77)
        bad -> HkBad
        hot -> Color(0xFF8F72FF)
        held -> Color(0xFF4A3A9C)
        else -> HkKeyTop
    }
    val bottomColor = when {
        ok -> Color(0xFF2E9E5C)
        bad -> Color(0xFFC33A4E)
        hot -> Color(0xFF6A4BFF)
        held -> Color(0xFF372C74)
        else -> HkKeyBottom
    }
    val font = when (cap.label.length) {
        1 -> 12.sp
        in 2..3 -> 10.sp
        else -> 8.sp
    }

    Box(
        Modifier
            .weight(cap.w)
            .height(38.dp)
            .padding(horizontal = 1.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(sideColor)
            .clickable { onTap() }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .offset(y = 3.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(sideColor)
        )
        Column(
            Modifier
                .fillMaxSize()
                .offset(y = dip.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(
                    width = 1.dp,
                    color = if (hot || ok || bad) Color(0x66FFFFFF) else Color(0x22FFFFFF),
                    shape = RoundedCornerShape(7.dp)
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (cap.label == "Space") {
                Text("—", color = Color(0x66FFFFFF), fontSize = 11.sp)
            } else {
                Text(
                    cap.label,
                    color = if (hot || ok || bad) Color.White else Color(0xFFC9C9D4),
                    fontSize = font,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                val sub = HkRu[cap.label]
                if (sub != null) {
                    Text(sub, color = Color(0x88FFFFFF), fontSize = 8.sp, maxLines = 1)
                }
            }
        }
    }
}
