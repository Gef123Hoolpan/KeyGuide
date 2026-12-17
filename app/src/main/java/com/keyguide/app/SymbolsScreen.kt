package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SymbolsScreen(onBack: () -> Unit, onSymbol: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val list = if (query.isBlank()) {
        KGData.Symbols
    } else {
        KGData.Symbols.filter {
            matches(query, it.symbol + " " + it.name + " " + it.why + " " + it.keywords.joinToString(" "))
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
        TopRow("Символы и знаки", onBack)
        Spacer(Modifier.height(12.dp))
        SearchBar(
            value = query,
            onValueChange = { query = it },
            hint = "Найти: собачка, тире, кавычки…"
        )
        Spacer(Modifier.height(14.dp))

        if (list.isEmpty()) {
            Text(
                "Не нашёл. Попробуй иначе: «собака», «кавычки», «процент».",
                color = KGColors.dim,
                fontSize = 14.sp
            )
        }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            list.forEachIndexed { i, g ->
                Appear(i) {
                    PressCard(onClick = { onSymbol(g.symbol) }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(KGColors.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(g.symbol, color = KGColors.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(g.name, color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    g.why,
                                    color = KGColors.dim,
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun SymbolDetail(symbol: String) {
    val g = KGData.Symbols.firstOrNull { it.symbol == symbol } ?: return
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(KGColors.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(g.symbol, color = KGColors.accent, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(g.name, color = KGColors.white, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Как набрать — пошагово", color = KGColors.dim, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Почему так", color = KGColors.amber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(
            g.why,
            color = KGColors.white,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
        Spacer(Modifier.height(18.dp))
        g.methods.forEach { m ->
            Chip(m.layout, selected = true, onClick = {})
            Spacer(Modifier.height(10.dp))
            StepsRow(m.steps)
            Spacer(Modifier.height(18.dp))
        }
        Text(
            "Подсказка: раскладку переключает Alt + Shift (или Win + Пробел). Shift держат, пока нажимают вторую клавишу.",
            color = KGColors.dim,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
        Spacer(Modifier.height(24.dp))
    }
}
