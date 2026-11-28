package com.example.edutrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.edutrack.ui.components.ColorDot
import com.example.edutrack.ui.components.EmptyState
import com.example.edutrack.ui.components.GlassCard
import com.example.edutrack.ui.components.GradientBar
import com.example.edutrack.ui.components.ProgressRing
import com.example.edutrack.ui.components.SectionTitle
import com.example.edutrack.ui.components.StreakChip
import com.example.edutrack.ui.components.WeekBarChart
import com.example.edutrack.util.formatDay
import com.example.edutrack.util.formatDuration
import com.example.edutrack.viewmodel.DashboardViewModel
import com.example.edutrack.viewmodel.SubjectSummary
import java.time.LocalTime
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    vm: DashboardViewModel,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenSubjects: () -> Unit,
    onMessage: (String) -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning ☀️"
        in 12..16 -> "Good afternoon 🌤️"
        in 17..21 -> "Good evening 🌙"
        else -> "Burning the midnight oil 🦉"
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item("header") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(greeting, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                    Text(
                        "EduTrack",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            brush = Brush.horizontalGradient(listOf(scheme.primary, scheme.secondary, scheme.tertiary))
                        )
                    )
                }
                IconButton(onClick = onToggleTheme) {
                    Icon(if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Toggle theme")
                }
            }
        }

        if (!state.loaded) return@LazyColumn

        if (!state.hasSubjects) {
            item("empty") {
                GlassCard {
                    EmptyState(
                        "🌌", "Your study galaxy is empty",
                        "Add your first subject to start tracking, or load sample data to explore every feature."
                    ) {
                        Button(onClick = onOpenSubjects) { Text("Add a subject") }
                        OutlinedButton(onClick = { vm.loadDemoData(onMessage) }) { Text("Load sample data") }
                    }
                }
            }
            return@LazyColumn
        }

        // ---- Hero: weekly goal ring + today + streak ----
        item("hero") {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    ProgressRing(state.goalProgress, listOf(scheme.secondary, scheme.primary), size = 132.dp, stroke = 13.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${(state.goalProgress * 100).roundToInt()}%", style = MaterialTheme.typography.headlineMedium)
                            Text("weekly goal", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatLine("Today", formatDuration(state.todayMinutes))
                        StatLine("This week", "${formatDuration(state.weekMinutes)} / ${formatDuration(state.weeklyGoalMinutes)}")
                        StreakChip(state.streak)
                    }
                }
            }
        }

        // ---- Level / XP ----
        item("level") {
            val l = state.level
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚡", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Level ${l.level} · ${l.title}", style = MaterialTheme.typography.titleMedium)
                        Text("${l.xpIntoLevel} / ${l.xpForNext} XP to next level", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(12.dp))
                GradientBar(l.progress, listOf(scheme.tertiary, scheme.primary), height = 12.dp)
            }
        }

        // ---- Last 7 days ----
        item("chart") {
            GlassCard {
                SectionTitle("Last 7 days")
                Spacer(Modifier.height(12.dp))
                WeekBarChart(state.last7)
            }
        }

        // ---- Focus timer teaser ----
        item("timer") {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Start a focus sprint 🍅", style = MaterialTheme.typography.titleLarge, color = scheme.onPrimary)
                    Text(
                        "The timer logs your session automatically.",
                        style = MaterialTheme.typography.bodySmall, color = scheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
                FilledTonalButton(
                    onClick = onOpenTimer,
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White, contentColor = Color(0xFF3B2FA6))
                ) {
                    Icon(Icons.Rounded.PlayArrow, null)
                    Text("Go")
                }
            }
        }

        item("subjects_title") {
            SectionTitle("Your subjects") {
                TextButton(onClick = onOpenSubjects) { Text("Manage") }
            }
        }
        items(state.subjects, key = { it.subject.id }) { SubjectActivityCard(it) }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SubjectActivityCard(item: SubjectSummary) {
    val color = Color(item.subject.colorArgb)
    val goal = (item.subject.weeklyGoalHours * 60).roundToInt()
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ColorDot(color, 14.dp)
            Spacer(Modifier.width(10.dp))
            Text(item.subject.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
                "${formatDuration(item.weekMinutes)} / ${formatDuration(goal)}",
                style = MaterialTheme.typography.labelLarge, color = color
            )
        }
        Spacer(Modifier.height(10.dp))
        GradientBar(if (goal == 0) 0f else item.weekMinutes.toFloat() / goal, listOf(color.copy(alpha = 0.6f), color))
        Spacer(Modifier.height(8.dp))
        Text(
            item.lastSession?.let { "Last studied ${formatDay(it.epochDay).lowercase()} · ${formatDuration(it.durationMinutes)}" }
                ?: "No sessions yet — time to start!",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
