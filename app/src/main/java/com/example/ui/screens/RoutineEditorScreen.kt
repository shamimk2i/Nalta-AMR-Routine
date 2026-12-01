package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.ScheduleCalculator
import com.example.model.AcademicGroup
import com.example.model.AcademicYear
import com.example.model.CollegeWeekday
import com.example.model.RoutineEntry
import com.example.model.Season
import com.example.model.VerificationStatus
import com.example.ui.MainUiState
import com.example.ui.components.RoomPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onSaveEntry: (RoutineEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var filterGroup by rememberSaveable { mutableStateOf(uiState.preferences.selectedGroup) }
    var filterYear by rememberSaveable { mutableStateOf(uiState.preferences.selectedYear) }
    var filterSeason by rememberSaveable { mutableStateOf(uiState.activeSeason) }
    var filterWeekday by rememberSaveable {
        mutableStateOf(
            if (uiState.todayWeekday.isCollegeDay) uiState.todayWeekday else CollegeWeekday.SUNDAY,
        )
    }

    var editingEntry by remember { mutableStateOf<RoutineEntry?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var showPasteImportDialog by remember { mutableStateOf(false) }
    var showJsonFeedback by remember { mutableStateOf<String?>(null) }

    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(onExportJson().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                showJsonFeedback = "Routine JSON exported successfully."
            }.onFailure {
                showJsonFeedback = "Could not save JSON file."
            }
        }
    }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.onSuccess { text ->
                if (!text.isNullOrBlank()) {
                    onImportJson(text)
                }
            }.onFailure {
                showJsonFeedback = "Failed to read selected JSON file."
            }
        }
    }

    val filteredEntries = uiState.allEntries
        .filter {
            it.academicGroup == filterGroup &&
                it.academicYear == filterYear &&
                it.season == filterSeason &&
                it.weekday == filterWeekday
        }
        .sortedBy { it.periodNumber }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Routine Management",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "Administrator Timetable Editor",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Settings",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    isCreatingNew = true
                    editingEntry = RoutineEntry(
                        id = "custom_${UUID.randomUUID().toString().take(8)}",
                        academicYear = filterYear,
                        academicGroup = filterGroup,
                        season = filterSeason,
                        weekday = filterWeekday,
                        periodNumber = (filteredEntries.maxOfOrNull { it.periodNumber } ?: 0) + 1,
                        startTime = if (filterSeason == Season.WINTER) "09:30" else "09:00",
                        endTime = if (filterSeason == Season.WINTER) "10:10" else "09:40",
                        subjectName = "",
                        subjectNameEnglish = "",
                        roomNumber = null,
                        teacherName = null,
                        notes = null,
                        verificationStatus = VerificationStatus.VERIFIED,
                        isCancelled = false,
                    )
                },
                modifier = Modifier.testTag("editor_add_entry_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Class Entry")
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // JSON Import / Export Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "JSON Data Import & Export",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { exportFileLauncher.launch("nalta_routine_backup.json") },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Export File", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { importFileLauncher.launch(arrayOf("application/json", "text/plain")) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Import File", maxLines = 1)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TextButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Nalta Routine JSON", onExportJson()))
                                        showJsonFeedback = "Routine JSON copied to clipboard."
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy JSON")
                                }
                                TextButton(
                                    onClick = { showPasteImportDialog = true },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Paste JSON")
                                }
                            }
                            showJsonFeedback?.let { msg ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                // Filters Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Filter Timetable",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AcademicGroup.entries.forEach { group ->
                                    FilterChip(
                                        selected = filterGroup == group,
                                        onClick = { filterGroup = group },
                                        label = { Text(group.shortName) },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Season.entries.forEach { season ->
                                    FilterChip(
                                        selected = filterSeason == season,
                                        onClick = { filterSeason = season },
                                        label = { Text(season.displayName) },
                                    )
                                }
                                AcademicYear.entries.forEach { year ->
                                    FilterChip(
                                        selected = filterYear == year,
                                        onClick = { filterYear = year },
                                        label = { Text(year.shortName) },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CollegeWeekday.collegeDays.forEach { day ->
                                    FilterChip(
                                        selected = filterWeekday == day,
                                        onClick = { filterWeekday = day },
                                        label = { Text(day.shortName) },
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredEntries.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Text(
                                text = "No entries found for ${filterGroup.shortName} • ${filterYear.shortName} • ${filterSeason.displayName} • ${filterWeekday.displayName}. Tap + to add a class.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(20.dp),
                            )
                        }
                    }
                } else {
                    items(
                        items = filteredEntries,
                        key = { it.id },
                    ) { entry ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                        ) {
                                            Text(
                                                text = "P${entry.periodNumber}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                ),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            )
                                        }
                                        Text(
                                            text = ScheduleCalculator.formatTimeRange(
                                                entry.startTime,
                                                entry.endTime,
                                                uiState.preferences.use24HourClock,
                                            ),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                        )
                                        if (entry.verificationStatus == VerificationStatus.UNVERIFIED) {
                                            Text(
                                                text = "Unverified",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = AmberWarning,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                        }
                                    }

                                    Text(
                                        text = entry.subjectName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        RoomPill(roomLabel = entry.displayRoom)
                                        entry.displayTeacher?.let { t ->
                                            Text(
                                                text = t,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        if (entry.isCancelled) {
                                            Text(
                                                text = "• Cancelled",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MaterialTheme.colorScheme.error,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        isCreatingNew = false
                                        editingEntry = entry
                                    },
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit Entry")
                                }
                                IconButton(
                                    onClick = { pendingDeleteId = entry.id },
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Delete Entry",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    editingEntry?.let { entry ->
        EditRoutineEntryDialog(
            initialEntry = entry,
            isNew = isCreatingNew,
            onDismiss = { editingEntry = null },
            onSave = { updated ->
                onSaveEntry(updated)
                editingEntry = null
            },
        )
    }

    pendingDeleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("Delete Class Entry?") },
            text = { Text("This period will be removed from the selected season and weekday routine.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEntry(id)
                        pendingDeleteId = null
                    },
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showPasteImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasteImportDialog = false },
            title = { Text("Import Routine JSON") },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text("Paste exported JSON bundle") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportJson(jsonInput)
                        showPasteImportDialog = false
                    },
                    enabled = jsonInput.isNotBlank(),
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteImportDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun EditRoutineEntryDialog(
    initialEntry: RoutineEntry,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (RoutineEntry) -> Unit,
) {
    var group by remember { mutableStateOf(initialEntry.academicGroup) }
    var year by remember { mutableStateOf(initialEntry.academicYear) }
    var season by remember { mutableStateOf(initialEntry.season) }
    var weekday by remember { mutableStateOf(initialEntry.weekday) }
    var periodText by remember { mutableStateOf(initialEntry.periodNumber.toString()) }
    var startTime by remember { mutableStateOf(initialEntry.startTime) }
    var endTime by remember { mutableStateOf(initialEntry.endTime) }
    var subjectName by remember { mutableStateOf(initialEntry.subjectName) }
    var roomNumber by remember { mutableStateOf(initialEntry.roomNumber.orEmpty()) }
    var teacherName by remember { mutableStateOf(initialEntry.teacherName.orEmpty()) }
    var notes by remember { mutableStateOf(initialEntry.notes.orEmpty()) }
    var status by remember { mutableStateOf(initialEntry.verificationStatus) }
    var isCancelled by remember { mutableStateOf(initialEntry.isCancelled) }

    val startValid = ScheduleCalculator.parseLocalTime(startTime) != null
    val endValid = ScheduleCalculator.parseLocalTime(endTime) != null
    val canSave = subjectName.isNotBlank() && startValid && endValid

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Class Entry" else "Edit Class Entry") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Group & Season", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AcademicGroup.entries.forEach { g ->
                        FilterChip(
                            selected = group == g,
                            onClick = { group = g },
                            label = { Text(g.shortName) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Season.entries.forEach { s ->
                        FilterChip(
                            selected = season == s,
                            onClick = { season = s },
                            label = { Text(s.displayName) },
                        )
                    }
                    AcademicYear.entries.forEach { y ->
                        FilterChip(
                            selected = year == y,
                            onClick = { year = y },
                            label = { Text(y.shortName) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CollegeWeekday.collegeDays.forEach { d ->
                        FilterChip(
                            selected = weekday == d,
                            onClick = { weekday = d },
                            label = { Text(d.shortName) },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = periodText,
                        onValueChange = { periodText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Period") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it.take(5) },
                        label = { Text("Start (HH:mm)") },
                        isError = !startValid,
                        modifier = Modifier.weight(1.3f),
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it.take(5) },
                        label = { Text("End (HH:mm)") },
                        isError = !endValid,
                        modifier = Modifier.weight(1.3f),
                    )
                }

                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Subject Name *") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("Classroom Number (leave empty if unassigned)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = teacherName,
                    onValueChange = { teacherName = it },
                    label = { Text("Teacher Name (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Section Breakdown") },
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    VerificationStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.displayName) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Mark class as cancelled", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isCancelled, onCheckedChange = { isCancelled = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    onSave(
                        initialEntry.copy(
                            academicYear = year,
                            academicGroup = group,
                            season = season,
                            weekday = weekday,
                            periodNumber = periodText.toIntOrNull()?.coerceIn(1, 12) ?: 1,
                            startTime = startTime.trim(),
                            endTime = endTime.trim(),
                            subjectName = subjectName.trim(),
                            subjectNameEnglish = subjectName.trim(),
                            roomNumber = roomNumber.trim().takeIf { it.isNotEmpty() },
                            teacherName = teacherName.trim().takeIf { it.isNotEmpty() },
                            notes = notes.trim().takeIf { it.isNotEmpty() },
                            verificationStatus = status,
                            isCancelled = isCancelled,
                        ),
                    )
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
