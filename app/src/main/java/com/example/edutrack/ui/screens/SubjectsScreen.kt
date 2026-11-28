package com.example.edutrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.edutrack.data.Subject
import com.example.edutrack.ui.components.ColorDot
import com.example.edutrack.ui.components.EmptyState
import com.example.edutrack.ui.components.GlassCard
import com.example.edutrack.ui.components.GradientBar
import com.example.edutrack.ui.theme.SubjectPalette
import com.example.edutrack.util.formatDuration
import com.example.edutrack.viewmodel.SubjectErrors
import com.example.edutrack.viewmodel.SubjectRow
import com.example.edutrack.viewmodel.SubjectsViewModel
import kotlin.math.roundToInt

private sealed interface DialogMode {
    data object Create : DialogMode
    data class Edit(val subject: Subject) : DialogMode
}

@Composable
fun SubjectsScreen(vm: SubjectsViewModel, onMessage: (String) -> Unit) {
    val rows by vm.rows.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<DialogMode?>(null) }
    var toDelete by remember { mutableStateOf<SubjectRow?>(null) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item("title") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Subjects", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
                FilledTonalButton(onClick = { dialog = DialogMode.Create }) {
                    Icon(Icons.Rounded.Add, null); Text(" New")
                }
            }
        }
        if (rows.isEmpty()) {
            item("empty") {
                EmptyState("🧩", "No subjects yet", "Create a subject with a colour tag and a weekly goal to start logging sessions.")
            }
        }
        items(rows, key = { it.subject.id }) { row ->
            val color = Color(row.subject.colorArgb)
            val goal = (row.subject.weeklyGoalHours * 60).roundToInt()
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ColorDot(color, 16.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(row.subject.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Goal ${row.subject.weeklyGoalHours.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() }} h / week · ${row.sessionCount} sessions · ${formatDuration(row.totalMinutes)} total",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { dialog = DialogMode.Edit(row.subject) }) { Icon(Icons.Rounded.Edit, "Edit") }
                    IconButton(onClick = { toDelete = row }) { Icon(Icons.Rounded.Delete, "Delete", tint = MaterialTheme.colorScheme.error) }
                }
                Spacer(Modifier.height(10.dp))
                GradientBar(if (goal == 0) 0f else row.weekMinutes.toFloat() / goal, listOf(color.copy(alpha = 0.6f), color))
                Text(
                    "This week: ${formatDuration(row.weekMinutes)} of ${formatDuration(goal)}",
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }

    dialog?.let { mode ->
        SubjectDialog(
            editing = (mode as? DialogMode.Edit)?.subject,
            vm = vm,
            onDismiss = { dialog = null },
            onSaved = { dialog = null; onMessage(it) }
        )
    }

    toDelete?.let { row ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete “${row.subject.name}”?") },
            text = { Text("Its ${row.sessionCount} logged sessions will be deleted too. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(row.subject, onMessage); toDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SubjectDialog(editing: Subject?, vm: SubjectsViewModel, onDismiss: () -> Unit, onSaved: (String) -> Unit) {
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var goal by remember { mutableStateOf(editing?.weeklyGoalHours?.toString()?.removeSuffix(".0") ?: "5") }
    var color by remember { mutableStateOf(editing?.colorArgb ?: SubjectPalette.first().toArgb()) }
    var errors by remember { mutableStateOf(SubjectErrors()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editing == null) "New subject" else "Edit subject") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it; errors = errors.copy(name = null) },
                    label = { Text("Subject name") }, singleLine = true,
                    isError = errors.name != null, supportingText = { errors.name?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = goal, onValueChange = { goal = it; errors = errors.copy(goal = null) },
                    label = { Text("Weekly goal") }, suffix = { Text("hours") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = errors.goal != null, supportingText = { errors.goal?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Colour tag", style = MaterialTheme.typography.labelLarge)
                SubjectPalette.chunked(5).forEach { rowColors ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowColors.forEach { c ->
                            val selected = c.toArgb() == color
                            Box(
                                Modifier.size(38.dp).clip(CircleShape).background(c)
                                    .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                    .clickable { color = c.toArgb() },
                                contentAlignment = Alignment.Center
                            ) { if (selected) Icon(Icons.Rounded.Check, null, tint = Color.Black.copy(alpha = 0.7f)) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                vm.save(editing, name, goal, color) { e, msg ->
                    errors = e
                    if (msg != null) onSaved(msg)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
