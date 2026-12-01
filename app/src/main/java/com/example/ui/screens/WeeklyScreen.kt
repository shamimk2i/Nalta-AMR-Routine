package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ScheduleCalculator
import com.example.model.AcademicGroup
import com.example.model.CollegeWeekday
import com.example.model.PeriodVisualState
import com.example.model.RoutineEntry
import com.example.model.Season
import com.example.ui.MainUiState
import com.example.ui.components.AppCreditFooter
import com.example.ui.components.RoomPill
import com.example.ui.components.RoutineTimelineCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.groupAccentColor
import com.example.ui.theme.groupContainerColor

@Composable
fun WeeklyScreen(
    uiState: MainUiState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val prefs = uiState.preferences
    var filterGroup by rememberSaveable(prefs.selectedGroup) {
        mutableStateOf(prefs.selectedGroup)
    }
    var filterSeason by rememberSaveable(uiState.activeSeason) {
        mutableStateOf(uiState.activeSeason)
    }
    var selectedWeekday by rememberSaveable {
        mutableStateOf(
            if (uiState.todayWeekday.isCollegeDay) uiState.todayWeekday else CollegeWeekday.SUNDAY,
        )
    }

    val filteredAllForGroupSeason = uiState.allEntries.filter {
        it.academicYear == prefs.selectedYear &&
            it.academicGroup == filterGroup &&
            it.season == filterSeason
    }

    val dayEntries = filteredAllForGroupSeason
        .filter { it.weekday == selectedWeekday }
        .sortedBy { it.periodNumber }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Filter Controls (Group + Season)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Weekly Routine",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${prefs.selectedYear.shortName} • ${filterSeason.displayName} (${filterSeason.scheduleRangeLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Group Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AcademicGroup.entries.forEach { group ->
                            val selected = filterGroup == group
                            val accent = groupAccentColor(group, isDark)
                            val container = groupContainerColor(group, isDark)
                            FilterChip(
                                selected = selected,
                                onClick = { filterGroup = group },
                                modifier = Modifier.testTag("weekly_group_${group.name.lowercase()}"),
                                label = {
                                    Text(
                                        text = group.shortName,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = container,
                                    selectedLabelColor = accent,
                                ),
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Season.entries.forEach { season ->
                            val selected = filterSeason == season
                            FilterChip(
                                selected = selected,
                                onClick = { filterSeason = season },
                                modifier = Modifier.testTag("weekly_season_${season.name.lowercase()}"),
                                label = { Text(season.displayName) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (season == Season.WINTER) Icons.Filled.AcUnit else Icons.Filled.WbSunny,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                            )
                        }
                    }

                    // Weekday Tabs (shown on mobile; desktop shows all college days in grid!)
                    if (!isWideScreen) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CollegeWeekday.collegeDays.forEach { day ->
                                val isToday = day == uiState.todayWeekday
                                val selected = day == selectedWeekday
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedWeekday = day },
                                    modifier = Modifier.testTag("weekly_day_${day.name.lowercase()}"),
                                    label = {
                                        Text(
                                            text = if (isToday) "${day.shortName} • Today" else day.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            if (isWideScreen) {
                // Tablet / Desktop Multi-Day Timetable Grid
                WeeklyDesktopGrid(
                    entries = filteredAllForGroupSeason,
                    todayWeekday = uiState.todayWeekday,
                    use24Hour = prefs.use24HourClock,
                )
            } else {
                // Mobile Vertical Timeline for Selected Day
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (dayEntries.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Weekend,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp),
                                    )
                                    Text(
                                        text = "No classes on ${selectedWeekday.displayName}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }
                    } else {
                        items(
                            items = dayEntries,
                            key = { it.id },
                        ) { entry ->
                            val visualState = if (
                                filterGroup == prefs.selectedGroup &&
                                filterSeason == uiState.activeSeason &&
                                selectedWeekday == uiState.todayWeekday
                            ) {
                                ScheduleCalculator.computePeriodVisualState(
                                    entry = entry,
                                    now = uiState.nowDhaka,
                                    viewingWeekday = selectedWeekday,
                                )
                            } else {
                                PeriodVisualState.UPCOMING
                            }

                            RoutineTimelineCard(
                                entry = entry,
                                visualState = visualState,
                                use24HourClock = prefs.use24HourClock,
                                isDark = isDark,
                            )
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Friday and Saturday are weekly college holidays.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    item { AppCreditFooter() }
                }
            }
        }
    }
}

@Composable
private fun WeeklyDesktopGrid(
    entries: List<RoutineEntry>,
    todayWeekday: CollegeWeekday,
    use24Hour: Boolean,
) {
    val periods = (1..7).toList()
    val horizontalScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .horizontalScroll(horizontalScroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header Row (Weekday + Periods 1..7)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                modifier = Modifier.width(120.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = "Weekday",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(12.dp),
                )
            }
            periods.forEach { period ->
                val sample = entries.firstOrNull { it.periodNumber == period }
                Surface(
                    modifier = Modifier.width(185.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Period $period",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        if (sample != null) {
                            Text(
                                text = ScheduleCalculator.formatTimeRange(sample.startTime, sample.endTime, use24Hour),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Rows per college weekday
        CollegeWeekday.collegeDays.forEach { day ->
            val isToday = day == todayWeekday
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier
                        .width(120.dp)
                        .height(112.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Column {
                            Text(
                                text = day.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = day.bengaliName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isToday) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }

                periods.forEach { period ->
                    val cell = entries.firstOrNull { it.weekday == day && it.periodNumber == period }
                    Card(
                        modifier = Modifier
                            .width(185.dp)
                            .height(112.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (cell == null) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        if (cell == null) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "No class",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = cell.subjectName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                RoomPill(roomLabel = cell.displayRoom)
                            }
                        }
                    }
                }
            }
        }
    }
}
