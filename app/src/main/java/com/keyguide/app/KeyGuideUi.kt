package com.keyguide.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

object KGColors {
    // Спокойная графитовая палитра с мягкими лавандово-голубыми акцентами.
    val bg = Color(0xFF0B0E14)
    val card = Color(0xFF151B24)
    val cardLight = Color(0xFF1D2531)
    val accent = Color(0xFF9B91FF)
    val accentSoft = Color(0xFF292840)
    val amber = Color(0xFF9CCBFF)
    val white = Color(0xFFF3F5FA)
    val dim = Color(0xFFA0A9B8)
    val keyTop = Color(0xFF465365)
    val keyFront = Color(0xFF27313E)
    val keyTopLit = Color(0xFFB4A9FF)
    val keyFrontLit = Color(0xFF6559B2)
    val keyTopHold = Color(0xFFB2D7FF)
    val keyFrontHold = Color(0xFF537FA8)
    val keyTopDim = Color(0xFF303A48)
    val keyFrontDim = Color(0xFF202833)
}

enum class KeyTone { Normal, Lit, Hold, Dim }

/** Объёмная клавиша: светлая «шляпка» сверху и тёмная «ножка» снизу. Нажимается с анимацией. */
@Composable
fun Key3D(
    label: String,
    tone: KeyTone = KeyTone.Normal,
    modifier: Modifier = Modifier,
    width: Dp = 52.dp
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "key3d"
    )

    val top = when (tone) {
        KeyTone.Normal -> KGColors.keyTop
        KeyTone.Lit -> KGColors.keyTopLit
        KeyTone.Hold -> KGColors.keyTopHold
        KeyTone.Dim -> KGColors.keyTopDim
    }
    val front = when (tone) {
        KeyTone.Normal -> KGColors.keyFront
        KeyTone.Lit -> KGColors.keyFrontLit
        KeyTone.Hold -> KGColors.keyFrontHold
        KeyTone.Dim -> KGColors.keyFrontDim
    }
    val labelColor = if (tone == KeyTone.Dim) KGColors.dim else KGColors.white

    Column(
        modifier = modifier
            .width(width)
            .scale(scale)
            .clickable(interactionSource = interaction, indication = null) { }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                .background(top)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                .background(front),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                color = labelColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

/** Пошаговая комбинация: клавиши со стрелками и пояснением под каждой. */
@Composable
fun StepsRow(steps: List<KeyStep>) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        steps.forEachIndexed { i, s ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Key3D(
                    label = s.label,
                    tone = if (s.hold) KeyTone.Hold else KeyTone.Lit,
                    width = (34 + s.label.length * 8).dp
                )
                Text(
                    s.note,
                    color = KGColors.dim,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp).width(76.dp)
                )
            }
            if (i < steps.lastIndex) {
                Text(
                    "→",
                    color = KGColors.accent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        }
    }
}

/** Комбинация для горячих клавиш: Ctrl + C, Win + Shift + S и т. д. */
@Composable
fun KeyCombo(keys: List<String>, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
    ) {
        keys.forEachIndexed { i, k ->
            Key3D(label = k, tone = KeyTone.Lit, width = (30 + k.length * 9).dp)
            if (i < keys.lastIndex) Text("+", color = KGColors.dim, fontSize = 13.sp)
        }
    }
}

/** Поле поиска с подсказкой, курсором-фитилём и кнопкой очистки. */
@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(KGColors.cardLight)
            .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🔍", fontSize = 15.sp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(hint, color = KGColors.dim, fontSize = 15.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = KGColors.white, fontSize = 15.sp),
                cursorBrush = SolidColor(KGColors.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            Text(
                "✕",
                color = KGColors.dim,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onValueChange("") }
            )
        }
    }
}

/** Плавное появление элемента при входе на экран, с задержкой по индексу. */
@Composable
fun Appear(index: Int = 0, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 70L)
        shown = true
    }
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 4 }
    ) {
        content()
    }
}

/** Карточка, которая слегка проседает при нажатии. */
@Composable
fun PressCard(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    color: Color = KGColors.card,
    content: @Composable ColumnScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card3d"
    )
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color)
            .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(20.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .scale(scale),
        content = content
    )
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Column {
        Text(title, color = KGColors.white, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (subtitle != null) {
            Text(subtitle, color = KGColors.dim, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
fun TopRow(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(KGColors.cardLight)
                .clickable(onClick = onBack)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text("← Назад", color = KGColors.white, fontSize = 14.sp)
        }
        Spacer(Modifier.width(12.dp))
        Text(title, color = KGColors.white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) KGColors.accent else KGColors.cardLight
    val fg = if (selected) KGColors.white else KGColors.dim
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
