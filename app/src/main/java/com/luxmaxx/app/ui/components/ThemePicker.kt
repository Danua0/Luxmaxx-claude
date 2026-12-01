package com.luxmaxx.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luxmaxx.app.ui.theme.AppTheme
import com.luxmaxx.app.ui.theme.PacificoFamily
import com.luxmaxx.app.ui.theme.Palette
import com.luxmaxx.app.ui.theme.Palettes

/** Сетка 2×2 из «живых» превью тем. Нажатие сразу применяет тему. */
@Composable
fun ThemePicker(current: AppTheme, onPick: (AppTheme) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppTheme.entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { t ->
                    ThemePreview(Palettes.of(t), t == current, Modifier.weight(1f)) { onPick(t) }
                }
            }
        }
    }
}

@Composable
private fun ThemePreview(p: Palette, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    val src = remember { MutableInteractionSource() }
    Column(
        modifier
            .pressScale(src)
            .clip(shape)
            .background(p.bg)
            .border(if (selected) 2.5.dp else 1.dp, if (selected) Brush.linearGradient(listOf(p.accent, p.accent2)) else Brush.linearGradient(listOf(p.stroke, p.stroke)), shape)
            .clickable(interactionSource = src, indication = null, onClick = onClick),
    ) {
        // мини-сцена
        Box(Modifier.fillMaxWidth().aspectRatio(1.6f)) {
            PhotoBackdrop(p, Modifier.fillMaxSize())
            Text(
                "Aa",
                modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                color = if (p.retro) Color.White else p.textHi,
                style = TextStyle(
                    fontFamily = p.display, fontSize = if (p.display == PacificoFamily) 22.sp else 20.sp,
                    fontWeight = if (p.display == PacificoFamily) FontWeight.Normal else FontWeight.Black,
                    shadow = if (p.glow) Shadow(p.accent, blurRadius = 16f) else null,
                ),
            )
            if (selected) Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp).size(24.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(p.accent, p.accent2))),
                contentAlignment = Alignment.Center,
            ) { Text("✓", color = p.onAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
        }
        Column(Modifier.background(p.surface1).fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp)) {
            Text(p.theme.title, color = p.textHi,
                style = TextStyle(fontFamily = p.body, fontWeight = FontWeight.Bold, fontSize = 13.sp))
            Text(p.theme.subtitle, color = p.textLo, style = TextStyle(fontFamily = p.body, fontWeight = FontWeight.Medium, fontSize = 11.sp))
        }
    }
}
