package com.keyguide.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.keyguide.app.KeyData
import com.keyguide.app.KGRepo
import com.keyguide.app.keyboard3d.DemoKeyboard3D
import com.keyguide.app.ui.components.*
import com.keyguide.app.ui.theme.KGColors

@Composable
fun SymbolsScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    initialSymbol: KeyData.SymbolItem? = null
) {
    var selected by remember { mutableStateOf<KeyData.SymbolItem?>(initialSymbol) }

    LaunchedEffect(initialSymbol) {
        selected = initialSymbol
    }

    val sel = selected
    if (sel != null) {
        SymbolDetail(symbol = sel, onBack = { selected = null })
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .statusBarsPadding()
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Appear(0) { TopRow("Символы", onBack) }
            Appear(1) {
                SearchBar(
                    value = query,
                    onValueChange = onQueryChange,
                    hint = "Например: собака",
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        val list = KGRepo.searchSymbols(query)
        if (list.isEmpty()) {
            Column(Modifier.padding(16.dp)) {
                Text("Ничего не нашлось", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Попробуй другое слово: «собака», «рубль», «стрелка»",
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
                items(list) { s ->
                    PressCard(onClick = { selected = s }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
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
                                if (s.keywords.isNotEmpty()) {
                                    Text(
                                        s.keywords.take(3).joinToString(" · "),
                                        color = KGColors.dim,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SymbolDetail(symbol: KeyData.SymbolItem, onBack: () -> Unit) {
    var showKeyboard by remember { mutableStateOf(false) }
    if (showKeyboard) {
        DemoKeyboard3D(
            modifier = Modifier.fillMaxSize(),
            keys = com.keyguide.app.extractKeySequence(symbol.steps),
            layout = symbol.layout,
            title = symbol.name,
            onBack = { showKeyboard = false }
        )
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        TopRow(symbol.name, onBack)

        LayoutHintChip(layout = symbol.layout, onClick = { showKeyboard = true })

        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(KGColors.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(
                symbol.char,
                color = KGColors.white,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        }

        PressCard(onClick = { showKeyboard = true }, modifier = Modifier.padding(top = 12.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Как набрать", color = KGColors.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                StepsRow(symbol.steps)
                Text(
                    symbol.note,
                    color = KGColors.dim,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(
                    "Нажми — покажу на 3D-клавиатуре, что и в каком порядке жать",
                    color = KGColors.amber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }

        PressCard(onClick = null, modifier = Modifier.padding(top = 12.dp), color = KGColors.accentSoft) {
            Text(
                KGRepo.LAYOUT_HINT,
                color = KGColors.amber,
                fontSize = 12.sp,
                modifier = Modifier.padding(14.dp)
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}