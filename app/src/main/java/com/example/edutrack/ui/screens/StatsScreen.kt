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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.edutrack.ui.components.ColorDot
import com.example.edutrack.ui.components.EmptyState
import com.example.edutrack.ui.components.GlassCard
import com.example.edutrack.ui.components.GradientBar
import com.example.edutrack.ui.components.Heatmap
import com.example.edutrack.ui.components.SectionTitle
import com.example.edutrack.ui.components.WeekBarChart
import com.example.edutrack.ui.theme.Edu
import com.example.edutrack.util.Achievement
import com.example.edutrack.util.formatDuration
import com.example.edutrack.viewmodel.StatsViewModel
import java.util.Locale

@Composable
fun StatsScreen(vm: StatsViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item("title") { Text("Progress", style = MaterialTheme.typography.headlineLarge) }

        if (state.totalSessions == 0) {
            item("empty") { EmptyState("📊", "Nothing to chart yet", "Log a few sessions and your stats will light up here.") }
        }

        item("tiles") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Total time", formatDuration(state.totalMinutes), "⏳", Modifier.weight(1f))
                StatTile("Sessions", state.totalSessions.toString(), "📚", Modifier.weight(1f))
                StatTile("Avg focus", if (state.totalSessions == 0) "–" else String.format(Locale.US, "%.1f★", state.avgFocus), "🎯", Modifier.weight(1f))
            }
        }

        item("streak") {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = Edu.colors.flameStart, modifier = Modifier.width(44.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${state.currentStreak}-day streak", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Longest ever: ${state.longestStreak} days",
                            style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant
                        )
                    }
                    Text("Lv ${state.level.level}", style = MaterialTheme.typography.titleLarge, color = scheme.primary)
                }
            }
        }

        item("week") {
            GlassCard {
                SectionTitle("This week")
                Spacer(Modifier.height(12.dp))
                WeekBarChart(state.weekBars)
            }
        }

        item("subjects") {
            GlassCard(verticalArrangementSpacing = 14) {
                SectionTitle("Hours per subject (this week)")
                if (state.subjectBars.isEmpty()) {
                    Text("No subjects yet.", color = scheme.onSurfaceVariant)
                }
                state.subjectBars.forEach { bar ->
                    val c = Color(bar.subject.colorArgb)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ColorDot(c)
                            Spacer(Modifier.width(8.dp))
                            Text(bar.subject.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${formatDuration(bar.minutes)} / ${formatDuration(bar.goalMinutes)}",
                                style = MaterialTheme.typography.labelMedium, color = c
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        GradientBar(if (bar.goalMinutes == 0) 0f else bar.minutes.toFloat() / bar.goalMinutes, listOf(c.copy(alpha = 0.55f), c))
                    }
                }
            }
        }

        item("heatmap") {
            GlassCard {
                SectionTitle("Consistency · last 12 weeks")
                Spacer(Modifier.height(12.dp))
                Heatmap(state.heatColumns)
                Text(
                    "Darker = more study time. Mon–Sun top to bottom.",
                    style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        item("ach_title") {
            val unlocked = state.achievements.count { it.unlocked }
            SectionTitle("Achievements  $unlocked/${state.achievements.size}")
        }
        items(state.achievements.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { AchievementTile(it, Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, emoji: String, modifier: Modifier) {
    GlassCard(modifier, contentPadding = 12.dp) {
        Text(emoji)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AchievementTile(a: Achievement, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    GlassCard(modifier.alpha(if (a.unlocked) 1f else 0.7f), contentPadding = 14.dp) {
        Text(if (a.unlocked) a.emoji else "🔒", style = MaterialTheme.typography.headlineMedium)
        Text(a.title, style = MaterialTheme.typography.titleMedium)
        Text(a.description, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant, minLines = 2)
        Spacer(Modifier.height(8.dp))
        GradientBar(a.progress, listOf(scheme.secondary, scheme.primary), height = 6.dp)
    }
}
