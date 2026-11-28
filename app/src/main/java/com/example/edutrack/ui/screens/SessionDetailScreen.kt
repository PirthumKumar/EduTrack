package com.example.edutrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.edutrack.ui.components.GlassCard
import com.example.edutrack.ui.components.StarRating
import com.example.edutrack.util.StatsCalculator
import com.example.edutrack.util.formatDayLong
import com.example.edutrack.util.formatDuration
import com.example.edutrack.viewmodel.DetailViewModel

@Composable
fun SessionDetailScreen(
    vm: DetailViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDeleted: (String) -> Unit
) {
    val item by vm.session.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val data = item

    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
            Text("Session details", style = MaterialTheme.typography.headlineMedium)
        }
        if (data == null) return@Column

        val color = Color(data.subject.colorArgb)
        val s = data.session

        Column(
            Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(color.copy(alpha = 0.85f), color.copy(alpha = 0.25f))))
                .padding(24.dp)
        ) {
            Text(data.subject.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(
                formatDuration(s.durationMinutes),
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White
            )
            Text(formatDayLong(s.epochDay), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
        }

        Spacer(Modifier.height(16.dp))
        GlassCard(verticalArrangementSpacing = 14) {
            DetailRow("Focus") { StarRating(s.focusRating, size = 22.dp) }
            DetailRow("XP earned") { Text("+${StatsCalculator.sessionXp(s)} ⚡", fontWeight = FontWeight.Bold) }
            DetailRow("Logged via") { Text(if (s.fromTimer) "⏱ Focus Timer" else "✍️ Manual entry") }
        }

        Spacer(Modifier.height(16.dp))
        GlassCard {
            Text("Notes", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                s.notes.ifBlank { "No notes for this session." },
                style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { onEdit(s.id) }, modifier = Modifier.weight(1f).height(52.dp)) {
                Icon(Icons.Rounded.Edit, null); Text("  Edit")
            }
            OutlinedButton(
                onClick = { confirmDelete = true }, modifier = Modifier.weight(1f).height(52.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Rounded.Delete, null); Text("  Delete")
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this session?") },
            text = { Text("This can't be undone.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.delete(onDeleted) }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        value()
    }
}
