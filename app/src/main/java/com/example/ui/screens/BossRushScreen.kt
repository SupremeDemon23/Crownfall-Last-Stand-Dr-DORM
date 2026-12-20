package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BattleMutator
import com.example.model.BossPhase
import com.example.model.DailyMutatorSchedule
import com.example.model.GameUiState
import com.example.model.ReactionMood
import com.example.ui.components.ChubbyDreadAvatar
import com.example.ui.components.ComicActionButton
import com.example.ui.components.ComicChip
import com.example.ui.components.ComicPanel
import com.example.ui.components.HalftoneComicBackground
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
import com.example.ui.theme.PanelElevated

@Composable
fun BossRushScreen(
    state: GameUiState,
    onToggleDailyMutator: (Boolean) -> Unit,
    onStartStandardWithMutator: () -> Unit,
    onStartBossRush: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = state.todayMutator
    val hero = state.selectedHero

    Box(modifier = modifier.fillMaxSize()) {
        HalftoneComicBackground(
            accentColor = today.accentColor,
            secondaryAccent = ActionCrimson,
            showSpeedLines = true
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 680.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MUTATORS & BOSS RUSH",
                        fontFamily = BangersFontFamily,
                        fontSize = 30.sp,
                        letterSpacing = 1.2.sp,
                        color = ActionGold
                    )
                    Text(
                        text = "Daily battle twists & endless streak multipliers.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                }
                Surface(
                    color = PanelElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, ActionGold)
                ) {
                    Text(
                        text = "🏆 BEST: W${state.rushBestStreak}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = ActionGold
                    )
                }
            }

            // Today's Daily Mutator Card
            ComicPanel(
                containerColor = Color(0xFF171B2E),
                borderColor = InkBlack,
                highlightBorderColor = today.accentColor,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                text = "TODAY'S TWIST",
                                backgroundColor = today.accentColor,
                                contentColor = InkBlack
                            )
                            ComicChip(
                                text = "x${"%.2f".format(today.rewardBonusMultiplier)} GOLD",
                                backgroundColor = ActionGold,
                                contentColor = InkBlack
                            )
                        }
                        Switch(
                            checked = state.todayMutatorEnabled,
                            onCheckedChange = onToggleDailyMutator,
                            modifier = Modifier.testTag("daily_mutator_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = InkBlack,
                                checkedTrackColor = today.accentColor,
                                uncheckedThumbColor = InkWhite,
                                uncheckedTrackColor = PanelDark
                            )
                        )
                    }

                    Text(
                        text = "${today.emoji} ${today.title.uppercase()}",
                        fontFamily = BangersFontFamily,
                        fontSize = 26.sp,
                        letterSpacing = 1.sp,
                        color = today.accentColor
                    )
                    Text(
                        text = today.description,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = InkWhite.copy(alpha = 0.92f)
                    )
                    ComicActionButton(
                        text = if (state.todayMutatorEnabled) {
                            "PLAY ${today.shortBadge} DUEL"
                        } else {
                            "ENABLE & PLAY TODAY'S TWIST"
                        },
                        emoji = today.emoji,
                        containerColor = today.accentColor,
                        contentColor = InkBlack,
                        height = 50.dp,
                        testTag = "play_daily_mutator_button",
                        onClick = {
                            if (!state.todayMutatorEnabled) onToggleDailyMutator(true)
                            onStartStandardWithMutator()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Endless Boss Rush Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF281224), Color(0xFF141828))
                        )
                    )
                    .border(3.dp, ActionCrimson, RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            ComicChip(
                                text = "ENDLESS GAUNTLET",
                                backgroundColor = ActionCrimson,
                                contentColor = InkWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "BOSS RUSH MODE",
                                fontFamily = BangersFontFamily,
                                fontSize = 30.sp,
                                letterSpacing = 1.2.sp,
                                color = InkWhite
                            )
                            Text(
                                text = "Fight escalating waves of Lord Dread with ${hero.name}! Recover +40% HP between wins while streak gold rises +0.25x every wave.",
                                fontFamily = InterFontFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                color = InkWhite.copy(alpha = 0.88f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        ChubbyDreadAvatar(
                            phase = BossPhase.PHASE_3,
                            mood = ReactionMood.LAUGH,
                            size = 86.dp
                        )
                    }

                    // Upcoming Wave Preview Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..4).forEach { wave ->
                            val mut = DailyMutatorSchedule.rushWaveMutator(wave)
                            val mult = DailyMutatorSchedule.rushStreakMultiplier(wave)
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = PanelDark,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.5.dp, mut.accentColor.copy(alpha = 0.8f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "W$wave",
                                        fontFamily = BangersFontFamily,
                                        fontSize = 15.sp,
                                        color = mut.accentColor
                                    )
                                    Text(
                                        text = mut.shortBadge,
                                        fontFamily = ChakraPetchFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = InkWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "x${"%.2f".format(mult)}",
                                        fontFamily = ChakraPetchFontFamily,
                                        fontSize = 9.sp,
                                        color = ActionGold
                                    )
                                }
                            }
                        }
                    }

                    ComicActionButton(
                        text = "START BOSS RUSH — ${hero.name.uppercase()}",
                        emoji = "🔥",
                        containerColor = ActionCrimson,
                        contentColor = InkWhite,
                        height = 54.dp,
                        pulseWhenReady = true,
                        testTag = "start_boss_rush_button",
                        onClick = onStartBossRush,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Full Mutator Lineup Reference
            Text(
                text = "ALL ROTATING MUTATORS",
                fontFamily = BangersFontFamily,
                fontSize = 20.sp,
                letterSpacing = 1.sp,
                color = DoomEmerald,
                modifier = Modifier.align(Alignment.Start)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BattleMutator.entries.filter { it != BattleMutator.NONE }.forEach { mut ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = PanelDark,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, mut.accentColor.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = mut.emoji, fontSize = 22.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mut.title,
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = mut.accentColor
                                )
                                Text(
                                    text = mut.description,
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.5.sp,
                                    color = InkMuted
                                )
                            }
                            ComicChip(
                                text = "x${"%.2f".format(mut.rewardBonusMultiplier)}",
                                backgroundColor = mut.accentColor,
                                contentColor = InkBlack
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
