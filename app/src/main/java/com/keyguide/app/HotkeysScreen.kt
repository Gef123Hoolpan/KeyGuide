package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Экран горячих клавиш: поиск, чипы-категории и список комбинаций на 3D-клавишах. */
@Composable
fun HotkeysScreen(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Все") }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
    ) {
        Column(Modifier.padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(18.dp))
            TopRow("Горячие клавиши", onBack)
            Spacer(Modifier.height(14.dp))
            Appear(0) {
                SearchBar(
                    value = query,
                    onValueChange = { query = it },
                    hint = "Например: скриншот, копировать…"
                )
            }
            Spacer(Modifier.height(12.dp))
            Appear(1) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KGRepo.categories.forEach { cat ->
                        Chip(text = cat, selected = cat == category) { category = cat }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        val results = remember(query, category) { KGRepo.searchHotkeys(query, category) }

        if (results.isEmpty()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🤷", fontSize = 40.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Ничего не нашлось",
                    color = KGColors.white,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Попробуй другое слово — например «скопировать» или «окна»",
                    color = KGColors.dim,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
            ) {
                results.forEachIndexed { i, hk ->
                    Appear(i.coerceAtMost(10)) {
                        PressCard(
                            onClick = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                KeyCombo(hk.keys)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    hk.title,
                                    color = KGColors.white,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    hk.desc,
                                    color = KGColors.dim,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(hk.category, color = KGColors.amber, fontSize = 11.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(KGRepo.LAYOUT_HINT, color = KGColors.dim, fontSize = 11.sp)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
