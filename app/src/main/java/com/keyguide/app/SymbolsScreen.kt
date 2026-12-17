package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

@Composable
fun SymbolsScreen(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { KGRepo.searchSymbols(query) }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        TopRow("Символы", onBack)
        Spacer(Modifier.height(14.dp))
        Appear(0) {
            SearchBar(
                value = query,
                onValueChange = { query = it },
                hint = "Найди символ: собака, рубль, градус…"
            )
        }
        Spacer(Modifier.height(14.dp))

        if (results.isEmpty()) {
            Appear(1) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🤷", fontSize = 40.sp)
                    Text(
                        "Не нашёл такого. Попробуй другое слово —\nнапример «собака» или «рубль».",
                        color = KGColors.dim,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(results) { item ->
                    Appear(if (query.isEmpty()) results.indexOf(item).coerceAtMost(8) else 0) {
                        PressCard(onClick = null) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(KGColors.accentSoft)
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            item.char,
                                            color = KGColors.white,
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Text(
                                        item.name,
                                        color = KGColors.white,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                StepsRow(item.steps)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    item.note,
                                    color = KGColors.dim,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SymbolDetail(symbol: SymbolItem, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        TopRow(symbol.name, onBack)
        Spacer(Modifier.height(18.dp))
        PressCard(onClick = null, color = KGColors.accentSoft) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(symbol.char, color = KGColors.white, fontSize = 64.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))
        SectionHeader("Как набрать", "по шагам")
        Spacer(Modifier.height(12.dp))
        StepsRow(symbol.steps)
        Spacer(Modifier.height(16.dp))
        SectionHeader("Что это")
        Spacer(Modifier.height(8.dp))
        Text(symbol.note, color = KGColors.dim, fontSize = 14.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(20.dp))
        PressCard(onClick = null, color = KGColors.card) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("💡", fontSize = 16.sp)
                Spacer(Modifier.width(10.dp))
                Text(
                    KGRepo.LAYOUT_HINT,
                    color = KGColors.amber,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
