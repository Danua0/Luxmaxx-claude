package com.luxmaxx.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.luxmaxx.app.logic.Muscle
import com.luxmaxx.app.logic.Muscles
import com.luxmaxx.app.logic.PlannedExercise
import com.luxmaxx.app.ui.theme.*

private val regions = mapOf(
    "Верх" to listOf(Muscle.CHEST, Muscle.BACK, Muscle.SHOULDERS, Muscle.TRAPS, Muscle.BICEPS, Muscle.TRICEPS, Muscle.FOREARMS),
    "Кор" to listOf(Muscle.ABS, Muscle.LOWER_BACK),
    "Ноги" to listOf(Muscle.QUADS, Muscle.HAMS, Muscle.GLUTES, Muscle.CALVES),
)

@Composable
fun WeeklyMuscleLoad(sets: Map<Muscle, Float>) {
    var region by rememberSaveable { mutableStateOf("Верх") }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        regions.keys.forEach { name ->
            val active = name == region
            Text(name, Modifier.clip(CircleShape).background(if (active) Gold else Surface2)
                .clickable { region = name }.padding(horizontal = 17.dp, vertical = 10.dp),
                style = MaterialTheme.typography.labelLarge, color = if (active) OnAccent else TextHi)
        }
    }
    val muscles = regions.getValue(region)
    muscles.sortedByDescending { (sets[it] ?: 0f) / it.weeklyTarget }.forEach { muscle ->
        val count = sets[muscle] ?: 0f
        val fraction = count / muscle.weeklyTarget
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(muscle.title, style = MaterialTheme.typography.bodyMedium, color = TextHi)
            Text("${count.toDouble().fmt()} / ${muscle.weeklyTarget.toInt()}", style = MaterialTheme.typography.labelLarge, color = TextHi)
        }
        Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(Track)) {
            if (count > 0f) Box(Modifier.fillMaxWidth(fraction.coerceAtMost(1f)).fillMaxHeight()
                .background(if (fraction >= 1f) Green else Gold, CircleShape))
        }
    }
    Text(if (sets.isEmpty()) "Пока нет учтённых подходов за последние 7 дней."
        else "Взвешенные подходы / недельная цель. Косвенная нагрузка учитывается частично.",
        style = MaterialTheme.typography.bodySmall, color = TextLo)
}

@Composable
fun PlannedMuscleLoad(exercises: List<PlannedExercise>) {
    val ranked = remember(exercises) { Muscles.planHeat(exercises).filterValues { it > 0f }
        .entries.sortedByDescending { it.value }.take(3) }
    if (ranked.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("ОСНОВНАЯ НАГРУЗКА", style = MaterialTheme.typography.labelSmall, color = TextLo)
        Text(ranked.joinToString("  ·  ") { it.key.title }, style = MaterialTheme.typography.titleMedium, color = TextHi)
    }
}
