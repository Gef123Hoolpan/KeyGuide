package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
    onOpenHotkeys: () -> Unit,
    onOpenScanner: () -> Unit
) {
    val tip = remember { KGRepo.tipOfDay() }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Appear(0) {
            Text("КлавиГид", color = KGColors.white, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(
                "Как набрать символ и не гуглить комбинации",
                color = KGColors.dim,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Appear(1) {
            SearchBar(value = query, onValueChange = onQueryChange, hint = "Найди: собака, скриншот, рубль…")
        }

        if (query.isBlank()) {
            Spacer(Modifier.height(24.dp))
            Appear(2) { SectionHeader("Часто нужны") }
            Spacer(Modifier.height(12.dp))
            Appear(3) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    KGRepo.popular.forEach { ch ->
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(KGColors.cardLight)
                                .clickable(onClick = onOpenSymbols)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(ch, color = KGColors.white, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Appear(4) {
                PressCard(onClick = onOpenSymbols, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Символы", color = KGColors.white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Собака, рубль, градус — с пошаговыми комбинациями",
                            color = KGColors.dim, fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Appear(5) {
                PressCard(onClick = onOpenHotkeys, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Горячие клавиши", color = KGColors.white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Сорок с лишним комбинаций: Windows, Word, Excel и не только",
                            color = KGColors.dim, fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Appear(6) {
                PressCard(onClick = onOpenScanner, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Сканер", color = KGColors.white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Наведи камеру на клавиатуру — подскажу, что нажать",
                            color = KGColors.dim, fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Appear(7) {
                PressCard(onClick = null, modifier = Modifier.fillMaxWidth(), color = KGColors.accentSoft) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Совет дня", color = KGColors.amber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            tip,
                            color = KGColors.white, fontSize = 14.sp, lineHeight = 20.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        } else {
            val symbolsFound = KGRepo.searchSymbols(query)
            val hotkeysFound = KGRepo.searchHotkeys(query, "Все")

            Spacer(Modifier.height(20.dp))
            Appear(2) { SectionHeader("Символы", "нашлось: ${symbolsFound.size}") }
            Spacer(Modifier.height(10.dp))
            symbolsFound.take(4).forEachIndexed { i, s ->
                Appear(3 + i) {
                    PressCard(onClick = onOpenSymbols, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text(s.name, color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                s.steps.joinToString("  →  ") { it.label },
                                color = KGColors.dim, fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Appear(9) { SectionHeader("Клавиши", "нашлось: ${hotkeysFound.size}") }
            Spacer(Modifier.height(10.dp))
            hotkeysFound.take(4).forEachIndexed { i, h ->
                Appear(10 + i) {
                    PressCard(onClick = onOpenHotkeys, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            KeyCombo(h.keys)
                            Text(
                                h.title,
                                color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Text(
                                h.desc,
                                color = KGColors.dim, fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
            if (symbolsFound.isEmpty() && hotkeysFound.isEmpty()) {
                Text(
                    "Ничего не нашлось. Попробуй другое слово — например «скопировать» или «собака».",
                    color = KGColors.dim, fontSize = 14.sp, lineHeight = 20.sp
                )
            }
        }
    }
}
