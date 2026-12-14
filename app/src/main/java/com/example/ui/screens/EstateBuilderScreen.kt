package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EstateUpgrade
import com.example.data.SystemCommentaryEngine
import com.example.ui.EstateUiState
import com.example.ui.components.SystemTagPill
import com.example.ui.components.SystemWindowCard
import com.example.ui.theme.EstateTheme

@Composable
fun EstateBuilderScreen(
    uiState: EstateUiState,
    onBuildUpgrade: (EstateUpgrade) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val builtIds = profile.builtUpgradeIds
    val totalBonusRp = SystemCommentaryEngine.totalEstateBonusRp(builtIds)
    val totalUpgrades = SystemCommentaryEngine.estateUpgrades.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.estate_builder_header),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Invest your hoarded RP into ridiculous fiefdom infrastructure for permanent passive RP bonuses on every quest cleared.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Treasury & Passive Bonus Overview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SystemWindowCard(
                    accentColor = EstateTheme.systemColors.gold,
                    cornerRadius = 10.dp,
                    contentPadding = 12.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "${profile.rp} RP",
                        style = MaterialTheme.typography.titleMedium,
                        color = EstateTheme.systemColors.gold
                    )
                    Text(
                        text = "TREASURY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SystemWindowCard(
                    accentColor = EstateTheme.systemColors.emerald,
                    cornerRadius = 10.dp,
                    contentPadding = 12.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "+$totalBonusRp RP",
                        style = MaterialTheme.typography.titleMedium,
                        color = EstateTheme.systemColors.emerald
                    )
                    Text(
                        text = "PER QUEST",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SystemWindowCard(
                    accentColor = MaterialTheme.colorScheme.primary,
                    cornerRadius = 10.dp,
                    contentPadding = 12.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "${builtIds.size} / $totalUpgrades",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "BUILT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Debt Warning if in Debt Collector Mode
        if (profile.rpDebt > 0) {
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
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = EstateTheme.systemColors.crimson
                        )
                        Text(
                            text = "CONSTRUCTION FROZEN: Pay off your ${profile.rpDebt} RP Estate Debt by clearing quests before building new landmarks!",
                            style = MaterialTheme.typography.bodySmall,
                            color = EstateTheme.systemColors.crimsonSoft
                        )
                    }
                }
            }
        }

        // Live Holographic Estate Blueprint Canvas
        item {
            EstateBlueprintCanvasCard(builtIds = builtIds)
        }

        item {
            Text(
                text = "[ FIEFDOM CONSTRUCTION BLUEPRINTS ]",
                style = MaterialTheme.typography.titleSmall,
                color = EstateTheme.systemColors.gold
            )
        }

        items(SystemCommentaryEngine.estateUpgrades, key = { it.id }) { upgrade ->
            val isBuilt = upgrade.id in builtIds
            val canAfford = profile.rp >= upgrade.costRp && profile.rpDebt == 0
            EstateUpgradeCard(
                upgrade = upgrade,
                isBuilt = isBuilt,
                canAfford = canAfford,
                onBuild = { onBuildUpgrade(upgrade) }
            )
        }
    }
}

