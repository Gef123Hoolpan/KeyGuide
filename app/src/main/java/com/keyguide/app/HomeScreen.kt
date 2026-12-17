package com.keyguide.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Accent = Color(0xFF7C5CFF)
private val AccentSide = Color(0xFF5A3FD6)
private val Amber = Color(0xFFFFB84D)
private val AmberSide = Color(0xFFC98A2B)
private val CardBg = Color(0xFF1C1C24)
private val ScreenBg = Color(0xFF111116)
private val DimText = Color(0xFF9E9EAB)
private val White = Color(0xFFFFFFFF)
private val KeyTop = Color(0xFF2B2B37)
private val KeySide = Color(0xFF15151C)
private val DimTop = Color(0xFF1F1F29)
private val DimSide = Color(0xFF13131A)
private val ChipBg = Color(0xFF2A2A36)

data class Step(val key: String, val hold: Boolean = false, val note: String = "")
data class Combo(val layout: String, val hint: String = "", val steps: List<Step>)
data class Guide(
    val id: String,
    val title: String,
    val name: String,
    val desc: String,
    val kind: String,
    val combos: List<Combo>,
    val keys: List<String> = emptyList()
)

private val Guides: List<Guide> = listOf(
    Guide(
        id = "@",
        title = "@",
        name = "Собачка",
        desc = "Почта и упоминания: ivan@mail.ru, @username. Живёт только на английской раскладке — на русской такой клавиши нет.",
        kind = "symbol",
        combos = listOf(
            Combo("EN", "Раскладка английская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("2", note = "цифра сверху")
            )),
            Combo("RU", "На русской @ нет — переключи раскладку", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("Shift", hold = true, note = "нажми — станет EN"),
                Step("Shift", hold = true, note = "снова удерживай"),
                Step("2", note = "цифра сверху")
            ))
        ),
        keys = listOf("Shift", "2")
    ),
    Guide(
        id = "#",
        title = "#",
        name = "Решётка",
        desc = "Хэштеги и нумерация: #задача. На английской ставится через Shift+3, а на русской та же комбинация даёт знак № — это разные символы.",
        kind = "symbol",
        combos = listOf(
            Combo("EN", "Раскладка английская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("3", note = "цифра сверху")
            )),
            Combo("RU", "Выйдет №, а не # — сначала переключи раскладку", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("Shift", hold = true, note = "нажми — станет EN"),
                Step("Shift", hold = true, note = "снова удерживай"),
                Step("3", note = "цифра сверху")
            ))
        ),
        keys = listOf("Shift", "3")
    ),
    Guide(
        id = "$",
        title = "$",
        name = "Доллар",
        desc = "Знак валюты в ценах и коде: $100. На английской — Shift+4, а на русской Shift+4 даёт точку с запятой.",
        kind = "symbol",
        combos = listOf(
            Combo("EN", "Раскладка английская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("4", note = "цифра сверху")
            )),
            Combo("RU", "Выйдет ;, а не $ — сначала переключи раскладку", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("Shift", hold = true, note = "нажми — станет EN"),
                Step("Shift", hold = true, note = "снова удерживай"),
                Step("4", note = "цифра сверху")
            ))
        ),
        keys = listOf("Shift", "4")
    ),
    Guide(
        id = "%",
        title = "%",
        name = "Процент",
        desc = "Редкий случай: живёт на обеих раскладках одинаково, раскладку переключать не нужно.",
        kind = "symbol",
        combos = listOf(
            Combo("EN и RU", "Одинаково на обеих раскладках", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("5", note = "цифра сверху")
            ))
        ),
        keys = listOf("Shift", "5")
    ),
    Guide(
        id = "&",
        title = "&",
        name = "Амперсанд",
        desc = "Соединяет слова в адресах и коде: cats&dogs. На английской — Shift+7, а на русской Shift+7 даёт вопросительный знак.",
        kind = "symbol",
        combos = listOf(
            Combo("EN", "Раскладка английская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("7", note = "цифра сверху")
            )),
            Combo("RU", "Выйдет ?, а не & — сначала переключи раскладку", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("Shift", hold = true, note = "нажми — станет EN"),
                Step("Shift", hold = true, note = "снова удерживай"),
                Step("7", note = "цифра сверху")
            ))
        ),
        keys = listOf("Shift", "7")
    ),
    Guide(
        id = "*",
        title = "*",
        name = "Звёздочка",
        desc = "Умножение, сноски и жирный текст в мессенджерах. На обеих раскладках ставится одинаково.",
        kind = "symbol",
        combos = listOf(
            Combo("EN и RU", "Одинаково на обеих раскладках", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("8", note = "цифра сверху")
            ))
        ),
        keys = listOf("Shift", "8")
    ),
    Guide(
        id = "()",
        title = "( )",
        name = "Скобки",
        desc = "Круглые скобки в тексте и математике. Есть на обеих раскладках на одних и тех же клавишах.",
        kind = "symbol",
        combos = listOf(
            Combo("EN и RU", "Открывающая", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("9", note = "выйдет (")
            )),
            Combo("EN и RU", "Закрывающая", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("0", note = "выйдет )")
            ))
        ),
        keys = listOf("Shift", "9", "0")
    ),
    Guide(
        id = "№",
        title = "№",
        name = "Номер",
        desc = "Знак номера: №5, №документа. Это русская раскладка — на английской такой клавиши нет.",
        kind = "symbol",
        combos = listOf(
            Combo("RU", "Раскладка русская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("3", note = "цифра сверху")
            ))
        ),
        keys = listOf("Shift", "3")
    ),
    Guide(
        id = ";",
        title = ";",
        name = "Точка с запятой",
        desc = "Разделитель в коде и списках. На русской — Shift+4, на английской живёт своей клавишей справа от L.",
        kind = "symbol",
        combos = listOf(
            Combo("RU", "Раскладка русская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("4", note = "цифра сверху")
            )),
            Combo("EN", "Просто нажми без Shift", listOf(
                Step(";", note = "клавиша правее L")
            ))
        ),
        keys = listOf("Shift", "4", ";")
    ),
    Guide(
        id = "?",
        title = "?",
        name = "Вопросительный знак",
        desc = "Вопросы в любом тексте. На английской — Shift и клавиша справа от точки, на русской — Shift+7.",
        kind = "symbol",
        combos = listOf(
            Combo("EN", "Раскладка английская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("/", note = "клавиша правее точки")
            )),
            Combo("RU", "Раскладка русская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("7", note = "цифра сверху")
            ))
        ),
        keys = listOf("Shift", "7", "/")
    ),
    Guide(
        id = "~",
        title = "~",
        name = "Тильда",
        desc = "Пути вроде ~/folder и математика. На английской — Shift и клавиша слева от единицы, на русской её нет.",
        kind = "symbol",
        combos = listOf(
            Combo("EN", "Раскладка английская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("`", note = "слева от 1")
            )),
            Combo("RU", "На русской ~ нет — переключи раскладку", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("Shift", hold = true, note = "нажми — станет EN")
            ))
        ),
        keys = listOf("Shift", "`")
    ),
    Guide(
        id = "|",
        title = "|",
        name = "Вертикальная черта",
        desc = "Разделитель в коде и командах: cat a | b. На английской — Shift и клавиша с обратным слэшем, на русской та же клавиша даёт /.",
        kind = "symbol",
        combos = listOf(
            Combo("EN", "Раскладка английская", listOf(
                Step("Shift", hold = true, note = "удерживай"),
                Step("\\", note = "клавиша в верхнем ряду")
            )),
            Combo("RU", "Выйдет /, а не | — сначала переключи раскладку", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("Shift", hold = true, note = "нажми — станет EN")
            ))
        ),
        keys = listOf("Shift", "\\")
    ),
    Guide(
        id = "«»",
        title = "«»",
        name = "Кавычки-ёлочки",
        desc = "Правильные русские кавычки для цитат. Прямой клавиши нет ни на одной раскладке — набираются Alt-кодом на правой цифровой клавиатуре.",
        kind = "symbol",
        combos = listOf(
            Combo("Alt-код", "Работает на любой раскладке", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("0171", note = "набери на цифровом блоке"),
                Step("Alt", hold = true, note = "отпусти — выйдет «")
            )),
            Combo("Alt-код", "Закрывающая", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("0187", note = "набери на цифровом блоке"),
                Step("Alt", hold = true, note = "отпусти — выйдет »")
            ))
        ),
        keys = listOf("Alt")
    ),
    Guide(
        id = "—",
        title = "—",
        name = "Длинное тире",
        desc = "Не путай с обычным дефисом: дефис — это -, а тире шире и разделяет части предложения. Ставится Alt-кодом.",
        kind = "symbol",
        combos = listOf(
            Combo("Alt-код", "Работает на любой раскладке", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("0151", note = "набери на цифровом блоке"),
                Step("Alt", hold = true, note = "отпусти — выйдет —")
            ))
        ),
        keys = listOf("Alt")
    ),
    Guide(
        id = "ctrl+c",
        title = "Ctrl + C",
        name = "Копировать",
        desc = "Кладёт выделенный текст или файл в буфер обмена. Работает в чатах, документах, браузере и проводнике.",
        kind = "hotkey",
        combos = listOf(
            Combo("Windows", "", listOf(
                Step("Ctrl", hold = true, note = "удерживай"),
                Step("C", note = "copy — запомни как «копи»")
            ))
        ),
        keys = listOf("Ctrl", "C")
    ),
    Guide(
        id = "ctrl+v",
        title = "Ctrl + V",
        name = "Вставить",
        desc = "Достаёт из буфера обмена то, что скопировал или вырезал. Работает в паре с Ctrl+C и Ctrl+X.",
        kind = "hotkey",
        combos = listOf(
            Combo("Windows", "", listOf(
                Step("Ctrl", hold = true, note = "удерживай"),
                Step("V", note = "вставить значение")
            ))
        ),
        keys = listOf("Ctrl", "V")
    ),
    Guide(
        id = "ctrl+x",
        title = "Ctrl + X",
        name = "Вырезать",
        desc = "Убирает выделенное и сразу кладёт в буфер — удобно, чтобы перенести файл или абзац, а не продублировать.",
        kind = "hotkey",
        combos = listOf(
            Combo("Windows", "", listOf(
                Step("Ctrl", hold = true, note = "удерживай"),
                Step("X", note = "вырезать")
            ))
        ),
        keys = listOf("Ctrl", "X")
    ),
    Guide(
        id = "ctrl+z",
        title = "Ctrl + Z",
        name = "Отменить",
        desc = "Откатывает последнее действие: стёртый текст, случайный файл. Помни его — спасает чаще всего.",
        kind = "hotkey",
        combos = listOf(
            Combo("Windows", "", listOf(
                Step("Ctrl", hold = true, note = "удерживай"),
                Step("Z", note = "шаг назад")
            ))
        ),
        keys = listOf("Ctrl", "Z")
    ),
    Guide(
        id = "ctrl+a",
        title = "Ctrl + A",
        name = "Выделить всё",
        desc = "Выделяет весь текст или все файлы сразу. Первая кнопка в связке с копированием и удалением.",
        kind = "hotkey",
        combos = listOf(
            Combo("Windows", "", listOf(
                Step("Ctrl", hold = true, note = "удерживай"),
                Step("A", note = "all — всё")
            ))
        ),
        keys = listOf("Ctrl", "A")
    ),
    Guide(
        id = "alt+tab",
        title = "Alt + Tab",
        name = "Переключение окон",
        desc = "Показывает открытые окна. Удерживай Alt и жми Tab — каждый повтор прыгает к следующему окну, Alt не отпускай.",
        kind = "hotkey",
        combos = listOf(
            Combo("Windows", "", listOf(
                Step("Alt", hold = true, note = "удерживай"),
                Step("Tab", note = "нажимай повторно, не отпуская Alt")
            ))
        ),
        keys = listOf("Alt", "Tab")
    ),
    Guide(
        id = "ctrl+alt+del",
        title = "Ctrl + Alt + Del",
        name = "Аварийное меню",
        desc = "Экран входа и диспетчер задач. Спасает, когда программа зависла и не отвечает.",
        kind = "hotkey",
        combos = listOf(
            Combo("Windows", "", listOf(
                Step("Ctrl", hold = true, note = "удерживай"),
                Step("Alt", hold = true, note = "и это удерживай"),
                Step("Del", note = "нажми последним")
            ))
        ),
        keys = listOf("Ctrl", "Alt", "Del")
    )
)

