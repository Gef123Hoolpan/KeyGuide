package com.keyguide.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KGApp()
        }
    }
}

@Composable
fun KGApp() {
    var screen by remember { mutableStateOf(KGScreen.Home) }
    var query by remember { mutableStateOf("") }

    Box(
        Modifier
            .fillMaxSize()
            .background(KGColors.bg)
    ) {
        Crossfade(targetState = screen, animationSpec = tween(250), label = "nav") { s ->
            when (s) {
                KGScreen.Home -> HomeScreen(
                    query = query,
                    onQueryChange = { query = it },
                    onOpenSymbols = { screen = KGScreen.Symbols },
                    onOpenHotkeys = { screen = KGScreen.Hotkeys },
                    onOpenScanner = { screen = KGScreen.Scanner }
                )
                KGScreen.Symbols -> SymbolsScreen(
                    query = query,
                    onQueryChange = { query = it },
                    onBack = { screen = KGScreen.Home }
                )
                KGScreen.Hotkeys -> HotkeysScreen(
                    query = query,
                    onQueryChange = { query = it },
                    onBack = { screen = KGScreen.Home }
                )
                KGScreen.Scanner -> ScannerScreen(
                    onBack = { screen = KGScreen.Home }
                )
            }
        }
    }
}