@Composable
private fun EstateBlueprintCanvasCard(builtIds: Set<String>) {
    val cyan = MaterialTheme.colorScheme.primary
    val gold = EstateTheme.systemColors.gold
    val emerald = EstateTheme.systemColors.emerald
    val muted = MaterialTheme.colorScheme.outline
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLowest

    SystemWindowCard(
        accentColor = cyan,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.HomeWork,
                    contentDescription = null,
                    tint = cyan,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "[ HOLOGRAPHIC FIEFDOM MAP ]",
                    style = MaterialTheme.typography.labelLarge,
                    color = cyan
                )
            }
            SystemTagPill(
                text = "ESTATE LV.${builtIds.size + 1}",
                accent = gold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, cyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
        ) {
            drawRect(color = surfaceBg)
            val w = size.width
            val h = size.height

            // Blueprint grid
            val step = w / 12f
            for (i in 1..11) {
                drawLine(cyan.copy(alpha = 0.12f), Offset(i * step, 0f), Offset(i * step, h), 1f)
            }
            for (j in 1..4) {
                drawLine(cyan.copy(alpha = 0.12f), Offset(0f, j * (h / 5f)), Offset(w, j * (h / 5f)), 1f)
            }

            // Ground horizon line
            val groundY = h * 0.80f
            drawLine(cyan.copy(alpha = 0.7f), Offset(0f, groundY), Offset(w, groundY), 2f)

            // 1. Heated Floors foundation (glowing strip)
            val hasFloors = "heated_floors" in builtIds
            drawRect(
                color = if (hasFloors) gold.copy(alpha = 0.4f) else muted.copy(alpha = 0.25f),
                topLeft = Offset(w * 0.08f, groundY),
                size = Size(w * 0.84f, 10f)
            )

            // 2. Aqueduct arches (left)
            val hasAqueduct = "overpriced_aqueduct" in builtIds
            val aqColor = if (hasAqueduct) cyan else muted.copy(alpha = 0.3f)
            drawLine(aqColor, Offset(w * 0.06f, h * 0.45f), Offset(w * 0.34f, h * 0.45f), 4f)
            for (p in 0..3) {
                val px = w * (0.08f + p * 0.08f)
                drawLine(aqColor, Offset(px, h * 0.45f), Offset(px, groundY), 3f)
            }

            // 3. Central Manor / Water Citadel
            val hasCitadel = "water_citadel" in builtIds
            val manorColor = if (hasCitadel) gold else cyan.copy(alpha = 0.75f)
            val manorTop = if (hasCitadel) h * 0.22f else h * 0.40f
            drawRect(
                color = manorColor.copy(alpha = 0.18f),
                topLeft = Offset(w * 0.38f, manorTop),
                size = Size(w * 0.24f, groundY - manorTop)
            )
            drawRect(
                color = manorColor,
                topLeft = Offset(w * 0.38f, manorTop),
                size = Size(w * 0.24f, groundY - manorTop),
                style = Stroke(width = 2.5f)
            )
            // Roof triangle
            val roofPath = Path().apply {
                moveTo(w * 0.35f, manorTop)
                lineTo(w * 0.50f, manorTop - h * 0.14f)
                lineTo(w * 0.65f, manorTop)
                close()
            }
            drawPath(roofPath, color = manorColor, style = Stroke(width = 2.5f))

            // 4. Toll Bridge (bottom right)
            val hasBridge = "toll_bridge" in builtIds
            val brColor = if (hasBridge) emerald else muted.copy(alpha = 0.3f)
            drawLine(brColor, Offset(w * 0.66f, groundY - 12f), Offset(w * 0.94f, groundY - 12f), 4f)
            drawLine(brColor, Offset(w * 0.72f, groundY - 34f), Offset(w * 0.72f, groundY), 3f)
            drawLine(brColor, Offset(w * 0.88f, groundY - 34f), Offset(w * 0.88f, groundY), 3f)

            // 5. Golden Shovel Monument (gleaming diamond spire)
            if ("golden_shovel_statue" in builtIds) {
                val sx = w * 0.80f
                val sy = h * 0.28f
                drawLine(gold, Offset(sx, sy), Offset(sx, groundY - 12f), 4f)
                drawCircle(color = gold, radius = 10f, center = Offset(sx, sy))
            }

            // 6. Shovel Armory / Knight Lounge / Concrete Mixer glowing nodes
            val bonusNodes = listOf(
                ("shovel_shed" in builtIds) to Offset(w * 0.20f, groundY - 18f),
                ("knight_lounge" in builtIds) to Offset(w * 0.50f, groundY - 22f),
                ("concrete_mixer" in builtIds) to Offset(w * 0.80f, groundY - 26f)
            )
            bonusNodes.forEach { (active, pt) ->
                drawCircle(
                    color = if (active) Color(0xFF34D399) else muted.copy(alpha = 0.25f),
                    radius = if (active) 7f else 4f,
                    center = pt
                )
            }
        }
    }
}

@Composable
private fun EstateUpgradeCard(
    upgrade: EstateUpgrade,
    isBuilt: Boolean,
    canAfford: Boolean,
    onBuild: () -> Unit
) {
    val accent = when {
        isBuilt -> EstateTheme.systemColors.emerald
        canAfford -> EstateTheme.systemColors.gold
        else -> MaterialTheme.colorScheme.primary
    }

    SystemWindowCard(
        accentColor = accent,
        contentPadding = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("estate_upgrade_${upgrade.id}")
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
                SystemTagPill(text = upgrade.categoryTag, accent = accent)
                SystemTagPill(
                    text = "+${upgrade.bonusRpPerQuest} RP / QUEST",
                    accent = EstateTheme.systemColors.emerald
                )
            }
            if (isBuilt) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Built",
                    tint = EstateTheme.systemColors.emerald,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = upgrade.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = upgrade.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            if (isBuilt) {
                SystemTagPill(text = "BUILT", accent = EstateTheme.systemColors.emerald)
            } else {
                Button(
                    onClick = onBuild,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EstateTheme.systemColors.gold,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("build_upgrade_${upgrade.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Construction,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${upgrade.costRp} RP",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
