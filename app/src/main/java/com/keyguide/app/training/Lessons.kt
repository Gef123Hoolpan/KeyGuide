package com.keyguide.app.training

import com.keyguide.app.data.*
import com.keyguide.app.KeyData.KeyStep

/** Все уроки приложения */
object Lessons {

    val allLessons: List<Lesson> = listOf(
        // === МОДУЛЬ 1: Основы (Новичок) ===
        Lesson(
            id = "basics_home_row",
            title = "Домашний ряд: А С Д Ф / Ф Ы В А",
            description = "Научим пальцы находить базовые клавиши. Это фундамент слепой печати.",
            difficulty = Difficulty.BEGINNER,
            order = 1,
            requiredKeys = listOf("A", "S", "D", "F", "J", "K", "L", ";"),
            exercises = listOf(
                Exercise(
                    id = "home_row_left",
                    type = ExerciseType.SINGLE_KEY,
                    title = "Левая рука: А С Д Ф",
                    description = "Мизинец — А, безымянный — С, средний — Д, указательный — Ф",
                    targetKeys = listOf("A", "S", "D", "F"),
                    targetSequence = listOf(listOf("A"), listOf("S"), listOf("D"), listOf("F")),
                    fingerHints = mapOf(
                        "A" to Finger.LEFT_PINKY, "S" to Finger.LEFT_RING,
                        "D" to Finger.LEFT_MIDDLE, "F" to Finger.LEFT_INDEX
                    ),
                    minAccuracy = 0.8f
                ),
                Exercise(
                    id = "home_row_right",
                    type = ExerciseType.SINGLE_KEY,
                    title = "Правая рука: J K L ;",
                    description = "Указательный — J, средний — K, безымянный — L, мизинец — ;",
                    targetKeys = listOf("J", "K", "L", ";"),
                    targetSequence = listOf(listOf("J"), listOf("K"), listOf("L"), listOf(";")),
                    fingerHints = mapOf(
                        "J" to Finger.RIGHT_INDEX, "K" to Finger.RIGHT_MIDDLE,
                        "L" to Finger.RIGHT_RING, ";" to Finger.RIGHT_PINKY
                    ),
                    minAccuracy = 0.8f
                ),
                Exercise(
                    id = "home_row_combo",
                    type = ExerciseType.KEY_COMBO,
                    title = "Чередование рук: А J, S K, D L, F ;",
                    description = "Практикуем координацию обеих рук",
                    targetKeys = listOf("A", "S", "D", "F", "J", "K", "L", ";"),
                    targetSequence = listOf(
                        listOf("A"), listOf("J"),
                        listOf("S"), listOf("K"),
                        listOf("D"), listOf("L"),
                        listOf("F"), listOf(";")
                    ),
                    fingerHints = mapOf(
                        "A" to Finger.LEFT_PINKY, "J" to Finger.RIGHT_INDEX,
                        "S" to Finger.LEFT_RING, "K" to Finger.RIGHT_MIDDLE,
                        "D" to Finger.LEFT_MIDDLE, "L" to Finger.RIGHT_RING,
                        "F" to Finger.LEFT_INDEX, ";" to Finger.RIGHT_PINKY
                    ),
                    minAccuracy = 0.75f
                )
            )
        ),

        Lesson(
            id = "basics_top_row",
            title = "Верхний ряд: Q W E R / Й Ц У К",
            description = "Пальцы поднимаются вверх от домашнего ряда.",
            difficulty = Difficulty.BEGINNER,
            order = 2,
            requiredKeys = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
            unlockRequirements = listOf("basics_home_row"),
            exercises = listOf(
                Exercise(
                    id = "top_row_left",
                    type = ExerciseType.SINGLE_KEY,
                    title = "Левая рука: Q W E R T",
                    description = "Те же пальцы, но на ряд выше: Q(мизинец), W(безымянный), E(средний), R(указательный), T(указательный)",
                    targetKeys = listOf("Q", "W", "E", "R", "T"),
                    targetSequence = listOf(listOf("Q"), listOf("W"), listOf("E"), listOf("R"), listOf("T")),
                    fingerHints = mapOf(
                        "Q" to Finger.LEFT_PINKY, "W" to Finger.LEFT_RING,
                        "E" to Finger.LEFT_MIDDLE, "R" to Finger.LEFT_INDEX, "T" to Finger.LEFT_INDEX
                    ),
                    minAccuracy = 0.75f
                ),
                Exercise(
                    id = "top_row_right",
                    type = ExerciseType.SINGLE_KEY,
                    title = "Правая рука: Y U I O P",
                    description = "Y(указательный), U(указательный), I(средний), O(безымянный), P(мизинец)",
                    targetKeys = listOf("Y", "U", "I", "O", "P"),
                    targetSequence = listOf(listOf("Y"), listOf("U"), listOf("I"), listOf("O"), listOf("P")),
                    fingerHints = mapOf(
                        "Y" to Finger.RIGHT_INDEX, "U" to Finger.RIGHT_INDEX,
                        "I" to Finger.RIGHT_MIDDLE, "O" to Finger.RIGHT_RING, "P" to Finger.RIGHT_PINKY
                    ),
                    minAccuracy = 0.75f
                ),
                Exercise(
                    id = "top_row_words",
                    type = ExerciseType.WORD_TYPING,
                    title = "Слова из верхнего ряда",
                    description = "Печатаем простые слова: QWERTY, TYPE, QUIT, POWER",
                    targetKeys = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
                    targetSequence = listOf(
                        listOf("Q", "W", "E", "R", "T", "Y"),
                        listOf("T", "Y", "P", "E"),
                        listOf("Q", "U", "I", "T"),
                        listOf("P", "O", "W", "E", "R")
                    ),
                    fingerHints = mapOf(
                        "Q" to Finger.LEFT_PINKY, "W" to Finger.LEFT_RING, "E" to Finger.LEFT_MIDDLE,
                        "R" to Finger.LEFT_INDEX, "T" to Finger.LEFT_INDEX, "Y" to Finger.RIGHT_INDEX,
                        "U" to Finger.RIGHT_INDEX, "I" to Finger.RIGHT_MIDDLE, "O" to Finger.RIGHT_RING,
                        "P" to Finger.RIGHT_PINKY
                    ),
                    minAccuracy = 0.7f
                )
            )
        ),

        Lesson(
            id = "basics_bottom_row",
            title = "Нижний ряд: Z X C V / Я Ч С М",
            description = "Пальцы опускаются вниз от домашнего ряда.",
            difficulty = Difficulty.BEGINNER,
            order = 3,
            requiredKeys = listOf("Z", "X", "C", "V", "B", "N", "M", ",", ".", "/"),
            unlockRequirements = listOf("basics_top_row"),
            exercises = listOf(
                Exercise(
                    id = "bottom_row_left",
                    type = ExerciseType.SINGLE_KEY,
                    title = "Левая рука: Z X C V B",
                    description = "Z(мизинец), X(безымянный), C(средний), V(указательный), B(указательный)",
                    targetKeys = listOf("Z", "X", "C", "V", "B"),
                    targetSequence = listOf(listOf("Z"), listOf("X"), listOf("C"), listOf("V"), listOf("B")),
                    fingerHints = mapOf(
                        "Z" to Finger.LEFT_PINKY, "X" to Finger.LEFT_RING,
                        "C" to Finger.LEFT_MIDDLE, "V" to Finger.LEFT_INDEX, "B" to Finger.LEFT_INDEX
                    ),
                    minAccuracy = 0.7f
                ),
                Exercise(
                    id = "bottom_row_right",
                    type = ExerciseType.SINGLE_KEY,
                    title = "Правая рука: N M , . /",
                    description = "N(указательный), M(указательный), ,(средний), .(безымянный), /(мизинец)",
                    targetKeys = listOf("N", "M", ",", ".", "/"),
                    targetSequence = listOf(listOf("N"), listOf("M"), listOf(","), listOf("."), listOf("/")),
                    fingerHints = mapOf(
                        "N" to Finger.RIGHT_INDEX, "M" to Finger.RIGHT_INDEX,
                        "," to Finger.RIGHT_MIDDLE, "." to Finger.RIGHT_RING, "/" to Finger.RIGHT_PINKY
                    ),
                    minAccuracy = 0.7f
                ),
                Exercise(
                    id = "all_rows_mixed",
                    type = ExerciseType.WORD_TYPING,
                    title = "Все три ряда вместе",
                    description = "Слова используют все ряды: ZERO, QUICK, BROWN, FOX, JUMPS",
                    targetKeys = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P",
                        "A", "S", "D", "F", "G", "H", "J", "K", "L",
                        "Z", "X", "C", "V", "B", "N", "M"),
                    targetSequence = listOf(
                        listOf("Z", "E", "R", "O"),
                        listOf("Q", "U", "I", "C", "K"),
                        listOf("B", "R", "O", "W", "N"),
                        listOf("F", "O", "X"),
                        listOf("J", "U", "M", "P", "S")
                    ),
                    fingerHints = FingerMapping.getAllMappings(),
                    minAccuracy = 0.7f
                )
            )
        ),

