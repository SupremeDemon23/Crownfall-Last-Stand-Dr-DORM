package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.EndVerdictState
import com.example.model.GameUiState
import com.example.model.ShopTonicOffer
import com.example.model.ShopWeaponId
import com.example.ui.components.ArmoryShopDialog
import com.example.ui.components.ChubbyDreadAvatar
import com.example.ui.components.ChubbyHeroAvatar
import com.example.ui.components.ComicActionButton
import com.example.ui.components.ComicChip
import com.example.ui.components.ComicPanel
import com.example.ui.components.HalftoneComicBackground
import com.example.ui.components.StarburstCallout
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionGold
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWhite
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PanelDark

@Composable
fun EndScreen(
    isVictory: Boolean,
    state: GameUiState,
    onPlayAgain: () -> Unit,
    onSwitchHero: () -> Unit,
    onOpenShop: () -> Unit,
    onCloseShop: () -> Unit,
    onBuyWeapon: (ShopWeaponId) -> Unit,
    onEquipWeapon: (ShopWeaponId?) -> Unit,
    onBuyTonic: (ShopTonicOffer) -> Unit,
    onRefreshVerdict: () -> Unit,
    onUseOfflineVerdict: () -> Unit,
    onContinueRush: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val hero = state.player?.hero ?: state.selectedHero
    val accent = if (isVictory) ActionGold else ActionCrimson
    val bgAccent = if (isVictory) DoomEmerald else state.boss.phase.accentColor

    Box(modifier = modifier.fillMaxSize()) {
        HalftoneComicBackground(
            accentColor = bgAccent,
            secondaryAccent = accent,
            showSpeedLines = true
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = accent,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(2.dp, InkBlack),
                modifier = Modifier.rotate(-3f)
            ) {
                Text(
                    text = if (isVictory) "VICTORY ISSUE" else "DEFEAT ISSUE",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = if (isVictory) InkBlack else InkWhite
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(if (isVictory) R.string.victory_title else R.string.defeat_title),
                    fontFamily = BangersFontFamily,
                    fontSize = 48.sp,
                    letterSpacing = 1.8.sp,
                    color = InkBlack,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.offset(x = 4.dp, y = 4.dp)
                )
                Text(
                    text = stringResource(if (isVictory) R.string.victory_title else R.string.defeat_title),
                    fontFamily = BangersFontFamily,
                    fontSize = 48.sp,
                    letterSpacing = 1.8.sp,
                    color = accent,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(contentAlignment = Alignment.Center) {
                StarburstCallout(
                    word = if (isVictory) "K.O.!" else "DREAD!",
                    color = if (isVictory) ActionGold else state.boss.phase.accentColor,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 46.dp, y = (-18).dp)
                )
                if (isVictory) {
                    ChubbyHeroAvatar(
                        hero = hero,
                        mood = state.playerMood,
                        size = 152.dp,
                        isDefending = false
                    )
                } else {
                    ChubbyDreadAvatar(
                        phase = state.boss.phase,
                        mood = state.bossMood,
                        shieldActive = state.boss.shield > 0,
                        hitFlash = false,
                        weakened = false,
                        size = 160.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isVictory) {
                    "${hero.name} shattered Lord Dread's Drakonian empire and restored peace to Earth!"
                } else {
                    "${hero.name} fought bravely, but Lord Dread crushed the resistance in ${state.boss.phase.arcLabel}."
                },
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = InkWhite.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // RPG Reward Banner (Rank, XP, Gold, Level-Up!)
            state.lastReward?.let { reward ->
                ComicPanel(
                    containerColor = if (reward.leveledUp) Color(0xFF1A2E20) else Color(0xFF161B2E),
                    highlightBorderColor = if (reward.leveledUp) DoomEmerald else ActionGold,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (reward.leveledUp) "🎉 LEVEL UP → LV.${reward.newLevel}!" else "BATTLE REWARDS",
                                fontFamily = BangersFontFamily,
                                fontSize = 18.sp,
                                letterSpacing = 1.sp,
                                color = if (reward.leveledUp) DoomEmerald else ActionGold
                            )
                            Text(
                                text = "+${reward.xpEarned} XP  •  +${reward.goldEarned} Gold",
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = InkWhite
                            )
                            if (reward.goldBreakdown.isNotBlank()) {
                                Text(
                                    text = reward.goldBreakdown,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp,
                                    color = InkMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = ActionGold,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(2.dp, InkBlack)
                        ) {
                            Text(
                                text = "RANK ${reward.rank}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                fontFamily = BangersFontFamily,
                                fontSize = 20.sp,
                                color = InkBlack
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Live Reversed-Insanity Post-Fight Verdict Card
            if (state.endVerdictState !is EndVerdictState.Idle) {
                VerdictCard(
                    verdictState = state.endVerdictState,
                    onRefreshVerdict = onRefreshVerdict,
                    onUseOfflineVerdict = onUseOfflineVerdict
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 2x2 Battle Summary Stats Panel
            ComicPanel(
                containerColor = PanelDark,
                highlightBorderColor = accent,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile("TURNS", state.stats.turnsTaken.toString(), ActionGold, Modifier.weight(1f))
                        StatTile("DMG DEALT", state.stats.totalDamageDealt.toString(), ActionCrimson, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile("BLOCKED", state.stats.totalDamageBlocked.toString(), ActionCobalt, Modifier.weight(1f))
                        StatTile("ARC", "${state.stats.highestPhaseReached} / 3", DoomEmerald, Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isVictory && state.boss.isBossRush) {
                    ComicActionButton(
                        text = "CONTINUE RUSH — WAVE ${state.boss.rushWave + 1}",
                        emoji = "🔥",
                        containerColor = ActionCrimson,
                        contentColor = InkWhite,
                        height = 60.dp,
                        pulseWhenReady = true,
                        testTag = "continue_rush_button",
                        onClick = onContinueRush,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                ComicActionButton(
                    text = if (state.boss.isBossRush && !isVictory) "RETRY RUSH (WAVE 1)" else stringResource(R.string.play_again),
                    emoji = "🔁",
                    containerColor = accent,
                    contentColor = if (isVictory) InkBlack else InkWhite,
                    height = if (isVictory && state.boss.isBossRush) 54.dp else 60.dp,
                    pulseWhenReady = !(isVictory && state.boss.isBossRush),
                    testTag = "play_again_button",
                    onClick = onPlayAgain,
                    modifier = Modifier.fillMaxWidth()
                )
                ComicActionButton(
                    text = "ARMORY SHOP • 🪙 ${state.totalGold}",
                    emoji = "🛒",
                    containerColor = Color(0xFF1F2B1E),
                    contentColor = ActionGold,
                    height = 54.dp,
                    testTag = "end_open_shop_button",
                    onClick = onOpenShop,
                    modifier = Modifier.fillMaxWidth()
                )
                ComicActionButton(
                    text = stringResource(R.string.switch_hero),
                    emoji = "🦸",
                    containerColor = Color(0xFF232944),
                    contentColor = InkWhite,
                    height = 54.dp,
                    testTag = "switch_hero_button",
                    onClick = onSwitchHero,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (state.showShopDialog) {
            ArmoryShopDialog(
                totalGold = state.totalGold,
                ownedWeapons = state.ownedWeapons,
                equippedWeaponId = state.equippedWeaponId,
                stashedInventory = state.stashedInventory,
                shopFeedback = state.shopFeedback,
                onBuyWeapon = onBuyWeapon,
                onEquipWeapon = onEquipWeapon,
                onBuyTonic = onBuyTonic,
                onDismiss = onCloseShop
            )
        }
    }
}

@Composable
private fun VerdictCard(
    verdictState: EndVerdictState,
    onRefreshVerdict: () -> Unit,
    onUseOfflineVerdict: () -> Unit
) {
    val isStreaming = verdictState is EndVerdictState.Streaming
    val accent = when (verdictState) {
        is EndVerdictState.Error -> ActionCrimson
        else -> DoomEmerald
    }
    ComicPanel(
        containerColor = Color(0xFF151224),
        highlightBorderColor = accent,
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("end_verdict_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    ComicChip(
                        text = "REVERSED INSANITY",
                        backgroundColor = accent,
                        contentColor = InkBlack
                    )
                    Text(
                        text = "LORD DREAD'S VERDICT",
                        fontFamily = BangersFontFamily,
                        fontSize = 15.sp,
                        letterSpacing = 0.8.sp,
                        color = InkWhite
                    )
                }
            }

            when (verdictState) {
                is EndVerdictState.Streaming -> {
                    if (verdictState.partialText.isBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = DoomEmerald,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Lord Dread is judging your performance...",
                                fontFamily = InterFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 12.5.sp,
                                color = InkMuted
                            )
                        }
                    } else {
                        Text(
                            text = verdictState.partialText,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            color = InkWhite
                        )
                    }
                }

                is EndVerdictState.Success -> {
                    Text(
                        text = verdictState.quote,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = InkWhite
                    )
                }

                is EndVerdictState.Error -> {
                    Text(
                        text = verdictState.message,
                        fontFamily = InterFontFamily,
                        fontSize = 12.5.sp,
                        color = ActionCrimson
                    )
                }

                EndVerdictState.Idle -> Unit
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ComicActionButton(
                    text = if (isStreaming) "BREWING..." else "NEW ROAST",
                    emoji = "🔄",
                    containerColor = Color(0xFF281D3A),
                    contentColor = ActionGold,
                    height = 48.dp,
                    enabled = !isStreaming,
                    testTag = "refresh_verdict_button",
                    onClick = onRefreshVerdict,
                    modifier = Modifier.weight(1f)
                )
                ComicActionButton(
                    text = "OFFLINE",
                    emoji = "⚡",
                    containerColor = Color(0xFF192836),
                    contentColor = DoomEmerald,
                    height = 48.dp,
                    testTag = "offline_verdict_button",
                    onClick = onUseOfflineVerdict,
                    modifier = Modifier.weight(0.75f)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0xFF101320),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(2.dp, InkBlack)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = BangersFontFamily,
                fontSize = 28.sp,
                letterSpacing = 1.sp,
                color = color
            )
            Text(
                text = label,
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = InkMuted
            )
        }
    }
}
