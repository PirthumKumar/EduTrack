@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.edutrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.edutrack.ui.components.ColorDot
import com.example.edutrack.ui.components.DatePickerField
import com.example.edutrack.ui.components.EduDatePickerDialog
import com.example.edutrack.ui.components.EmptyState
import com.example.edutrack.ui.components.GlassCard
import com.example.edutrack.ui.components.StarRating
import com.example.edutrack.viewmodel.SessionFormViewModel
import androidx.compose.foundation.text.KeyboardOptions

@Composable
fun SessionFormScreen(
    vm: SessionFormViewModel,
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    onGoToSubjects: () -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    var menuOpen by remember { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val selected = subjects.firstOrNull { it.id == state.subjectId }

    Column(Modifier.imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
            Text(if (state.isEdit) "Edit session" else "Log a session", style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(Modifier.height(12.dp))

        if (subjects.isEmpty()) {
            GlassCard {
                EmptyState("📚", "Create a subject first", "Sessions belong to a subject, so add one in the Subject Manager.") {
                    Button(onClick = onGoToSubjects) { Text("Open Subject Manager") }
                }
            }
            return@Column
        }

        GlassCard(verticalArrangementSpacing = 14) {
            ExposedDropdownMenuBox(expanded = menuOpen, onExpandedChange = { menuOpen = it }) {
                OutlinedTextField(
                    value = selected?.name ?: "", onValueChange = {}, readOnly = true,
                    label = { Text("Subject") },
                    leadingIcon = { selected?.let { ColorDot(Color(it.colorArgb)) } },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuOpen) },
                    isError = state.subjectError != null,
                    supportingText = { state.subjectError?.let { Text(it) } },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    subjects.forEach { subject ->
                        DropdownMenuItem(
                            text = { Text(subject.name) },
                            leadingIcon = { ColorDot(Color(subject.colorArgb)) },
                            onClick = { vm.onSubject(subject.id); menuOpen = false }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = state.duration, onValueChange = vm::onDuration,
                label = { Text("Duration") }, suffix = { Text("min") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = state.durationError != null,
                supportingText = { state.durationError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 25, 45, 60, 90).forEach { m ->
                    SuggestionChip(onClick = { vm.onQuickDuration(m) }, label = { Text("${m}m") })
                }
            }

            DatePickerField("Date", state.epochDay, onClick = { showDatePicker = true }, error = state.dateError)

            OutlinedTextField(
                value = state.notes, onValueChange = vm::onNotes, label = { Text("Notes (optional)") },
                minLines = 3, maxLines = 5, isError = state.notesError != null,
                supportingText = { Text(state.notesError ?: "${state.notes.length.coerceAtMost(500)}/500") },
                modifier = Modifier.fillMaxWidth()
            )

            Column {
                Text("How focused were you?", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                StarRating(state.rating, onChange = vm::onRating, size = 36.dp)
                Text(
                    listOf("Distracted 😵", "Meh 😕", "Decent 🙂", "Focused 😎", "In the zone 🚀")[state.rating - 1],
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Button(onClick = { vm.save(onSaved) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Icon(Icons.Rounded.Check, null)
            Text(if (state.isEdit) "  Update session" else "  Save session", style = MaterialTheme.typography.titleMedium)
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
        Spacer(Modifier.height(24.dp))
    }

    if (showDatePicker) {
        EduDatePickerDialog(state.epochDay, onDismiss = { showDatePicker = false }, onPick = vm::onDate)
    }
}