        Lesson(
            id = "basics_space_enter",
            title = "Пробел и Enter: Большие пальцы",
            description = "Большие пальцы отвечают за пробел и Enter.",
            difficulty = Difficulty.BEGINNER,
            order = 4,
            requiredKeys = listOf("SPACE", "ENTER"),
            unlockRequirements = listOf("basics_bottom_row"),
            exercises = listOf(
                Exercise(
                    id = "space_practice",
                    type = ExerciseType.SENTENCE_TYPING,
                    title = "Пробел между словами",
                    description = "Печатаем предложения: THE QUICK BROWN FOX JUMPS OVER THE LAZY DOG",
                    targetKeys = listOf("SPACE", "T", "H", "E", "Q", "U", "I", "C", "K", "B", "R", "O", "W", "N", "F", "X", "J", "M", "P", "S", "V", "L", "A", "Z", "Y", "D", "G"),
                    targetSequence = listOf(
                        listOf("T", "H", "E"), listOf("SPACE"),
                        listOf("Q", "U", "I", "C", "K"), listOf("SPACE"),
                        listOf("B", "R", "O", "W", "N"), listOf("SPACE"),
                        listOf("F", "O", "X"), listOf("SPACE"),
                        listOf("J", "U", "M", "P", "S"), listOf("SPACE"),
                        listOf("O", "V", "E", "R"), listOf("SPACE"),
                        listOf("T", "H", "E"), listOf("SPACE"),
                        listOf("L", "A", "Z", "Y"), listOf("SPACE"),
                        listOf("D", "O", "G")
                    ),
                    fingerHints = FingerMapping.getAllMappings() + mapOf("SPACE" to Finger.LEFT_THUMB),
                    minAccuracy = 0.8f
                ),
                Exercise(
                    id = "enter_practice",
                    type = ExerciseType.SENTENCE_TYPING,
                    title = "Enter для новых строк",
                    description = "Печатаем список, нажимая Enter после каждого слова",
                    targetKeys = listOf("ENTER", "A", "P", "P", "L", "E", "B", "A", "N", "A", "N", "A", "C", "H", "E", "R", "R", "Y"),
                    targetSequence = listOf(
                        listOf("A", "P", "P", "L", "E"), listOf("ENTER"),
                        listOf("B", "A", "N", "A", "N", "A"), listOf("ENTER"),
                        listOf("C", "H", "E", "R", "R", "Y"), listOf("ENTER")
                    ),
                    fingerHints = FingerMapping.getAllMappings() + mapOf("ENTER" to Finger.RIGHT_PINKY),
                    minAccuracy = 0.8f
                )
            )
        ),

