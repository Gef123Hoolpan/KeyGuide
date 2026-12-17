package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
    onOpenHotkeys: () -> Unit,
    onOpenScanner: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Appear(0) {
            Text("KeyGuide", color = KGColors.white, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(
                "Символы и горячие клавиши — простым языком",
                color = KGColors.dim,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Appear(1) {
            SearchBar(
                value = query,
                onValueChange = onQueryChange,
                hint = "Например: собака, скриншот, копировать…",
                modifier = Modifier.padding(top = 18.dp)
            )
        }

        if (query.isBlank()) {
            Appear(2) {
                Column(Modifier.padding(top = 24.dp)) {
                    SectionHeader("Часто нужные", "Самые ходовые символы")
                    Row(
                        Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KGRepo.popular.forEach { c ->
                            Box(
                                Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(KGColors.cardLight)
                                    .clickable {
                                        onQueryChange(c)
                                        onOpenSymbols()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(c, color = KGColors.white, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }

            Appear(3) {
                PressCard(
                    onClick = onOpenSymbols,
                    modifier = Modifier
                        .padding(top = 24.dp)
                        .fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Символы", color = KGColors.white, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Как набрать @, №, ₽ и ещё 30 знаков — по шагам",
                            color = KGColors.dim,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Appear(4) {
                PressCard(
                    onClick = onOpenHotkeys,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Горячие клавиши", color = KGColors.white, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "45 комбинаций: Windows, Word, Excel и не только",
                            color = KGColors.dim,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Appear(5) {
                PressCard(
                    onClick = onOpenScanner,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Сканер клавиатуры", color = KGColors.white, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Посмотри свою клавиатуру крупно — какая клавиша где",
                            color = KGColors.dim,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Appear(6) {
                PressCard(
                    onClick = null,
                    modifier = Modifier
                        .padding(top = 24.dp)
                        .fillMaxWidth(),
                    color = KGColors.accentSoft
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            "Совет дня",
                            color = KGColors.amber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            KGRepo.tipOfDay(),
                            color = KGColors.white,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }

            Appear(7) {
                Text(
                    KGRepo.LAYOUT_HINT,
                    color = KGColors.dim,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        } else {
            Appear(2) {
                val foundKeys = KGRepo.searchHotkeys(query, "Все").take(4)
                val foundSymbols = KGRepo.searchSymbols(query).take(6)

                Column(Modifier.fillMaxWidth()) {
                    if (foundKeys.isEmpty() && foundSymbols.isEmpty()) {
                        Text(
                            "Ничего не нашлось. Попробуй другое слово — например «скриншот» или «копировать».",
                            color = KGColors.dim,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(top = 24.dp)
                        )
                    } else {
                        if (foundKeys.isNotEmpty()) {
                            SectionHeader("Клавиши", null)
                            foundKeys.forEach { hk ->
                                PressCard(
                                    onClick = onOpenHotkeys,
                                    modifier = Modifier
                                        .padding(top = 10.dp)
                                        .fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        KeyCombo(hk.keys)
                                        Text(
                                            hk.title,
                                            color = KGColors.white,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                        Text(hk.desc, color = KGColors.dim, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                        if (foundSymbols.isNotEmpty()) {
                            SectionHeader("Символы", null)
                            foundSymbols.forEach { sym ->
                                Row(
                                    Modifier
                                        .padding(top = 10.dp)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(KGColors.card)
                                        .clickable { onOpenSymbols() }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(sym.char, color = KGColors.white, fontSize = 24.sp)
                                    Spacer(Modifier.width(14.dp))
                                    Text(sym.name, color = KGColors.white, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