private val KeyboardRows = listOf(
    listOf("`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "\\"),
    listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
    listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'"),
    listOf("Z", "X", "C", "V", "B", "N", "M", ",", ".", "/"),
    listOf("Shift", "Ctrl", "Alt", "Space", "Del")
)

private fun mapKeyWidth(k: String): Dp = when (k) {
    "Space" -> 92.dp
    "Shift" -> 44.dp
    "Ctrl" -> 38.dp
    "Alt" -> 36.dp
    "Del" -> 34.dp
    else -> 21.dp
}

@Composable
fun KeyCap(
    label: String,
    modifier: Modifier = Modifier,
    height: Dp = 50.dp,
    fontSize: TextUnit = 15.sp,
    highlight: Boolean = false,
    hold: Boolean = false,
    dim: Boolean = false,
    pulsing: Boolean = false
) {
    val glow = if (highlight && pulsing) {
        rememberInfiniteTransition(label = "glow").animateFloat(
            initialValue = 0.25f,
            targetValue = 0.7f,
            animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
            label = "glowAlpha"
        ).value
    } else 0f

    val topColor = when {
        highlight -> Accent
        hold -> Amber
        dim -> DimTop
        else -> KeyTop
    }
    val sideColor = when {
        highlight -> AccentSide
        hold -> AmberSide
        dim -> DimSide
        else -> KeySide
    }
    val labelColor = if (dim) DimText else White

    Column(modifier = modifier) {
        Box(
            Modifier
                .height(height)
                .drawBehind {
                    val r = CornerRadius(10.dp.toPx())
                    drawRoundRect(color = sideColor, cornerRadius = r)
                    drawRoundRect(
                        color = topColor,
                        size = Size(size.width, size.height - 5.dp.toPx()),
                        cornerRadius = r
                    )
                    if (glow > 0f) {
                        drawRoundRect(
                            color = Accent.copy(alpha = glow),
                            topLeft = Offset(-3f, -3f),
                            size = Size(size.width + 6f, size.height - 2.dp.toPx() + 3f),
                            cornerRadius = r,
                            style = Stroke(width = 5f)
                        )
                    }
                }
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    label,
                    color = labelColor,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (hold) Text("удерживай", color = White, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun ComboSteps(combo: Combo) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    ) {
        combo.steps.forEachIndexed { i, s ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(ChipBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        "${i + 1}",
                        color = DimText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                KeyCap(
                    label = s.key,
                    highlight = s.hold,
                    hold = s.hold,
                    height = 46.dp,
                    fontSize = 14.sp
                )
                if (s.note.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        s.note,
                        color = DimText,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(72.dp)
                    )
                }
            }
            if (i != combo.steps.lastIndex) {
                Text("→", color = DimText, fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun KeyboardMap(active: Set<String>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    ) {
        KeyboardRows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { k ->
                    val isActive = k.uppercase() in active || k in active
                    KeyCap(
                        label = k,
                        modifier = Modifier.width(mapKeyWidth(k)),
                        height = 34.dp,
                        fontSize = 9.sp,
                        highlight = isActive,
                        dim = !isActive
                    )
                }
            }
        }
    }
}

@Composable
private fun SymbolCard(g: Guide, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .padding(2.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(g.title, color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            g.name,
            color = DimText,
            fontSize = 9.sp,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HotkeyCard(g: Guide, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val steps = g.combos.first().steps
        steps.forEachIndexed { i, s ->
            KeyCap(
                label = s.key,
                hold = s.hold,
                highlight = s.hold,
                height = 36.dp,
                fontSize = 12.sp
            )
            if (i != steps.lastIndex) {
                Text(
                    "+",
                    color = DimText,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 3.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(g.name, color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(g.desc, color = DimText, fontSize = 11.sp, maxLines = 2)
        }
    }
}

@Composable
fun CharGuideScreen(id: String?, onBack: () -> Unit) {
    val guide = id?.let { want -> Guides.firstOrNull { it.id == want } }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("Назад", color = Accent) }
        }

        if (guide == null) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Разбор пока не готов",
                    color = White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Этот символ скоро добавим — вернись на главный экран.",
                    color = DimText,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    KeyCap(
                        label = guide.title,
                        height = 76.dp,
                        fontSize = 26.sp,
                        highlight = true,
                        pulsing = true
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(guide.name, color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    guide.desc,
                    color = DimText,
                    fontSize = 14.sp,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(18.dp))

                guide.combos.forEach { combo ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardBg)
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val isRu = combo.layout.contains("RU")
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isRu) Amber.copy(alpha = 0.15f)
                                        else Accent.copy(alpha = 0.15f)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    combo.layout,
                                    color = if (isRu) Amber else Accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            if (combo.hint.isNotBlank()) {
                                Text(combo.hint, color = DimText, fontSize = 12.sp)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        ComboSteps(combo)
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Text(
                    "Где клавиша на клавиатуре",
                    color = White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                KeyboardMap(active = guide.keys.toSet())
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun HomeScreen(
    onOpenScanner: () -> Unit,
    onOpenGuide: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("КлавГид", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text("Подсказки для клавиатуры", color = DimText, fontSize = 12.sp)
            }
            Box(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Accent)
                    .clickable { onOpenScanner() }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text("Сканер", color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Text(
            "Символы",
            color = White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(10.dp))

        Guides.filter { it.kind == "symbol" }.chunked(3).forEach { rowItems ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                rowItems.forEach { g ->
                    SymbolCard(g, Modifier.weight(1f)) { onOpenGuide(g.id) }
                }
                if (rowItems.size < 3) Spacer(Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            "Горячие клавиши",
            color = White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(10.dp))

        Guides.filter { it.kind == "hotkey" }.forEach { g ->
            HotkeyCard(g, Modifier.padding(horizontal = 12.dp, vertical = 5.dp)) {
                onOpenGuide(g.id)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
