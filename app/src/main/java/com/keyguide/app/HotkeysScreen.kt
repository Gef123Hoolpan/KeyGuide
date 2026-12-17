package com.keyguide.app

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HotkeysScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    initialCategory: String = "Все",
    initialHotkey: HotkeyItem? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var category by remember(initialCategory) { mutableStateOf(initialCategory) }
    var board by remember(initialHotkey) {
        mutableStateOf(initialHotkey?.let { hotkeyToSteps(it.keys) })
    }

    board?.let { steps ->
        Keyboard3D(steps = steps, onBack = { board = null })
        return
    }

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
                    hint = "Например: копировать",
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
                    KGRepo.categories.forEach { item ->
                        Chip(text = item, selected = item == category, onClick = { category = item })
                    }
                }
            }
        }

        val list = KGRepo.searchHotkeys(query, category)
        if (list.isEmpty()) {
            Column(Modifier.padding(16.dp)) {
                Text("Ничего не найдено", color = KGColors.white, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Попробуй другое слово: «скриншот», «копировать», «сохранить».",
                    color = KGColors.dim,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list) { hotkey ->
                    PressCard(onClick = {
                        val steps = hotkeyToSteps(hotkey.keys)
                        if (steps.isNotEmpty()) {
                            board = steps
                        } else {
                            Toast.makeText(context, "Для этой команды пока нет схемы клавиатуры", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Column(Modifier.padding(13.dp)) {
                            KeyCombo(hotkey.keys)
                            Text(
                                hotkey.title,
                                color = KGColors.white,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Text(
                                hotkey.desc,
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
