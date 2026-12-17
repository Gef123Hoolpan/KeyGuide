package com.keyguide.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private val ScreenBg = Color(0xFF111116)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var screen by remember { mutableStateOf("home") }
            var guideId by remember { mutableStateOf<String?>(null) }

            Surface(modifier = Modifier.fillMaxSize(), color = ScreenBg) {
                Crossfade(targetState = screen, label = "nav") { s ->
                    when (s) {
                        "scanner" -> ScannerScreen(
                            onBack = { screen = "home" },
                            onSymbol = { id ->
                                guideId = id
                                screen = "guide"
                            }
                        )
                        "guide" -> CharGuideScreen(
                            id = guideId,
                            onBack = { screen = "home" }
                        )
                        else -> HomeScreen(
                            onOpenScanner = { screen = "scanner" },
                            onOpenGuide = { id ->
                                guideId = id
                                screen = "guide"
                            }
                        )
                    }
                }
            }
        }
    }
}
