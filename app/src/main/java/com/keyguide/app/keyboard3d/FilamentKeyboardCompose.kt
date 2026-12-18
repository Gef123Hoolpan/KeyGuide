package com.keyguide.app.keyboard3d

import android.content.Context
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import androidx.compose.ui.AndroidView
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.keyguide.app.training.TrainingEngine
import com.keyguide.app.training.KeyPressResult

/**
 * Compose wrapper for FilamentKeyboardView
 */
@androidx.compose.runtime.Composable
fun FilamentKeyboard(
    modifier: Modifier = Modifier,
    keys: List<String> = emptyList(),
    highlightedKeys: Set<String> = emptySet(),
    onKeyPress: ((String) -> Boolean)? = null,
    onKeyRelease: ((String) -> Unit)? = null,
    showDemo: Boolean = false,
    demoKeys: List<String> = emptyList(),
    practiceMode: Boolean = false,
    practiceIndex: Int = 0,
    graphicsQuality: FilamentKeyboardView.GraphicsQuality = FilamentKeyboardView.GraphicsQuality.AUTO
) {
    val context = LocalContext.current
    val demoStarted = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val lastPracticeIndex = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(-1) }

    AndroidView(
        factory = { ctx ->
            FilamentKeyboardView(ctx).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
                setKeyPressListener(onKeyPress)
                setKeyReleaseListener(onKeyRelease)
                this.graphicsQuality = graphicsQuality
            }
        },
        update = { view ->
            view.highlightKeys(highlightedKeys)

            // Start demo only once when showDemo becomes true
            if (showDemo && demoKeys.isNotEmpty() && !demoStarted.value) {
                view.startDemo(demoKeys)
                demoStarted.value = true
            }
            // Reset demo started flag when showDemo becomes false
            if (!showDemo) {
                demoStarted.value = false
            }

            // Update practice highlight when practiceIndex changes
            if (practiceMode && demoKeys.isNotEmpty() && practiceIndex < demoKeys.size && practiceIndex != lastPracticeIndex.value) {
                view.highlightKeys(emptySet()) // Clear previous highlights
                val currentKey = demoKeys[practiceIndex]
                view.highlightKey(currentKey, true)
                lastPracticeIndex.value = practiceIndex
            }
        },
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0F))
    )
}

/**
 * Interactive 3D Keyboard with training integration
 */
@androidx.compose.runtime.Composable
fun TrainingKeyboard3D(
    modifier: Modifier = Modifier,
    engine: TrainingEngine,
    graphicsQuality: FilamentKeyboardView.GraphicsQuality = FilamentKeyboardView.GraphicsQuality.AUTO
) {
    val state = engine.state.value
    val exercise = state.currentExercise
    
    if (exercise == null) return

    val targetKeys = engine.getCurrentStepKeys()
    val nextKey = engine.getNextExpectedKey()
    val pressedKeys = state.pressedKeys
    val correctKeys = state.correctKeys

    // Determine highlighted keys
    val highlightedKeys = mutableSetOf<String>()
    if (state.phase == com.keyguide.app.training.TrainingPhase.PRACTICE) {
        targetKeys.forEach { highlightedKeys.add(it) }
    }

    FilamentKeyboard(
        modifier = modifier,
        keys = exercise.targetKeys,
        highlightedKeys = highlightedKeys,
        practiceMode = state.phase == com.keyguide.app.training.TrainingPhase.PRACTICE,
        demoKeys = exercise.targetSequence.flatten(),
        practiceIndex = state.stepIndex,
        graphicsQuality = graphicsQuality,
        onKeyPress = { keyId ->
            when (engine.onKeyPressed(keyId)) {
                KeyPressResult.CORRECT -> true
                KeyPressResult.EXERCISE_COMPLETE -> true
                KeyPressResult.ERROR -> false
                else -> false
            }
        },
        onKeyRelease = { keyId ->
            engine.onKeyReleased(keyId)
        }
    )
}

/**
 * Standalone 3D Keyboard for demonstration (Symbols/Hotkeys screens)
 */
