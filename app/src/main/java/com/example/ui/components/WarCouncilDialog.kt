package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BossTier
import com.example.model.CouncilDifficultySummary
import com.example.model.CouncilPreset
import com.example.model.VILLAIN_ROSTER
import com.example.model.VillainDefinition
import com.example.model.VillainId
import com.example.model.VillainSide
import com.example.model.WarCouncilRules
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
import com.example.ui.theme.PanelElevated
import kotlin.math.roundToInt

@Composable
fun WarCouncilDialog(
    selectedTier: BossTier,
    assignments: Map<VillainId, VillainSide>,
    summary: CouncilDifficultySummary,
    feedback: String?,
    onSelectTier: (BossTier) -> Unit,
    onApplyPreset: (CouncilPreset) -> Unit,
    onAssignVillain: (VillainId, VillainSide) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ComicPanel(
            containerColor = PanelDark,
            borderColor = InkBlack,
            highlightBorderColor = summary.threatColor,
            shadowOffset = 5.dp,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .padding(horizontal = 14.dp)
                .testTag("war_council_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DREAD'S WAR COUNCIL",
                            fontFamily = BangersFontFamily,
                            fontSize = 26.sp,
                            letterSpacing = 1.2.sp,
                            color = summary.threatColor,
                            maxLines = 1
                        )
                        Text(
                            text = "Group villains on Dread's side or recruit defectors to yours",
                            fontFamily = InterFontFamily,
                            fontSize = 11.5.sp,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("council_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close War Council",
                            tint = InkWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Live Threat & Multiplier Readout
                Surface(
                    color = Color(0xFF0E1220),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, summary.threatColor.copy(alpha = 0.85f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ComicChip(
                                    text = "${summary.threatLabel} (${summary.threatScore}/10)",
                                    backgroundColor = summary.threatColor,
                                    contentColor = if (summary.threatScore >= 7) InkWhite else InkBlack
                                )
                                Text(
                                    text = "x${"%.2f".format(summary.effectiveRewardMultiplier)} REWARDS",
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = ActionGold
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Dread HP ${(summary.effectiveHpMultiplier * 100).roundToInt()}% • ATK ${(summary.effectiveAtkMultiplier * 100).roundToInt()}% • ${summary.dreadAllies.size}/${WarCouncilRules.MAX_DREAD_ALLIES} Dread • ${summary.heroAllies.size}/${WarCouncilRules.MAX_HERO_ALLIES} Yours",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp,
                                color = InkWhite.copy(alpha = 0.88f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Base Difficulty Tier Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                .testTag("council_tier_${tier.name.lowercase()}"),
                            color = if (isSelected) tierColor else PanelElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(if (isSelected) 2.dp else 1.5.dp, if (isSelected) InkBlack else tierColor.copy(alpha = 0.6f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = tier.label,
                                    fontFamily = BangersFontFamily,
                                    fontSize = 16.sp,
                                    letterSpacing = 0.8.sp,
                                    color = if (isSelected && tier != BossTier.MYTHIC) InkBlack else InkWhite
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Group Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CouncilPreset.entries.forEach { preset ->
                        Surface(
                            color = PanelElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, ActionGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable(onClick = { onApplyPreset(preset) })
                                .testTag("council_preset_${preset.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${preset.emoji} ${preset.label}",
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    color = ActionGold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = !feedback.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        color = ActionGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, ActionGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(
                            text = feedback.orEmpty(),
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = ActionGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Villain Roster with OFF / DREAD / HERO toggles
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 310.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(VILLAIN_ROSTER, key = { it.id.name }) { villain ->
                        VillainRow(
                            villain = villain,
                            currentSide = assignments[villain.id] ?: VillainSide.OFF,
                            onSelectSide = { side -> onAssignVillain(villain.id, side) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ComicActionButton(
                    text = "LOCK IN SQUAD",
                    emoji = "✓",
                    containerColor = summary.threatColor,
                    contentColor = if (summary.threatScore >= 7) InkWhite else InkBlack,
                    height = 50.dp,
                    testTag = "council_done_button",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun VillainRow(
    villain: VillainDefinition,
    currentSide: VillainSide,
    onSelectSide: (VillainSide) -> Unit
) {
    val borderColor = when (currentSide) {
        VillainSide.DREAD_SIDE -> ActionCrimson
        VillainSide.HERO_SIDE -> DoomEmerald
        VillainSide.OFF -> InkBlack
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF15192A))
            .border(2.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = villain.emoji, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = villain.name.uppercase(),
                            fontFamily = BangersFontFamily,
                            fontSize = 18.sp,
                            letterSpacing = 0.8.sp,
                            color = villain.accentColor,
                            maxLines = 1
                        )
                        if (villain.threatWeight >= 2) {
                            ComicChip("ELITE", ActionGold, InkBlack)
                        }
                    }
                    Text(
                        text = "Dread: ${villain.dreadAssistName} (+${(villain.dreadHpBonus * 100).roundToInt()}% HP) • Ally: ${villain.heroAssistName}",
                        fontFamily = InterFontFamily,
                        fontSize = 10.5.sp,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SideToggleButton(
                label = "OFF",
                selected = currentSide == VillainSide.OFF,
                selectedColor = ActionCobalt,
                textColorWhenSelected = InkWhite,
                testTag = "villain_${villain.id.name.lowercase()}_off",
                onClick = { onSelectSide(VillainSide.OFF) },
                modifier = Modifier.weight(0.8f)
            )
            SideToggleButton(
                label = "DREAD SIDE",
                selected = currentSide == VillainSide.DREAD_SIDE,
                selectedColor = ActionCrimson,
                textColorWhenSelected = InkWhite,
                testTag = "villain_${villain.id.name.lowercase()}_dread",
                onClick = { onSelectSide(VillainSide.DREAD_SIDE) },
                modifier = Modifier.weight(1.1f)
            )
            SideToggleButton(
                label = "YOUR SIDE",
                selected = currentSide == VillainSide.HERO_SIDE,
                selectedColor = DoomEmerald,
                textColorWhenSelected = InkBlack,
                testTag = "villain_${villain.id.name.lowercase()}_hero",
                onClick = { onSelectSide(VillainSide.HERO_SIDE) },
                modifier = Modifier.weight(1.1f)
            )
        }
    }
}

@Composable
private fun SideToggleButton(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    textColorWhenSelected: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = if (selected) selectedColor else Color(0xFF0E111B),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) InkBlack else selectedColor.copy(alpha = 0.4f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = if (selected) textColorWhenSelected else InkMuted,
                maxLines = 1
            )
        }
    }
}
