package com.luxmaxx.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luxmaxx.app.R
import com.luxmaxx.app.ui.theme.AppTheme
import com.luxmaxx.app.ui.theme.PacificoFamily
import com.luxmaxx.app.ui.theme.Palette
import com.luxmaxx.app.ui.theme.Palettes

/** Выбор темы с предпросмотром и мгновенным применением. */
@Composable
fun ThemePicker(current: AppTheme, onPick: (AppTheme) -> Unit) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
    val matcha = p.theme == AppTheme.ASTRYX_MATCHA
    val shape = RoundedCornerShape(if (matcha) 18.dp else 20.dp)
    val src = remember { MutableInteractionSource() }
    Column(
        modifier
            .pressScale(src)
            .clip(shape)
            .background(p.bg)
            .border(if (selected) 2.5.dp else 1.dp, if (selected) Brush.linearGradient(listOf(p.accent, p.accent2)) else Brush.linearGradient(listOf(p.stroke, p.stroke)), shape)
            .selectable(selected, interactionSource = src, indication = null, role = Role.RadioButton, onClick = onClick),
    ) {
        if (matcha) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 108.dp).padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1.15f).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(p.theme.title, color = p.textHi,
                        style = TextStyle(fontFamily = p.display, fontSize = 21.sp, fontWeight = FontWeight.Bold))
                    Text(p.theme.subtitle, color = p.textLo, style = TextStyle(fontFamily = p.body, fontSize = 12.sp))
                    Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf(p.accent, p.accent2, p.stroke).forEach { swatch ->
                            Box(Modifier.size(16.dp, 5.dp).background(swatch, CircleShape))
                        }
                    }
                }
                Box(Modifier.weight(1f).heightIn(min = 100.dp).clip(RoundedCornerShape(14.dp))) {
                    Image(painterResource(R.drawable.matcha_track), null, Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop, alignment = Alignment.CenterEnd)
                    if (selected) SelectedMark(p, Modifier.align(Alignment.TopEnd))
                }
            }
            return@Column
        }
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
            if (selected) SelectedMark(p, Modifier.align(Alignment.TopEnd))
        }
        Column(Modifier.background(p.surface1).fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp)) {
            Text(p.theme.title, color = p.textHi,
                style = TextStyle(fontFamily = p.body, fontWeight = FontWeight.Bold, fontSize = 13.sp))
            Text(p.theme.subtitle, color = p.textLo, style = TextStyle(fontFamily = p.body, fontWeight = FontWeight.Medium, fontSize = 11.sp))
        }
    }
}

@Composable
private fun SelectedMark(p: Palette, modifier: Modifier) {
    Box(
        modifier.padding(8.dp).size(24.dp).clip(CircleShape)
            .background(Brush.linearGradient(listOf(p.accent, p.accent2))),
        contentAlignment = Alignment.Center,
    ) { Text("✓", color = p.onAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
}