        // === МОДУЛЬ 2: Модификаторы и комбинации (Базовый) ===
        Lesson(
            id = "modifiers_shift_caps",
            title = "Shift и Caps Lock: Заглавные буквы",
            description = "Учимся набирать заглавные буквы правильными пальцами.",
            difficulty = Difficulty.BASIC,
            order = 5,
            requiredKeys = listOf("SHIFT", "CAPS"),
            unlockRequirements = listOf("basics_space_enter"),
            exercises = listOf(
                Exercise(
                    id = "shift_left",
                    type = ExerciseType.KEY_COMBO,
                    title = "Левый Shift + правые буквы",
                    description = "Правый мизинец держит Shift, левая рука печатает: Shift+A, Shift+S, Shift+D, Shift+F",
                    targetKeys = listOf("SHIFT", "A", "S", "D", "F"),
                    targetSequence = listOf(
                        listOf("SHIFT", "A"),
                        listOf("SHIFT", "S"),
                        listOf("SHIFT", "D"),
                        listOf("SHIFT", "F")
                    ),
                    fingerHints = mapOf(
                        "SHIFT" to Finger.LEFT_PINKY,
                        "A" to Finger.LEFT_PINKY, "S" to Finger.LEFT_RING,
                        "D" to Finger.LEFT_MIDDLE, "F" to Finger.LEFT_INDEX
                    ),
                    minAccuracy = 0.8f
                ),
                Exercise(
                    id = "shift_right",
                    type = ExerciseType.KEY_COMBO,
                    title = "Правый Shift + левые буквы",
                    description = "Левый мизинец держит Shift, правая рука печатает: Shift+J, Shift+K, Shift+L, Shift+;",
                    targetKeys = listOf("SHIFT", "J", "K", "L", ";"),
                    targetSequence = listOf(
                        listOf("SHIFT", "J"),
                        listOf("SHIFT", "K"),
                        listOf("SHIFT", "L"),
                        listOf("SHIFT", ";")
                    ),
                    fingerHints = mapOf(
                        "SHIFT" to Finger.RIGHT_PINKY,
                        "J" to Finger.RIGHT_INDEX, "K" to Finger.RIGHT_MIDDLE,
                        "L" to Finger.RIGHT_RING, ";" to Finger.RIGHT_PINKY
                    ),
                    minAccuracy = 0.8f
                ),
                Exercise(
                    id = "caps_lock",
                    type = ExerciseType.KEY_COMBO,
                    title = "Caps Lock для заголовков",
                    description = "Включаем Caps Lock, печатаем слово, выключаем",
                    targetKeys = listOf("CAPS", "H", "E", "L", "L", "O"),
                    targetSequence = listOf(
                        listOf("CAPS"),
                        listOf("H"), listOf("E"), listOf("L"), listOf("L"), listOf("O"),
                        listOf("CAPS")
                    ),
                    fingerHints = mapOf(
                        "CAPS" to Finger.LEFT_PINKY,
                        "H" to Finger.RIGHT_INDEX, "E" to Finger.LEFT_MIDDLE,
                        "L" to Finger.RIGHT_RING, "O" to Finger.RIGHT_RING
                    ),
                    minAccuracy = 0.8f
                )
            )
        ),

