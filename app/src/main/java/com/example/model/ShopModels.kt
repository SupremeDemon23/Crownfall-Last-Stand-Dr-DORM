package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionGold
import com.example.ui.theme.AstralPrimary
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.DoomViolet
import com.example.ui.theme.DragonAccent
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.SolarGlow

enum class ShopWeaponId {
    THUNDERAXE,
    STARBURST_GAUNTLETS,
    AEGIS_DISC,
    SHADOW_DAGGERS,
    KINETIC_CLAWS,
    CELESTIAL_BLADE,
    GOLDEN_RINGS,
    CHRONO_STAFF
}

data class ShopWeapon(
    val id: ShopWeaponId,
    val name: String,
    val tagline: String,
    val emoji: String,
    val cost: Int,
    val bonusAtk: Int = 0,
    val bonusDef: Int = 0,
    val bonusHp: Int = 0,
    val critBonus: Float = 0f,
    val shieldPierceBonus: Float = 0f,
    val healBoostRatio: Float = 0f,
    val accentColor: Color
) {
    val statSummary: String
        get() = buildList {
            if (bonusAtk > 0) add("+$bonusAtk ATK")
            if (bonusDef > 0) add("+$bonusDef DEF")
            if (bonusHp > 0) add("+$bonusHp HP")
            if (critBonus > 0f) add("+${(critBonus * 100).toInt()}% CRIT")
            if (shieldPierceBonus > 0f) add("+${(shieldPierceBonus * 100).toInt()}% PIERCE")
            if (healBoostRatio > 0f) add("+${(healBoostRatio * 100).toInt()}% HEAL")
        }.joinToString(" • ")
}

val SHOP_WEAPONS: List<ShopWeapon> = listOf(
    ShopWeapon(
        id = ShopWeaponId.THUNDERAXE,
        name = "Thunderaxe",
        tagline = "Storm-forged cleaver that cracks barriers wide open.",
        emoji = "🪓",
        cost = 60,
        bonusAtk = 6,
        shieldPierceBonus = 0.15f,
        accentColor = ActionCobalt
    ),
    ShopWeapon(
        id = ShopWeaponId.AEGIS_DISC,
        name = "Aegis Disc",
        tagline = "Balanced alloy shield built for fearless blockers.",
        emoji = "🛡️",
        cost = 75,
        bonusAtk = 2,
        bonusDef = 6,
        bonusHp = 25,
        accentColor = DoomEmerald
    ),
    ShopWeapon(
        id = ShopWeaponId.STARBURST_GAUNTLETS,
        name = "Starburst Gauntlets",
        tagline = "Plasma wrist cannons with steady armored kick.",
        emoji = "🥊",
        cost = 80,
        bonusAtk = 5,
        bonusDef = 2,
        bonusHp = 15,
        accentColor = SolarGlow
    ),
    ShopWeapon(
        id = ShopWeaponId.SHADOW_DAGGERS,
        name = "Shadow Daggers",
        tagline = "Twin shock blades tuned for nasty critical hits.",
        emoji = "🗡️",
        cost = 95,
        bonusAtk = 8,
        critBonus = 0.08f,
        accentColor = ActionCrimson
    ),
    ShopWeapon(
        id = ShopWeaponId.KINETIC_CLAWS,
        name = "Kinetic Claws",
        tagline = "Royal impact gauntlets balancing fury and defense.",
        emoji = "🐾",
        cost = 110,
        bonusAtk = 7,
        bonusDef = 4,
        bonusHp = 12,
        accentColor = ObsidianPrimary
    ),
    ShopWeapon(
        id = ShopWeaponId.CELESTIAL_BLADE,
        name = "Celestial Blade",
        tagline = "Starlight greatsword forged to shred iron shields.",
        emoji = "⚔️",
        cost = 140,
        bonusAtk = 11,
        bonusDef = 3,
        shieldPierceBonus = 0.12f,
        accentColor = DoomViolet
    ),
    ShopWeapon(
        id = ShopWeaponId.GOLDEN_RINGS,
        name = "Golden Rings",
        tagline = "Ten mystical bands granting explosive crit combos.",
        emoji = "💍",
        cost = 165,
        bonusAtk = 10,
        bonusDef = 4,
        bonusHp = 20,
        critBonus = 0.10f,
        accentColor = DragonAccent
    ),
    ShopWeapon(
        id = ShopWeaponId.CHRONO_STAFF,
        name = "Chrono Staff",
        tagline = "Time-warping relic that amplifies every heal & guard.",
        emoji = "🪄",
        cost = 190,
        bonusAtk = 9,
        bonusDef = 5,
        bonusHp = 30,
        healBoostRatio = 0.25f,
        accentColor = AstralPrimary
    )
)

data class ShopTonicOffer(
    val id: String,
    val name: String,
    val subtitle: String,
    val emoji: String,
    val cost: Int,
    val medkits: Int = 0,
    val energyCells: Int = 0,
    val powerTonics: Int = 0,
    val accentColor: Color
)

val SHOP_TONIC_OFFERS: List<ShopTonicOffer> = listOf(
    ShopTonicOffer(
        id = "medkit",
        name = "Medkit",
        subtitle = "+1 battle pouch heal (+38% HP)",
        emoji = "🧪",
        cost = 25,
        medkits = 1,
        accentColor = DoomEmerald
    ),
    ShopTonicOffer(
        id = "energy_cell",
        name = "Energy Cell",
        subtitle = "+1 instant Special recharge + ATK boost",
        emoji = "⚡",
        cost = 35,
        energyCells = 1,
        accentColor = ActionCobalt
    ),
    ShopTonicOffer(
        id = "power_tonic",
        name = "Power Tonic",
        subtitle = "+1 rage elixir (+30% ATK for 2 turns)",
        emoji = "🔥",
        cost = 40,
        powerTonics = 1,
        accentColor = ActionCrimson
    ),
    ShopTonicOffer(
        id = "hero_bundle",
        name = "Hero Bundle",
        subtitle = "+1 Medkit, +1 Cell, +1 Tonic (Save 15g!)",
        emoji = "🎒",
        cost = 85,
        medkits = 1,
        energyCells = 1,
        powerTonics = 1,
        accentColor = ActionGold
    )
)

sealed interface EndVerdictState {
    data object Idle : EndVerdictState
    data class Streaming(val partialText: String) : EndVerdictState
    data class Success(val quote: String) : EndVerdictState
    data class Error(val message: String) : EndVerdictState
}
