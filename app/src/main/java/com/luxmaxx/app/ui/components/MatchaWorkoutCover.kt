package com.luxmaxx.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.luxmaxx.app.R
import com.luxmaxx.app.ui.theme.AstryxMatcha

@Composable
internal fun MatchaWorkoutCover(
    status: String,
    title: String,
    details: String,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
) {
    val p = AstryxMatcha
    Box(
        modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClickLabel = "Открыть тренировки", onClick = onOpen),
    ) {
        Image(painterResource(R.drawable.matcha_track), null, Modifier.matchParentSize(),
            alignment = Alignment.CenterEnd, contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(
            Color.Transparent, Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.88f),
        ))))
        Column(
            Modifier.fillMaxWidth().heightIn(min = 224.dp).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                status, Modifier.clip(CircleShape).background(p.bg).padding(horizontal = 10.dp, vertical = 5.dp),
                color = p.textHi, style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, color = p.onAccent, style = MaterialTheme.typography.headlineLarge)
                    Text(details, color = p.onAccent, style = MaterialTheme.typography.bodyMedium)
                }
                Box(Modifier.size(40.dp).background(p.bg, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = p.accent)
                }
            }
        }
    }
}
