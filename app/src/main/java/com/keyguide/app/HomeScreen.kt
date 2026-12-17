package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenSymbols: () -> Unit,
    onOpenSymbol: (String) -> Unit,
    onOpenHotkeys: () -> Unit,
    onOpenHotkey: (HotkeyItem) -> Unit,
    onOpenOffice: (String) -> Unit,
    onOpenScanner: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("КлавГид", color = KGColors.white, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            "Подскажу, какую клавишу нажать",
            color = KGColors.dim,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 3.dp, bottom = 14.dp)
        )

        SearchBar(
            value = query,
            onValueChange = onQueryChange,
            hint = "Найти символ или действие…"
        )

        if (query.isNotBlank()) {
            val symbols = KGRepo.searchSymbols(query)
            val hotkeys = KGRepo.searchHotkeys(query, "Все")
            Text("Результаты", color = KGColors.white, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
            symbols.forEach { symbol ->
                PressCard(
                    onClick = { onOpenSymbol(symbol.char) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(symbol.char, color = KGColors.white, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(symbol.name, color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Показать, какие клавиши нажать", color = KGColors.dim, fontSize = 12.sp)
                        }
                    }
                }
            }
            hotkeys.forEach { hotkey ->
                PressCard(
                    onClick = { onOpenHotkey(hotkey) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(hotkey.title, color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(hotkey.keys.joinToString(" + "), color = KGColors.accent, fontSize = 13.sp,
                            modifier = Modifier.padding(top = 3.dp))
                        Text(hotkey.desc, color = KGColors.dim, fontSize = 12.sp,
                            modifier = Modifier.padding(top = 3.dp))
                    }
                }
            }
            if (symbols.isEmpty() && hotkeys.isEmpty()) {
                Text("Ничего не найдено. Попробуй другое слово.", color = KGColors.dim,
                    modifier = Modifier.padding(top = 12.dp))
            }
            Spacer(Modifier.height(20.dp))
        } else {
            Text("Часто ищут", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 18.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KGRepo.popular.forEach { symbol ->
                    PressCard(onClick = { onOpenSymbol(symbol) }) {
                        Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                            Text(symbol, color = KGColors.white, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Text("Разделы", color = KGColors.white, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 20.dp, bottom = 9.dp))
            MenuRow("⌨", "Символы", "Как набрать @, ₽, №, стрелки и другие знаки", onOpenSymbols)
            MenuRow("⚡", "Горячие клавиши", "Копировать, вставить, скриншот и Windows", onOpenHotkeys)

            Text("Офисные программы", color = KGColors.white, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 18.dp, bottom = 9.dp))
            MenuRow("W", "Microsoft Word", "Текст, страницы, оформление", { onOpenOffice("Word") })
            MenuRow("X", "Microsoft Excel", "Таблицы, формулы, данные", { onOpenOffice("Excel") })
            MenuRow("P", "Microsoft PowerPoint", "Слайды и презентации", { onOpenOffice("PowerPoint") })

            Text("Дополнительно", color = KGColors.white, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 18.dp, bottom = 9.dp))
            MenuRow("▧", "Сканер символов", "Найти знак на фотографии или картинке", onOpenScanner)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun MenuRow(icon: String, title: String, subtitle: String, onClick: () -> Unit) {
    PressCard(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(KGColors.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, color = KGColors.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = KGColors.dim, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
            }
            Text("›", color = KGColors.accent, fontSize = 24.sp)
        }
    }
}
