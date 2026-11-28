@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.edutrack.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.edutrack.data.SessionWithSubject
import com.example.edutrack.ui.theme.Edu
import com.example.edutrack.util.DayBar
import com.example.edutrack.util.HeatCell
import com.example.edutrack.util.epochDayToMillis
import com.example.edutrack.util.formatDay
import com.example.edutrack.util.formatDayShort
import com.example.edutrack.util.formatDuration
import com.example.edutrack.util.millisToEpochDay
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val isDark = Edu.colors.isDark
    val transition = rememberInfiniteTransition(label = "aurora")
    val t by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "aurora_t"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .drawBehind {
                val w = size.width
                val h = size.height
                val a = if (isDark) 0.38f else 0.22f
                fun blob(color: Color, cx: Float, cy: Float, r: Float) {
                    drawRect(
                        Brush.radialGradient(
                            listOf(color.copy(alpha = a), Color.Transparent),
                            center = Offset(cx, cy), radius = r
                        )
                    )
                }
                blob(scheme.primary, w * (0.1f + 0.6f * t), h * 0.08f, w)
                blob(scheme.secondary, w * (0.9f - 0.5f * t), h * 0.45f, w * 0.9f)
                blob(scheme.tertiary, w * (0.2f + 0.4f * t), h * 0.95f, w)
            },
        content = content
    )
}

/** Frosted-glass card with a luminous border. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    verticalArrangementSpacing: Int = 0,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    val edu = Edu.colors
    Column(
        modifier = modifier
            .clip(shape)
            .background(edu.glass)
            .border(1.dp, Brush.linearGradient(listOf(edu.glassBorder, edu.glassBorder.copy(alpha = 0.03f))), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(verticalArrangementSpacing.dp),
        content = content
    )
}

@Composable
fun gradientText(colors: List<Color>) = Brush.horizontalGradient(colors)

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: @Composable () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        action()
    }
}

/** Animated circular progress with a gradient sweep. */
@Composable
fun ProgressRing(
    progress: Float,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
    stroke: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val anim by animateFloatAsState(progress.coerceIn(0f, 1f), tween(1200, easing = FastOutSlowInEasing), label = "ring")
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = stroke.toPx()
            val arcSize = Size(this.size.width - s, this.size.height - s)
            val topLeft = Offset(s / 2, s / 2)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(s, cap = StrokeCap.Round))
            if (anim > 0.001f) {
                rotate(-90f) {
                    drawArc(
                        brush = Brush.sweepGradient(colors + colors.first()),
                        startAngle = 0f, sweepAngle = 360f * anim, useCenter = false,
                        topLeft = topLeft, size = arcSize, style = Stroke(s, cap = StrokeCap.Round)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun GradientBar(progress: Float, colors: List<Color>, modifier: Modifier = Modifier, height: Dp = 10.dp) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "bar")
    val brushColors = if (colors.size > 1) colors else listOf(colors.first(), colors.first())
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(p)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(brushColors))
        )
    }
}

@Composable
fun ColorDot(color: Color, size: Dp = 12.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(color))
}

@Composable
fun StreakChip(days: Int, modifier: Modifier = Modifier) {
    val edu = Edu.colors
    Row(
        modifier
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(edu.flameStart.copy(alpha = 0.25f), edu.flameEnd.copy(alpha = 0.25f))))
            .border(1.dp, edu.flameEnd.copy(alpha = 0.5f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.LocalFireDepartment, null, tint = edu.flameStart, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            if (days == 1) "1 day streak" else "$days day streak",
            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StarRating(rating: Int, modifier: Modifier = Modifier, onChange: ((Int) -> Unit)? = null, size: Dp = 28.dp) {
    Row(modifier) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = "$i stars",
                tint = if (i <= rating) Edu.colors.gold else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .size(size)
                    .then(if (onChange != null) Modifier.clip(CircleShape).clickable { onChange(i) } else Modifier)
            )
        }
    }
}

@Composable
fun EmptyState(emoji: String, title: String, message: String, modifier: Modifier = Modifier, actions: @Composable () -> Unit = {}) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(emoji, style = MaterialTheme.typography.displayMedium)
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            message, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        actions()
    }
}

