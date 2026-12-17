package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HotkeysScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit
) {
    var category by remember { mutableStateOf("Все") }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        TopRow("Горячие клавиши", onBack = onBack)
        Spacer(Modifier.height(14.dp))
        SearchBar(value = query, onValueChange = onQueryChange, hint = "Найди: скопировать, скриншот, фильтр…")
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            KGRepo.categories.forEach { c ->
                Chip(text = c, selected = category == c, onClick = { category = c })
            }
        }
        Spacer(Modifier.height(12.dp))

        val found = KGRepo.searchHotkeys(query, category)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (found.isEmpty()) {
                Text(
                    "Пусто. Попробуй другое слово или выбери другой раздел.",
                    color = KGColors.dim, fontSize = 14.sp
                )
            }
            found.forEachIndexed { i, h ->
                Appear(i.coerceAtMost(8)) {
                    PressCard(onClick = null, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            KeyCombo(h.keys)
                            Text(
                                h.title,
                                color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Text(
                                h.desc,
                                color = KGColors.dim, fontSize = 13.sp, lineHeight = 18.sp,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
