package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.MainUiState
import com.example.ui.components.AppCreditFooter
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningBgDark
import com.example.ui.theme.AmberWarningBgLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.LiveGreenBgDark
import com.example.ui.theme.LiveGreenBgLight

@Composable
fun NotificationsScreen(
    uiState: MainUiState,
    isDark: Boolean,
    hasNotificationPermission: Boolean,
    onRequestPermission: () -> Unit,
    onUpdatePrefs: (
        upcomingEnabled: Boolean?,
        startingEnabled: Boolean?,
        dailyEnabled: Boolean?,
        nextDayEnabled: Boolean?,
        minutesBefore: Int?,
    ) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val prefs = uiState.preferences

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
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Class alerts tailored to ${prefs.selectedGroup.shortName} (${uiState.activeSeason.displayName} schedule)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Permission Status Card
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (hasNotificationPermission) {
                                    if (isDark) LiveGreenBgDark else LiveGreenBgLight
                                } else {
                                    if (isDark) AmberWarningBgDark else AmberWarningBgLight
                                },
                                modifier = Modifier.size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (hasNotificationPermission) {
                                            Icons.Filled.CheckCircle
                                        } else {
                                            Icons.Filled.NotificationsOff
                                        },
                                        contentDescription = null,
                                        tint = if (hasNotificationPermission) LiveGreen else AmberWarning,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasNotificationPermission) {
                                        "Notifications Active"
                                    } else if (prefs.notificationPermissionDenied) {
                                        "Notifications Blocked in System"
                                    } else {
                                        "Notification Permission Needed"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = if (hasNotificationPermission) {
                                        "Scheduled via Android AlarmManager in Asia/Dhaka time."
                                    } else if (prefs.notificationPermissionDenied) {
                                        "You can still use the full routine anytime. Enable notifications in system settings if you change your mind."
                                    } else {
                                        "Allow alerts so you never miss a class or classroom change."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (!hasNotificationPermission) {
                            if (prefs.notificationPermissionDenied) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.fromParts("package", context.packageName, null)
                                        }
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Open App Settings")
                                }
                            } else {
                                Button(
                                    onClick = onRequestPermission,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("notifications_request_permission_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NotificationsActive,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Allow Notification Permission")
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSendTestNotification,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("test_notification_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Send Test Class Notification")
                            }
                        }
                    }
                }
            }

            // Reminder Toggles Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Alert Types",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        NotificationToggleRow(
                            title = "Upcoming class reminders",
                            subtitle = "Alert before a scheduled class starts with room number.",
                            checked = prefs.upcomingClassReminderEnabled,
                            testTag = "toggle_upcoming_reminder",
                            onCheckedChange = { onUpdatePrefs(it, null, null, null, null) },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        NotificationToggleRow(
                            title = "Class starting reminders",
                            subtitle = "Alert right when a class period begins.",
                            checked = prefs.classStartingReminderEnabled,
                            testTag = "toggle_starting_reminder",
                            onCheckedChange = { onUpdatePrefs(null, it, null, null, null) },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        NotificationToggleRow(
                            title = "Daily routine reminders",
                            subtitle = "Morning summary at 8:00 AM on college days.",
                            checked = prefs.dailyRoutineReminderEnabled,
                            testTag = "toggle_daily_reminder",
                            onCheckedChange = { onUpdatePrefs(null, null, it, null, null) },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        NotificationToggleRow(
                            title = "Next-day schedule reminders",
                            subtitle = "Evening reminder at 8:30 PM when tomorrow has classes.",
                            checked = prefs.nextDayScheduleReminderEnabled,
                            testTag = "toggle_next_day_reminder",
                            onCheckedChange = { onUpdatePrefs(null, null, null, it, null) },
                        )
                    }
                }
            }

            // Reminder Timing Selector (5 / 10 / 15 min)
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
                            text = "Upcoming Reminder Timing",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "Choose how early to notify before each class.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(5, 10, 15).forEach { mins ->
                                FilterChip(
                                    selected = prefs.reminderMinutesBefore == mins,
                                    onClick = { onUpdatePrefs(null, null, null, null, mins) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reminder_timing_${mins}m"),
                                    label = {
                                        Text(
                                            text = "$mins min before",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Message Preview Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Notification Previews",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        PreviewBubble(
                            label = "Upcoming (${prefs.reminderMinutesBefore}m)",
                            text = "Your next class, Economics, starts in ${prefs.reminderMinutesBefore} minutes. Room 303.",
                        )
                        PreviewBubble(
                            label = "Starting Now",
                            text = "Your English class is starting now. Head to Room 402.",
                        )
                        PreviewBubble(
                            label = "Next-Day",
                            text = "Your college routine for tomorrow is ready.",
                        )
                    }
                }
            }

            // Delivery Architecture Note
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudSync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Reliable Delivery Architecture",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "Class reminders run natively on Android AlarmManager and reschedule automatically after device restart, avoiding duplicate alerts and skipping cancelled periods. For college-wide emergency notices when devices are offline, an optional Firebase Cloud Messaging backend can be connected.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item { AppCreditFooter() }
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun PreviewBubble(label: String, text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
