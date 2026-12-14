package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CustomMemeEntity
import com.example.data.QuestActionOutcome
import com.example.data.QuestRank
import com.example.data.SystemCommentaryEngine
import com.example.ui.theme.EstateTheme

/**
 * Full-screen atmospheric obsidian canvas with subtle arcane system grid lines
 * and top radial cyan aura.
 */
@Composable
fun SystemBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bg = MaterialTheme.colorScheme.background
    val gridColor = EstateTheme.systemColors.gridLine
    val cyanGlow = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .drawBehind {
                // Subtle top holographic glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(cyanGlow, Color.Transparent),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width.coerceAtLeast(size.height) * 0.72f
                    )
                )
                // Subtle tactical blueprint grid
                val step = 36.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += step
                }
            }
    ) {
        content()
    }
}

/**
 * Signature Manhwa Holographic System Panel with glowing L-shaped corner brackets.
 */
@Composable
fun SystemWindowCard(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    cornerRadius: Dp = 12.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val surfaceColor = EstateTheme.systemColors.surfaceGlass
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        surfaceColor,
                        MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.45f),
                shape = shape
            )
            .drawBehind {
                val bracket = 12.dp.toPx()
                val stroke = 2.5.dp.toPx()
                val inset = 2.dp.toPx()

                // Top-left bracket
                drawLine(accentColor, Offset(inset, inset), Offset(inset + bracket, inset), stroke)
                drawLine(accentColor, Offset(inset, inset), Offset(inset, inset + bracket), stroke)
                // Top-right bracket
                drawLine(accentColor, Offset(size.width - inset, inset), Offset(size.width - inset - bracket, inset), stroke)
                drawLine(accentColor, Offset(size.width - inset, inset), Offset(size.width - inset, inset + bracket), stroke)
                // Bottom-left bracket
                drawLine(accentColor, Offset(inset, size.height - inset), Offset(inset + bracket, size.height - inset), stroke)
                drawLine(accentColor, Offset(inset, size.height - inset), Offset(inset, size.height - inset - bracket), stroke)
                // Bottom-right bracket
                drawLine(accentColor, Offset(size.width - inset, size.height - inset), Offset(size.width - inset - bracket, size.height - inset), stroke)
                drawLine(accentColor, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - bracket), stroke)
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun rankAccentColor(rank: QuestRank): Color = when (rank) {
    QuestRank.F -> MaterialTheme.colorScheme.onSurfaceVariant
    QuestRank.C -> MaterialTheme.colorScheme.primary
    QuestRank.A -> EstateTheme.systemColors.gold
    QuestRank.S -> EstateTheme.systemColors.violet
    QuestRank.PENALTY -> EstateTheme.systemColors.crimson
}

@Composable
fun tierAccentColor(tier: Int): Color = when (tier.coerceIn(1, 5)) {
    1 -> MaterialTheme.colorScheme.primary
    2 -> EstateTheme.systemColors.cyanGlow
    3 -> EstateTheme.systemColors.gold
    4 -> EstateTheme.systemColors.crimsonSoft
    else -> EstateTheme.systemColors.crimson
}

@Composable
fun SystemTagPill(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MemeArtwork(
    meme: CustomMemeEntity?,
    fallbackArtKey: String = SystemCommentaryEngine.ART_SMUG,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val modelUrl = meme?.imageUri?.takeIf { it.isNotBlank() }
        ?: SystemCommentaryEngine.imageUrlForKey(meme?.builtInDrawableKey ?: fallbackArtKey)

    AsyncImage(
        model = modelUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
    )
}

/**
 * Dramatic Manhwa System Popup Dialog shown on Quest Clear, Snooze, Abandon, or Meme Preview.
 */
@Composable
fun SystemReactionDialog(
    outcome: QuestActionOutcome,
    onDismiss: () -> Unit
) {
    val accent = if (outcome.isAlertTone) {
        EstateTheme.systemColors.crimson
    } else {
        EstateTheme.systemColors.gold
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SystemWindowCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            accentColor = accent,
            contentPadding = 18.dp
        ) {
            Text(
                text = outcome.header,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            ) {
                MemeArtwork(
                    meme = outcome.meme,
                    fallbackArtKey = if (outcome.isAlertTone) {
                        SystemCommentaryEngine.ART_UNHINGED
                    } else {
                        SystemCommentaryEngine.ART_SMUG
                    },
                    contentDescription = stringResource(R.string.cd_system_reaction),
                    modifier = Modifier.fillMaxSize()
                )
                if (outcome.meme != null && outcome.meme.caption.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                                    )
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = outcome.meme.caption,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                SystemTagPill(text = outcome.rewardTag, accent = accent)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = outcome.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = if (outcome.isAlertTone) {
                        MaterialTheme.colorScheme.onError
                    } else {
                        MaterialTheme.colorScheme.onSecondary
                    }
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("dismiss_reaction_dialog_button")
            ) {
                Text(
                    text = stringResource(R.string.action_dismiss),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