        Lesson(
            id = "modifiers_ctrl_shortcuts",
            title = "Ctrl + комбинации: Копировать, Вставить, Отменить",
            description = "Самые важные горячие клавиши для работы с текстом.",
            difficulty = Difficulty.BASIC,
            order = 6,
            requiredKeys = listOf("CTRL", "C", "V", "X", "Z", "Y", "A", "S", "F"),
            unlockRequirements = listOf("modifiers_shift_caps"),
            exercises = listOf(
                Exercise(
                    id = "ctrl_c",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+C — Копировать",
                    description = "Левый мизинец на Ctrl, левый указательный на C. Держи Ctrl, жми C.",
                    targetKeys = listOf("CTRL", "C"),
                    targetSequence = listOf(listOf("CTRL", "C")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "C" to Finger.LEFT_MIDDLE),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "ctrl_v",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+V — Вставить",
                    description = "Тот же Ctrl, указательный на V (рядом с C).",
                    targetKeys = listOf("CTRL", "V"),
                    targetSequence = listOf(listOf("CTRL", "V")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "V" to Finger.LEFT_INDEX),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "ctrl_x",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+X — Вырезать",
                    description = "Ctrl + X (рядом с C и V).",
                    targetKeys = listOf("CTRL", "X"),
                    targetSequence = listOf(listOf("CTRL", "X")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "X" to Finger.LEFT_RING),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "ctrl_z",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+Z — Отменить (самое важное!)",
                    description = "Ctrl + Z (левый мизинец + левый указательный). Спасает от ошибок.",
                    targetKeys = listOf("CTRL", "Z"),
                    targetSequence = listOf(listOf("CTRL", "Z")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "Z" to Finger.LEFT_PINKY),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "ctrl_combo_sequence",
                    type = ExerciseType.KEY_COMBO,
                    title = "Последовательность: Выделить (Ctrl+A), Копировать (Ctrl+C), Вставить (Ctrl+V)",
                    description = "Практикуем полный цикл работы с текстом",
                    targetKeys = listOf("CTRL", "A", "C", "V"),
                    targetSequence = listOf(
                        listOf("CTRL", "A"),
                        listOf("CTRL", "C"),
                        listOf("CTRL", "V")
                    ),
                    fingerHints = mapOf(
                        "CTRL" to Finger.LEFT_PINKY,
                        "A" to Finger.LEFT_PINKY, "C" to Finger.LEFT_MIDDLE, "V" to Finger.LEFT_INDEX
                    ),
                    minAccuracy = 0.85f
                )
            )
        ),

        Lesson(
            id = "modifiers_alt_win",
            title = "Alt и Win: Системные комбинации",
            description = "Alt+Tab, Win+D, Win+E и другие полезные сочетания.",
            difficulty = Difficulty.BASIC,
            order = 7,
            requiredKeys = listOf("ALT", "WIN", "TAB", "D", "E", "L", "I", "V", "S"),
            unlockRequirements = listOf("modifiers_ctrl_shortcuts"),
            exercises = listOf(
                Exercise(
                    id = "alt_tab",
                    type = ExerciseType.KEY_COMBO,
                    title = "Alt+Tab — Переключение окон",
                    description = "Большой палец на Alt, указательный на Tab. Не отпускай Alt!",
                    targetKeys = listOf("ALT", "TAB"),
                    targetSequence = listOf(listOf("ALT", "TAB")),
                    fingerHints = mapOf("ALT" to Finger.LEFT_THUMB, "TAB" to Finger.LEFT_PINKY),
                    minAccuracy = 0.85f
                ),
                Exercise(
                    id = "win_d",
                    type = ExerciseType.KEY_COMBO,
                    title = "Win+D — Рабочий стол",
                    description = "Большой палец на Win, средний палец левой руки на D.",
                    targetKeys = listOf("WIN", "D"),
                    targetSequence = listOf(listOf("WIN", "D")),
                    fingerHints = mapOf("WIN" to Finger.LEFT_THUMB, "D" to Finger.LEFT_MIDDLE),
                    minAccuracy = 0.85f
                ),
                Exercise(
                    id = "win_e",
                    type = ExerciseType.KEY_COMBO,
                    title = "Win+E — Проводник",
                    description = "Win (большой палец) + E (средний палец левой руки).",
                    targetKeys = listOf("WIN", "E"),
                    targetSequence = listOf(listOf("WIN", "E")),
                    fingerHints = mapOf("WIN" to Finger.LEFT_THUMB, "E" to Finger.LEFT_MIDDLE),
                    minAccuracy = 0.85f
                ),
                Exercise(
                    id = "ctrl_shift_esc",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+Shift+Esc — Диспетчер задач",
                    description = "Три клавиши левой рукой: Ctrl(мизинец) + Shift(мизинец) + Esc(мизинец). Сложно, но полезно!",
                    targetKeys = listOf("CTRL", "SHIFT", "ESC"),
                    targetSequence = listOf(listOf("CTRL", "SHIFT", "ESC")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "SHIFT" to Finger.LEFT_PINKY, "ESC" to Finger.LEFT_PINKY),
                    minAccuracy = 0.8f
                )
            )
        ),

