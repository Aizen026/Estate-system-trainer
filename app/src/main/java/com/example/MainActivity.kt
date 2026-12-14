package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.EstateDatabase
import com.example.data.EstateRepository
import com.example.ui.EstateViewModel
import com.example.ui.components.SystemBackdrop
import com.example.ui.components.SystemReactionDialog
import com.example.ui.screens.AddMemeBottomSheet
import com.example.ui.screens.AddQuestBottomSheet
import com.example.ui.screens.AlertsCenterScreen
import com.example.ui.screens.EstateBuilderScreen
import com.example.ui.screens.MemeVaultScreen
import com.example.ui.screens.QuestBoardScreen
import com.example.ui.screens.StatusWindowScreen
import com.example.ui.theme.EstateSystemTheme
import com.example.ui.theme.EstateTheme
import kotlinx.coroutines.launch

private enum class EstateDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    QUESTS(
        route = "quests",
        labelRes = R.string.nav_quests,
        selectedIcon = Icons.AutoMirrored.Filled.FormatListBulleted,
        unselectedIcon = Icons.AutoMirrored.Filled.FormatListBulleted
    ),
    STATUS(
        route = "status",
        labelRes = R.string.nav_status,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    ),
    ESTATE(
        route = "estate",
        labelRes = R.string.nav_estate,
        selectedIcon = Icons.Filled.AccountBalance,
        unselectedIcon = Icons.Outlined.AccountBalance
    ),
    ALERTS(
        route = "alerts",
        labelRes = R.string.nav_alerts,
        selectedIcon = Icons.Filled.NotificationsActive,
        unselectedIcon = Icons.Outlined.Notifications
    ),
    MEMES(
        route = "memes",
        labelRes = R.string.nav_memes,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = EstateRepository(
            context = applicationContext,
            dao = EstateDatabase.getInstance(applicationContext).estateDao()
        )

        setContent {
            EstateSystemTheme {
                val viewModel: EstateViewModel = viewModel(
                    factory = EstateViewModel.provideFactory(repository)
                )
                EstateSystemApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun EstateSystemApp(viewModel: EstateViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by rememberSaveable { mutableStateOf(EstateDestination.QUESTS) }
    var showAddQuestSheet by rememberSaveable { mutableStateOf(false) }
    var showAddMemeSheet by rememberSaveable { mutableStateOf(false) }

    // Support system back gesture returning from secondary tabs to Quest Board
    BackHandler(enabled = currentTab != EstateDestination.QUESTS) {
        currentTab = EstateDestination.QUESTS
    }

    val shakeOffset = remember { Animatable(0f) }
    val glitchFlashAlpha = remember { Animatable(0f) }

    LaunchedEffect(uiState.glitchNonce) {
        if (uiState.glitchNonce > 0) {
            launch {
                glitchFlashAlpha.snapTo(0.38f)
                glitchFlashAlpha.animateTo(0.12f, animationSpec = tween(70))
                glitchFlashAlpha.animateTo(0.30f, animationSpec = tween(60))
                glitchFlashAlpha.animateTo(0f, animationSpec = tween(260))
            }
            val pattern = listOf(22f, -22f, 16f, -16f, 10f, -10f, 5f, -5f, 0f)
            pattern.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(32))
            }
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    SystemBackdrop {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = shakeOffset.value }
        ) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            tonalElevation = 0.dp
                        ) {
                            EstateDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    when (currentTab) {
                        EstateDestination.QUESTS -> {
                            ExtendedFloatingActionButton(
                                onClick = { showAddQuestSheet = true },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = stringResource(R.string.cd_add_quest)
                                    )
                                },
                                text = {
                                    Text(
                                        text = stringResource(R.string.action_new_quest),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("fab_forge_quest")
                            )
                        }
                        EstateDestination.MEMES -> {
                            ExtendedFloatingActionButton(
                                onClick = { showAddMemeSheet = true },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = stringResource(R.string.action_add_meme)
                                    )
                                },
                                text = {
                                    Text(
                                        text = stringResource(R.string.action_add_meme),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                containerColor = EstateTheme.systemColors.gold,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.testTag("fab_add_meme")
                            )
                        }
                        else -> Unit
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            EstateDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("rail_${dest.route}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)

                        when (currentTab) {
                            EstateDestination.QUESTS -> QuestBoardScreen(
                                uiState = uiState,
                                onSelectFilter = viewModel::selectFilter,
                                onPokeSystem = viewModel::pokeSystem,
                                onOpenAddQuest = { showAddQuestSheet = true },
                                onCompleteQuest = viewModel::completeQuest,
                                onSnoozeQuest = viewModel::snoozeQuest,
                                onAbandonQuest = viewModel::abandonQuest,
                                onRoastQuest = viewModel::triggerQuestRoastAlert,
                                onToggleBossSubtask = viewModel::toggleBossSubtask,
                                modifier = contentModifier
                            )

                            EstateDestination.STATUS -> StatusWindowScreen(
                                uiState = uiState,
                                onUpdateHostName = viewModel::updateHostName,
                                onUpdateHostNickname = viewModel::updateHostNickname,
                                onEquipOrBuyTitle = viewModel::equipOrBuyTitle,
                                onBribeSystem = viewModel::bribeSystem,
                                modifier = contentModifier
                            )

                            EstateDestination.ESTATE -> EstateBuilderScreen(
                                uiState = uiState,
                                onBuildUpgrade = viewModel::buildEstateUpgrade,
                                modifier = contentModifier
                            )

                            EstateDestination.ALERTS -> AlertsCenterScreen(
                                uiState = uiState,
                                onFireEscalationTest = viewModel::fireGlobalEscalationTest,
                                onResetTier = viewModel::resetEscalationTier,
                                onUpdateSettings = viewModel::updateNotificationSettings,
                                onClearLogs = viewModel::clearRoastLogs,
                                onToggleJavierMode = viewModel::toggleJavierMode,
                                onToggleSoundEffects = viewModel::toggleSoundEffects,
                                onTriggerPenalty = viewModel::triggerEmergencyPenalty,
                                onSimulateDebt = viewModel::simulateDebtHit,
                                onTestGlitch = viewModel::triggerGlitchMeltdownTest,
                                modifier = contentModifier
                            )

                            EstateDestination.MEMES -> MemeVaultScreen(
                                uiState = uiState,
                                onPreviewMeme = viewModel::previewMeme,
                                onDeleteMeme = viewModel::deleteCustomMeme,
                                onOpenAddMeme = { showAddMemeSheet = true },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }

            if (glitchFlashAlpha.value > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(EstateTheme.systemColors.crimson.copy(alpha = glitchFlashAlpha.value))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .offset(y = 140.dp)
                            .background(EstateTheme.systemColors.cyanGlow.copy(alpha = glitchFlashAlpha.value * 1.4f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .offset(y = 320.dp)
                            .background(EstateTheme.systemColors.crimsonSoft.copy(alpha = glitchFlashAlpha.value * 1.6f))
                    )
                }
            }
        }
    }

    if (showAddQuestSheet) {
        AddQuestBottomSheet(
            onDismiss = { showAddQuestSheet = false },
            onCreateQuest = { title, notes, stat, dueInMinutes, notificationsEnabled, isDaily, isBoss, bossSubtasks ->
                viewModel.addQuest(
                    title = title,
                    notes = notes,
                    stat = stat,
                    dueInMinutes = dueInMinutes,
                    notificationsEnabled = notificationsEnabled,
                    isDaily = isDaily,
                    isBoss = isBoss,
                    bossSubtasks = bossSubtasks
                )
            }
        )
    }

    if (showAddMemeSheet) {
        AddMemeBottomSheet(
            onDismiss = { showAddMemeSheet = false },
            onSaveMeme = { caption, subCaption, pickedUri, fallbackArtKey, trigger ->
                viewModel.addCustomMeme(
                    context = context,
                    caption = caption,
                    subCaption = subCaption,
                    pickedUri = pickedUri,
                    fallbackArtKey = fallbackArtKey,
                    trigger = trigger
                )
            }
        )
    }

    val activePopup = uiState.activePopup
    if (activePopup != null) {
        SystemReactionDialog(
            outcome = activePopup,
            onDismiss = viewModel::dismissPopup
        )
    }
}
