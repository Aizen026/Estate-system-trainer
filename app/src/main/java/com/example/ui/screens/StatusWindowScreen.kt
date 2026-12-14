package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HostProfileEntity
import com.example.data.HostTier
import com.example.data.HostTierSystem
import com.example.data.PassiveSkill
import com.example.data.SystemCommentaryEngine
import com.example.data.UnlockableTitle
import com.example.data.WeeklyAuditReport
import com.example.ui.EstateUiState
import com.example.ui.components.SystemTagPill
import com.example.ui.components.SystemWindowCard
import com.example.ui.theme.EstateTheme

@Composable
fun StatusWindowScreen(
    uiState: EstateUiState,
    onUpdateHostName: (String) -> Unit,
    onUpdateHostNickname: (String) -> Unit,
    onEquipOrBuyTitle: (UnlockableTitle) -> Unit,
    onBribeSystem: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val currentTier = profile.currentTier
    val nextTier = profile.nextTier
    val now = System.currentTimeMillis()
    val activeCount = uiState.quests.count { !it.isCompleted }
    val overdueCount = uiState.quests.count {
        !it.isCompleted && it.dueAtMillis != null && it.dueAtMillis < now
    }
    val evaluation = remember(profile, activeCount, overdueCount) {
        SystemCommentaryEngine.evaluateHostStatus(profile, activeCount, overdueCount)
    }
    val avatarUrl = remember(profile.hostName) {
        SystemCommentaryEngine.avatarUrlForHost(profile.hostName)
    }
    val weeklyAudit = remember(profile) {
        SystemCommentaryEngine.generateWeeklyAudit(profile)
    }
    val passiveSkills = remember(profile) {
        SystemCommentaryEngine.computePassiveSkills(profile)
    }
    val skillBonusRp = remember(profile) {
        SystemCommentaryEngine.skillBonusRp(profile)
    }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(profile.hostName) { mutableStateOf(profile.hostName) }

    var showEditNicknameDialog by remember { mutableStateOf(false) }
    var draftNickname by remember(profile.hostNickname) { mutableStateOf(profile.safeNickname) }

    var showWeeklyAuditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "[ ${profile.safeNickname.uppercase()} STATUS WINDOW ]",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Host Profile Hero Window (Open-source DiceBear Avatar + Auto Tier Bar)
        item {
            SystemWindowCard(
                accentColor = MaterialTheme.colorScheme.primary,
                contentPadding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = stringResource(R.string.cd_host_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .border(2.dp, EstateTheme.systemColors.gold, CircleShape)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = profile.hostName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            IconButton(
                                onClick = {
                                    draftName = profile.hostName
                                    showEditNameDialog = true
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("edit_host_name_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.cd_edit_name),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        SystemTagPill(
                            text = "TITLE: ${profile.equippedTitle}",
                            accent = EstateTheme.systemColors.gold
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SystemTagPill(
                                text = "TIER ${currentTier.tier}",
                                accent = MaterialTheme.colorScheme.primary
                            )
                            SystemTagPill(
                                text = currentTier.rankCode,
                                accent = EstateTheme.systemColors.violet
                            )
                            SystemTagPill(
                                text = "${profile.rp} RP",
                                accent = EstateTheme.systemColors.gold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (nextTier != null) {
                            "AUTO-PROMOTION TO TIER ${nextTier.tier} (${nextTier.rankCode})"
                        } else {
                            "MAX TIER ACHIEVED"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (nextTier != null) {
                            "${profile.questsCleared} / ${nextTier.minQuests} QUESTS"
                        } else {
                            "${profile.questsCleared} CLEARED"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { profile.tierProgress },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                // System Nickname ("Host" alias) selector bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "SYSTEM NICKNAME",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Calls you \"${profile.safeNickname}\"",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            draftNickname = profile.safeNickname
                            showEditNicknameDialog = true
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("edit_host_nickname_button")
                    ) {
                        Text(text = "Change", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "CLEARED: ${profile.questsCleared}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EstateTheme.systemColors.emerald
                    )
                    Text(
                        text = "SNOOZES: ${profile.totalSnoozes}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EstateTheme.systemColors.gold
                    )
                    Text(
                        text = "ABANDONED: ${profile.questsAbandoned}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EstateTheme.systemColors.crimsonSoft
                    )
                }
            }
        }

        // System Evaluation Roast Panel
        item {
            SystemWindowCard(
                accentColor = if (profile.dignity < 40 || overdueCount > 0) {
                    EstateTheme.systemColors.crimson
                } else {
                    EstateTheme.systemColors.gold
                },
                contentPadding = 14.dp
            ) {
                Text(
                    text = "[ SYSTEM EVALUATION ]",
                    style = MaterialTheme.typography.titleSmall,
                    color = EstateTheme.systemColors.gold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = evaluation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Weekly Estate Audit Report Card Launcher
        item {
            val gradeColor = when (weeklyAudit.grade) {
                "SSS" -> EstateTheme.systemColors.gold
                "A" -> EstateTheme.systemColors.emerald
                "C" -> MaterialTheme.colorScheme.primary
                "D" -> EstateTheme.systemColors.violet
                else -> EstateTheme.systemColors.crimson
            }
            SystemWindowCard(
                accentColor = gradeColor,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(gradeColor.copy(alpha = 0.18f))
                                .border(1.5.dp, gradeColor, RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = weeklyAudit.grade,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = gradeColor
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "[ WEEKLY ESTATE AUDIT ]",
                                style = MaterialTheme.typography.labelLarge,
                                color = gradeColor
                            )
                            Text(
                                text = weeklyAudit.gradeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${profile.weeklyClears} clears • ${profile.streakDays}d streak • Score ${weeklyAudit.netEfficiencyScore}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { showWeeklyAuditDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gradeColor,
                            contentColor = if (weeklyAudit.grade == "F") {
                                MaterialTheme.colorScheme.onError
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("open_weekly_audit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Report", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Passive Skill Tree Panel
        item {
            SystemWindowCard(
                accentColor = EstateTheme.systemColors.emerald,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[ PASSIVE SKILL TREE ]",
                        style = MaterialTheme.typography.titleSmall,
                        color = EstateTheme.systemColors.emerald
                    )
                    SystemTagPill(
                        text = "+$skillBonusRp RP / QUEST",
                        accent = EstateTheme.systemColors.gold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Passive perks awaken and level up automatically as your stats, streaks, and Estate grow.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    passiveSkills.forEach { skill ->
                        PassiveSkillRow(skill = skill)
                    }
                }
            }
        }

        // Automatic Tier Progression Ladder
        item {
            SystemWindowCard(
                accentColor = EstateTheme.systemColors.violet,
                contentPadding = 14.dp
            ) {
                Text(
                    text = "[ AUTOMATIC TIER PROGRESSION ]",
                    style = MaterialTheme.typography.titleSmall,
                    color = EstateTheme.systemColors.violet
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your Tier levels up automatically as you clear quests—granting free titles and bonus RP.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HostTierSystem.tiers.forEach { tier ->
                        TierMilestoneRow(
                            tier = tier,
                            isReached = profile.questsCleared >= tier.minQuests,
                            isCurrent = currentTier.tier == tier.tier
                        )
                    }
                }
            }
        }

        // RPG Attributes Grid (2x3)
        item {
            SystemWindowCard(
                accentColor = MaterialTheme.colorScheme.primary,
                contentPadding = 14.dp
            ) {
                Text(
                    text = "[ CORE ATTRIBUTES ]",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBarTile(
                            code = "STR",
                            label = "Grind",
                            value = profile.strStat,
                            maxValue = 50,
                            accent = EstateTheme.systemColors.crimsonSoft,
                            modifier = Modifier.weight(1f)
                        )
                        StatBarTile(
                            code = "INT",
                            label = "Engineering",
                            value = profile.intStat,
                            maxValue = 50,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBarTile(
                            code = "CHA",
                            label = "Scheming",
                            value = profile.chaStat,
                            maxValue = 50,
                            accent = EstateTheme.systemColors.violet,
                            modifier = Modifier.weight(1f)
                        )
                        StatBarTile(
                            code = "VIT",
                            label = "Survival",
                            value = profile.vitStat,
                            maxValue = 50,
                            accent = EstateTheme.systemColors.emerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBarTile(
                            code = "GREED",
                            label = "Estate Spirit",
                            value = profile.greedStat,
                            maxValue = 50,
                            accent = EstateTheme.systemColors.gold,
                            modifier = Modifier.weight(1f)
                        )
                        StatBarTile(
                            code = "DIGNITY",
                            label = "Remaining Pride",
                            value = profile.dignity,
                            maxValue = 100,
                            suffix = "%",
                            accent = if (profile.dignity < 40) {
                                EstateTheme.systemColors.crimson
                            } else {
                                EstateTheme.systemColors.cyanGlow
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // RP Shop Header + System Forgiveness Bribe
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "[ RP TITLE EXCHANGE ]",
                    style = MaterialTheme.typography.titleSmall,
                    color = EstateTheme.systemColors.gold
                )
                SystemTagPill(
                    text = "BALANCE: ${profile.rp} RP",
                    accent = EstateTheme.systemColors.gold
                )
            }
        }

        item {
            SystemWindowCard(
                accentColor = EstateTheme.systemColors.crimsonSoft,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = EstateTheme.systemColors.gold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "System Forgiveness Bribe",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Slip the System 100 RP to restore +25% Dignity. Totally ethical.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = onBribeSystem,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EstateTheme.systemColors.gold,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bribe_system_button")
                    ) {
                        Text(text = "100 RP", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        items(SystemCommentaryEngine.shopTitles, key = { it.name }) { title ->
            val unlocked = title.name in profile.unlockedTitles
            val equipped = profile.equippedTitle == title.name
            TitleShopCard(
                title = title,
                unlocked = unlocked,
                equipped = equipped,
                canAfford = profile.rp >= title.costRp,
                onClick = { onEquipOrBuyTitle(title) }
            )
        }
    }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "[ RENAME PROFILE ]",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("Profile Name (updates avatar too)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("host_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateHostName(draftName)
                        showEditNameDialog = false
                    },
                    modifier = Modifier.testTag("save_host_name_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showEditNicknameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNicknameDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "[ CHANGE \"HOST\" NICKNAME ]",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Choose what the System calls you in roasts, status evaluations, and notifications instead of \"Host\":",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = draftNickname,
                        onValueChange = { draftNickname = it },
                        label = { Text("System Nickname") },
                        placeholder = { Text("e.g. Master, Peasant, Boss, Bro") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("host_nickname_input")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SystemCommentaryEngine.nicknamePresets.forEach { preset ->
                            FilterChip(
                                selected = draftNickname.equals(preset, ignoreCase = true),
                                onClick = { draftNickname = preset },
                                label = { Text(preset, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateHostNickname(draftNickname)
                        showEditNicknameDialog = false
                    },
                    enabled = draftNickname.isNotBlank(),
                    modifier = Modifier.testTag("save_host_nickname_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNicknameDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showWeeklyAuditDialog) {
        WeeklyAuditDialog(
            profile = profile,
            report = weeklyAudit,
            onDismiss = { showWeeklyAuditDialog = false }
        )
    }
}

@Composable
private fun PassiveSkillRow(skill: PassiveSkill) {
    val accent = if (skill.unlocked) EstateTheme.systemColors.emerald else MaterialTheme.colorScheme.onSurfaceVariant
    val fraction = (skill.level.toFloat() / skill.maxLevel.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (skill.unlocked) EstateTheme.systemColors.emerald.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f)
            )
            .border(
                width = 1.dp,
                color = accent.copy(alpha = if (skill.unlocked) 0.55f else 0.25f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (skill.unlocked) Icons.Default.Bolt else Icons.Default.Lock,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = skill.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (skill.unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SystemTagPill(
                text = if (skill.unlocked) "LV.${skill.level}/${skill.maxLevel}" else "LOCKED",
                accent = accent
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Text(
            text = skill.effectText,
            style = MaterialTheme.typography.bodySmall,
            color = if (skill.unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "How to level: ${skill.requirementText}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WeeklyAuditDialog(
    profile: HostProfileEntity,
    report: WeeklyAuditReport,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val gradeColor = when (report.grade) {
        "SSS" -> EstateTheme.systemColors.gold
        "A" -> EstateTheme.systemColors.emerald
        "C" -> MaterialTheme.colorScheme.primary
        "D" -> EstateTheme.systemColors.violet
        else -> EstateTheme.systemColors.crimson
    }

    Dialog(onDismissRequest = onDismiss) {
        SystemWindowCard(
            accentColor = gradeColor,
            contentPadding = 16.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[ WEEKLY ESTATE AUDIT ]",
                        style = MaterialTheme.typography.titleMedium,
                        color = gradeColor
                    )
                    SystemTagPill(
                        text = "SCORE ${report.netEfficiencyScore}",
                        accent = EstateTheme.systemColors.gold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(gradeColor.copy(alpha = 0.2f))
                            .border(2.dp, gradeColor, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = report.grade,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = gradeColor
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = report.gradeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${profile.hostName} • Tier ${profile.currentTier.tier} (${profile.currentTier.rankCode})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Weekly Metrics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AuditStatPill(
                        label = "CLEARED",
                        value = "${profile.weeklyClears}",
                        accent = EstateTheme.systemColors.emerald,
                        modifier = Modifier.weight(1f)
                    )
                    AuditStatPill(
                        label = "STREAK",
                        value = "${profile.streakDays}d",
                        accent = EstateTheme.systemColors.gold,
                        modifier = Modifier.weight(1f)
                    )
                    AuditStatPill(
                        label = "SNOOZED",
                        value = "${profile.weeklySnoozes}",
                        accent = EstateTheme.systemColors.violet,
                        modifier = Modifier.weight(1f)
                    )
                    AuditStatPill(
                        label = "DEBT",
                        value = "${profile.rpDebt}",
                        accent = EstateTheme.systemColors.crimsonSoft,
                        modifier = Modifier.weight(1f)
                    )
                }

                // System Verdict
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "SYSTEM VERDICT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = report.systemVerdict,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Sir Javier Verdict
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(EstateTheme.systemColors.violetContainer.copy(alpha = 0.4f))
                        .border(1.dp, EstateTheme.systemColors.violet.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ESCORT KNIGHT JAVIER'S NOTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = EstateTheme.systemColors.violet
                    )
                    Text(
                        text = report.javierVerdict,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("close_weekly_audit_button")
                    ) {
                        Text(text = "Close", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = {
                            val shareText = buildString {
                                appendLine("[ ESTATE SYSTEM • WEEKLY AUDIT ]")
                                appendLine("Grade: ${report.grade} — ${report.gradeTitle}")
                                appendLine("${profile.hostName} (${profile.currentTier.rankCode})")
                                appendLine("Cleared: ${profile.weeklyClears} | Streak: ${profile.streakDays}d | Snoozes: ${profile.weeklySnoozes} | RP Debt: ${profile.rpDebt}")
                                appendLine("System Verdict: ${report.systemVerdict}")
                                append("Sir Javier: ${report.javierVerdict}")
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "My Estate System Weekly Audit: Grade ${report.grade}")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Weekly Estate Audit"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gradeColor,
                            contentColor = if (report.grade == "F") {
                                MaterialTheme.colorScheme.onError
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("share_weekly_audit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Share Audit", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TierMilestoneRow(
    tier: HostTier,
    isReached: Boolean,
    isCurrent: Boolean
) {
    val accent = when {
        isCurrent -> EstateTheme.systemColors.gold
        isReached -> EstateTheme.systemColors.emerald
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isCurrent) EstateTheme.systemColors.gold.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f)
            )
            .border(
                width = if (isCurrent) 1.5.dp else 1.dp,
                color = accent.copy(alpha = if (isCurrent) 0.85f else 0.3f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (isReached) Icons.Default.CheckCircle else Icons.Default.Lock,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = "TIER ${tier.tier} • ${tier.rankCode} — ${tier.title}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isReached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (tier.bonusRp > 0) {
                    Text(
                        text = "Auto reward: +${tier.bonusRp} RP",
                        style = MaterialTheme.typography.labelSmall,
                        color = EstateTheme.systemColors.gold.copy(alpha = if (isReached) 1f else 0.65f)
                    )
                }
            }
        }
        SystemTagPill(
            text = if (isCurrent) "ACTIVE" else "${tier.minQuests} Q",
            accent = accent
        )
    }
}

@Composable
private fun StatBarTile(
    code: String,
    label: String,
    value: Int,
    maxValue: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    suffix: String = ""
) {
    val fraction = (value.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = code,
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
            Text(
                text = "$value$suffix",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TitleShopCard(
    title: UnlockableTitle,
    unlocked: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit
) {
    val accent = when {
        equipped -> EstateTheme.systemColors.emerald
        unlocked -> MaterialTheme.colorScheme.primary
        else -> EstateTheme.systemColors.gold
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
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Default.AutoAwesome else Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = title.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = title.flavor,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (equipped) {
                SystemTagPill(text = "EQUIPPED", accent = EstateTheme.systemColors.emerald)
            } else if (unlocked) {
                OutlinedButton(
                    onClick = onClick,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(text = "Equip", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = onClick,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EstateTheme.systemColors.gold,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(text = "${title.costRp} RP", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
