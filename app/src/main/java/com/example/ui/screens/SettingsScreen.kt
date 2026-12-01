package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AcademicGroup
import com.example.model.AcademicYear
import com.example.model.SeasonPreference
import com.example.model.ThemeMode
import com.example.ui.MainUiState
import com.example.ui.components.AppCreditFooter

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onSelectGroup: (AcademicGroup) -> Unit,
    onSelectYear: (AcademicYear) -> Unit,
    onSelectSeason: (SeasonPreference) -> Unit,
    onUpdateSeasonalDates: (Int, Int, Int, Int) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenRoutineEditor: () -> Unit,
    onResetPreferences: () -> Unit,
    onResetOfficialRoutine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = uiState.preferences
    var showSeasonalDatesDialog by remember { mutableStateOf(false) }
    var showResetPrefsDialog by remember { mutableStateOf(false) }
    var showResetRoutineDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Manage academic profile, seasonal timings, and appearance",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Academic Group & Year
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Academic Profile",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )

                        Text(
                            text = "Academic Group",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AcademicGroup.entries.forEach { group ->
                                val selected = prefs.selectedGroup == group
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectGroup(group) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_group_${group.name.lowercase()}"),
                                    label = {
                                        Text(
                                            text = group.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    },
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "Academic Year",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AcademicYear.entries.forEach { year ->
                                val selected = prefs.selectedYear == year
                                FilterChip(
                                    selected = selected,
                                    onClick = { if (year.isSupported) onSelectYear(year) },
                                    enabled = year.isSupported,
                                    modifier = Modifier.weight(1f),
                                    label = {
                                        Text(
                                            text = if (year.isSupported) year.shortName else "${year.shortName} (Soon)",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Season Configuration
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Seasonal Timetable",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "Winter (9:30 AM – 2:10 PM) and Summer (9:00 AM – 1:40 PM) use independent period schedules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SeasonPreference.entries.forEach { pref ->
                                FilterChip(
                                    selected = prefs.seasonPreference == pref,
                                    onClick = { onSelectSeason(pref) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_season_${pref.name.lowercase()}"),
                                    label = { Text(pref.displayName) },
                                )
                            }
                        }

                        if (prefs.seasonPreference == SeasonPreference.AUTOMATIC) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Automatic Season Dates",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        )
                                        Text(
                                            text = "Winter starts ${prefs.winterStartMonth}/${prefs.winterStartDay} • Summer starts ${prefs.summerStartMonth}/${prefs.summerStartDay}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    TextButton(onClick = { showSeasonalDatesDialog = true }) {
                                        Text("Edit")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Display & Clock
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Display & Clock",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "24-hour clock format",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                )
                                Text(
                                    text = if (prefs.use24HourClock) "Showing 13:30 instead of 1:30 PM" else "Showing 1:30 PM (12-hour)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = prefs.use24HourClock,
                                onCheckedChange = onToggle24Hour,
                                modifier = Modifier.testTag("settings_24h_switch"),
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "App Theme",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.themeMode == mode,
                                    onClick = { onSelectTheme(mode) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_theme_${mode.name.lowercase()}"),
                                    label = { Text(mode.displayName) },
                                )
                            }
                        }
                    }
                }
            }

            // Shortcuts: Notifications & Separate Admin Routine Management
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenNotifications)
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Notification Preferences",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = "Reminder timing: ${prefs.reminderMinutesBefore} min before class",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open",
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_routine_editor_row")
                                .clickable(onClick = onOpenRoutineEditor)
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EditCalendar,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Routine Management (Admin)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = "Add, edit, delete classes, verify rooms, and import/export JSON",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open Routine Editor",
                            )
                        }
                    }
                }
            }

            // About & Reset Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "About Nalta Routine",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                        Text(
                            text = "Designed for Higher Secondary students of Nalta Ahsania Mission Residential Degree College, Nalta Mobaraknagar, Kaliganj, Satkhira. Timezone locked to Asia/Dhaka (BDT). Routine dataset 2026.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showResetRoutineDialog = true },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Restore Routine", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showResetPrefsDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reset_preferences_button"),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                            ) {
                                Text("Reset Preferences", maxLines = 1)
                            }
                        }
                    }
                }
            }

            item { AppCreditFooter() }
        }
    }

    if (showSeasonalDatesDialog) {
        SeasonalDatesDialog(
            winterMonth = prefs.winterStartMonth,
            winterDay = prefs.winterStartDay,
            summerMonth = prefs.summerStartMonth,
            summerDay = prefs.summerStartDay,
            onDismiss = { showSeasonalDatesDialog = false },
            onSave = { wm, wd, sm, sd ->
                onUpdateSeasonalDates(wm, wd, sm, sd)
                showSeasonalDatesDialog = false
            },
        )
    }

    if (showResetPrefsDialog) {
        AlertDialog(
            onDismissRequest = { showResetPrefsDialog = false },
            title = { Text("Reset Preferences?") },
            text = { Text("This will clear your selected academic group, season, theme, and notification settings and return to first-time onboarding.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetPrefsDialog = false
                        onResetPreferences()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetPrefsDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showResetRoutineDialog) {
        AlertDialog(
            onDismissRequest = { showResetRoutineDialog = false },
            title = { Text("Restore Official Routine?") },
            text = { Text("This will replace any custom edits in the local routine database with the official Nalta College 2026 timetable.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetRoutineDialog = false
                        onResetOfficialRoutine()
                    },
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetRoutineDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun SeasonalDatesDialog(
    winterMonth: Int,
    winterDay: Int,
    summerMonth: Int,
    summerDay: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int) -> Unit,
) {
    var wMonth by remember { mutableStateOf(winterMonth.toString()) }
    var wDay by remember { mutableStateOf(winterDay.toString()) }
    var sMonth by remember { mutableStateOf(summerMonth.toString()) }
    var sDay by remember { mutableStateOf(summerDay.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Automatic Season Dates") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Define start dates (Month 1–12, Day 1–28) for Automatic detection.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text("Winter Starts", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = wMonth,
                        onValueChange = { wMonth = it.filter(Char::isDigit).take(2) },
                        label = { Text("Month") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = wDay,
                        onValueChange = { wDay = it.filter(Char::isDigit).take(2) },
                        label = { Text("Day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                Text("Summer Starts", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sMonth,
                        onValueChange = { sMonth = it.filter(Char::isDigit).take(2) },
                        label = { Text("Month") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = sDay,
                        onValueChange = { sDay = it.filter(Char::isDigit).take(2) },
                        label = { Text("Day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        wMonth.toIntOrNull()?.coerceIn(1, 12) ?: 11,
                        wDay.toIntOrNull()?.coerceIn(1, 28) ?: 1,
                        sMonth.toIntOrNull()?.coerceIn(1, 12) ?: 3,
                        sDay.toIntOrNull()?.coerceIn(1, 28) ?: 1,
                    )
                },
            ) {
                Text("Save Dates")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
