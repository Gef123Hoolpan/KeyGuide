package com.keyguide.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keyguide.app.ui.theme.KGColors
import kotlinx.coroutines.delay

/** Объёмная клавиша для UI (не 3D) */
enum class KeyTone { Normal, Lit, Hold, Dim }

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

/** Пошаговая комбинация клавиш */
@Composable
fun StepsRow(steps: List<com.keyguide.app.KeyData.KeyStep>) {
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

/** Комбинация клавиш для горячих клавиш */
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

/** Поле поиска */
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

/** Плавное появление */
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

/** Карточка с нажатием */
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

/** Чип подсказки раскладки */
@Composable
fun LayoutHintChip(layout: String, onClick: () -> Unit) {
    val label = when (layout) {
        "Английская" -> "Раскладка: английская (EN)"
        "Русская" -> "Раскладка: русская (RU)"
        else -> "Раскладка: любая"
    }
    val color = when (layout) {
        "Английская" -> KGColors.accent
        "Русская" -> KGColors.amber
        else -> KGColors.dim
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 8.dp, end = 4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            label,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (layout != "Любая") {
            Spacer(Modifier.width(6.dp))
            Text(
                "(показать на клавиатуре)",
                color = color.copy(alpha = 0.7f),
                fontSize = 11.sp,
                modifier = Modifier.clickable(onClick = onClick)
                    .padding(vertical = 2.dp)
            )
        }
    }
}

/** Прогресс-бар */
@Composable
fun ProgressBar(
    progress: Float, // 0..1
    modifier: Modifier = Modifier,
    color: Color = KGColors.accent,
    trackColor: Color = KGColors.cardLight,
    height: Dp = 6.dp
) {
    Column(modifier = modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(height)
                .background(trackColor)
                .clip(RoundedCornerShape(height / 2))
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .width(progress * 100f)
                    .height(height)
                    .background(color)
                    .clip(RoundedCornerShape(height / 2))
                    .animateContentSize()
            )
        }
    }
}

/** Статистика карточка */
@Composable
fun StatCard(
    title: String,
    value: String,
    icon: String = "",
    color: Color = KGColors.accent,
    modifier: Modifier = Modifier
) {
    PressCard(onClick = null, modifier = modifier.padding(8.dp).weight(1f), color = KGColors.card) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (icon.isNotBlank()) {
                Text(icon, fontSize = 24.sp)
                Spacer(Modifier.height(8.dp))
            }
            Text(value, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(title, color = KGColors.dim, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

/** Пустой экран */
@Composable
fun EmptyState(
    icon: String,
    title: String,
    message: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(icon, fontSize = 48.sp)
        Spacer(Modifier.height(16.dp))
        Text(title, color = KGColors.white, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(message, color = KGColors.dim, fontSize = 14.sp, textAlign = TextAlign.Center)
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(24.dp))
            PressCard(onClick = onAction, color = KGColors.accent) {
                Text(actionText, color = KGColors.white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
            }
        }
    }
}

/** Аватар/иконка достижения */
@Composable
fun AchievementIcon(
    unlocked: Boolean,
    iconRes: String = "🏆",
    modifier: Modifier = Modifier.size(64.dp)
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (unlocked) KGColors.accentSoft else KGColors.cardLight)
    ) {
        Text(
            iconRes,
            fontSize = 32.sp,
            color = if (unlocked) KGColors.accent else KGColors.dim,
            modifier = Modifier.align(Alignment.Center)
        )
        if (!unlocked) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clip(RoundedCornerShape(16.dp))
            )
        }
    }
}