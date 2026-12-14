package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HostProfileEntity
import com.example.data.QuestEntity
import com.example.data.QuestStat
import com.example.data.SystemCommentaryEngine
import com.example.ui.EstateUiState
import com.example.ui.QuestFilter
import com.example.ui.components.SystemTagPill
import com.example.ui.components.SystemWindowCard
import com.example.ui.components.rankAccentColor
import com.example.ui.components.tierAccentColor
import com.example.ui.theme.EstateTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuestBoardScreen(
    uiState: EstateUiState,
    onSelectFilter: (QuestFilter) -> Unit,
    onPokeSystem: () -> Unit,
    onOpenAddQuest: () -> Unit,
    onCompleteQuest: (QuestEntity) -> Unit,
    onToggleBossSubtask: (QuestEntity, Int) -> Unit,
    onSnoozeQuest: (QuestEntity) -> Unit,
    onAbandonQuest: (QuestEntity) -> Unit,
    onRoastQuest: (QuestEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val filteredQuests = remember(uiState.quests, uiState.selectedFilter, now) {
        when (uiState.selectedFilter) {
            QuestFilter.ALL -> uiState.quests
            QuestFilter.ACTIVE -> uiState.quests.filter { !it.isCompleted }
            QuestFilter.DAILY -> uiState.quests.filter { it.isDaily }
            QuestFilter.BOSS -> uiState.quests.filter { it.isBoss }
            QuestFilter.OVERDUE -> uiState.quests.filter {
                !it.isCompleted && it.dueAtMillis != null && it.dueAtMillis < now
            }
            QuestFilter.CLEARED -> uiState.quests.filter { it.isCompleted }
        }
    }

    val activeCount = uiState.quests.count { !it.isCompleted }
    val overdueCount = uiState.quests.count {
        !it.isCompleted && it.dueAtMillis != null && it.dueAtMillis < now
    }
    val hasActivePenalty = uiState.quests.any { !it.isCompleted && it.isPenalty }
    val javierRemark = remember(uiState.profile, hasActivePenalty, overdueCount, activeCount) {
        SystemCommentaryEngine.generateJavierRemark(
            profile = uiState.profile,
            hasPenalty = hasActivePenalty,
            overdueCount = overdueCount,
            activeCount = activeCount
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.quest_board_header),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${uiState.profile.hostName} • ${uiState.profile.equippedTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = EstateTheme.systemColors.gold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Emergency Penalty Lockout Alert Banner
        if (hasActivePenalty) {
            item {
                SystemWindowCard(
                    accentColor = EstateTheme.systemColors.crimson,
                    contentPadding = 12.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = EstateTheme.systemColors.crimson,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "[ EMERGENCY PENALTY LOCKOUT ]",
                                style = MaterialTheme.typography.labelLarge,
                                color = EstateTheme.systemColors.crimson
                            )
                            Text(
                                text = "Normal quest RP rewards are FROZEN until you complete the crimson Penalty Quest below!",
                                style = MaterialTheme.typography.bodySmall,
                                color = EstateTheme.systemColors.crimsonSoft
                            )
                        }
                    }
                }
            }
        }

        // RP Debt Collector Alert Banner
        if (uiState.profile.rpDebt > 0) {
            item {
                SystemWindowCard(
                    accentColor = EstateTheme.systemColors.crimsonSoft,
                    contentPadding = 12.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "[ DEBT COLLECTOR MODE ]",
                                style = MaterialTheme.typography.labelLarge,
                                color = EstateTheme.systemColors.crimsonSoft
                            )
                            Text(
                                text = "Estate Debt: ${uiState.profile.rpDebt} RP. Cleared quest rewards garnish automatically until paid off.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SystemTagPill(
                            text = "-${uiState.profile.rpDebt} RP",
                            accent = EstateTheme.systemColors.crimson
                        )
                    }
                }
            }
        }

        // Compact Telemetry HUD Strip (Tier, RP, Streak, Dignity)
        item {
            TelemetryHudStrip(profile = uiState.profile)
        }

        // Automatic Quest-Based Tier Progress Bar
        item {
            AutoTierProgressBar(profile = uiState.profile)
        }

        // Live Sarcastic System Roast Banner
        item {
            SystemRoastBanner(
                artKey = uiState.banner.artKey,
                moodTag = uiState.banner.moodTag,
                message = uiState.banner.message,
                onPoke = onPokeSystem
            )
        }

        // Escort Knight Sidekick ("Javier Mode")
        if (uiState.profile.javierMode) {
            item {
                JavierSidekickBanner(remark = javierRemark)
            }
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuestFilter.entries.forEach { filter ->
                    val selected = uiState.selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFilter(filter) },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = EstateTheme.systemColors.frameBorder,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("quest_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredQuests.isEmpty()) {
            item {
                EmptyQuestBoardCard(
                    filter = uiState.selectedFilter,
                    onForgeQuest = onOpenAddQuest
                )
            }
        } else {
            items(filteredQuests, key = { it.id }) { quest ->
                QuestCard(
                    quest = quest,
                    isOverdue = !quest.isCompleted && quest.dueAtMillis != null && quest.dueAtMillis < now,
                    onComplete = { onCompleteQuest(quest) },
                    onToggleBossSubtask = { idx -> onToggleBossSubtask(quest, idx) },
                    onSnooze = { onSnoozeQuest(quest) },
                    onAbandon = { onAbandonQuest(quest) },
                    onRoast = { onRoastQuest(quest) }
                )
            }
        }
    }
}

