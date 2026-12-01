package com.luxmaxx.app.ui.components

import android.content.res.Resources
import android.graphics.Region
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.PathParser
import com.luxmaxx.app.R
import com.luxmaxx.app.logic.Muscle
import com.luxmaxx.app.logic.Muscles
import com.luxmaxx.app.logic.PlannedExercise
import com.luxmaxx.app.ui.theme.*

private const val width = 1448f
private const val height = 1344f
private const val top = 38f
private data class Part(val muscle: Muscle?, val path: Path, val hitArea: Region)

// Both views share one coordinate system. Hit regions use the exact same contours as the paint.
private object Anatomy {
    private var cached: List<Part>? = null

    @Synchronized
    fun load(resources: Resources): List<Part> {
        cached?.let { return it }
        val bounds = Region(0, 0, 1448, 1448)
        return resources.openRawResource(R.raw.muscle_atlas).bufferedReader().useLines { lines ->
            lines.map { line ->
                val key = line.substringBefore('\t')
                val muscle = if (key == "-") null else Muscle.valueOf(key)
                val path = requireNotNull(PathParser.createPathFromPathData(line.substringAfter('\t')))
                Part(muscle, path.asComposePath(), Region().apply { setPath(path, bounds) })
            }.toList()
        }.also { cached = it }
    }
}

private val copper = Color(0xFFBA7751)
private val amber = Color(0xFFFFC35A)
private val coral = Color(0xFFFF705A)

private fun loadColor(ratio: Float, resting: Color): Color = when {
    ratio <= 0f -> resting
    ratio <= 1f -> lerp(copper, amber, ratio)
    else -> lerp(amber, coral, ((ratio - 1f) / 0.3f).coerceAtMost(1f))
}

@Composable
private fun Atlas(
    heat: Map<Muscle, Float>, modifier: Modifier, selected: Muscle? = null,
    select: ((Muscle) -> Unit)? = null,
) {
    val resources = LocalContext.current.resources
    val parts = remember(resources) { Anatomy.load(resources) }
    val resting = lerp(Surface2, TextLo, 0.52f)
    val neutral = lerp(Surface2, TextLo, 0.25f)
    val outline = TextHi
    val input = if (select == null) Modifier else Modifier.pointerInput(parts) {
        detectTapGestures { tap ->
            val x = (tap.x * width / size.width).toInt()
            val y = (top + tap.y * height / size.height).toInt()
            parts.firstOrNull { it.muscle != null && it.hitArea.contains(x, y) }?.muscle?.let(select)
        }
    }.semantics {
        contentDescription = "Мышцы спереди и сзади. Выбери группу для подробностей."
        customActions = Muscle.entries.map { muscle ->
            CustomAccessibilityAction(muscle.title) { select(muscle); true }
        }
    }
    Canvas(modifier.aspectRatio(width / height).then(input)) {
        withTransform({
            scale(size.width / width, size.height / height, Offset.Zero)
            translate(0f, -top)
        }) {
            parts.forEach { part ->
                val color = part.muscle?.let { loadColor(heat[it] ?: 0f, resting) } ?: neutral
                val box = part.path.getBounds()
                drawPath(part.path, Brush.linearGradient(
                    listOf(lerp(color, Color.White, 0.11f), color, lerp(color, Color.Black, 0.18f)),
                    box.topLeft, box.bottomRight))
                if (selected != null && selected == part.muscle)
                    drawPath(part.path, outline, style = Stroke(3f))
            }
        }
    }
}

@Composable
fun WeeklyMuscleLoad(sets: Map<Muscle, Float>) {
    var selected by rememberSaveable { mutableStateOf<Muscle?>(null) }
    val heat = remember(sets) { Muscles.heat(sets) }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface2).padding(10.dp)) {
        Row(Modifier.fillMaxWidth()) {
            listOf("СПЕРЕДИ", "СЗАДИ").forEach {
                Text(it, Modifier.weight(1f), color = TextLo, style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center)
            }
        }
        Atlas(heat, Modifier.fillMaxWidth(), selected) { selected = it }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf("0" to loadColor(0f, lerp(Surface2, TextLo, 0.52f)), "<100%" to copper,
            "100%" to amber, ">100%" to coral).forEach { (label, color) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).background(color, CircleShape))
                Spacer(Modifier.width(4.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, color = TextLo)
            }
        }
    }
    val muscle = selected
    if (muscle == null) {
        Text(if (sets.isEmpty()) "За 7 дней пока нет учтённых подходов. Нажми на мышцу, чтобы увидеть её цель."
            else "Нажми на мышцу, чтобы увидеть подходы и недельную цель.",
            style = MaterialTheme.typography.bodySmall, color = TextLo)
    } else {
        val count = sets[muscle] ?: 0f
        Text(muscle.title, style = MaterialTheme.typography.titleMedium, color = TextHi)
        Text("Взвешенные подходы: ${count.toDouble().fmt()} из ${muscle.weeklyTarget.toInt()} за 7 дней",
            style = MaterialTheme.typography.bodyMedium, color = TextLo)
    }
}

@Composable
fun PlannedMuscleLoad(exercises: List<PlannedExercise>) {
    val heat = remember(exercises) { Muscles.planHeat(exercises) }
    val primary = heat.entries.filter { it.value > 0f }.sortedByDescending { it.value }.take(3)
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Surface2).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Atlas(heat, Modifier.width(96.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("НАГРУЗКА ДНЯ", style = MaterialTheme.typography.labelSmall, color = TextLo)
            Text(if (primary.isEmpty()) "Группы не определены" else primary.joinToString(" · ") { it.key.title },
                style = MaterialTheme.typography.titleMedium, color = TextHi)
        }
    }
}
