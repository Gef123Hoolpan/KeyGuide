package com.keyguide.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HotkeysScreen(onBack: () -> Unit, initialQuery: String = "") {
    var query by remember { mutableStateOf(initialQuery) }
    var catId by remember { mutableStateOf("all") }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
        TopRow("Горячие клавиши", onBack)
        Spacer(Modifier.height(12.dp))
        SearchBar(
            value = query,
            onValueChange = { query = it },
            hint = "Например: скопировать, скриншот, Excel…"
        )
        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Chip("Все", catId == "all") { catId = "all" } }
            items(KGData.Hotkeys) { c ->
                Chip(c.title, catId == c.id) { catId = c.id }
            }
        }
        Spacer(Modifier.height(6.dp))

        val visibleCats = if (catId == "all") KGData.Hotkeys else KGData.Hotkeys.filter { it.id == catId }
        val hasResults = query.isBlank() || visibleCats.any { cat ->
            cat.items.any { hk ->
                matches(
                    query,
                    hk.title + " " + hk.desc + " " + hk.keys.joinToString(" ") + " " + hk.keywords.joinToString(" ")
                )
            }
        }

        if (!hasResults) {
            Spacer(Modifier.height(20.dp))
            Text(
                "Не нашёл ничего по запросу. Попробуй другое слово: «скопировать», «скриншот», «выравнивание».",
                color = KGColors.dim,
                fontSize = 14.sp
            )
        }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            visibleCats.forEach { cat ->
                val items = cat.items.filter { hk ->
                    query.isBlank() || matches(
                        query,
                        hk.title + " " + hk.desc + " " + hk.keys.joinToString(" ") + " " + hk.keywords.joinToString(" ")
                    )
                }
                if (items.isEmpty()) return@forEach
                Spacer(Modifier.height(8.dp))
                SectionHeader(cat.title, cat.subtitle)
                Spacer(Modifier.height(10.dp))
                items.forEachIndexed { i, hk ->
                    Appear(i) {
                        PressCard(onClick = null) {
                            Column(Modifier.padding(16.dp)) {
                                Text(hk.title, color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    hk.desc,
                                    color = KGColors.dim,
                                    fontSize = 13.sp,
                                    lineHeight = 17.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                KeyCombo(hk.keys)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
