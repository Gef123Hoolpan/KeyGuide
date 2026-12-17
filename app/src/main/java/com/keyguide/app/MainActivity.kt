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
    var selectedSymbol by remember { mutableStateOf<SymbolItem?>(null) }
    var selectedHotkey by remember { mutableStateOf<HotkeyItem?>(null) }

    when (screen) {
        KGScreen.Home -> HomeScreen(
            query = query,
            onQueryChange = { query = it },
            onOpenSymbols = { symbol: SymbolItem? ->
                selectedSymbol = symbol
                screen = KGScreen.Symbols
            },
            onOpenHotkeys = { hotkey: HotkeyItem? ->
                selectedHotkey = hotkey
                screen = KGScreen.Hotkeys
            },
            onOpenScanner = { screen = KGScreen.Scanner }
        )
        KGScreen.Symbols -> SymbolsScreen(
            query = query,
            onQueryChange = { query = it },
            onBack = { screen = KGScreen.Home; query = ""; selectedSymbol = null },
            initialSymbol = selectedSymbol
        )
        KGScreen.Hotkeys -> HotkeysScreen(
            query = query,
            onQueryChange = { query = it },
            onBack = { screen = KGScreen.Home; query = ""; selectedHotkey = null },
            initialHotkey = selectedHotkey
        )
        KGScreen.Scanner -> ScannerScreen(
            onSymbol = { symbol -> screen = KGScreen.Symbols; query = symbol; selectedSymbol = null },
            onBack = { screen = KGScreen.Home; query = "" }
        )
    }
}