        // === МОДУЛЬ 3: Продвинутые комбинации (Средний) ===
        Lesson(
            id = "advanced_office_word",
            title = "Word: Форматирование и навигация",
            description = "Горячие клавиши Microsoft Word для быстрой работы с документами.",
            difficulty = Difficulty.INTERMEDIATE,
            order = 8,
            requiredKeys = listOf("CTRL", "SHIFT", "B", "I", "U", "E", "L", "R", "J", "N", "ENTER", "H", "F7"),
            unlockRequirements = listOf("modifiers_alt_win"),
            exercises = listOf(
                Exercise(
                    id = "word_bold",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+B — Полужирный",
                    description = "Выдели текст → Ctrl+B. Тот же сочетание снимает жирность.",
                    targetKeys = listOf("CTRL", "B"),
                    targetSequence = listOf(listOf("CTRL", "B")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "B" to Finger.LEFT_INDEX),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "word_italic",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+I — Курсив",
                    description = "Ctrl + I (средний палец правой руки).",
                    targetKeys = listOf("CTRL", "I"),
                    targetSequence = listOf(listOf("CTRL", "I")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "I" to Finger.RIGHT_MIDDLE),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "word_underline",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+U — Подчёркивание",
                    description = "Ctrl + U (указательный правой руки).",
                    targetKeys = listOf("CTRL", "U"),
                    targetSequence = listOf(listOf("CTRL", "U")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "U" to Finger.RIGHT_INDEX),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "word_align",
                    type = ExerciseType.KEY_COMBO,
                    title = "Выравнивание: Ctrl+E (центр), Ctrl+L (влево), Ctrl+R (вправо), Ctrl+J (по ширине)",
                    description = "Практикуем все четыре выравнивания подряд.",
                    targetKeys = listOf("CTRL", "E", "L", "R", "J"),
                    targetSequence = listOf(
                        listOf("CTRL", "E"),
                        listOf("CTRL", "L"),
                        listOf("CTRL", "R"),
                        listOf("CTRL", "J")
                    ),
                    fingerHints = mapOf(
                        "CTRL" to Finger.LEFT_PINKY,
                        "E" to Finger.LEFT_MIDDLE, "L" to Finger.RIGHT_RING,
                        "R" to Finger.RIGHT_INDEX, "J" to Finger.RIGHT_INDEX
                    ),
                    minAccuracy = 0.85f
                ),
                Exercise(
                    id = "word_page_break",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+Enter — Разрыв страницы",
                    description = "Начинай новую страницу без лишних Enтеров.",
                    targetKeys = listOf("CTRL", "ENTER"),
                    targetSequence = listOf(listOf("CTRL", "ENTER")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "ENTER" to Finger.RIGHT_PINKY),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "word_replace",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+H — Найти и заменить",
                    description = "Мощный инструмент для массовых изменений в документе.",
                    targetKeys = listOf("CTRL", "H"),
                    targetSequence = listOf(listOf("CTRL", "H")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "H" to Finger.RIGHT_INDEX),
                    minAccuracy = 0.9f
                )
            )
        ),

        Lesson(
            id = "advanced_office_excel",
            title = "Excel: Данные и формулы",
            description = "Автосумма, фильтры, закрепление ссылок, форматы ячеек.",
            difficulty = Difficulty.INTERMEDIATE,
            order = 9,
            requiredKeys = listOf("CTRL", "SHIFT", "ALT", "F4", "T", "SEMICOLON", "PAGEDOWN", "L", "EQUALS"),
            unlockRequirements = listOf("advanced_office_word"),
            exercises = listOf(
                Exercise(
                    id = "excel_autosum",
                    type = ExerciseType.KEY_COMBO,
                    title = "Alt+= — Автосумма",
                    description = "Стань под колонкой чисел, нажми Alt+=, Enter — готово!",
                    targetKeys = listOf("ALT", "EQUALS"),
                    targetSequence = listOf(listOf("ALT", "EQUALS")),
                    fingerHints = mapOf("ALT" to Finger.LEFT_THUMB, "EQUALS" to Finger.RIGHT_PINKY),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "excel_filter",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+Shift+L — Вкл/выкл фильтр",
                    description = "Стрелочки на шапке таблицы появятся/исчезнут мгновенно.",
                    targetKeys = listOf("CTRL", "SHIFT", "L"),
                    targetSequence = listOf(listOf("CTRL", "SHIFT", "L")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "SHIFT" to Finger.LEFT_PINKY, "L" to Finger.RIGHT_RING),
                    minAccuracy = 0.85f
                ),
                Exercise(
                    id = "excel_f4",
                    type = ExerciseType.KEY_COMBO,
                    title = "F4 — Закрепить ссылку ($)",
                    description = "Стоишь на ссылке в формуле — жми F4. Циклит: A1 → $A$1 → A$1 → $A1 → A1.",
                    targetKeys = listOf("F4"),
                    targetSequence = listOf(listOf("F4")),
                    fingerHints = mapOf("F4" to Finger.LEFT_PINKY),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "excel_table",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+T — Умная таблица",
                    description = "Выдели диапазон → Ctrl+T. Получишь фильтры, полосы, авторазмер.",
                    targetKeys = listOf("CTRL", "T"),
                    targetSequence = listOf(listOf("CTRL", "T")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "T" to Finger.LEFT_INDEX),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "excel_date",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+; — Текущая дата",
                    description = "Мгновенно вставляет сегодняшнюю дату в ячейку.",
                    targetKeys = listOf("CTRL", "SEMICOLON"),
                    targetSequence = listOf(listOf("CTRL", "SEMICOLON")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "SEMICOLON" to Finger.RIGHT_PINKY),
                    minAccuracy = 0.9f
                )
            )
        ),

