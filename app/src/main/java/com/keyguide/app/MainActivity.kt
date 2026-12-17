package com.keyguide.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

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
    var hotkeyQuery by remember { mutableStateOf("") }

    Box(Modifier.fillMaxSize().background(KGColors.bg)) {
        Crossfade(targetState = screen, animationSpec = tween(250), label = "nav") { s ->
            when (s) {
                "scanner" -> ScannerScreen(
                    onBack = { screen = "home" },
                    onSymbol = { guideChar = it }
                )
                "symbols" -> SymbolsScreen(
                    onBack = { screen = "home" },
                    onSymbol = { guideChar = it }
                )
                "hotkeys" -> HotkeysScreen(
                    onBack = { screen = "home" },
                    initialQuery = hotkeyQuery
                )
                else -> HomeScreen(
                    onOpenScanner = { screen = "scanner" },
                    onOpenSymbols = { screen = "symbols" },
                    onOpenHotkeys = { q ->
                        hotkeyQuery = q
                        screen = "hotkeys"
                    },
                    onSymbol = { guideChar = it }
                )
            }
        }
    }

    guideChar?.let { ch ->
        ModalBottomSheet(
            onDismissRequest = { guideChar = null },
            containerColor = KGColors.card
        ) {
            SymbolDetail(ch)
        }
    }
}
