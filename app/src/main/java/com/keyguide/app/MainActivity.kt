package com.keyguide.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun KGApp() {
    var screen by remember { mutableStateOf(KGScreen.Home) }
    var query by remember { mutableStateOf("") }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            fadeIn(tween(250)) togetherWith fadeOut(tween(250))
        },
        label = "kgScreens"
    ) { current ->
        Column(
            Modifier
                .fillMaxSize()
                .background(KGColors.bg)
                .systemBarsPadding()
        ) {
            when (current) {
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
