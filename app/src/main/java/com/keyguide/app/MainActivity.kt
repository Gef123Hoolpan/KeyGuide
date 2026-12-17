package com.keyguide.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KGApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KGApp() {
    var screen by remember { mutableStateOf("home") }
    var guideChar by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize().background(KGColors.bg)) {
        Crossfade(targetState = screen, label = "nav") { s ->
            when (s) {
                "scanner" -> ScannerScreen(
                    onBack = { screen = "home" },
                    onSymbol = { guideChar = it }
                )
                else -> HomeScreen(
                    onOpenScanner = { screen = "scanner" },
                    onChar = { guideChar = it }
                )
            }
        }
    }

    guideChar?.let { ch ->
        ModalBottomSheet(
            onDismissRequest = { guideChar = null },
            containerColor = KGColors.card
        ) {
            GuideContent(ch)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onOpenScanner: () -> Unit, onChar: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf(KeyData.HOTKEYS[0].category) }

    val q = query.trim().lowercase()
    val cats = KeyData.HOTKEYS.map { it.category }.distinct()
    val items = if (q.isEmpty()) {
        KeyData.HOTKEYS.filter { it.category == cat }
    } else {
        KeyData.HOTKEYS.filter {
            it.title.lowercase().contains(q) ||
                it.combo.joinToString("").lowercase().contains(q)
        }
    }

    Column(Modifier.fillMaxSize().background(KGColors.bg)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text("КлавГид", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = KGColors.text)
            Text("Как набрать символ и куда жать на ПК", fontSize = 13.sp, color = KGColors.dim)
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, end = 16.dp, bottom = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Карточка сканера
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(KGColors.gradient)
                        .clickable { onOpenScanner() }
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(52.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📷", fontSize = 24.sp)
                        }
                        Spacer(Modifier.size(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Сканер символа", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Фото надписи → тап по символу → схема клавиатуры",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                        Text("→", color = Color.White, fontSize = 22.sp)
                    }
                }
            }

            // Фильтры категорий
            item {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cats.forEach { c ->
                        val sel = c == cat && q.isEmpty()
                        val bg by animateColorAsState(
                            if (sel) KGColors.accent else KGColors.card,
                            label = "chip"
                        )
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(bg)
                                .border(
                                    1.dp,
                                    if (sel) KGColors.accent else KGColors.keyBorder,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { cat = c; query = "" }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(c, color = if (sel) Color.White else KGColors.dim, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Список горячих клавиш
            if (items.isEmpty()) {
                item {
                    Text(
                        "Ничего не нашлось. Введите одиночный символ — покажу его раскладку.",
                        color = KGColors.dim,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(items.size) { i ->
                    val h = items[i]
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(KGColors.card)
                            .border(1.dp, KGColors.keyBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Text(h.title, color = KGColors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(7.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            h.combo.forEachIndexed { j, k ->
                                if (j > 0) PillSep("+")
                                PillKey(k, KGColors.accent)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(h.desc, color = KGColors.dim, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }

            // Быстрые символы
            item {
                Text("Быстрые символы", color = KGColors.dim, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeyData.QUICK_SYMBOLS.forEach { ch ->
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(KGColors.key)
                                .border(1.dp, KGColors.accent, RoundedCornerShape(12.dp))
                                .clickable { onChar(ch) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(ch, color = KGColors.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Нижняя строка ввода
        Column(
            Modifier
                .fillMaxWidth()
                .background(KGColors.surface)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            TextField(
                value = query,
                onValueChange = { v ->
                    query = v
                    if (v.length == 1) {
                        val c = v[0]
                        if (KeyData.charGuide(c) != null) onChar(c.toString())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Введите символ: @, №, ? … или имя клавиши", color = KGColors.dim, fontSize = 14.sp) },
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = KGColors.key,
                    unfocusedContainerColor = KGColors.key,
                    focusedTextColor = KGColors.text,
                    unfocusedTextColor = KGColors.text,
                    cursorColor = KGColors.accent,
                    focusedIndicatorColor = KGColors.accent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "1 символ — покажу клавиши · слово — найду горячую клавишу",
                color = KGColors.dim,
                fontSize = 11.sp
            )
        }
    }
}
