package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.configureAppCheck
import com.example.model.GameScreen
import com.example.ui.components.HubNavigationBar
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.BossRushScreen
import com.example.ui.screens.CharacterLoungeScreen
import com.example.ui.screens.CharacterSelectScreen
import com.example.ui.screens.EndScreen
import com.example.ui.screens.StickerVaultScreen
import com.example.ui.theme.DoomShowdownTheme
import com.example.viewmodel.BattleViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            DoomShowdownTheme {
                DoomShowdownApp()
            }
        }
    }
}

@Composable
fun DoomShowdownApp(
    viewModel: BattleViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pause background synth music cleanly whenever the app leaves the foreground
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppPaused()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Hardware back returns cleanly from secondary screens to Character Select
    BackHandler(enabled = state.screen != GameScreen.CHARACTER_SELECT) {
        viewModel.returnToCharacterSelect()
    }

    val isHubScreen = state.screen == GameScreen.CHARACTER_SELECT ||
        state.screen == GameScreen.BOSS_RUSH ||
        state.screen == GameScreen.STICKER_VAULT ||
        state.screen == GameScreen.CHARACTER_LOUNGE

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isHubScreen) {
                HubNavigationBar(
                    currentScreen = state.screen,
                    onNavigate = viewModel::navigateToHub
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            AnimatedContent(
                targetState = state.screen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "screenTransition"
            ) { screen ->
                when (screen) {
                    GameScreen.CHARACTER_SELECT -> {
                        CharacterSelectScreen(
                            selectedHeroId = state.selectedHeroId,
                            selectedTier = state.selectedTier,
                            councilAssignments = state.councilAssignments,
                            councilSummary = state.councilSummary,
                            showCouncilDialog = state.showCouncilDialog,
                            councilFeedback = state.councilFeedback,
                            heroProgress = state.heroProgress,
                            totalGold = state.totalGold,
                            ownedWeapons = state.ownedWeapons,
                            equippedWeaponId = state.equippedWeaponId,
                            stashedInventory = state.stashedInventory,
                            showShopDialog = state.showShopDialog,
                            shopFeedback = state.shopFeedback,
                            sfxEnabled = state.sfxEnabled,
                            musicEnabled = state.musicEnabled,
                            onToggleSfx = viewModel::toggleSfx,
                            onToggleMusic = viewModel::toggleMusic,
                            onSelectTier = viewModel::selectBossTier,
                            onSelectHero = viewModel::selectHero,
                            onOpenCouncil = { viewModel.toggleCouncilDialog(true) },
                            onCloseCouncil = { viewModel.toggleCouncilDialog(false) },
                            onApplyCouncilPreset = viewModel::applyCouncilPreset,
                            onAssignVillain = viewModel::assignVillain,
                            onOpenShop = { viewModel.toggleShopDialog(true) },
                            onCloseShop = { viewModel.toggleShopDialog(false) },
                            onBuyWeapon = viewModel::buyWeapon,
                            onEquipWeapon = viewModel::equipWeapon,
                            onBuyTonic = viewModel::buyTonic,
                            onStartBattle = { viewModel.startBattle(state.selectedHeroId) }
                        )
                    }

                    GameScreen.BOSS_RUSH -> {
                        BossRushScreen(
                            state = state,
                            onToggleDailyMutator = viewModel::toggleDailyMutator,
                            onStartStandardWithMutator = { viewModel.startBattle(state.selectedHeroId) },
                            onStartBossRush = { viewModel.startBossRush(state.selectedHeroId) }
                        )
                    }

                    GameScreen.STICKER_VAULT -> {
                        StickerVaultScreen(
                            state = state,
                            onBuySticker = viewModel::buySticker,
                            onEquipSticker = viewModel::equipSticker,
                            onPreviewSticker = viewModel::previewSticker
                        )
                    }

                    GameScreen.CHARACTER_LOUNGE -> {
                        CharacterLoungeScreen(
                            state = state,
                            onSelectCharacter = viewModel::selectLoungeCharacter,
                            onSendMessage = viewModel::sendLoungeMessage,
                            onUseOfflineReply = viewModel::useOfflineLoungeReply,
                            onDismissError = viewModel::dismissLoungeError
                        )
                    }

                    GameScreen.BATTLE -> {
                        BattleScreen(
                            state = state,
                            onAttack = viewModel::onAttack,
                            onDefend = viewModel::onDefend,
                            onSpecial = viewModel::onSpecial,
                            onToggleItemPouch = viewModel::toggleItemPouch,
                            onUseItem = viewModel::useItem,
                            onOpenTaunt = { viewModel.toggleTauntDialog(true) },
                            onCloseTaunt = { viewModel.toggleTauntDialog(false) },
                            onSendTaunt = viewModel::sendTaunt,
                            onRoastLastTurn = viewModel::roastLastTurn,
                            onUseOfflineTaunt = viewModel::useOfflineTaunt,
                            onDismissTauntError = viewModel::dismissTauntError,
                            onFlexSticker = viewModel::triggerEquippedStickerInBattle,
                            onToggleSfx = viewModel::toggleSfx,
                            onToggleMusic = viewModel::toggleMusic,
                            onBackToSelect = viewModel::returnToCharacterSelect
                        )
                    }

                    GameScreen.VICTORY -> {
                        EndScreen(
                            isVictory = true,
                            state = state,
                            onPlayAgain = {
                                if (state.boss.isBossRush) {
                                    viewModel.startBossRush(state.selectedHeroId)
                                } else {
                                    viewModel.startBattle(state.selectedHeroId)
                                }
                            },
                            onSwitchHero = viewModel::returnToCharacterSelect,
                            onOpenShop = { viewModel.toggleShopDialog(true) },
                            onCloseShop = { viewModel.toggleShopDialog(false) },
                            onBuyWeapon = viewModel::buyWeapon,
                            onEquipWeapon = viewModel::equipWeapon,
                            onBuyTonic = viewModel::buyTonic,
                            onRefreshVerdict = viewModel::refreshEndVerdict,
                            onUseOfflineVerdict = viewModel::useOfflineVerdict,
                            onContinueRush = viewModel::continueBossRush
                        )
                    }

                    GameScreen.DEFEAT -> {
                        EndScreen(
                            isVictory = false,
                            state = state,
                            onPlayAgain = {
                                if (state.boss.isBossRush) {
                                    viewModel.startBossRush(state.selectedHeroId)
                                } else {
                                    viewModel.startBattle(state.selectedHeroId)
                                }
                            },
                            onSwitchHero = viewModel::returnToCharacterSelect,
                            onOpenShop = { viewModel.toggleShopDialog(true) },
                            onCloseShop = { viewModel.toggleShopDialog(false) },
                            onBuyWeapon = viewModel::buyWeapon,
                            onEquipWeapon = viewModel::equipWeapon,
                            onBuyTonic = viewModel::buyTonic,
                            onRefreshVerdict = viewModel::refreshEndVerdict,
                            onUseOfflineVerdict = viewModel::useOfflineVerdict
                        )
                    }
                }
            }
        }
    }
}