@androidx.compose.runtime.Composable
fun DemoKeyboard3D(
    modifier: Modifier = Modifier,
    keys: List<String>,
    layout: String,
    title: String,
    onBack: () -> Unit,
    graphicsQuality: FilamentKeyboardView.GraphicsQuality = FilamentKeyboardView.GraphicsQuality.AUTO
) {
    var phase by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) } // 0=demo, 1=practice, 2=complete
    var demoIndex by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
    var practiceIndex by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
    var pressedKey by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var flashGood by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var flashBad by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var activeKey by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }

    val highlightKeys = androidx.compose.runtime.remember { mutableSetOf<String>() }
    val pressedKeys = androidx.compose.runtime.remember { mutableSetOf<String>() }

    // Demo animation
    androidx.compose.runtime.LaunchedEffect(keys) {
        phase = 0
        demoIndex = 0
        practiceIndex = 0
        pressedKey = null
        flashGood = null
        flashBad = null
        activeKey = null
        highlightKeys.clear()
        pressedKeys.clear()
        if (keys.isEmpty()) {
            phase = 3
            return@LaunchedEffect
        }
        androidx.coroutines.delay(800)
        var i = 0
        while (i < keys.size) {
            demoIndex = i
            activeKey = keys[i]
            pressedKey = keys[i]
            highlightKeys.add(keys[i])
            androidx.coroutines.delay(900)
            pressedKey = null
            highlightKeys.remove(keys[i])
            activeKey = null
            androidx.coroutines.delay(300)
            i++
        }
        demoIndex = keys.size
        phase = 1
        if (keys.isNotEmpty()) {
            highlightKeys.add(keys[0])
        }
    }

    // Reset flashes
    androidx.compose.runtime.LaunchedEffect(phase, flashGood, flashBad) {
        if (phase == 1 || phase == 2) {
            androidx.coroutines.delay(300)
            flashGood = null
            flashBad = null
        }
    }

    val onKey: (String) -> Unit = { k ->
        if (phase == 1) {
            pressedKey = k
            pressedKeys.add(k)
            val expected = if (practiceIndex < keys.size) keys[practiceIndex] else null
            if (expected != null && k == expected) {
                flashGood = k
                practiceIndex++
                activeKey = k
                highlightKeys.remove(k)
                if (practiceIndex < keys.size) {
                    highlightKeys.add(keys[practiceIndex])
                } else {
                    phase = 2
                    activeKey = null
                    highlightKeys.clear()
                }
            } else {
                flashBad = k
            }
        }
    }

    val restart: () -> Unit = {
        demoIndex = 0
        practiceIndex = 0
        flashGood = null
        flashBad = null
        pressedKey = null
        pressedKeys.clear()
        activeKey = null
        phase = 0
    }

    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .fillMaxSize()
            .background(com.keyguide.app.KGColors.bg),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(0.dp)
    ) {
        // Toolbar
        androidx.compose.foundation.layout.Box(
            modifier = androidx.compose.foundation.layout.Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(com.keyguide.app.KGColors.card)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = androidx.compose.foundation.layout.Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                androidx.compose.material3.TextButton(onClick = onBack) {
                    androidx.compose.material3.Text("← Назад", color = com.keyguide.app.KGColors.white, fontSize = 14.sp)
                }
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.width(12.dp))
                androidx.compose.material3.Text(title, color = com.keyguide.app.KGColors.white, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }

        // Layout hint
        androidx.compose.foundation.layout.Box(
            modifier = androidx.compose.foundation.layout.Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            val label = when (layout) {
                "Английская" -> "Раскладка: английская (EN)"
                "Русская" -> "Раскладка: русская (RU)"
                else -> "Раскладка: любая"
            }
            val color = when (layout) {
                "Английская" -> com.keyguide.app.KGColors.accent
                "Русская" -> com.keyguide.app.KGColors.amber
                else -> com.keyguide.app.KGColors.dim
            }
            androidx.compose.material3.Text(label, color = color, fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
        }

        // Instruction
        val stepText = when {
            phase == 0 -> if (keys.isEmpty()) "Клавиши не распознаны" else "Смотри: показываю, что нажимать (${demoIndex + 1} из ${keys.size})"
            phase == 1 -> "Твоя очередь! Жми подсвеченную клавишу (${practiceIndex + 1} из ${keys.size})"
            phase == 2 -> "Готово! Повтори на настоящей клавиатуре"
            else -> "Клавиши не распознаны — используй клавиатуру ниже как подсказку"
        }

        androidx.compose.material3.Text(
            stepText,
            color = if (phase == 2) com.keyguide.app.KGColors.keyTopLit else com.keyguide.app.KGColors.white,
            fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            modifier = androidx.compose.foundation.layout.Modifier.padding(horizontal = 16.dp, top = 8.dp)
        )

        if (flashBad != null) {
            androidx.compose.material3.Text(
                "Не та клавиша — дождись подсветки и нажми её",
                color = com.keyguide.app.KGColors.amber,
                fontSize = 12.sp,
                modifier = androidx.compose.foundation.layout.Modifier.padding(horizontal = 16.dp, top = 4.dp)
            )
        }

        // 3D Keyboard
        androidx.compose.foundation.layout.Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .weight(1f)
                .background(Color(0xFF0D0D14))
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            // For standalone demo use, creates its own engine.
            // For training integration, use TrainingKeyboard3D directly with a shared engine.
            TrainingKeyboard3D(
                modifier = androidx.compose.foundation.layout.Modifier.fillMaxSize(),
                engine = androidx.compose.runtime.remember { TrainingEngine() },
                graphicsQuality = graphicsQuality
            )
        }

        // Controls
        androidx.compose.foundation.layout.Row(
            modifier = androidx.compose.foundation.layout.Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
        ) {
            androidx.compose.material3.FilledButton(
                onClick = restart,
                modifier = androidx.compose.foundation.layout.Modifier.weight(1f).height(48.dp)
            ) {
                androidx.compose.material3.Text("Заново", color = com.keyguide.app.KGColors.white, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            }
            if (phase != 3 && phase != 2) {
                androidx.compose.material3.OutlinedButton(
                    onClick = { phase = 3 },
                    modifier = androidx.compose.foundation.layout.Modifier.weight(1f).height(48.dp)
                ) {
                    androidx.compose.material3.Text("Не получилось?", color = com.keyguide.app.KGColors.amber, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                }
            } else if (phase == 3) {
                androidx.compose.material3.FilledButton(
                    onClick = { phase = 1 },
                    modifier = androidx.compose.foundation.layout.Modifier.weight(1f).height(48.dp)
                ) {
                    androidx.compose.material3.Text("К практике", color = com.keyguide.app.KGColors.white, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                }
            } else {
                androidx.compose.material3.FilledButton(
                    onClick = restart,
                    modifier = androidx.compose.foundation.layout.Modifier.weight(1f).height(48.dp)
                ) {
                    androidx.compose.material3.Text("Заново", color = com.keyguide.app.KGColors.white, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                }
            }
        }
    }
}