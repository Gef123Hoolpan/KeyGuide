package com.keyguide.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KGApp() }
    }
}

@Composable
fun KGApp() {
    var screen by remember { mutableStateOf(KGScreen.Home) }
    var query by remember { mutableStateOf("") }
    var symbolToOpen by remember { mutableStateOf<String?>(null) }
    var hotkeyToOpen by remember { mutableStateOf<HotkeyItem?>(null) }
    var hotkeyCategory by remember { mutableStateOf("Все") }

    when (screen) {
        KGScreen.Home -> HomeScreen(
            query = query,
            onQueryChange = { query = it },
            onOpenSymbols = { query = ""; symbolToOpen = null; screen = KGScreen.Symbols },
            onOpenSymbol = { symbol -> query = symbol; symbolToOpen = symbol; screen = KGScreen.Symbols },
            onOpenHotkeys = { query = ""; hotkeyToOpen = null; hotkeyCategory = "Все"; screen = KGScreen.Hotkeys },
            onOpenHotkey = { hotkey -> query = ""; hotkeyToOpen = hotkey; hotkeyCategory = hotkey.category; screen = KGScreen.Hotkeys },
            onOpenOffice = { category -> query = ""; hotkeyToOpen = null; hotkeyCategory = category; screen = KGScreen.Hotkeys },
            onOpenScanner = { screen = KGScreen.Scanner }
        )
        KGScreen.Symbols -> SymbolsScreen(
            query = query,
            onQueryChange = { query = it },
            initialSymbol = symbolToOpen,
            onBack = { screen = KGScreen.Home; query = ""; symbolToOpen = null }
        )
        KGScreen.Hotkeys -> HotkeysScreen(
            query = query,
            onQueryChange = { query = it },
            initialCategory = hotkeyCategory,
            initialHotkey = hotkeyToOpen,
            onBack = { screen = KGScreen.Home; query = ""; hotkeyToOpen = null; hotkeyCategory = "Все" }
        )
        KGScreen.Scanner -> ScannerScreen(
            onSymbol = { symbol -> screen = KGScreen.Symbols; query = symbol; symbolToOpen = symbol },
            onBack = { screen = KGScreen.Home; query = "" }
        )
    }
}
