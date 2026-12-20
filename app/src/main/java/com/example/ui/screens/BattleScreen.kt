package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BattleLogEntry
import com.example.model.BossIntent
import com.example.model.BossPhase
import com.example.model.GameUiState
import com.example.model.LogTone
import com.example.model.PopupTarget
import com.example.model.ProjectileSide
import com.example.model.RpgItem
import com.example.ui.components.ChubbyDreadAvatar
import com.example.ui.components.ChubbyHeroAvatar
import com.example.ui.components.ComicActionButton
import com.example.ui.components.ComicChip
import com.example.ui.components.ComicHpBar
import com.example.ui.components.ComicPanel
import com.example.ui.components.HalftoneComicBackground
import com.example.ui.components.StarburstCallout
import com.example.ui.components.TauntChatDialog
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionGold
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.DoomShieldCyan
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWhite
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PanelDark
import com.example.ui.theme.PanelElevated
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun BattleScreen(
    state: GameUiState,
    onAttack: () -> Unit,
    onDefend: () -> Unit,
    onSpecial: () -> Unit,
    onToggleItemPouch: () -> Unit,
    onUseItem: (RpgItem) -> Unit,
    onOpenTaunt: () -> Unit,
    onCloseTaunt: () -> Unit,
    onSendTaunt: (String) -> Unit,
    onRoastLastTurn: () -> Unit,
    onUseOfflineTaunt: () -> Unit,
    onDismissTauntError: () -> Unit,
    onFlexSticker: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleMusic: () -> Unit,
    onBackToSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val player = state.player ?: return
    val boss = state.boss

    // Screen shake Animatable driven by hit counter
    val shakeX = remember { Animatable(0f) }
    val shakeY = remember { Animatable(0f) }
    val shakeRot = remember { Animatable(0f) }

    LaunchedEffect(state.shakeCounter) {
        if (state.shakeCounter > 0) {
            val power = (state.shakeIntensity * 14f).coerceIn(8f, 34f)
            val steps = 7
            for (i in 0 until steps) {
                val decay = 1f - (i.toFloat() / steps)
                val tx = (Random.nextFloat() * 2f - 1f) * power * decay
                val ty = (Random.nextFloat() * 2f - 1f) * power * 0.65f * decay
                val tr = (Random.nextFloat() * 2f - 1f) * 1.4f * state.shakeIntensity * decay
                shakeX.snapTo(tx)
                shakeY.snapTo(ty)
                shakeRot.snapTo(tr)
                kotlinx.coroutines.delay(34)
            }
            shakeX.animateTo(0f, tween(60))
            shakeY.animateTo(0f, tween(60))
            shakeRot.animateTo(0f, tween(60))
        }
    }

    val playerLunge by animateDpAsState(
        targetValue = if (player.isLunging) 32.dp else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "playerLunge"
    )
    val bossLunge by animateDpAsState(
        targetValue = if (boss.isLunging) (-32).dp else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "bossLunge"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = shakeX.value
                translationY = shakeY.value
                rotationZ = shakeRot.value
            }
    ) {
        HalftoneComicBackground(
            accentColor = boss.phase.accentColor,
            secondaryAccent = player.hero.primaryColor,
            showSpeedLines = true
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
                .padding(horizontal = 14.dp)
        ) {
            // Top Arena HUD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = PanelElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, InkBlack)
                ) {
                    IconButton(
                        onClick = onBackToSelect,
                        modifier = Modifier.testTag("back_to_heroes_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.change_hero),
                            tint = InkWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ComicChip(
                        text = if (boss.isBossRush) "W${boss.rushWave}" else "T${state.stats.turnsTaken + 1}",
                        backgroundColor = if (boss.isBossRush) ActionCrimson else ActionGold,
                        contentColor = if (boss.isBossRush) InkWhite else InkBlack
                    )
                    if (boss.activeMutator != com.example.model.BattleMutator.NONE) {
                        ComicChip(
                            text = boss.activeMutator.shortBadge,
                            backgroundColor = boss.activeMutator.accentColor,
                            contentColor = InkBlack
                        )
                    } else {
                        ComicChip(
                            text = "${boss.phase.arcLabel} • ${boss.phase.location.uppercase()}",
                            backgroundColor = boss.phase.accentColor,
                            contentColor = InkBlack
                        )
                    }
                    IconButton(
                        onClick = onToggleSfx,
                        modifier = Modifier.testTag("battle_sfx_toggle")
                    ) {
                        Icon(
                            imageVector = if (state.sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (state.sfxEnabled) "Mute SFX" else "Enable SFX",
                            tint = if (state.sfxEnabled) ActionGold else InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier.testTag("battle_music_toggle")
                    ) {
                        Icon(
                            imageVector = if (state.musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                            contentDescription = if (state.musicEnabled) "Mute Music" else "Enable Music",
                            tint = if (state.musicEnabled) DoomEmerald else InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dual HP Bar Comic Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComicPanel(
                    containerColor = Color(0xFF15192B),
                    shadowOffset = 3.dp,
                    borderWidth = 2.dp,
                    contentPadding = PaddingValues(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ComicHpBar(
                        label = "${player.hero.name} LV.${player.level}",
                        hp = player.hp,
                        maxHp = player.maxHp,
                        accentColor = player.hero.primaryColor,
                        barHeight = 16.dp
                    )
                }
                ComicPanel(
                    containerColor = Color(0xFF141E22),
                    shadowOffset = 3.dp,
                    borderWidth = 2.dp,
                    highlightBorderColor = boss.phase.accentColor,
                    contentPadding = PaddingValues(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ComicHpBar(
                        label = "Lord Dread",
                        hp = boss.hp,
                        maxHp = boss.maxHp,
                        shield = boss.shield,
                        maxShield = boss.maxShield,
                        phaseMarkers = true,
                        accentColor = boss.phase.accentColor,
                        barHeight = 16.dp
                    )
                }
            }

            if (boss.heroAllies.isNotEmpty() || boss.dreadAllies.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        boss.heroAllies.forEach { ally ->
                            ComicChip(
                                text = "${ally.emoji} ${ally.name}",
                                backgroundColor = DoomEmerald.copy(alpha = 0.24f),
                                contentColor = DoomEmerald
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        boss.dreadAllies.forEach { villain ->
                            ComicChip(
                                text = "${villain.emoji} ${villain.name}",
                                backgroundColor = ActionCrimson.copy(alpha = 0.24f),
                                contentColor = villain.accentColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Battlefield Panel: Player on LEFT, Lord Dread on RIGHT
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(226.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF121628),
                                Color(0xFF0A0F1A),
                                boss.phase.accentColor.copy(alpha = 0.14f)
                            )
                        )
                    )
                    .border(3.dp, InkBlack, RoundedCornerShape(14.dp))
            ) {
                // Perspective comic arena floor
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1A2136), Color(0xFF0E1220))
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.08f))
                )

                // Doom Arc & title plate top right
                Surface(
                    color = InkBlack.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.5.dp, boss.phase.accentColor),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${boss.phase.arcLabel}: ${boss.phase.title}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.6.sp,
                        color = boss.phase.accentColor
                    )
                }

                // Active Turn Indicator top left
                Surface(
                    color = if (state.isPlayerTurn) ActionGold else ActionCrimson,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.5.dp, InkBlack),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (state.isPlayerTurn) "YOUR TURN" else "DREAD'S TURN",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.6.sp,
                        color = if (state.isPlayerTurn) InkBlack else InkWhite
                    )
                }

                // Characters Face-Off Row
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // PLAYER (LEFT)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.offset(x = playerLunge)
                    ) {
                        // Active status tags
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (player.isDefending || player.hasGuardBuff) {
                                ComicChip("GUARD", ActionCobalt, InkWhite)
                            }
                            if (player.dodgeBuffActive) {
                                ComicChip("DODGE", ActionGold, InkBlack)
                            }
                            if (player.attackBuffTurns > 0) {
                                ComicChip("ATK+ (${player.attackBuffTurns}T)", ActionCrimson, InkWhite)
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        ChubbyHeroAvatar(
                            hero = player.hero,
                            mood = state.playerMood,
                            size = 116.dp,
                            isDefending = player.isDefending || player.hasGuardBuff,
                            dodgeReady = player.dodgeBuffActive,
                            hitFlash = player.hitFlash
                        )
                    }

                    // Center VS badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .rotate(-6f)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0E1220))
                            .border(2.5.dp, ActionGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "VS",
                            fontFamily = BangersFontFamily,
                            fontSize = 20.sp,
                            color = ActionGold
                        )
                    }

                    // LORD DREAD (RIGHT)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.offset(x = bossLunge)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val intentColor = when (boss.nextIntent) {
                                BossIntent.HEAVY -> ActionCrimson
                                BossIntent.BARRIER -> DoomShieldCyan
                                BossIntent.DRAIN -> Color(0xFFC47BFF)
                                BossIntent.STRIKE -> ActionGold
                            }
                            ComicChip(
                                text = "${boss.nextIntent.emoji} ${boss.nextIntent.label}",
                                backgroundColor = intentColor,
                                contentColor = if (boss.nextIntent == BossIntent.HEAVY) InkWhite else InkBlack
                            )
                            if (boss.weakenedTurns > 0) {
                                ComicChip("WEAK", Color(0xFFFF80AB), InkBlack)
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        ChubbyDreadAvatar(
                            phase = boss.phase,
                            mood = state.bossMood,
                            shieldActive = boss.shield > 0,
                            hitFlash = boss.hitFlash,
                            weakened = boss.weakenedTurns > 0,
                            size = 122.dp
                        )
                    }
                }

                // Energy beam projectile flash across battlefield
                if (state.projectileSide != ProjectileSide.NONE) {
                    val beamBrush = if (state.projectileSide == ProjectileSide.PLAYER_TO_BOSS) {
                        Brush.horizontalGradient(listOf(Color.Transparent, state.projectileColor, Color.White))
                    } else {
                        Brush.horizontalGradient(listOf(Color.White, state.projectileColor, Color.Transparent))
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = 14.dp)
                            .fillMaxWidth(0.62f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(beamBrush)
                    )
                }

                // Comic starburst hit word (POW!, ZAP!, SMASH!, DOOM!)
                state.activeBurst?.let { burst ->
                    val burstAlign = if (burst.target == PopupTarget.BOSS) Alignment.CenterEnd else Alignment.CenterStart
                    val xOff = if (burst.target == PopupTarget.BOSS) (-26).dp else 26.dp
                    StarburstCallout(
                        word = burst.word,
                        color = burst.color,
                        modifier = Modifier
                            .align(burstAlign)
                            .offset(x = xOff, y = (-26).dp)
                    )
                }

                // Floating Damage / Status Popup
                state.activePopup?.let { popup ->
                    val popAlign = if (popup.target == PopupTarget.BOSS) Alignment.TopEnd else Alignment.TopStart
                    val popX = if (popup.target == PopupTarget.BOSS) (-22).dp else 22.dp
                    val floatY by animateFloatAsState(
                        targetValue = -14f,
                        animationSpec = tween(550, easing = FastOutSlowInEasing),
                        label = "popupFloat"
                    )
                    Surface(
                        color = InkBlack.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(2.dp, popup.color),
                        modifier = Modifier
                            .align(popAlign)
                            .padding(top = 42.dp)
                            .offset { IntOffset(popX.roundToPx(), floatY.roundToInt()) }
                    ) {
                        Text(
                            text = popup.text,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontFamily = BangersFontFamily,
                            fontSize = 24.sp,
                            letterSpacing = 1.sp,
                            color = popup.color
                        )
                    }
                }

                // Dramatic Phase Transition Banner (66% and 33% HP)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.phaseBanner != null,
                    enter = scaleIn(spring(stiffness = 380f)) + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    state.phaseBanner?.let { phase ->
                        Surface(
                            color = InkBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(3.dp, phase.accentColor),
                            modifier = Modifier
                                .rotate(-2f)
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${phase.arcLabel}: ${phase.location.uppercase()}",
                                    fontFamily = BangersFontFamily,
                                    fontSize = 28.sp,
                                    letterSpacing = 1.4.sp,
                                    color = phase.accentColor,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = phase.arcStory,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    color = InkWhite,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Live hero banger speech bubble strip (appears after hero attacks/specials/defends)
            state.playerBanger?.let { heroLine ->
                Surface(
                    color = Color(0xFF1A223A),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, player.hero.accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .testTag("hero_banger_bubble")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${player.hero.name.uppercase()}:",
                            fontFamily = BangersFontFamily,
                            fontSize = 13.5.sp,
                            letterSpacing = 0.8.sp,
                            color = player.hero.accentColor
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = heroLine,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            lineHeight = 14.sp,
                            color = InkWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Interactive comic villain speech bubble strip + live Taunt Chat trigger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFFF6F7FB),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, InkBlack),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable(onClick = onOpenTaunt)
                        .testTag("boss_dialogue_bubble")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DREAD:",
                            fontFamily = BangersFontFamily,
                            fontSize = 14.sp,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFF0A4D3C)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = state.bossDialogue ?: "\"Step forward and speak, challenger...\"",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            lineHeight = 14.sp,
                            color = InkBlack,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = state.equippedSticker.accentColor,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, InkBlack),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(enabled = !state.isAnimating, onClick = onFlexSticker)
                        .testTag("battle_sticker_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = state.equippedSticker.emoji, fontSize = 18.sp)
                    }
                }

                Surface(
                    color = ActionGold,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, InkBlack),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onOpenTaunt)
                        .testTag("taunt_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "💬", fontSize = 14.sp)
                        Text(
                            text = stringResource(R.string.taunt_button),
                            fontFamily = BangersFontFamily,
                            fontSize = 15.sp,
                            letterSpacing = 0.8.sp,
                            color = InkBlack
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Battle Log Panel
            ComicPanel(
                containerColor = PanelDark,
                shadowOffset = 3.dp,
                contentPadding = PaddingValues(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.battle_log_title),
                            fontFamily = BangersFontFamily,
                            fontSize = 18.sp,
                            letterSpacing = 1.sp,
                            color = ActionGold
                        )
                        if (boss.lastMoveName.isNotEmpty()) {
                            Text(
                                text = "Last: ${boss.lastMoveName}",
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = InkMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("battle_log_list"),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        itemsIndexed(state.log, key = { _, entry -> entry.id }) { index, entry ->
                            BattleLogRow(entry = entry, isLatest = index == 0)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Big Mobile-Friendly Action Buttons + Inline RPG Item Pouch
            val controlsEnabled = state.isPlayerTurn && !state.isAnimating

            androidx.compose.animation.AnimatedVisibility(
                visible = state.showItemPouch && controlsEnabled,
                enter = fadeIn() + scaleIn(initialScale = 0.95f),
                exit = fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RpgItem.entries.forEach { item ->
                        val count = player.inventory.countOf(item)
                        val available = count > 0
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable(
                                    enabled = available && controlsEnabled,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = androidx.compose.material3.ripple(color = ActionGold),
                                    onClick = { onUseItem(item) }
                                )
                                .testTag("item_${item.name.lowercase()}"),
                            color = if (available) Color(0xFF1F2A44) else Color(0xFF151824),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(2.dp, if (available) DoomEmerald else InkBlack)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = "${item.emoji} ${item.label} ($count)",
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = if (available) InkWhite else InkMuted,
                                    maxLines = 1
                                )
                                Text(
                                    text = item.shortEffect,
                                    fontFamily = InterFontFamily,
                                    fontSize = 9.sp,
                                    color = if (available) DoomEmerald else InkMuted.copy(alpha = 0.6f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ComicActionButton(
                    text = stringResource(R.string.action_attack),
                    subtitle = player.hero.attackName,
                    emoji = "👊",
                    containerColor = ActionCrimson,
                    contentColor = InkWhite,
                    enabled = controlsEnabled,
                    height = 66.dp,
                    testTag = "attack_button",
                    onClick = onAttack,
                    modifier = Modifier.weight(1f)
                )

                ComicActionButton(
                    text = stringResource(R.string.action_defend),
                    subtitle = "BLOCK + HEAL",
                    emoji = "🛡️",
                    containerColor = ActionCobalt,
                    contentColor = InkWhite,
                    enabled = controlsEnabled,
                    height = 66.dp,
                    testTag = "defend_button",
                    onClick = onDefend,
                    modifier = Modifier.weight(1f)
                )

                val specialReady = player.isSpecialReady
                ComicActionButton(
                    text = if (specialReady) player.hero.specialShort else "WAIT",
                    subtitle = if (specialReady) "READY!" else "CD: ${player.specialCooldownRemaining}T",
                    emoji = if (specialReady) "💥" else "⏳",
                    containerColor = if (specialReady) ActionGold else Color(0xFF282D3F),
                    contentColor = if (specialReady) InkBlack else InkMuted,
                    enabled = controlsEnabled && specialReady,
                    pulseWhenReady = controlsEnabled && specialReady,
                    height = 66.dp,
                    testTag = "special_button",
                    onClick = onSpecial,
                    modifier = Modifier.weight(1f)
                )

                val itemCount = player.inventory.totalItems
                ComicActionButton(
                    text = "BAG",
                    subtitle = "$itemCount LEFT",
                    emoji = "🎒",
                    containerColor = if (state.showItemPouch) DoomEmerald else Color(0xFF28364A),
                    contentColor = if (state.showItemPouch) InkBlack else InkWhite,
                    enabled = controlsEnabled && itemCount > 0,
                    height = 66.dp,
                    testTag = "items_button",
                    onClick = onToggleItemPouch,
                    modifier = Modifier.weight(0.72f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        if (state.showTauntDialog) {
            TauntChatDialog(
                heroName = player.hero.name,
                heroColor = player.hero.accentColor,
                lastPlayerMove = player.lastMoveName,
                bossPhase = boss.phase,
                bossShieldActive = boss.shield > 0,
                messages = state.tauntMessages,
                tauntUiState = state.tauntUiState,
                onSendTaunt = onSendTaunt,
                onRoastLastTurn = onRoastLastTurn,
                onUseOfflineTaunt = onUseOfflineTaunt,
                onDismissError = onDismissTauntError,
                onDismiss = onCloseTaunt
            )
        }
    }
}

@Composable
private fun BattleLogRow(
    entry: BattleLogEntry,
    isLatest: Boolean
) {
    val accent = when (entry.tone) {
        LogTone.PLAYER_ATTACK -> ActionCrimson
        LogTone.PLAYER_SPECIAL -> ActionGold
        LogTone.PLAYER_DEFEND -> ActionCobalt
        LogTone.PLAYER_ITEM -> DoomEmerald
        LogTone.BOSS_ATTACK -> DoomEmerald
        LogTone.BOSS_SHIELD -> DoomShieldCyan
        LogTone.BOSS_DIALOGUE -> ActionGold
        LogTone.PHASE_SHIFT -> Color(0xFFC47BFF)
        LogTone.SYSTEM -> InkMuted
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isLatest) 1f else 0.78f)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isLatest) accent.copy(alpha = 0.16f) else Color(0xFF101422))
            .border(1.dp, if (isLatest) accent.copy(alpha = 0.7f) else InkBlack, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = entry.text,
            fontFamily = InterFontFamily,
            fontWeight = if (isLatest) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = if (isLatest) InkWhite else InkMuted
        )
    }
}