        Lesson(
            id = "advanced_office_powerpoint",
            title = "PowerPoint: Презентации",
            description = "Быстрый запуск показа, навигация, чёрный экран.",
            difficulty = Difficulty.INTERMEDIATE,
            order = 10,
            requiredKeys = listOf("F5", "SHIFT", "ESC", "B", "CTRL", "M"),
            unlockRequirements = listOf("advanced_office_excel"),
            exercises = listOf(
                Exercise(
                    id = "ppt_start",
                    type = ExerciseType.KEY_COMBO,
                    title = "F5 — Показ с начала",
                    description = "Один раз нажал — презентация началась с первого слайда.",
                    targetKeys = listOf("F5"),
                    targetSequence = listOf(listOf("F5")),
                    fingerHints = mapOf("F5" to Finger.LEFT_PINKY),
                    minAccuracy = 0.95f
                ),
                Exercise(
                    id = "ppt_current",
                    type = ExerciseType.KEY_COMBO,
                    title = "Shift+F5 — Показ с текущего слайда",
                    description = "Не надо мотать в начало. Правый Shift + F5.",
                    targetKeys = listOf("SHIFT", "F5"),
                    targetSequence = listOf(listOf("SHIFT", "F5")),
                    fingerHints = mapOf("SHIFT" to Finger.RIGHT_PINKY, "F5" to Finger.LEFT_PINKY),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "ppt_black",
                    type = ExerciseType.KEY_COMBO,
                    title = "B — Чёрный экран во время показа",
                    description = "Аудитория смотрит на тебя, а не на слайд. Ещё раз B — слайд вернётся.",
                    targetKeys = listOf("B"),
                    targetSequence = listOf(listOf("B")),
                    fingerHints = mapOf("B" to Finger.LEFT_INDEX),
                    minAccuracy = 0.95f
                ),
                Exercise(
                    id = "ppt_new_slide",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+M — Новый слайд",
                    description = "Быстрее, чем мышкой искать кнопку.",
                    targetKeys = listOf("CTRL", "M"),
                    targetSequence = listOf(listOf("CTRL", "M")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "M" to Finger.RIGHT_INDEX),
                    minAccuracy = 0.9f
                )
            )
        ),

        // === МОДУЛЬ 4: Браузер и файлы (Продвинутый) ===
        Lesson(
            id = "advanced_browser",
            title = "Браузер: Вкладки и навигация",
            description = "Ctrl+T, Ctrl+W, Ctrl+Shift+T, Ctrl+L, F5, Ctrl+D.",
            difficulty = Difficulty.ADVANCED,
            order = 11,
            requiredKeys = listOf("CTRL", "SHIFT", "T", "W", "L", "D", "F5"),
            unlockRequirements = listOf("advanced_office_powerpoint"),
            exercises = listOf(
                Exercise(
                    id = "browser_new_tab",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+T — Новая вкладка",
                    description = "Самая частая комбинация в браузере.",
                    targetKeys = listOf("CTRL", "T"),
                    targetSequence = listOf(listOf("CTRL", "T")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "T" to Finger.LEFT_INDEX),
                    minAccuracy = 0.95f
                ),
                Exercise(
                    id = "browser_close_tab",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+W — Закрыть вкладку",
                    description = "Закрыл лишнюю — Ctrl+W. Закрыл нужную — Ctrl+Shift+T вернёт!",
                    targetKeys = listOf("CTRL", "W"),
                    targetSequence = listOf(listOf("CTRL", "W")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "W" to Finger.LEFT_RING),
                    minAccuracy = 0.95f
                ),
                Exercise(
                    id = "browser_restore_tab",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+Shift+T — Вернуть закрытую вкладку",
                    description = "Магия! Рабодает даже после перезапуска браузера (иногда).",
                    targetKeys = listOf("CTRL", "SHIFT", "T"),
                    targetSequence = listOf(listOf("CTRL", "SHIFT", "T")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "SHIFT" to Finger.LEFT_PINKY, "T" to Finger.LEFT_INDEX),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "browser_address",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+L — Адресная строка",
                    description = "Курсор прыгает в адресную строку. Вводи сайт или поиск.",
                    targetKeys = listOf("CTRL", "L"),
                    targetSequence = listOf(listOf("CTRL", "L")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "L" to Finger.RIGHT_RING),
                    minAccuracy = 0.95f
                ),
                Exercise(
                    id = "browser_refresh",
                    type = ExerciseType.KEY_COMBO,
                    title = "F5 — Обновить страницу",
                    description = "Страница зависла или обновилась? F5.",
                    targetKeys = listOf("F5"),
                    targetSequence = listOf(listOf("F5")),
                    fingerHints = mapOf("F5" to Finger.LEFT_PINKY),
                    minAccuracy = 0.95f
                )
            )
        ),

