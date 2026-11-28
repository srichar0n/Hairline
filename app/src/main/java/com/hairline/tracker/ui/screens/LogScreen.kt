package com.hairline.tracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hairline.tracker.data.DateUtils
import com.hairline.tracker.data.TreatmentItem
import com.hairline.tracker.ui.HairlineUiState
import com.hairline.tracker.ui.components.GlassCard
import com.hairline.tracker.ui.theme.EmeraldPrimary
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun LogScreen(
    uiState: HairlineUiState,
    onToggleTreatment: (treatmentId: Long, dateKey: String) -> Unit,
    onAddTreatment: (name: String, dosage: String, frequency: String) -> Unit,
    onArchiveTreatment: (TreatmentItem) -> Unit,
    onSaveMetrics: (shedding: Int, comfort: Int, notes: String, dateKey: String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDateKey by remember { mutableStateOf(uiState.todayKey) }

    val logsByDate = remember(uiState.dailyLogs) {
        uiState.dailyLogs.associateBy { it.dateKey }
    }
    val selectedLog = logsByDate[selectedDateKey]
    val hasSavedLog = selectedLog != null

    var isEditing by remember(selectedDateKey) { mutableStateOf(!hasSavedLog) }
    var showAddDialog by remember { mutableStateOf(false) }

    var sheddingLevel by remember(selectedDateKey, selectedLog) {
        mutableIntStateOf(selectedLog?.sheddingLevel ?: 3)
    }
    var scalpComfort by remember(selectedDateKey, selectedLog) {
        mutableIntStateOf(selectedLog?.scalpComfort ?: 4)
    }
    var notes by remember(selectedDateKey, selectedLog) {
        mutableStateOf(selectedLog?.notes ?: "")
    }

    LaunchedEffect(selectedDateKey, selectedLog) {
        sheddingLevel = selectedLog?.sheddingLevel ?: 3
        scalpComfort = selectedLog?.scalpComfort ?: 4
        notes = selectedLog?.notes ?: ""
    }

    if (showAddDialog) {
        AddTreatmentDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, dosage, frequency ->
                onAddTreatment(name, dosage, frequency)
                showAddDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Routine Calendar",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = DateUtils.formatDisplayDate(selectedDateKey),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        // Interactive Month Calendar
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month")
                        }
                        Text(
                            text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Next month")
                        }
                    }

                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                            Text(
                                text = d,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Calendar Grid
                    val firstOfMonth = currentMonth.atDay(1)
                    val leadingEmpty = firstOfMonth.dayOfWeek.value - 1 // Monday=1 -> 0
                    val daysInMonth = currentMonth.lengthOfMonth()
                    val totalCells = ((leadingEmpty + daysInMonth + 6) / 7) * 7

                    for (rowStart in 0 until totalCells step 7) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (col in 0 until 7) {
                                val cellIndex = rowStart + col
                                val dayNum = cellIndex - leadingEmpty + 1
                                if (dayNum in 1..daysInMonth) {
                                    val date = currentMonth.atDay(dayNum)
                                    val dateKey = date.toString()
                                    val isLogged = logsByDate.containsKey(dateKey)
                                    val isSelected = dateKey == selectedDateKey
                                    val isFuture = date.isAfter(LocalDate.now())

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isLogged -> EmeraldPrimary
                                                    isFuture -> Color.Transparent
                                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                                }
                                            )
                                            .then(
                                                if (isSelected) {
                                                    Modifier.border(
                                                        width = 2.5.dp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = CircleShape
                                                    )
                                                } else Modifier
                                            )
                                            .clickable(enabled = !isFuture) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedDateKey = dateKey
                                                isEditing = !logsByDate.containsKey(dateKey)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$dayNum",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected || isLogged) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                isLogged -> Color.White
                                                isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Legend
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Logged",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Not Logged",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Saved Summary Card (shown when logged & not editing)
        item {
            AnimatedVisibility(visible = hasSavedLog && !isEditing, enter = fadeIn(), exit = fadeOut()) {
                selectedLog?.let { log ->
                    GlassCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldPrimary
                                    )
                                    Column {
                                        Text(
                                            text = "Saved for ${DateUtils.formatShortDate(log.dateKey)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${log.completedIds().size} of ${uiState.treatments.size} treatments done",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { isEditing = true },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit")
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SummaryPill("Shedding: ${log.sheddingLevel}/5")
                                SummaryPill("Comfort: ${log.scalpComfort}/5")
                            }

                            if (log.notes.isNotBlank()) {
                                Text(
                                    text = "\"${log.notes}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expandable Form (shown when not yet saved OR editing)
        if (!hasSavedLog || isEditing) {
            item {
                val completedOnDate = selectedLog?.completedIds() ?: emptySet()
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Protocol for ${DateUtils.formatShortDate(selectedDateKey)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (uiState.treatments.isEmpty()) {
                            Text(
                                text = "Tap + Add to build your treatment routine.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            uiState.treatments.forEach { item ->
                                val checked = item.id in completedOnDate
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (checked) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleTreatment(item.id, selectedDateKey)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(if (checked) EmeraldPrimary else Color.Transparent)
                                                .border(
                                                    2.dp,
                                                    if (checked) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (checked) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            val sub = listOf(item.dosageOrNote, item.frequency)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" • ")
                                            if (sub.isNotBlank()) {
                                                Text(
                                                    text = sub,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        IconButton(onClick = { onArchiveTreatment(item) }) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Remove treatment",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Observations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        RatingSelector(
                            title = "Hair Shedding",
                            subtitle = sheddingLabel(sheddingLevel),
                            selected = sheddingLevel,
                            onSelect = { sheddingLevel = it }
                        )

                        RatingSelector(
                            title = "Scalp Comfort",
                            subtitle = comfortLabel(scalpComfort),
                            selected = scalpComfort,
                            onSelect = { scalpComfort = it }
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Notes (haircut, itchiness, missed dose...)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4
                        )

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSaveMetrics(sheddingLevel, scalpComfort, notes, selectedDateKey)
                                isEditing = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Log")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun RatingSelector(
    title: String,
    subtitle: String,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { level ->
                val isSelected = selected == level
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(level)
                        }
                ) {
                    Text(
                        text = "$level",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AddTreatmentDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, dosage: String, frequency: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("Daily") }

    val presets = listOf(
        Triple("Topical Minoxidil + Finasteride", "1 ml (5% / 0.1%)", "Daily"),
        Triple("Topical Minoxidil", "1 ml / foam", "Twice daily"),
        Triple("Oral Finasteride", "1 mg", "Daily"),
        Triple("Oral Dutasteride", "0.5 mg", "Daily"),
        Triple("Rosemary Oil", "Scalp massage", "3x / week"),
        Triple("Biotin / Supplements", "1 tablet", "Daily")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Treatment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick Presets",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { (pName, pDosage, pFreq) ->
                        FilterChip(
                            selected = name == pName,
                            onClick = {
                                name = pName
                                dosage = pDosage
                                frequency = pFreq
                            },
                            label = { Text(pName, maxLines = 1) }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Treatment name") },
                    placeholder = { Text("e.g., Topical Minoxidil + Finasteride") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosage / note (optional)") },
                    placeholder = { Text("e.g., 1 ml, 5000 mcg") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = frequency,
                    onValueChange = { frequency = it },
                    label = { Text("Frequency") },
                    placeholder = { Text("e.g., Daily, Twice daily, Weekly") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, dosage, frequency) },
                enabled = name.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun sheddingLabel(level: Int): String = when (level) {
    1 -> "1 • Minimal"
    2 -> "2 • Low"
    3 -> "3 • Moderate"
    4 -> "4 • Noticeable"
    else -> "5 • Heavy"
}

private fun comfortLabel(level: Int): String = when (level) {
    1 -> "1 • Irritated"
    2 -> "2 • Mild itch"
    3 -> "3 • Okay"
    4 -> "4 • Good"
    else -> "5 • Great"
}
