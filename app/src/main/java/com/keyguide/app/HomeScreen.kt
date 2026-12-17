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
    onOpenSymbols: (SymbolItem? = null) -> Unit,
    onOpenHotkeys: (HotkeyItem? = null) -> Unit,
    onOpenScanner: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Appear(0) {
            Column {
                Text("КлавиГид", color = KGColors.white, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Как набрать ₽, © и что нажать, чтобы скопировать",
                    color = KGColors.dim,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Appear(1) {
            SearchBar(
                value = query,
                onValueChange = onQueryChange,
                hint = "Символ или команда…",
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        val searching = query.isNotBlank()
        if (searching) {
            val syms = KGRepo.searchSymbols(query)
            val hks = KGRepo.searchHotkeys(query, "Все")

            if (syms.isEmpty() && hks.isEmpty()) {
                Appear(2) {
                    Column(Modifier.padding(top = 20.dp)) {
                        Text("Ничего не нашлось", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Попробуй другое слово: «собака», «скриншот», «тире»",
                            color = KGColors.dim,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                if (hks.isNotEmpty()) {
                    Appear(2) {
                        Column(Modifier.padding(top = 18.dp)) {
                            SectionHeader("Команды")
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 10.dp)) {
                                hks.take(3).forEach { hk ->
                                    PressCard(onClick = { onOpenHotkeys(hk) }) {
                                        Column(Modifier.padding(12.dp)) {
                                            KeyCombo(hk.keys)
                                            Text(
                                                hk.title,
                                                color = KGColors.white,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(top = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (syms.isNotEmpty()) {
                    Appear(3) {
                        Column(Modifier.padding(top = 18.dp)) {
                            SectionHeader("Символы")
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(top = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                syms.take(8).forEach { s ->
                                    PressCard(onClick = { onOpenSymbols(s) }) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Text(s.char, color = KGColors.white, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                                            Text(
                                                s.name.substringBefore(" ("),
                                                color = KGColors.dim,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Appear(2) {
                Column(Modifier.padding(top = 20.dp)) {
                    SectionHeader("Часто нужны")
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KGRepo.popular.forEach { c ->
                            val symbol = KGRepo.symbols.firstOrNull { it.char == c }
                            PressCard(onClick = { onOpenSymbols(symbol) }) {
                                Box(
                                    Modifier.size(56.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(c, color = KGColors.white, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Appear(3) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 18.dp)) {
                    PressCard(onClick = { onOpenSymbols(null) }) {
                        Column(Modifier.padding(16.dp)) {
                            Text("✦", color = KGColors.accent, fontSize = 20.sp)
                            Text("Символы", color = KGColors.white, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                            Text("Собака, рубль, градус и ещё 30 знаков — с пошаговыми комбинациями клавиш.", color = KGColors.dim, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    PressCard(onClick = { onOpenHotkeys(null) }) {
                        Column(Modifier.padding(16.dp)) {
                            Text("⚡", color = KGColors.amber, fontSize = 20.sp)
                            Text("Горячие клавиши", color = KGColors.white, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                            Text("Ctrl+C, скриншот, диспетчер задач — по разделам, человеческим языком.", color = KGColors.dim, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    PressCard(onClick = onOpenScanner) {
                        Column(Modifier.padding(16.dp)) {
                            Text("📷", color = KGColors.accent, fontSize = 20.sp)
                            Text("Сканер", color = KGColors.white, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                            Text("Наведи камеру на текст — приложение найдёт символы на фото.", color = KGColors.dim, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }

            Appear(4) {
                PressCard(onClick = null, modifier = Modifier.padding(top = 12.dp), color = KGColors.accentSoft) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Совет дня", color = KGColors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            KGRepo.tipOfDay(),
                            color = KGColors.white,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