        Lesson(
            id = "advanced_files",
            title = "Файлы: Explorer/Finder операции",
            description = "F2, Delete, Shift+Delete, Ctrl+Shift+N, Alt+Enter.",
            difficulty = Difficulty.ADVANCED,
            order = 12,
            requiredKeys = listOf("F2", "DELETE", "SHIFT", "CTRL", "N", "ALT", "ENTER"),
            unlockRequirements = listOf("advanced_browser"),
            exercises = listOf(
                Exercise(
                    id = "file_rename",
                    type = ExerciseType.KEY_COMBO,
                    title = "F2 — Переименовать",
                    description = "Выдели файл → F2 → введи имя → Enter. Быстрее правой кнопки мыши.",
                    targetKeys = listOf("F2"),
                    targetSequence = listOf(listOf("F2")),
                    fingerHints = mapOf("F2" to Finger.LEFT_PINKY),
                    minAccuracy = 0.95f
                ),
                Exercise(
                    id = "file_delete",
                    type = ExerciseType.KEY_COMBO,
                    title = "Delete — В корзину",
                    description = "Обратимое удаление. Можно вернуть из корзины.",
                    targetKeys = listOf("DELETE"),
                    targetSequence = listOf(listOf("DELETE")),
                    fingerHints = mapOf("DELETE" to Finger.RIGHT_PINKY),
                    minAccuracy = 0.95f
                ),
                Exercise(
                    id = "file_permanent_delete",
                    type = ExerciseType.KEY_COMBO,
                    title = "Shift+Delete — Удалить навсегда",
                    description = "ОСТОРОЖНО! Мимо корзины. Без возврата. Используй осознанно.",
                    targetKeys = listOf("SHIFT", "DELETE"),
                    targetSequence = listOf(listOf("SHIFT", "DELETE")),
                    fingerHints = mapOf("SHIFT" to Finger.RIGHT_PINKY, "DELETE" to Finger.RIGHT_PINKY),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "file_new_folder",
                    type = ExerciseType.KEY_COMBO,
                    title = "Ctrl+Shift+N — Новая папка",
                    description = "Создаёт папку прямо там, где стоишь.",
                    targetKeys = listOf("CTRL", "SHIFT", "N"),
                    targetSequence = listOf(listOf("CTRL", "SHIFT", "N")),
                    fingerHints = mapOf("CTRL" to Finger.LEFT_PINKY, "SHIFT" to Finger.LEFT_PINKY, "N" to Finger.RIGHT_INDEX),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "file_properties",
                    type = ExerciseType.KEY_COMBO,
                    title = "Alt+Enter — Свойства файла",
                    description = "Размер, даты создания/изменения, атрибуты, права доступа.",
                    targetKeys = listOf("ALT", "ENTER"),
                    targetSequence = listOf(listOf("ALT", "ENTER")),
                    fingerHints = mapOf("ALT" to Finger.LEFT_THUMB, "ENTER" to Finger.RIGHT_PINKY),
                    minAccuracy = 0.9f
                )
            )
        ),

