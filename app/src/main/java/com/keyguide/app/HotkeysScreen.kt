package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
                    PressCard(onClick = null) {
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
                        }
                    }
                }
            }
        }
    }
}
