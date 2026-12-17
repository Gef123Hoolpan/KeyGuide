package com.keyguide.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PillKey(label: String, color: Color, soft: Boolean = false) {
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (soft) color.copy(alpha = 0.22f) else color.copy(alpha = 0.9f))
            .border(1.dp, color, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            label,
            color = if (soft) color else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun PillSep(symbol: String) {
    Text(symbol, color = KGColors.dim, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 3.dp))
}

@Composable
fun StepsPills(g: CharGuide) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        if (KeyData.isSwitched(g)) {
            PillKey("Alt", KGColors.amber)
            PillSep("+")
            PillKey("Shift", KGColors.amber)
            PillSep("→")
            PillKey(if (g.layoutName.contains("английск")) "ENG" else "RU", KGColors.amber, soft = true)
            PillSep("→")
        }
        if (g.needShift) {
            PillKey("Shift", KGColors.amber)
            PillSep("+")
        }
        PillKey(g.keyLabel, KGColors.accent)
    }
}

@Composable
fun RowScope.KeyCapView(cap: KeyCap, state: Int) {
    val bgc = when (state) {
        1 -> KGColors.accent
        2 -> KGColors.amberDim
        else -> KGColors.key
    }
    val border = when (state) {
        1 -> KGColors.accent
        2 -> KGColors.amber
        else -> KGColors.keyBorder
    }
    val labelColor = if (state == 0) KGColors.text else Color.White
    val smallColor = if (state == 0) KGColors.dim else Color(0xFFE0D6FF)

    Box(
        Modifier
            .weight(cap.width)
            .padding(horizontal = 1.5.dp, vertical = 2.dp)
            .height(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bgc)
            .border(1.dp, border, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (cap.shift != null && cap.label.length == 1 && cap.shift.length == 1) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(cap.shift, fontSize = 9.sp, color = smallColor, fontFamily = FontFamily.Monospace)
                Text(cap.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = labelColor)
            }
        } else {
            Text(
                cap.label,
                fontSize = if (cap.label.length > 4) 7.sp else if (cap.label.length > 2) 8.sp else 11.sp,
                color = labelColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun KeyboardLayoutView(g: CharGuide) {
    val layout = if (g.layoutName.contains("английск")) KeyData.US_LAYOUT else KeyData.RU_LAYOUT
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(KGColors.surface)
            .border(1.dp, KGColors.keyBorder, RoundedCornerShape(14.dp))
            .padding(6.dp)
    ) {
        layout.forEachIndexed { r, row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEachIndexed { c, cap ->
                    val state = when {
                        r == g.row && c == g.col -> 1
                        KeyData.isSwitched(g) && cap.label == "Alt" -> 2
                        g.needShift && cap.label == "Shift" -> 2
                        else -> 0
                    }
                    KeyCapView(cap, state)
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(KGColors.accent))
        Text("  нажать   ", color = KGColors.dim, fontSize = 11.sp)
        Box(Modifier.size(10.dp).clip(CircleShape).background(KGColors.amber))
        Text("  зажать / переключить", color = KGColors.dim, fontSize = 11.sp)
    }
}

@Composable
fun GuideContent(ch: String) {
    val c = ch.firstOrNull() ?: return
    val g = KeyData.charGuide(c)
    Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(KGColors.gradient),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (c == ' ') "␣" else c.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(Modifier.size(12.dp))
            Column {
                Text("Как набрать на клавиатуре ПК", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = KGColors.text)
                Text(
                    g?.layoutName ?: "—",
                    fontSize = 12.sp,
                    color = KGColors.dim
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (g == null) {
            Text(
                "Похоже, этого символа нет на стандартных раскладках US и ЙЦУКЕН. Если это эмодзи — на ПК набирайте его через Win+. (клавиша с точкой).",
                color = KGColors.dim,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            return
        }
        KeyboardLayoutView(g)
        Spacer(Modifier.height(16.dp))
        StepsPills(g)
        Spacer(Modifier.height(12.dp))
        Text(KeyData.guideExplanation(g), color = KGColors.dim, fontSize = 14.sp, lineHeight = 20.sp)
    }
}