        // === МОДУЛЬ 5: Символы и спецклавиши (Эксперт) ===
        Lesson(
            id = "expert_symbols",
            title = "Символы: @ № ₽ ° € и Alt-коды",
            description = "Набор редких символов через Alt-коды и раскладки.",
            difficulty = Difficulty.EXPERT,
            order = 13,
            requiredKeys = listOf("ALT", "SHIFT", "2", "3", "0", "1", "7", "6", "8", "9", "4", "5", "NUMPAD"),
            unlockRequirements = listOf("advanced_files"),
            exercises = listOf(
                Exercise(
                    id = "symbol_at",
                    type = ExerciseType.KEY_COMBO,
                    title = "@ — Shift+2 (английская раскладка)",
                    description = "Переключись на EN (Alt+Shift), зажми Shift, жми 2.",
                    targetKeys = listOf("SHIFT", "2"),
                    targetSequence = listOf(listOf("SHIFT", "2")),
                    fingerHints = mapOf("SHIFT" to Finger.LEFT_PINKY, "2" to Finger.LEFT_RING),
                    minAccuracy = 0.9f
                ),
                Exercise(
                    id = "symbol_ruble",
                    type = ExerciseType.KEY_COMBO,
                    title = "₽ — Alt+X после 20BD (Word) или копипаст",
                    description = "В Word: набери 20BD, зажми Alt, жми X. В остальных местах — копируй отсюда: ₽",
                    targetKeys = listOf("2", "0", "B", "D", "ALT", "X"),
                    targetSequence = listOf(
                        listOf("2"), listOf("0"), listOf("B"), listOf("D"),
                        listOf("ALT", "X")
                    ),
                    fingerHints = mapOf(
                        "2" to Finger.LEFT_RING, "0" to Finger.RIGHT_PINKY,
                        "B" to Finger.LEFT_INDEX, "D" to Finger.LEFT_MIDDLE,
                        "ALT" to Finger.LEFT_THUMB, "X" to Finger.LEFT_RING
                    ),
                    minAccuracy = 0.8f
                ),
                Exercise(
                    id = "symbol_degree",
                    type = ExerciseType.KEY_COMBO,
                    title = "° — Alt+0176 (нумератор справа!)",
                    description = "NumLock ВКЛ! Зажми Alt, набери 0176 на ПРАВОЙ цифровой клавиатуре, отпусти Alt.",
                    targetKeys = listOf("ALT", "NUMPAD_0", "NUMPAD_1", "NUMPAD_7", "NUMPAD_6"),
                    targetSequence = listOf(listOf("ALT", "NUMPAD_0", "NUMPAD_1", "NUMPAD_7", "NUMPAD_6")),
                    fingerHints = mapOf(
                        "ALT" to Finger.LEFT_THUMB,
                        "NUMPAD_0" to Finger.RIGHT_THUMB, "NUMPAD_1" to Finger.LEFT_PINKY,
                        "NUMPAD_7" to Finger.LEFT_INDEX, "NUMPAD_6" to Finger.LEFT_INDEX
                    ),
                    minAccuracy = 0.7f
                ),
                Exercise(
                    id = "symbol_em_dash",
                    type = ExerciseType.KEY_COMBO,
                    title = "— — Alt+0151 (длинное тире, не дефис!)",
                    description = "Правильное тире для текста. Alt + 0151 на нумераторе.",
                    targetKeys = listOf("ALT", "NUMPAD_0", "NUMPAD_1", "NUMPAD_5", "NUMPAD_1"),
                    targetSequence = listOf(listOf("ALT", "NUMPAD_0", "NUMPAD_1", "NUMPAD_5", "NUMPAD_1")),
                    fingerHints = mapOf(
                        "ALT" to Finger.LEFT_THUMB,
                        "NUMPAD_0" to Finger.RIGHT_THUMB, "NUMPAD_1" to Finger.LEFT_PINKY,
                        "NUMPAD_5" to Finger.LEFT_MIDDLE
                    ),
                    minAccuracy = 0.7f
                )
            )
        ),

        Lesson(
            id = "expert_speed_test",
            title = "Тест скорости: 1 минута",
            description = "Проверь свою скорость и точность печати случайного текста.",
            difficulty = Difficulty.EXPERT,
            order = 14,
            requiredKeys = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z", "SPACE", ",", "."),
            unlockRequirements = listOf("expert_symbols"),
            exercises = listOf(
                Exercise(
                    id = "speed_test_1min",
                    type = ExerciseType.SPEED_TEST,
                    title = "Тест на 1 минуту",
                    description = "Печатай предложенный текст максимально быстро и точно. Результат: WPM и точность.",
                    targetKeys = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z", "SPACE", ",", "."),
                    targetSequence = listOf(),
                    fingerHints = FingerMapping.getAllMappings() + mapOf("SPACE" to Finger.LEFT_THUMB, "," to Finger.RIGHT_MIDDLE, "." to Finger.RIGHT_RING),
                    timeLimitSec = 60,
                    minAccuracy = 0.5f,
                    minWpm = 0f
                )
            )
        )
    )

    /** Получить урок по ID */
    fun getLesson(id: String): Lesson? = allLessons.firstOrNull { it.id == id }

    /** Получить все уроки по порядку */
    fun getAllLessons(): List<Lesson> = allLessons.sortedBy { it.order }

    /** Получить доступные уроки (с учётом разблокировки) */
    fun getAvailableLessons(completedLessonIds: Set<String>): List<Lesson> {
        return allLessons.filter { lesson ->
            lesson.unlockRequirements.all { req -> req in completedLessonIds }
        }.sortedBy { it.order }
    }
}