@Composable
private fun JavierSidekickBanner(remark: String) {
    val accent = EstateTheme.systemColors.cyanGlow
    SystemWindowCard(
        accentColor = accent,
        cornerRadius = 10.dp,
        contentPadding = 12.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "Sir Javier Escort Knight",
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SIR JAVIER • ESCORT KNIGHT",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = remark,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun TelemetryHudStrip(profile: HostProfileEntity) {
    val tier = profile.currentTier
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HudMetricChip(
            label = "TIER ${tier.tier}",
            sub = tier.rankCode,
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        HudMetricChip(
            label = "${profile.rp}",
            sub = "RP",
            accent = EstateTheme.systemColors.gold,
            modifier = Modifier.weight(1f)
        )
        HudMetricChip(
            label = "${profile.streakDays}d",
            sub = "STREAK",
            accent = if (profile.streakDays > 0) EstateTheme.systemColors.emerald else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        HudMetricChip(
            label = "${profile.dignity}%",
            sub = "DIGNITY",
            accent = if (profile.dignity < 40) EstateTheme.systemColors.crimson else EstateTheme.systemColors.cyanGlow,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AutoTierProgressBar(profile: HostProfileEntity) {
    val current = profile.currentTier
    val next = profile.nextTier
    val accent = if (next == null) EstateTheme.systemColors.gold else MaterialTheme.colorScheme.primary

    SystemWindowCard(
        accentColor = accent,
        cornerRadius = 10.dp,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AUTO-TIER • TIER ${current.tier} (${current.rankCode})",
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
            Text(
                text = if (next != null) {
                    "${profile.questsCleared} / ${next.minQuests} QUESTS"
                } else {
                    "${profile.questsCleared} QUESTS • MAX"
                },
                style = MaterialTheme.typography.labelMedium,
                color = EstateTheme.systemColors.gold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { profile.tierProgress },
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = if (next != null) {
                "Clear ${profile.questsRemainingForNextTier} more quest${if (profile.questsRemainingForNextTier == 1) "" else "s"} to auto-promote to Tier ${next.tier} (${next.rankCode}: ${next.title})"
            } else {
                "Maximum Tier unlocked! You have conquered the System's entire rank ladder."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HudMetricChip(
    label: String,
    sub: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    SystemWindowCard(
        modifier = modifier,
        accentColor = accent,
        cornerRadius = 10.dp,
        contentPadding = 10.dp
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SystemRoastBanner(
    artKey: String,
    moodTag: String,
    message: String,
    onPoke: () -> Unit
) {
    val accent = when (artKey) {
        SystemCommentaryEngine.ART_UNHINGED -> EstateTheme.systemColors.crimson
        SystemCommentaryEngine.ART_SMUG, SystemCommentaryEngine.ART_TIER_UP -> EstateTheme.systemColors.gold
        else -> MaterialTheme.colorScheme.primary
    }

    SystemWindowCard(
        accentColor = accent,
        contentPadding = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPoke)
            .testTag("system_roast_banner")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = SystemCommentaryEngine.imageUrlForKey(artKey),
                contentDescription = stringResource(R.string.cd_system_reaction),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .border(1.5.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SystemTagPill(text = "[ $moodTag ]", accent = accent)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_poke_system),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun EmptyQuestBoardCard(
    filter: QuestFilter,
    onForgeQuest: () -> Unit
) {
    val copy = when (filter) {
        QuestFilter.OVERDUE -> "Zero overdue quests? Suspiciously responsible. Don't let it go to your head."
        QuestFilter.DAILY -> "No Recurring Daily Quests yet. Add daily habits that auto-reset every midnight (or spawn Penalty Quests if missed!)."
        QuestFilter.BOSS -> "No Boss Raids active. Forge a Boss Raid with multiple phases and a live Boss HP bar!"
        QuestFilter.CLEARED -> "Zero cleared quests. Clear 2 quests to auto-promote to Tier 2!"
        else -> "Zero active quests. Either you've conquered the empire or you're refusing to write down your chores."
    }

    SystemWindowCard(
        accentColor = MaterialTheme.colorScheme.primary,
        contentPadding = 18.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = SystemCommentaryEngine.imageUrlForKey(SystemCommentaryEngine.ART_JUDGING),
                contentDescription = stringResource(R.string.cd_system_reaction),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        RoundedCornerShape(10.dp)
                    )
            )
            Text(
                text = "[ QUEST LOG EMPTY ]",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = copy,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onForgeQuest,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("empty_state_forge_quest_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_new_quest),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun QuestCard(
    quest: QuestEntity,
    isOverdue: Boolean,
    onComplete: () -> Unit,
    onToggleBossSubtask: (Int) -> Unit,
    onSnooze: () -> Unit,
    onAbandon: () -> Unit,
    onRoast: () -> Unit
) {
    val rank = quest.questRank
    val accent = when {
        quest.isCompleted -> EstateTheme.systemColors.emerald
        quest.isPenalty -> EstateTheme.systemColors.crimson
        quest.isBoss -> EstateTheme.systemColors.violet
        isOverdue -> EstateTheme.systemColors.crimson
        else -> rankAccentColor(rank)
    }

    val dueLabel = remember(quest.dueAtMillis) {
        quest.dueAtMillis?.let {
            SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(it))
        }
    }

    SystemWindowCard(
        accentColor = accent,
        contentPadding = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quest_card_${quest.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (quest.isPenalty) {
                    SystemTagPill(text = "PENALTY", accent = EstateTheme.systemColors.crimson)
                } else if (quest.isBoss) {
                    SystemTagPill(text = "BOSS RAID", accent = EstateTheme.systemColors.violet)
                } else {
                    SystemTagPill(text = rank.code, accent = rankAccentColor(rank))
                }
                if (quest.isDaily) {
                    SystemTagPill(text = "DAILY", accent = EstateTheme.systemColors.cyanGlow)
                }
                SystemTagPill(
                    text = "+${quest.rpReward} RP • ${quest.questStat.code}",
                    accent = EstateTheme.systemColors.gold
                )
                if (quest.escalationTier > 0 && !quest.isCompleted) {
                    SystemTagPill(
                        text = "S${quest.escalationTier}",
                        accent = tierAccentColor(quest.escalationTier)
                    )
                }
            }
            if (quest.isCompleted) {
                SystemTagPill(text = "CLEARED", accent = EstateTheme.systemColors.emerald)
            } else if (isOverdue) {
                SystemTagPill(text = "OVERDUE!", accent = EstateTheme.systemColors.crimson)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = quest.title,
            style = MaterialTheme.typography.titleMedium,
            color = if (quest.isCompleted) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            textDecoration = if (quest.isCompleted) TextDecoration.LineThrough else TextDecoration.None
        )

        if (quest.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = quest.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Boss Raid HP Bar & Interactive Phase Checklist
        if (quest.isBoss && quest.subtasks.isNotEmpty()) {
            val subtasks = quest.subtasks
            val hpPercent = (quest.bossHpFraction * 100).toInt()
            val remaining = subtasks.count { !it.done }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BOSS HP: $hpPercent%",
                    style = MaterialTheme.typography.labelMedium,
                    color = EstateTheme.systemColors.crimsonSoft
                )
                Text(
                    text = "$remaining / ${subtasks.size} PHASES LEFT",
                    style = MaterialTheme.typography.labelSmall,
                    color = EstateTheme.systemColors.violet
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { quest.bossHpFraction },
                color = EstateTheme.systemColors.crimson,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                subtasks.forEachIndexed { idx, subtask ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f))
                            .clickable(enabled = !quest.isCompleted) { onToggleBossSubtask(idx) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (subtask.done) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (subtask.done) EstateTheme.systemColors.emerald else EstateTheme.systemColors.violet,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = subtask.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (subtask.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (subtask.done) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                }
            }
        }

        if (quest.isDaily && !quest.isCompleted) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "DAILY QUEST: Resets every midnight — failure triggers a Penalty Quest!",
                style = MaterialTheme.typography.labelSmall,
                color = EstateTheme.systemColors.cyanGlow
            )
        }

        if (dueLabel != null || quest.snoozeCount > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (dueLabel != null) {
                    Text(
                        text = if (isOverdue) "DEADLINE BREACHED: $dueLabel" else "DUE: $dueLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOverdue) EstateTheme.systemColors.crimsonSoft else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (quest.snoozeCount > 0) {
                    Text(
                        text = "SNOOZED x${quest.snoozeCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EstateTheme.systemColors.gold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!quest.isCompleted) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onComplete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (quest.isPenalty) EstateTheme.systemColors.crimson else EstateTheme.systemColors.emerald,
                        contentColor = if (quest.isPenalty) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("complete_quest_${quest.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (quest.isPenalty) "Survive" else stringResource(R.string.action_clear_quest),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (!quest.isPenalty) {
                    OutlinedButton(
                        onClick = onSnooze,
                        border = BorderStroke(1.dp, EstateTheme.systemColors.gold.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = EstateTheme.systemColors.gold
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("snooze_quest_${quest.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Snooze,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_snooze_quest),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    IconButton(
                        onClick = onRoast,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("roast_quest_${quest.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = stringResource(R.string.action_test_roast),
                            tint = EstateTheme.systemColors.crimsonSoft
                        )
                    }

                    IconButton(
                        onClick = onAbandon,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("abandon_quest_${quest.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(R.string.action_abandon_quest),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onAbandon,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.action_abandon_quest),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQuestBottomSheet(
    onDismiss: () -> Unit,
    onCreateQuest: (
        title: String,
        notes: String,
        stat: QuestStat,
        dueInMinutes: Long?,
        notificationsEnabled: Boolean,
        isDaily: Boolean,
        isBoss: Boolean,
        bossSubtasks: List<String>
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedStat by remember { mutableStateOf(QuestStat.INT) }
    var selectedDueOption by remember { mutableStateOf<Pair<String, Long?>>("15 min" to 15L) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var isDaily by remember { mutableStateOf(false) }
    var isBoss by remember { mutableStateOf(false) }
    val bossPhases = remember { mutableStateListOf("", "", "") }

    val dueOptions: List<Pair<String, Long?>> = remember {
        listOf(
            "1m Demo" to 1L,
            "15 min" to 15L,
            "1 hour" to 60L,
            "3 hours" to 180L,
            "Tomorrow" to 1440L,
            "No Timer" to null
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "[ FORGE NEW QUEST ]",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Quest Objective") },
                placeholder = { Text("e.g. Finish math assignment before midnight") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = EstateTheme.systemColors.frameBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quest_title_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Excuses / Notes (Optional)") },
                placeholder = { Text("Details or stakes if you fail...") },
                maxLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = EstateTheme.systemColors.frameBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quest_notes_input")
            )

            // Quest Mode Toggles: Recurring Daily & Boss Raid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = isDaily,
                    onClick = { isDaily = !isDaily },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Daily Quest", style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("toggle_daily_quest")
                )
                FilterChip(
                    selected = isBoss,
                    onClick = { isBoss = !isBoss },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Boss Raid", style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EstateTheme.systemColors.violetContainer,
                        selectedLabelColor = EstateTheme.systemColors.violet
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("toggle_boss_quest")
                )
            }

            if (isBoss) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "BOSS PHASES (TAP TO DEAL HP DAMAGE)",
                        style = MaterialTheme.typography.labelMedium,
                        color = EstateTheme.systemColors.violet
                    )
                    bossPhases.forEachIndexed { idx, phase ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = phase,
                                onValueChange = { bossPhases[idx] = it },
                                label = { Text("Phase ${idx + 1}") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            if (bossPhases.size > 2) {
                                IconButton(onClick = { bossPhases.removeAt(idx) }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove phase",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (bossPhases.size < 6) {
                        OutlinedButton(
                            onClick = { bossPhases.add("") },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Boss Phase", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "STAT TRAINED (${selectedStat.label})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuestStat.entries.forEach { stat ->
                        FilterChip(
                            selected = selectedStat == stat,
                            onClick = { selectedStat = stat },
                            label = {
                                Text(
                                    text = stat.code,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "HARASSMENT TIMER",
                    style = MaterialTheme.typography.labelMedium,
                    color = EstateTheme.systemColors.gold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dueOptions.forEach { option ->
                        FilterChip(
                            selected = selectedDueOption.first == option.first,
                            onClick = { selectedDueOption = option },
                            label = {
                                Text(
                                    text = option.first,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Escalating Unhinged Alerts",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Starts sarcastic, escalates to feral if ignored",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onCreateQuest(
                            title,
                            notes,
                            selectedStat,
                            selectedDueOption.second,
                            notificationsEnabled,
                            isDaily,
                            isBoss,
                            bossPhases.toList()
                        )
                        onDismiss()
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_forge_quest_button")
            ) {
                Icon(
                    imageVector = if (isBoss) Icons.Default.LocalFireDepartment else Icons.Default.Bolt,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBoss) "SUMMON BOSS RAID" else "ACCEPT QUEST",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
