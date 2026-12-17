package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SymbolsScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit
) {
    var selected by remember { mutableStateOf<SymbolItem?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        if (selected == null) {
            TopRow("Символы", onBack = onBack)
            Spacer(Modifier.height(14.dp))
            SearchBar(value = query, onValueChange = onQueryChange, hint = "Найди символ: собака, рубль, градус…")
            Spacer(Modifier.height(12.dp))

            val found = KGRepo.searchSymbols(query)
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (found.isEmpty()) {
                    Text(
                        "Ничего не нашлось. Попробуй другое слово — например «собака» или «стрелка».",
                        color = KGColors.dim, fontSize = 14.sp, lineHeight = 20.sp
                    )
                }
                found.forEachIndexed { i, s ->
                    Appear(i.coerceAtMost(8)) {
                        PressCard(onClick = { selected = s }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(KGColors.accentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(s.char, color = KGColors.white, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(Modifier.padding(start = 12.dp)) {
                                    Text(s.name, color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        s.steps.joinToString("  →  ") { it.label },
                                        color = KGColors.dim, fontSize = 12.sp,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            SymbolDetail(s = selected!!, onBack = { selected = null })
        }
    }
}

@Composable
private fun SymbolDetail(s: SymbolItem, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TopRow(s.name, onBack = onBack)
        Spacer(Modifier.height(20.dp))
        SectionHeader("Как набрать")
        Spacer(Modifier.height(12.dp))
        StepsRow(s.steps)
        Spacer(Modifier.height(16.dp))
        PressCard(onClick = null, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(s.note, color = KGColors.white, fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            KGRepo.LAYOUT_HINT,
            color = KGColors.dim, fontSize = 12.sp, lineHeight = 16.sp
        )
    }
}
