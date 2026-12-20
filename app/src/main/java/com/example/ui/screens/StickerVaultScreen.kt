package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameUiState
import com.example.model.ReactionMood
import com.example.model.SMUG_STICKERS
import com.example.model.SmugSticker
import com.example.model.StickerId
import com.example.ui.components.ChubbyHeroAvatar
import com.example.ui.components.ComicChip
import com.example.ui.components.HalftoneComicBackground
import com.example.ui.components.StarburstCallout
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
fun StickerVaultScreen(
    state: GameUiState,
    onBuySticker: (StickerId) -> Unit,
    onEquipSticker: (StickerId) -> Unit,
    onPreviewSticker: (StickerId) -> Unit,
    modifier: Modifier = Modifier
) {
    val equipped = state.equippedSticker
    val previewPopup = state.stickerPreviewPopup ?: equipped.popupWord
    var customMood by remember { mutableStateOf<ReactionMood?>(null) }
    val activeMood = customMood ?: state.stickerPreviewMood

    Box(modifier = modifier.fillMaxSize()) {
        HalftoneComicBackground(
            accentColor = if (activeMood == ReactionMood.RAGE) Color(0xFFFF1744) else equipped.accentColor,
            secondaryAccent = ActionGold,
            showSpeedLines = false
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 720.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Header + Gold
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SMUG STICKER VAULT",
                        fontFamily = BangersFontFamily,
                        fontSize = 30.sp,
                        letterSpacing = 1.2.sp,
                        color = ActionGold
                    )
                    Text(
                        text = "Unlock reaction poses, comic pop-ups & taunt audio stings!",
                        fontFamily = InterFontFamily,
                        fontSize = 11.5.sp,
                        color = InkMuted
                    )
                }
                Surface(
                    color = PanelElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, ActionGold)
                ) {
                    Text(
                        text = "🪙 ${state.totalGold}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = ActionGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live Smug Reaction Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF141828))
                    .border(
                        3.dp,
                        if (activeMood == ReactionMood.RAGE) Color(0xFFFF1744) else equipped.accentColor,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = equipped.accentColor),
                        onClick = {
                            customMood = null
                            onPreviewSticker(equipped.id)
                        }
                    )
                    .padding(12.dp)
                    .testTag("sticker_preview_stage")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ChubbyHeroAvatar(
                        hero = state.selectedHero,
                        mood = activeMood,
                        size = 96.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        StarburstCallout(
                            word = previewPopup,
                            color = if (activeMood == ReactionMood.RAGE) Color(0xFFFF1744) else equipped.accentColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "EQUIPPED: ${equipped.emoji} ${equipped.name}",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Audio cue: ${equipped.sting.label} (tap to replay)",
                            fontFamily = InterFontFamily,
                            fontSize = 10.5.sp,
                            color = InkMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Expression Tester Bar (try RAGE red face, CRY tears, COOL shades, SHOCK, LAUGH, SMIRK!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val previewMoods = listOf(
                    ReactionMood.SMIRK to "😏 SMIRK",
                    ReactionMood.RAGE to "😡 RAGE",
                    ReactionMood.COOL to "😎 COOL",
                    ReactionMood.LAUGH to "🤣 LAUGH",
                    ReactionMood.CRY to "😭 CRY",
                    ReactionMood.SHOCK to "😱 SHOCK"
                )
                previewMoods.forEach { (mood, label) ->
                    val selected = activeMood == mood
                    val chipCol = if (mood == ReactionMood.RAGE) Color(0xFFFF1744) else ActionGold
                    Surface(
                        color = if (selected) chipCol else PanelDark,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, if (selected) InkBlack else chipCol.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { customMood = mood }
                            .testTag("mood_preview_${mood.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = if (selected && mood != ReactionMood.RAGE) InkBlack else InkWhite
                            )
                        }
                    }
                }
            }

            if (!state.stickerFeedback.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = PanelElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, DoomEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.stickerFeedback,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = DoomEmerald,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sticker Cards Grid
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val cols = if (maxWidth >= 580.dp) 3 else 2
                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    contentPadding = PaddingValues(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(SMUG_STICKERS, key = { it.id.name }) { sticker ->
                        val owned = sticker.id in state.ownedStickers
                        val isEquipped = sticker.id == state.equippedStickerId
                        StickerCard(
                            sticker = sticker,
                            owned = owned,
                            isEquipped = isEquipped,
                            canAfford = state.totalGold >= sticker.costGold,
                            onPreview = { onPreviewSticker(sticker.id) },
                            onAction = {
                                if (owned) onEquipSticker(sticker.id) else onBuySticker(sticker.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StickerCard(
    sticker: SmugSticker,
    owned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onPreview: () -> Unit,
    onAction: () -> Unit
) {
    val borderColor = if (isEquipped) ActionGold else sticker.accentColor.copy(alpha = 0.7f)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sticker_card_${sticker.id.name.lowercase()}"),
        color = if (isEquipped) Color(0xFF232944) else PanelDark,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isEquipped) 3.dp else 2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = sticker.emoji, fontSize = 24.sp)
                ComicChip(
                    text = when {
                        isEquipped -> "EQUIPPED"
                        owned -> "OWNED"
                        else -> "🪙 ${sticker.costGold}"
                    },
                    backgroundColor = when {
                        isEquipped -> ActionGold
                        owned -> DoomEmerald
                        else -> PanelElevated
                    },
                    contentColor = if (owned || isEquipped) InkBlack else ActionGold
                )
            }
            Text(
                text = sticker.popupWord,
                fontFamily = BangersFontFamily,
                fontSize = 20.sp,
                letterSpacing = 0.8.sp,
                color = sticker.accentColor,
                maxLines = 1
            )
            Text(
                text = sticker.name,
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = InkWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Cue: ${sticker.sting.label}",
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                color = InkMuted,
                maxLines = 1
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = PanelElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, InkBlack),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = sticker.accentColor),
                            onClick = onPreview
                        )
                        .testTag("sticker_preview_${sticker.id.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "🔊",
                            fontSize = 14.sp
                        )
                    }
                }
                Surface(
                    color = when {
                        isEquipped -> DoomEmerald
                        owned -> ActionGold
                        canAfford -> sticker.accentColor
                        else -> Color(0xFF2B2F42)
                    },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, InkBlack),
                    modifier = Modifier
                        .weight(1.9f)
                        .height(48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = InkWhite),
                            onClick = onAction
                        )
                        .testTag("sticker_action_${sticker.id.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when {
                                isEquipped -> "ACTIVE"
                                owned -> "EQUIP"
                                canAfford -> "BUY"
                                else -> "LOCKED"
                            },
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = if (isEquipped || owned || canAfford) InkBlack else InkMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