/** Animated Mon..Sun (or last-7-days) bar chart. */
@Composable
fun WeekBarChart(bars: List<DayBar>, modifier: Modifier = Modifier) {
    val maxMinutes = (bars.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(30)
    val maxBar = 110.dp
    Row(
        modifier.fillMaxWidth().height(maxBar + 48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { bar ->
            val frac by animateFloatAsState(bar.minutes.toFloat() / maxMinutes, tween(900, easing = FastOutSlowInEasing), label = "wk")
            val fill = if (bar.isToday)
                Brush.verticalGradient(listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.primary))
            else
                Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Text(
                    if (bar.minutes > 0) formatDuration(bar.minutes) else "",
                    style = MaterialTheme.typography.labelSmall, maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier.fillMaxWidth().height(maxBar * frac.coerceAtLeast(0.03f))
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                        .background(fill)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    bar.label.take(3), style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (bar.isToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** GitHub-style consistency heat-map (columns are weeks, rows are Mon..Sun). */
@Composable
fun Heatmap(columns: List<List<HeatCell>>, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val levels = listOf(
        scheme.onSurface.copy(alpha = 0.08f), scheme.primary.copy(alpha = 0.35f),
        scheme.primary.copy(alpha = 0.6f), scheme.primary, scheme.secondary
    )
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        columns.forEach { week ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { cell ->
                    Box(
                        Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(5.dp))
                            .background(if (cell.isFuture) Color.Transparent else levels[cell.level])
                    )
                }
            }
        }
    }
}

@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val palette = listOf(
        Color(0xFF9D8CFF), Color(0xFF2EE6C5), Color(0xFFFF80C8), Color(0xFFFFB86B), Color(0xFFFFD166)
    )
    data class P(val x: Float, val speed: Float, val r: Float, val color: Color, val phase: Float)
    val particles = remember {
        List(60) {
            P(Random.nextFloat(), 0.5f + Random.nextFloat(), 3f + Random.nextFloat() * 5f, palette.random(), Random.nextFloat())
        }
    }
    val t by rememberInfiniteTransition(label = "confetti").animateFloat(
        0f, 1f, infiniteRepeatable(tween(3500, easing = LinearEasing)), label = "confetti_t"
    )
    Canvas(modifier) {
        particles.forEach { p ->
            val y = ((t * p.speed + p.phase) % 1f) * size.height
            val x = p.x * size.width + sin(t * 12.56f + p.phase * 6.28f) * 18f
            drawCircle(p.color, p.r.dp.toPx(), Offset(x, y))
        }
    }
}


@Composable
fun DatePickerField(
    label: String, epochDay: Long, onClick: () -> Unit,
    modifier: Modifier = Modifier, error: String? = null
) {
    Box(modifier) {
        OutlinedTextField(
            value = formatDay(epochDay), onValueChange = {}, readOnly = true,
            label = { Text(label) },
            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
            isError = error != null,
            supportingText = { if (error != null) Text(error) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable(onClick = onClick))
    }
}

@Composable
fun EduDatePickerDialog(initialEpochDay: Long?, onDismiss: () -> Unit, onPick: (Long) -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialEpochDay?.let { epochDayToMillis(it) })
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { onPick(millisToEpochDay(it)) }
                onDismiss()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) { DatePicker(state = state) }
}

/** Row used by the history list. */
@Composable
fun SessionCard(item: SessionWithSubject, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val subjectColor = Color(item.subject.colorArgb)
    GlassCard(modifier, onClick = onClick, contentPadding = 0.dp) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(Brush.verticalGradient(listOf(subjectColor, subjectColor.copy(alpha = 0.3f)))))
            Column(Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.subject.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), maxLines = 1)
                    if (item.session.fromTimer) Text("⏱", modifier = Modifier.padding(end = 6.dp))
                    Text(
                        formatDuration(item.session.durationMinutes),
                        style = MaterialTheme.typography.titleMedium, color = subjectColor, fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    item.session.notes.ifBlank { "No notes" },
                    style = MaterialTheme.typography.bodySmall, maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StarRating(item.session.focusRating, size = 14.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        formatDayShort(item.session.epochDay), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
