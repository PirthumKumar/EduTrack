@file:OptIn(ExperimentalMaterial3Api::class)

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.edutrack.ui.components.ColorDot
import com.example.edutrack.ui.components.EduDatePickerDialog
import com.example.edutrack.ui.components.EmptyState
import com.example.edutrack.ui.components.SessionCard
import com.example.edutrack.util.formatDay
import com.example.edutrack.util.formatDayShort
import com.example.edutrack.util.formatDuration
import com.example.edutrack.viewmodel.HistoryViewModel

private enum class PickerTarget { FROM, TO }

@Composable
fun HistoryScreen(vm: HistoryViewModel, onOpenSession: (Long) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    var picker by remember { mutableStateOf<PickerTarget?>(null) }
    val grouped = state.items.groupBy { it.session.epochDay }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item("title") { Text("History", style = MaterialTheme.typography.headlineLarge) }

        // ---- Subject filter chips ----
        item("subject_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = state.subjectFilter == null, onClick = { vm.setSubject(null) }, label = { Text("All") })
                }
                items(state.subjects, key = { it.id }) { s ->
                    FilterChip(
                        selected = state.subjectFilter == s.id,
                        onClick = { vm.setSubject(if (state.subjectFilter == s.id) null else s.id) },
                        label = { Text(s.name) },
                        leadingIcon = { ColorDot(Color(s.colorArgb), 10.dp) }
                    )
                }
            }
        }

        // ---- Date range ----
        item("date_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    item {
                        AssistChip(
                            onClick = { picker = PickerTarget.FROM },
                            label = { Text("From: ${state.fromDay?.let { formatDayShort(it) } ?: "any"}") },
                            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(18.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { picker = PickerTarget.TO },
                            label = { Text("To: ${state.toDay?.let { formatDayShort(it) } ?: "any"}") },
                            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(18.dp)) }
                        )
                    }
                    item { AssistChip(onClick = vm::setThisWeek, label = { Text("This week") }) }
                    item { AssistChip(onClick = vm::setLast30Days, label = { Text("30 days") }) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${state.items.size} sessions · ${formatDuration(state.totalMinutes)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.hasFilter) {
                        TextButton(onClick = vm::clearFilters) {
                            Icon(Icons.Rounded.Close, null, Modifier.size(16.dp))
                            Text(" Clear filters")
                        }
                    }
                }
            }
        }

        if (state.items.isEmpty()) {
            item("empty") {
                EmptyState(
                    "🔍",
                    if (state.hasFilter) "No sessions match" else "No sessions yet",
                    if (state.hasFilter) "Try widening your filters." else "Tap “Log session” to record your first study session."
                )
            }
        }

        grouped.forEach { (day, list) ->
            item(key = "h$day") {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(
                        formatDay(day), style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f)
                    )
                    Text(
                        formatDuration(list.sumOf { it.session.durationMinutes }),
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(list, key = { it.session.id }) { item ->
                SessionCard(item, onClick = { onOpenSession(item.session.id) })
            }
        }
    }

    picker?.let { target ->
        EduDatePickerDialog(
            initialEpochDay = if (target == PickerTarget.FROM) state.fromDay else state.toDay,
            onDismiss = { picker = null },
            onPick = { if (target == PickerTarget.FROM) vm.setFrom(it) else vm.setTo(it) }
        )
    }
}
