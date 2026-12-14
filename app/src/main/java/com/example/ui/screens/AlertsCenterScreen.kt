package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EscalationCadence
import com.example.data.RoastLogEntity
import com.example.data.SystemCommentaryEngine
import com.example.notifications.NotificationHelper
import com.example.ui.EstateUiState
import com.example.ui.components.SystemTagPill
import com.example.ui.components.SystemWindowCard
import com.example.ui.components.tierAccentColor
import com.example.ui.theme.EstateTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AlertsCenterScreen(
    uiState: EstateUiState,
    onFireEscalationTest: () -> Unit,
    onResetTier: () -> Unit,
    onUpdateSettings: (Boolean, EscalationCadence) -> Unit,
    onClearLogs: () -> Unit,
    onToggleJavierMode: (Boolean) -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit,
    onTriggerPenalty: () -> Unit,
    onSimulateDebt: () -> Unit,
    onTestGlitch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    val profile = uiState.profile
    val currentTier = profile.globalRoastTier.coerceIn(1, 5)
    val currentTierColor = tierAccentColor(currentTier)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.alerts_header),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Notification Permission Banner (Android 13+)
        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                SystemWindowCard(
                    accentColor = EstateTheme.systemColors.crimson,
                    contentPadding = 14.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsOff,
                            contentDescription = null,
                            tint = EstateTheme.systemColors.crimson,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "System Muted by ${profile.safeNickname}!",
                                style = MaterialTheme.typography.titleMedium,
                                color = EstateTheme.systemColors.crimsonSoft
                            )
                            Text(
                                text = "Grant notification permission so the System can legally harass you in the notification shade.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EstateTheme.systemColors.crimson,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("grant_notification_permission_button")
                    ) {
                        Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_enable_notifications),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Progressive Escalation Simulator
        item {
            SystemWindowCard(
                accentColor = currentTierColor,
                contentPadding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[ UNHINGED ALERT LADDER ]",
                        style = MaterialTheme.typography.titleSmall,
                        color = currentTierColor
                    )
                    SystemTagPill(text = "NEXT: S$currentTier", accent = currentTierColor)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Ignore a quest and notifications spiral from mild sarcasm into full-blown feral shovel energy. Test every stage live below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 5-Step Escalation Meter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (stage in 1..5) {
                        val active = stage <= currentTier
                        val stepColor = tierAccentColor(stage)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (active) stepColor.copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                                .border(
                                    width = if (stage == currentTier) 1.5.dp else 1.dp,
                                    color = if (active) stepColor else EstateTheme.systemColors.frameBorder,
                                    shape = RoundedCornerShape(6.dp)
                                )
                        ) {
                            Text(
                                text = "S$stage",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) stepColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = SystemCommentaryEngine.escalationStageLabel(currentTier),
                    style = MaterialTheme.typography.labelLarge,
                    color = currentTierColor
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onFireEscalationTest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = currentTierColor,
                            contentColor = if (currentTier >= 4) {
                                MaterialTheme.colorScheme.onError
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("fire_next_escalation_button")
                    ) {
                        Icon(
                            imageVector = if (currentTier >= 4) Icons.Default.Warning else Icons.Default.Campaign,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_fire_next_tier),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onResetTier,
                        border = BorderStroke(1.dp, EstateTheme.systemColors.frameBorder),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("reset_escalation_tier_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.action_reset_tier),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Auto-Escalation Protocol Settings
        item {
            SystemWindowCard(
                accentColor = MaterialTheme.colorScheme.primary,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-Escalate Ignored Quests",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Each ignored reminder automatically unlocks a more unhinged follow-up",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.autoEscalate,
                        onCheckedChange = { enabled ->
                            onUpdateSettings(enabled, profile.escalationCadence)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("auto_escalate_switch")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "HARASSMENT CADENCE",
                    style = MaterialTheme.typography.labelMedium,
                    color = EstateTheme.systemColors.gold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EscalationCadence.entries.forEach { cadence ->
                        FilterChip(
                            selected = profile.escalationCadence == cadence,
                            onClick = { onUpdateSettings(profile.autoEscalate, cadence) },
                            label = {
                                Text(
                                    text = cadence.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = profile.escalationCadence.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // System FX, Sir Javier Mode & Chaos Lab Controls
        item {
            SystemWindowCard(
                accentColor = EstateTheme.systemColors.violet,
                contentPadding = 14.dp
            ) {
                Text(
                    text = "[ SYSTEM FX & CHAOS LAB ]",
                    style = MaterialTheme.typography.titleSmall,
                    color = EstateTheme.systemColors.violet
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Escort Knight Javier Mode Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = EstateTheme.systemColors.violet,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Escort Knight Javier Mode",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Polite deadpan sidekick roasts on your Quest Board",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = profile.javierMode,
                        onCheckedChange = onToggleJavierMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = EstateTheme.systemColors.violet
                        ),
                        modifier = Modifier.testTag("javier_mode_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sound Effects Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Holographic System Sound FX",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "RPG chimes for clears, level-ups, builds, and crimson alarms",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = profile.soundEnabled,
                        onCheckedChange = onToggleSoundEffects,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("sound_effects_switch")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "MANUAL CHAOS TRIGGERS",
                    style = MaterialTheme.typography.labelMedium,
                    color = EstateTheme.systemColors.crimsonSoft
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onTriggerPenalty,
                        border = BorderStroke(1.dp, EstateTheme.systemColors.crimson),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("trigger_penalty_quest_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = EstateTheme.systemColors.crimsonSoft,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Spawn Emergency Penalty Quest",
                            style = MaterialTheme.typography.labelLarge,
                            color = EstateTheme.systemColors.crimsonSoft
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSimulateDebt,
                            border = BorderStroke(1.dp, EstateTheme.systemColors.gold),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("simulate_debt_collector_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = null,
                                tint = EstateTheme.systemColors.gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Debt Hit",
                                style = MaterialTheme.typography.labelMedium,
                                color = EstateTheme.systemColors.gold
                            )
                        }

                        OutlinedButton(
                            onClick = onTestGlitch,
                            border = BorderStroke(1.dp, EstateTheme.systemColors.crimsonSoft),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("test_glitch_meltdown_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = EstateTheme.systemColors.crimsonSoft,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Glitch FX",
                                style = MaterialTheme.typography.labelMedium,
                                color = EstateTheme.systemColors.crimsonSoft
                            )
                        }
                    }
                }
            }
        }

        // Roast Log Feed Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "[ SYSTEM ROAST LOG (${uiState.roastLogs.size}) ]",
                    style = MaterialTheme.typography.titleSmall,
                    color = EstateTheme.systemColors.gold
                )
                if (uiState.roastLogs.isNotEmpty()) {
                    IconButton(
                        onClick = onClearLogs,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("clear_roast_logs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = stringResource(R.string.cd_clear_logs),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (uiState.roastLogs.isEmpty()) {
            item {
                SystemWindowCard(
                    accentColor = EstateTheme.systemColors.frameBorder,
                    contentPadding = 16.dp
                ) {
                    Text(
                        text = "No roasts logged yet. Tap 'Fire Next Unhinged Alert' above or snooze a quest to hear the System lose its mind.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.roastLogs, key = { it.id }) { log ->
                RoastLogCard(log = log)
            }
        }
    }
}

@Composable
private fun RoastLogCard(log: RoastLogEntity) {
    val accent = tierAccentColor(log.tier)
    val timeText = remember(log.timestampMillis) {
        SimpleDateFormat("h:mm:ss a", Locale.getDefault()).format(Date(log.timestampMillis))
    }

    SystemWindowCard(
        accentColor = accent,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SystemTagPill(text = "STAGE ${log.tier}", accent = accent)
                Text(
                    text = log.header,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
            }
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Target: ${log.questTitle}",
            style = MaterialTheme.typography.labelMedium,
            color = EstateTheme.systemColors.gold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = log.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
