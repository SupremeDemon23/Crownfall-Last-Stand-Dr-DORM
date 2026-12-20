package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BattleInventory
import com.example.model.BossPhase
import com.example.model.BossTier
import com.example.model.CouncilDifficultySummary
import com.example.model.CouncilPreset
import com.example.model.HERO_ROSTER
import com.example.model.HeroDefinition
import com.example.model.HeroId
import com.example.model.HeroProgress
import com.example.model.SHOP_WEAPONS
import com.example.model.ShopTonicOffer
import com.example.model.ShopWeapon
import com.example.model.ShopWeaponId
import com.example.model.VillainId
import com.example.model.VillainSide
import com.example.model.ReactionMood
import com.example.ui.components.ArmoryShopDialog
import com.example.ui.components.ChubbyDreadAvatar
import com.example.ui.components.ChubbyHeroAvatar
import com.example.ui.components.ComicActionButton
import com.example.ui.components.ComicChip
import com.example.ui.components.ComicPanel
import com.example.ui.components.ComicStatMiniBar
import com.example.ui.components.HalftoneComicBackground
import com.example.ui.components.WarCouncilDialog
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
fun CharacterSelectScreen(
    selectedHeroId: HeroId,
    selectedTier: BossTier,
    councilAssignments: Map<VillainId, VillainSide>,
    councilSummary: CouncilDifficultySummary,
    showCouncilDialog: Boolean,
    councilFeedback: String?,
    heroProgress: Map<HeroId, HeroProgress>,
    totalGold: Int,
    ownedWeapons: Set<ShopWeaponId>,
    equippedWeaponId: ShopWeaponId?,
    stashedInventory: BattleInventory,
    showShopDialog: Boolean,
    shopFeedback: String?,
    sfxEnabled: Boolean,
    musicEnabled: Boolean,
    onToggleSfx: () -> Unit,
    onToggleMusic: () -> Unit,
    onSelectTier: (BossTier) -> Unit,
    onSelectHero: (HeroId) -> Unit,
    onOpenCouncil: () -> Unit,
    onCloseCouncil: () -> Unit,
    onApplyCouncilPreset: (CouncilPreset) -> Unit,
    onAssignVillain: (VillainId, VillainSide) -> Unit,
    onOpenShop: () -> Unit,
    onCloseShop: () -> Unit,
    onBuyWeapon: (ShopWeaponId) -> Unit,
    onEquipWeapon: (ShopWeaponId?) -> Unit,
    onBuyTonic: (ShopTonicOffer) -> Unit,
    onStartBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedHero = HERO_ROSTER.first { it.id == selectedHeroId }
    val selectedProgress = heroProgress[selectedHeroId] ?: HeroProgress()
    val equippedWeapon = SHOP_WEAPONS.firstOrNull { it.id == equippedWeaponId }

    Box(modifier = modifier.fillMaxSize()) {
        HalftoneComicBackground(
            accentColor = DoomEmerald,
            secondaryAccent = selectedHero.primaryColor,
            showSpeedLines = false
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Bold Comic Story Header Banner
            StoryHeaderBanner()

            Spacer(modifier = Modifier.height(6.dp))

            // Compact 3-Arc Story Progression Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BossPhase.entries.forEach { arc ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = PanelDark,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, arc.accentColor.copy(alpha = 0.75f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = arc.arcLabel,
                                fontFamily = BangersFontFamily,
                                fontSize = 13.sp,
                                letterSpacing = 0.8.sp,
                                color = arc.accentColor,
                                maxLines = 1
                            )
                            Text(
                                text = arc.location,
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = InkWhite.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Boss Difficulty Tier Selector for RPG replayability
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BossTier.entries.forEach { tier ->
                    val isSelected = tier == selectedTier
                    val tierColor = when (tier) {
                        BossTier.NORMAL -> DoomEmerald
                        BossTier.HEROIC -> ActionGold
                        BossTier.MYTHIC -> ActionCrimson
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = tierColor),
                                onClick = { onSelectTier(tier) }
                            )
                            .testTag("tier_${tier.name.lowercase()}"),
                        color = if (isSelected) tierColor else PanelDark,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(if (isSelected) 2.dp else 1.5.dp, if (isSelected) InkBlack else tierColor.copy(alpha = 0.55f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${tier.label} • ${tier.rewardMultiplier}x XP",
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = if (isSelected && tier != BossTier.MYTHIC) InkBlack else InkWhite,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Quick Bar: Armory Shop + Dread's War Council (keeps narrow phones clean & readable)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PanelElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, ActionGold),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = ActionGold),
                            onClick = onOpenShop
                        )
                        .testTag("open_shop_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🛒 SHOP • 🪙 $totalGold",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = ActionGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    color = PanelElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, councilSummary.threatColor),
                    modifier = Modifier
                        .weight(1.18f)
                        .height(48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = councilSummary.threatColor),
                            onClick = onOpenCouncil
                        )
                        .testTag("open_council_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val squadTag = "D:${councilSummary.dreadAllies.size} U:${councilSummary.heroAllies.size}"
                        Text(
                            text = "☠️ COUNCIL • $squadTag • x${"%.2f".format(councilSummary.effectiveRewardMultiplier)}",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = councilSummary.threatColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.select_hero_header),
                        fontFamily = BangersFontFamily,
                        fontSize = 22.sp,
                        letterSpacing = 1.2.sp,
                        color = ActionGold
                    )
                    ComicChip(
                        text = councilSummary.threatLabel,
                        backgroundColor = councilSummary.threatColor,
                        contentColor = if (councilSummary.threatScore >= 7) InkWhite else InkBlack
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onToggleSfx,
                        modifier = Modifier.testTag("select_sfx_toggle")
                    ) {
                        Icon(
                            imageVector = if (sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (sfxEnabled) "Mute SFX" else "Enable SFX",
                            tint = if (sfxEnabled) ActionGold else InkMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier.testTag("select_music_toggle")
                    ) {
                        Icon(
                            imageVector = if (musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                            contentDescription = if (musicEnabled) "Mute Music" else "Enable Music",
                            tint = if (musicEnabled) DoomEmerald else InkMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Responsive Hero Roster Grid
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val columns = if (maxWidth >= 580.dp) 3 else 2
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 12.dp, end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(HERO_ROSTER, key = { it.id.name }) { hero ->
                        HeroRosterCard(
                            hero = hero,
                            progress = heroProgress[hero.id] ?: HeroProgress(),
                            equippedWeapon = equippedWeapon,
                            isSelected = hero.id == selectedHeroId,
                            onClick = { onSelectHero(hero.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Sticky Selected Hero Dossier & Big Enter Battle CTA
            ComicPanel(
                containerColor = Color(0xFF141828),
                borderColor = InkBlack,
                highlightBorderColor = selectedHero.accentColor,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${selectedHero.emoji} ${selectedHero.name.uppercase()}",
                                    fontFamily = BangersFontFamily,
                                    fontSize = 23.sp,
                                    letterSpacing = 1.sp,
                                    color = selectedHero.accentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                ComicChip(
                                    text = "LV.${selectedProgress.level}",
                                    backgroundColor = ActionGold,
                                    contentColor = InkBlack
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                ComicChip(
                                    text = "CD ${selectedHero.specialCooldown}T",
                                    backgroundColor = selectedHero.primaryColor,
                                    contentColor = InkWhite
                                )
                                equippedWeapon?.let { weapon ->
                                    Spacer(modifier = Modifier.width(4.dp))
                                    ComicChip(
                                        text = "${weapon.emoji} ${weapon.name}",
                                        backgroundColor = PanelElevated,
                                        contentColor = ActionGold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${selectedHero.specialName}: ${selectedHero.specialDescription}",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = InkWhite.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "XP ${selectedProgress.xp}/${selectedProgress.xpToNextLevel}",
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = InkMuted
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFF0A0C14))
                                        .border(1.dp, InkBlack, RoundedCornerShape(3.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(selectedProgress.xpRatio)
                                            .height(6.dp)
                                            .background(DoomEmerald)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ComicActionButton(
                        text = "${stringResource(R.string.fight_button)} — ${selectedHero.name.uppercase()}",
                        emoji = "⚔️",
                        containerColor = ActionCrimson,
                        contentColor = InkWhite,
                        height = 58.dp,
                        pulseWhenReady = true,
                        testTag = "start_battle_button",
                        onClick = onStartBattle,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        if (showShopDialog) {
            ArmoryShopDialog(
                totalGold = totalGold,
                ownedWeapons = ownedWeapons,
                equippedWeaponId = equippedWeaponId,
                stashedInventory = stashedInventory,
                shopFeedback = shopFeedback,
                onBuyWeapon = onBuyWeapon,
                onEquipWeapon = onEquipWeapon,
                onBuyTonic = onBuyTonic,
                onDismiss = onCloseShop
            )
        }

        if (showCouncilDialog) {
            WarCouncilDialog(
                selectedTier = selectedTier,
                assignments = councilAssignments,
                summary = councilSummary,
                feedback = councilFeedback,
                onSelectTier = onSelectTier,
                onApplyPreset = onApplyCouncilPreset,
                onAssignVillain = onAssignVillain,
                onDismiss = onCloseCouncil
            )
        }
    }
}

@Composable
private fun StoryHeaderBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF14182B), Color(0xFF0B2A1E))
                )
            )
            .border(3.dp, InkBlack, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = DoomEmerald,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.5.dp, InkBlack),
                    modifier = Modifier.rotate(-2f)
                ) {
                    Text(
                        text = "ISSUE #1 • FINAL STAND",
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        color = InkBlack
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box {
                    Text(
                        text = "CROWNFALL: LAST STAND",
                        fontFamily = BangersFontFamily,
                        fontSize = 29.sp,
                        letterSpacing = 1.1.sp,
                        color = InkBlack,
                        modifier = Modifier.offset(x = 3.dp, y = 3.dp),
                        maxLines = 1
                    )
                    Text(
                        text = "CROWNFALL: LAST STAND",
                        fontFamily = BangersFontFamily,
                        fontSize = 29.sp,
                        letterSpacing = 1.1.sp,
                        color = ActionGold,
                        maxLines = 1
                    )
                }
                Text(
                    text = stringResource(R.string.story_subtitle),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = InkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            ChubbyDreadAvatar(
                phase = BossPhase.PHASE_1,
                mood = ReactionMood.SMIRK,
                size = 82.dp
            )
        }
    }
}

@Composable
private fun HeroRosterCard(
    hero: HeroDefinition,
    progress: HeroProgress,
    equippedWeapon: ShopWeapon?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) ActionGold else InkBlack,
        label = "cardBorder"
    )
    val liftY by animateDpAsState(
        targetValue = if (isSelected) (-2).dp else 0.dp,
        animationSpec = spring(stiffness = 500f),
        label = "cardLift"
    )
    val bgColor = if (isSelected) Color(0xFF232944) else PanelDark
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = liftY)
            .testTag("hero_card_${hero.id.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 4.dp)
                .clip(shape)
                .background(if (isSelected) hero.primaryColor.copy(alpha = 0.7f) else InkBlack)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(bgColor)
                .border(if (isSelected) 3.dp else 2.dp, borderColor, shape)
                .clickable(
                    onClick = onClick,
                    indication = ripple(color = hero.accentColor),
                    interactionSource = remember { MutableInteractionSource() }
                )
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ComicChip(
                    text = if (isSelected) "LV.${progress.level} ✓" else "LV.${progress.level}",
                    backgroundColor = if (isSelected) ActionGold else Color(0xFF0E111B),
                    contentColor = if (isSelected) InkBlack else InkMuted
                )
                Text(
                    text = "CD ${hero.specialCooldown}",
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = hero.accentColor
                )
            }

            ChubbyHeroAvatar(
                hero = hero,
                mood = if (isSelected) ReactionMood.COOL else ReactionMood.SMIRK,
                size = 82.dp
            )

            Text(
                text = hero.name.uppercase(),
                fontFamily = BangersFontFamily,
                fontSize = 20.sp,
                letterSpacing = 0.8.sp,
                color = InkWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = hero.specialName,
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = hero.accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            ComicStatMiniBar(
                label = "HP",
                value = hero.maxHp + progress.bonusHp + (equippedWeapon?.bonusHp ?: 0),
                maxValue = 260,
                color = DoomEmerald
            )
            Spacer(modifier = Modifier.height(3.dp))
            ComicStatMiniBar(
                label = "ATK",
                value = hero.attack + progress.bonusAttack + (equippedWeapon?.bonusAtk ?: 0),
                maxValue = 65,
                color = ActionCrimson
            )
            Spacer(modifier = Modifier.height(3.dp))
            ComicStatMiniBar(
                label = "DEF",
                value = hero.defense + progress.bonusDefense + (equippedWeapon?.bonusDef ?: 0),
                maxValue = 30,
                color = hero.accentColor
            )
        }
    }
}
