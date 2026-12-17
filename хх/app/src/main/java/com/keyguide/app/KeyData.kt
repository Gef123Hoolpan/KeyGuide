package com.keyguide.app

data class KeyCap(val label: String, val shift: String? = null, val width: Float = 1f)

data class CharGuide(
    val char: String,
    val layoutName: String,
    val keyLabel: String,
    val needShift: Boolean,
    val switchLayout: Boolean,
    val row: Int,
    val col: Int
)

data class Hotkey(val title: String, val combo: List<String>, val desc: String, val category: String)

object KeyData {

    val US_LAYOUT: List<List<KeyCap>> = listOf(
        listOf(
            KeyCap("`", "~"), KeyCap("1", "!"), KeyCap("2", "@"), KeyCap("3", "#"),
            KeyCap("4", "$"), KeyCap("5", "%"), KeyCap("6", "^"), KeyCap("7", "&"),
            KeyCap("8", "*"), KeyCap("9", "("), KeyCap("0", ")"), KeyCap("-", "_"),
            KeyCap("=", "+"), KeyCap("Backspace", null, 2f)
        ),
        listOf(
            KeyCap("Tab", null, 1.5f), KeyCap("q", "Q"), KeyCap("w", "W"), KeyCap("e", "E"),
            KeyCap("r", "R"), KeyCap("t", "T"), KeyCap("y", "Y"), KeyCap("u", "U"),
            KeyCap("i", "I"), KeyCap("o", "O"), KeyCap("p", "P"), KeyCap("[", "{"),
            KeyCap("]", "}"), KeyCap("\\", "|", 1.5f)
        ),
        listOf(
            KeyCap("Caps", null, 1.8f), KeyCap("a", "A"), KeyCap("s", "S"), KeyCap("d", "D"),
            KeyCap("f", "F"), KeyCap("g", "G"), KeyCap("h", "H"), KeyCap("j", "J"),
            KeyCap("k", "K"), KeyCap("l", "L"), KeyCap(";", ":"), KeyCap("'", "\""),
            KeyCap("Enter", null, 1.9f)
        ),
        listOf(
            KeyCap("Shift", null, 2.1f), KeyCap("z", "Z"), KeyCap("x", "X"), KeyCap("c", "C"),
            KeyCap("v", "V"), KeyCap("b", "B"), KeyCap("n", "N"), KeyCap("m", "M"),
            KeyCap(",", "<"), KeyCap(".", ">"), KeyCap("/", "?"), KeyCap("Shift", null, 2.6f)
        ),
        listOf(
            KeyCap("Ctrl", null, 1.3f), KeyCap("Win", null, 1.3f), KeyCap("Alt", null, 1.3f),
            KeyCap("Пробел", null, 6.4f), KeyCap("Alt", null, 1.3f), KeyCap("Win", null, 1.3f),
            KeyCap("Ctrl", null, 1.3f), KeyCap("Menu", null, 1.1f)
        )
    )

    val RU_LAYOUT: List<List<KeyCap>> = listOf(
        listOf(
            KeyCap("ё", "Ё"), KeyCap("1", "!"), KeyCap("2", "\""), KeyCap("3", "№"),
            KeyCap("4", ";"), KeyCap("5", "%"), KeyCap("6", ":"), KeyCap("7", "?"),
            KeyCap("8", "*"), KeyCap("9", "("), KeyCap("0", ")"), KeyCap("-", "_"),
            KeyCap("=", "+"), KeyCap("Backspace", null, 2f)
        ),
        listOf(
            KeyCap("Tab", null, 1.5f), KeyCap("й", "Й"), KeyCap("ц", "Ц"), KeyCap("у", "У"),
            KeyCap("к", "К"), KeyCap("е", "Е"), KeyCap("н", "Н"), KeyCap("г", "Г"),
            KeyCap("ш", "Ш"), KeyCap("щ", "Щ"), KeyCap("з", "З"), KeyCap("х", "Х"),
            KeyCap("ъ", "Ъ"), KeyCap("\\", "/", 1.5f)
        ),
        listOf(
            KeyCap("Caps", null, 1.8f), KeyCap("ф", "Ф"), KeyCap("ы", "Ы"), KeyCap("в", "В"),
            KeyCap("а", "А"), KeyCap("п", "П"), KeyCap("р", "Р"), KeyCap("о", "О"),
            KeyCap("л", "Л"), KeyCap("д", "Д"), KeyCap("ж", "Ж"), KeyCap("э", "Э"),
            KeyCap("Enter", null, 1.9f)
        ),
        listOf(
            KeyCap("Shift", null, 2.1f), KeyCap("я", "Я"), KeyCap("ч", "Ч"), KeyCap("с", "С"),
            KeyCap("м", "М"), KeyCap("и", "И"), KeyCap("т", "Т"), KeyCap("ь", "Ь"),
            KeyCap("б", "Б"), KeyCap("ю", "Ю"), KeyCap(".", ","), KeyCap("Shift", null, 2.6f)
        ),
        listOf(
            KeyCap("Ctrl", null, 1.3f), KeyCap("Win", null, 1.3f), KeyCap("Alt", null, 1.3f),
            KeyCap("Пробел", null, 6.4f), KeyCap("Alt", null, 1.3f), KeyCap("Win", null, 1.3f),
            KeyCap("Ctrl", null, 1.3f), KeyCap("Menu", null, 1.1f)
        )
    )

