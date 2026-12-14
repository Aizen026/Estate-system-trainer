package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CustomMemeEntity
import com.example.data.MemeTrigger
import com.example.data.SystemCommentaryEngine
import com.example.ui.EstateUiState
import com.example.ui.components.MemeArtwork
import com.example.ui.components.SystemTagPill
import com.example.ui.components.SystemWindowCard
import com.example.ui.theme.EstateTheme

@Composable
fun MemeVaultScreen(
    uiState: EstateUiState,
    onPreviewMeme: (CustomMemeEntity) -> Unit,
    onDeleteMeme: (Long) -> Unit,
    onOpenAddMeme: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTrigger by remember { mutableStateOf<MemeTrigger?>(null) }

    val filteredMemes = remember(uiState.memes, selectedTrigger) {
        if (selectedTrigger == null) uiState.memes
        else uiState.memes.filter { it.memeTrigger == selectedTrigger }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.meme_vault_header),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "System reaction popups pull directly from this vault. Add your own screenshots or manhwa reaction panels anytime.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Trigger filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTrigger == null,
                    onClick = { selectedTrigger = null },
                    label = { Text("All (${uiState.memes.size})", style = MaterialTheme.typography.labelMedium) }
                )
                MemeTrigger.entries.forEach { trigger ->
                    FilterChip(
                        selected = selectedTrigger == trigger,
                        onClick = { selectedTrigger = trigger },
                        label = { Text(trigger.label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }

        if (filteredMemes.isEmpty()) {
            item {
                SystemWindowCard(
                    accentColor = EstateTheme.systemColors.gold,
                    contentPadding = 16.dp
                ) {
                    Text(
                        text = "No memes assigned to this trigger yet. Upload one and let the System weaponize it against you.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenAddMeme,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AddPhotoAlternate, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_add_meme))
                    }
                }
            }
        } else {
            items(filteredMemes, key = { it.id }) { meme ->
                MemeVaultCard(
                    meme = meme,
                    onClick = { onPreviewMeme(meme) },
                    onDelete = { onDeleteMeme(meme.id) }
                )
            }
        }
    }
}

@Composable
private fun MemeVaultCard(
    meme: CustomMemeEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = when (meme.memeTrigger) {
        MemeTrigger.CLEARED -> EstateTheme.systemColors.emerald
        MemeTrigger.UNHINGED, MemeTrigger.ABANDONED -> EstateTheme.systemColors.crimson
        MemeTrigger.PROCRASTINATING -> EstateTheme.systemColors.gold
        MemeTrigger.IDLE -> MaterialTheme.colorScheme.primary
    }

    SystemWindowCard(
        accentColor = accent,
        contentPadding = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("meme_card_${meme.id}")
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
                SystemTagPill(text = meme.memeTrigger.label.uppercase(), accent = accent)
                SystemTagPill(
                    text = if (meme.isBuiltIn) "BUILT-IN" else "CUSTOM",
                    accent = if (meme.isBuiltIn) MaterialTheme.colorScheme.primary else EstateTheme.systemColors.gold
                )
            }
            if (!meme.isBuiltIn) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_meme_${meme.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_meme),
                        tint = EstateTheme.systemColors.crimsonSoft
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
        ) {
            MemeArtwork(
                meme = meme,
                contentDescription = meme.caption,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = meme.caption,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (meme.subCaption.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = meme.subCaption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMemeBottomSheet(
    onDismiss: () -> Unit,
    onSaveMeme: (
        caption: String,
        subCaption: String,
        pickedUri: Uri?,
        fallbackArtKey: String,
        trigger: MemeTrigger
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var caption by remember { mutableStateOf("") }
    var subCaption by remember { mutableStateOf("") }
    var selectedTrigger by remember { mutableStateOf(MemeTrigger.PROCRASTINATING) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var fallbackArtKey by remember { mutableStateOf(SystemCommentaryEngine.ART_SMUG) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
        }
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
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "[ REGISTER CUSTOM MEME ]",
                style = MaterialTheme.typography.headlineSmall,
                color = EstateTheme.systemColors.gold
            )

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pick_meme_image_button")
            ) {
                Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (pickedUri == null) {
                        stringResource(R.string.action_pick_image)
                    } else {
                        "Change Selected Meme Image"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (pickedUri != null) {
                AsyncImage(
                    model = pickedUri,
                    contentDescription = "Selected meme preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, EstateTheme.systemColors.gold, RoundedCornerShape(10.dp))
                )
            } else {
                Text(
                    text = "OR AUTO-GENERATE VIA OPEN-SOURCE MEMEGEN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SystemCommentaryEngine.openSourceTemplates.forEach { (key, label) ->
                        FilterChip(
                            selected = fallbackArtKey == key,
                            onClick = { fallbackArtKey = key },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Bold Meme Caption") },
                placeholder = { Text("e.g. WATER IS GOOD. LLOYD IS WATER.") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("meme_caption_input")
            )

            OutlinedTextField(
                value = subCaption,
                onValueChange = { subCaption = it },
                label = { Text("System Roast Commentary (Optional)") },
                placeholder = { Text("Extra sarcastic roast displayed underneath...") },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("meme_subcaption_input")
            )

            Text(
                text = "TRIGGER EVENT",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MemeTrigger.entries.forEach { trigger ->
                    FilterChip(
                        selected = selectedTrigger == trigger,
                        onClick = { selectedTrigger = trigger },
                        label = { Text(trigger.label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            Button(
                onClick = {
                    if (caption.isNotBlank()) {
                        onSaveMeme(caption, subCaption, pickedUri, fallbackArtKey, selectedTrigger)
                        onDismiss()
                    }
                },
                enabled = caption.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_add_meme_button")
            ) {
                Text(
                    text = "SAVE TO SYSTEM VAULT",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
