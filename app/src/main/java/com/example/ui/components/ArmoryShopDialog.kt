package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.BattleInventory
import com.example.model.SHOP_TONIC_OFFERS
import com.example.model.SHOP_WEAPONS
import com.example.model.ShopTonicOffer
import com.example.model.ShopWeapon
import com.example.model.ShopWeaponId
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
fun ArmoryShopDialog(
    totalGold: Int,
    ownedWeapons: Set<ShopWeaponId>,
    equippedWeaponId: ShopWeaponId?,
    stashedInventory: BattleInventory,
    shopFeedback: String?,
    onBuyWeapon: (ShopWeaponId) -> Unit,
    onEquipWeapon: (ShopWeaponId?) -> Unit,
    onBuyTonic: (ShopTonicOffer) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = WEAPONS, 1 = TONICS

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ComicPanel(
            containerColor = PanelDark,
            borderColor = InkBlack,
            highlightBorderColor = ActionGold,
            shadowOffset = 5.dp,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 14.dp)
                .testTag("armory_shop_dialog")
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
                            text = "ARMORY & TONIC SHOP",
                            fontFamily = BangersFontFamily,
                            fontSize = 26.sp,
                            letterSpacing = 1.2.sp,
                            color = ActionGold,
                            maxLines = 1
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComicChip(
                                text = "🪙 $totalGold GOLD",
                                backgroundColor = ActionGold,
                                contentColor = InkBlack
                            )
                            Text(
                                text = "🧪${stashedInventory.medkits}  ⚡${stashedInventory.energyCells}  🔥${stashedInventory.powerTonics}",
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = InkWhite
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("shop_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close shop",
                            tint = InkWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Category Tabs (48.dp touch target)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShopTabButton(
                        label = "⚔️ WEAPONS (${SHOP_WEAPONS.size})",
                        selected = selectedTab == 0,
                        accent = ActionGold,
                        testTag = "shop_tab_weapons",
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    ShopTabButton(
                        label = "🧪 TONICS (${SHOP_TONIC_OFFERS.size})",
                        selected = selectedTab == 1,
                        accent = DoomEmerald,
                        testTag = "shop_tab_tonics",
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Inline purchase feedback banner
                AnimatedVisibility(
                    visible = shopFeedback != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    shopFeedback?.let { msg ->
                        Surface(
                            color = DoomEmerald.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, DoomEmerald),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Text(
                                text = msg,
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = InkWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Item List
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 380.dp)
                ) {
                    if (selectedTab == 0) {
                        items(SHOP_WEAPONS, key = { it.id.name }) { weapon ->
                            WeaponShopRow(
                                weapon = weapon,
                                owned = weapon.id in ownedWeapons,
                                equipped = weapon.id == equippedWeaponId,
                                canAfford = totalGold >= weapon.cost,
                                onBuy = { onBuyWeapon(weapon.id) },
                                onToggleEquip = {
                                    onEquipWeapon(if (weapon.id == equippedWeaponId) null else weapon.id)
                                }
                            )
                        }
                    } else {
                        items(SHOP_TONIC_OFFERS, key = { it.id }) { offer ->
                            TonicShopRow(
                                offer = offer,
                                canAfford = totalGold >= offer.cost,
                                onBuy = { onBuyTonic(offer) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopTabButton(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accent else PanelElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(2.dp, InkBlack),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = BangersFontFamily,
                fontSize = 17.sp,
                letterSpacing = 0.8.sp,
                color = if (selected) InkBlack else InkWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeaponShopRow(
    weapon: ShopWeapon,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit,
    onToggleEquip: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (equipped) Color(0xFF1F2D3A) else Color(0xFF121626))
            .border(
                width = if (equipped) 2.5.dp else 1.5.dp,
                color = if (equipped) ActionGold else weapon.accentColor.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(weapon.accentColor.copy(alpha = 0.2f))
                .border(1.5.dp, weapon.accentColor, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = weapon.emoji, fontSize = 22.sp)
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = weapon.name.uppercase(),
                    fontFamily = BangersFontFamily,
                    fontSize = 17.sp,
                    letterSpacing = 0.7.sp,
                    color = InkWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (equipped) {
                    ComicChip("ON", ActionGold, InkBlack)
                }
            }
            Text(
                text = weapon.statSummary,
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = weapon.accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = weapon.tagline,
                fontFamily = InterFontFamily,
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                color = InkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        val buttonColor = when {
            equipped -> Color(0xFF2B324A)
            owned -> DoomEmerald
            canAfford -> ActionGold
            else -> Color(0xFF222536)
        }
        val buttonLabel = when {
            equipped -> "REMOVE"
            owned -> "EQUIP"
            else -> "${weapon.cost}g"
        }
        val textColor = when {
            equipped -> InkWhite
            owned || canAfford -> InkBlack
            else -> InkMuted
        }

        Surface(
            color = buttonColor,
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(2.dp, InkBlack),
            modifier = Modifier
                .height(48.dp)
                .widthIn(min = 72.dp)
                .clickable(
                    enabled = owned || canAfford,
                    onClick = if (owned) onToggleEquip else onBuy
                )
                .testTag("shop_weapon_${weapon.id.name.lowercase()}")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            ) {
                Text(
                    text = buttonLabel,
                    fontFamily = BangersFontFamily,
                    fontSize = 15.sp,
                    letterSpacing = 0.6.sp,
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TonicShopRow(
    offer: ShopTonicOffer,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF121626))
            .border(1.5.dp, offer.accentColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(offer.accentColor.copy(alpha = 0.2f))
                .border(1.5.dp, offer.accentColor, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = offer.emoji, fontSize = 22.sp)
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = offer.name.uppercase(),
                fontFamily = BangersFontFamily,
                fontSize = 18.sp,
                letterSpacing = 0.7.sp,
                color = InkWhite,
                maxLines = 1
            )
            Text(
                text = offer.subtitle,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = InkMuted,
                maxLines = 2
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            color = if (canAfford) ActionGold else Color(0xFF222536),
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(2.dp, InkBlack),
            modifier = Modifier
                .height(48.dp)
                .widthIn(min = 72.dp)
                .clickable(enabled = canAfford, onClick = onBuy)
                .testTag("shop_tonic_${offer.id}")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            ) {
                Text(
                    text = if (canAfford) "${offer.cost}g" else "${offer.cost}g",
                    fontFamily = BangersFontFamily,
                    fontSize = 16.sp,
                    color = if (canAfford) InkBlack else ActionCrimson.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }
}