    val HOTKEYS: List<Hotkey> = listOf(
        Hotkey("Копировать", listOf("Ctrl", "C"), "Копирует выделенный текст или файл в буфер обмена.", "Основные"),
        Hotkey("Вставить", listOf("Ctrl", "V"), "Вставляет содержимое буфера обмена.", "Основные"),
        Hotkey("Вырезать", listOf("Ctrl", "X"), "Удаляет выделенное и копирует в буфер обмена.", "Основные"),
        Hotkey("Отменить", listOf("Ctrl", "Z"), "Отменяет последнее действие.", "Основные"),
        Hotkey("Повторить", listOf("Ctrl", "Y"), "Возвращает отменённое действие.", "Основные"),
        Hotkey("Найти", listOf("Ctrl", "F"), "Открывает поиск по документу или странице.", "Основные"),
        Hotkey("Сохранить", listOf("Ctrl", "S"), "Сохраняет текущий документ или проект.", "Основные"),
        Hotkey("Выделить всё", listOf("Ctrl", "A"), "Выделяет весь текст или все файлы.", "Основные"),
        Hotkey("Переключение окон", listOf("Alt", "Tab"), "Переключается между открытыми окнами. Держите Alt и жмите Tab.", "Окна"),
        Hotkey("Закрыть окно", listOf("Alt", "F4"), "Закрывает активное окно или приложение.", "Окна"),
        Hotkey("Свернуть всё", listOf("Win", "D"), "Показывает рабочий стол, свернув все окна.", "Окна"),
        Hotkey("Заблокировать ПК", listOf("Win", "L"), "Блокирует компьютер. Пригодится, когда отходите.", "Окна"),
        Hotkey("Проекция экрана", listOf("Win", "P"), "Переключает режим второго экрана или монитора.", "Окна"),
        Hotkey("Диспетчер задач", listOf("Ctrl", "Shift", "Esc"), "Открывает диспетчер задач напрямую, без экрана выбора.", "Система"),
        Hotkey("Скриншот области", listOf("Win", "Shift", "S"), "Вырезает нужный фрагмент экрана в буфер обмена.", "Система"),
        Hotkey("Проводник", listOf("Win", "E"), "Открывает проводник Windows.", "Система"),
        Hotkey("Параметры", listOf("Win", "I"), "Открывает настройки Windows.", "Система"),
        Hotkey("Экран безопасности", listOf("Ctrl", "Alt", "Del"), "Экран с блокировкой, сменой пользователя и диспетчером задач.", "Система")
    )

    val QUICK_SYMBOLS: List<String> = listOf(
        "@", "#", "$", "№", "%", "&", "*", "?", "!", ";", ":", "|", "\\", "_", "+", "=", "<", ">", "~", "^", "\""
    )

    private fun findIn(layout: List<List<KeyCap>>, ch: Char, name: String): CharGuide? {
        for ((r, row) in layout.withIndex()) {
            for ((c, cap) in row.withIndex()) {
                if (cap.label == "Пробел") {
                    if (ch == ' ') return CharGuide(ch.toString(), name, "Пробел", false, false, r, c)
                    continue
                }
                if (cap.label.length == 1 && cap.label[0] == ch)
                    return CharGuide(ch.toString(), name, cap.label, false, false, r, c)
                val sh = cap.shift
                if (sh != null && sh.length == 1 && sh[0] == ch)
                    return CharGuide(ch.toString(), name, cap.label, true, false, r, c)
            }
        }
        return null
    }

    fun charGuide(ch: Char): CharGuide? {
        if (ch == ' ') return CharGuide(" ", "английская (US)", "Пробел", false, false, 4, 3)
        val us = findIn(US_LAYOUT, ch, "английская (US)")
        val ru = findIn(RU_LAYOUT, ch, "русская (ЙЦУКЕН)")
        val cyr = (ch in 'а'..'я') || (ch in 'А'..'Я') || ch == 'ё' || ch == 'Ё'
        return if (cyr) ru ?: us else us ?: ru
    }

    fun isSwitched(g: CharGuide): Boolean {
        val cyr = (g.char[0] in 'а'..'я') || (g.char[0] in 'А'..'Я') || g.char[0] == 'ё' || g.char[0] == 'Ё'
        return if (cyr) g.layoutName.contains("английск") else g.layoutName.contains("русск")
    }

    fun guideExplanation(g: CharGuide): String {
        val sb = StringBuilder()
        if (isSwitched(g)) {
            sb.append("Переключите раскладку: зажмите Alt и, не отпуская, нажмите Shift (или Win+Space). ")
        }
        if (g.needShift) {
            sb.append("Зажмите Shift и, не отпуская его, нажмите клавишу «${g.keyLabel}».")
        } else {
            sb.append("Нажмите клавишу «${g.keyLabel}».")
        }
        return sb.toString()
    }
}
