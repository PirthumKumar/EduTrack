package com.example.edutrack.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.edutrack.ui.components.ColorDot
import com.example.edutrack.ui.components.Confetti
import com.example.edutrack.ui.components.EmptyState
import com.example.edutrack.ui.components.GlassCard
import com.example.edutrack.ui.components.ProgressRing
import com.example.edutrack.util.formatClock
import com.example.edutrack.viewmodel.TimerViewModel

@Composable
fun TimerScreen(vm: TimerViewModel, onMessage: (String) -> Unit, onOpenSubjects: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme

    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        0.92f, 1.08f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "pulse_v"
    )

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text("Focus Timer", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.fillMaxWidth())

            if (subjects.isEmpty()) {
                GlassCard {
                    EmptyState("🍅", "Add a subject first", "The timer saves each sprint to a subject.") {
                        Button(onClick = onOpenSubjects) { Text("Open Subject Manager") }
                    }
                }
                return@Column
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = 8.dp)) {
                Box(
                    Modifier.size(300.dp).scale(if (state.running) pulse else 1f)
                        .alpha(if (state.running) 1f else 0.5f)
                        .drawBehind {
                            drawCircle(
                                Brush.radialGradient(listOf(scheme.primary.copy(alpha = 0.35f), Color.Transparent)),
                                radius = size.minDimension / 2
                            )
                        }
                )
                ProgressRing(state.progress, listOf(scheme.secondary, scheme.primary, scheme.tertiary), size = 260.dp, stroke = 18.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            formatClock(state.remainingSeconds),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 56.sp, fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            when {
                                state.running -> "Deep focus…"
                                state.started -> "Paused"
                                else -> "Ready"
                            },
                            style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!state.started) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(1, 15, 25, 45, 60, 90)) { m ->
                        FilterChip(
                            selected = state.presetMinutes == m, onClick = { vm.selectPreset(m) },
                            label = { Text(if (m == 1) "1 min (test)" else "$m min") }
                        )
                    }
                }
            }

            GlassCard(Modifier.fillMaxWidth()) {
                Text("Studying", style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subjects, key = { it.id }) { s ->
                        FilterChip(
                            selected = state.subjectId == s.id, onClick = { vm.selectSubject(s.id) },
                            enabled = !state.started || state.subjectId == s.id,
                            label = { Text(s.name) }, leadingIcon = { ColorDot(Color(s.colorArgb), 10.dp) }
                        )
                    }
                }
            }


            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                if (state.running) {
                    FilledTonalButton(onClick = vm::pause, modifier = Modifier.weight(1f).height(56.dp)) {
                        Icon(Icons.Rounded.Pause, null); Text("  Pause")
                    }
                } else {
                    Button(
                        onClick = {
                            if (state.subjectId == null) onMessage("Choose a subject to start") else vm.start()
                        },
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null)
                        Text(if (state.started) "  Resume" else "  Start")
                    }
                }
                if (state.started) {
                    OutlinedButton(onClick = { vm.finishEarly(onMessage) }, modifier = Modifier.weight(1f).height(56.dp)) {
                        Icon(Icons.Rounded.Check, null); Text("  Finish")
                    }
                }
            }
            if (state.started) {
                OutlinedButton(onClick = vm::reset, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.RestartAlt, null); Text("  Discard & reset")
                }
            }
            Spacer(Modifier.height(120.dp))
        }


        AnimatedVisibility(
            visible = state.completed != null,
            enter = fadeIn() + scaleIn(initialScale = 0.8f), exit = fadeOut() + scaleOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            val done = state.completed
            Box(Modifier.fillMaxSize().background(scheme.background.copy(alpha = 0.92f)), contentAlignment = Alignment.Center) {
                Confetti(Modifier.fillMaxSize())
                if (done != null) {
                    GlassCard(Modifier.padding(32.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("🎉", fontSize = 56.sp)
                            Text("Session saved!", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "${done.minutes} min of ${done.subjectName}\n+${done.xp} XP earned ⚡",
                                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge,
                                color = scheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = vm::dismissCompleted) { Text("Awesome") }
                        }
                    }
                }
            }
        }
    }
}
