package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionGold
import com.example.ui.theme.DoomAmber
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.DoomShieldCyan
import com.example.ui.theme.DoomViolet
import kotlin.math.roundToInt

enum class VillainId {
    IRONFANG,
    ASH_MONARCH,
    CHRONO_VIPER,
    MIRROR_WRAITH,
    VOLT_TYRANT,
    RUIN_TITAN
}

enum class VillainSide {
    OFF,
    DREAD_SIDE,
    HERO_SIDE
}

enum class VillainAssistKind {
    STRIKE,
    SHIELD,
    HEAL
}

data class VillainDefinition(
    val id: VillainId,
    val name: String,
    val title: String,
    val emoji: String,
    val threatWeight: Int,
    val dreadHpBonus: Float,
    val dreadAtkBonus: Float,
    val heroAssistPower: Int,
    val dreadAssistPower: Int,
    val dreadAssistName: String,
    val heroAssistName: String,
    val dreadAssistKind: VillainAssistKind,
    val heroAssistKind: VillainAssistKind,
    val accentColor: Color
)

val VILLAIN_ROSTER: List<VillainDefinition> = listOf(
    VillainDefinition(
        id = VillainId.IRONFANG,
        name = "Ironfang",
        title = "Steel Enforcer",
        emoji = "🐺",
        threatWeight = 1,
        dreadHpBonus = 0.08f,
        dreadAtkBonus = 0.06f,
        heroAssistPower = 9,
        dreadAssistPower = 5,
        dreadAssistName = "Steel Rend",
        heroAssistName = "Pack Ambush",
        dreadAssistKind = VillainAssistKind.STRIKE,
        heroAssistKind = VillainAssistKind.STRIKE,
        accentColor = ActionCobalt
    ),
    VillainDefinition(
        id = VillainId.ASH_MONARCH,
        name = "Ash Monarch",
        title = "Cinder Caster",
        emoji = "🔥",
        threatWeight = 1,
        dreadHpBonus = 0.06f,
        dreadAtkBonus = 0.09f,
        heroAssistPower = 11,
        dreadAssistPower = 6,
        dreadAssistName = "Ember Lash",
        heroAssistName = "Cinder Volley",
        dreadAssistKind = VillainAssistKind.STRIKE,
        heroAssistKind = VillainAssistKind.STRIKE,
        accentColor = ActionCrimson
    ),
    VillainDefinition(
        id = VillainId.CHRONO_VIPER,
        name = "Chrono Viper",
        title = "Time Saboteur",
        emoji = "🐍",
        threatWeight = 1,
        dreadHpBonus = 0.10f,
        dreadAtkBonus = 0.05f,
        heroAssistPower = 10,
        dreadAssistPower = 9,
        dreadAssistName = "Time Hex",
        heroAssistName = "Stolen Second",
        dreadAssistKind = VillainAssistKind.SHIELD,
        heroAssistKind = VillainAssistKind.HEAL,
        accentColor = DoomEmerald
    ),
    VillainDefinition(
        id = VillainId.MIRROR_WRAITH,
        name = "Mirror Wraith",
        title = "Illusion Tactician",
        emoji = "🪞",
        threatWeight = 1,
        dreadHpBonus = 0.07f,
        dreadAtkBonus = 0.07f,
        heroAssistPower = 8,
        dreadAssistPower = 8,
        dreadAssistName = "Glass Ward",
        heroAssistName = "Mirage Veil",
        dreadAssistKind = VillainAssistKind.SHIELD,
        heroAssistKind = VillainAssistKind.HEAL,
        accentColor = DoomShieldCyan
    ),
    VillainDefinition(
        id = VillainId.VOLT_TYRANT,
        name = "Volt Tyrant",
        title = "Elite Arc Despot",
        emoji = "⚡",
        threatWeight = 2,
        dreadHpBonus = 0.09f,
        dreadAtkBonus = 0.11f,
        heroAssistPower = 14,
        dreadAssistPower = 8,
        dreadAssistName = "Static Surge",
        heroAssistName = "Arc Overload",
        dreadAssistKind = VillainAssistKind.STRIKE,
        heroAssistKind = VillainAssistKind.STRIKE,
        accentColor = ActionGold
    ),
    VillainDefinition(
        id = VillainId.RUIN_TITAN,
        name = "Ruin Titan",
        title = "Elite Siege Colossus",
        emoji = "🪨",
        threatWeight = 2,
        dreadHpBonus = 0.14f,
        dreadAtkBonus = 0.08f,
        heroAssistPower = 12,
        dreadAssistPower = 10,
        dreadAssistName = "Boulder Guard",
        heroAssistName = "Quake Cover",
        dreadAssistKind = VillainAssistKind.HEAL,
        heroAssistKind = VillainAssistKind.STRIKE,
        accentColor = DoomAmber
    )
)

enum class CouncilPreset(
    val label: String,
    val emoji: String,
    val recommendedTier: BossTier,
    val dreadSide: Set<VillainId>,
    val heroSide: Set<VillainId>
) {
    SOLO(
        label = "Solo Dread",
        emoji = "👑",
        recommendedTier = BossTier.NORMAL,
        dreadSide = emptySet(),
        heroSide = emptySet()
    ),
    ROGUE_RAID(
        label = "Rogue Raid",
        emoji = "🤝",
        recommendedTier = BossTier.NORMAL,
        dreadSide = setOf(VillainId.IRONFANG),
        heroSide = setOf(VillainId.CHRONO_VIPER)
    ),
    TWIN_SIEGE(
        label = "Twin Siege",
        emoji = "⚔️",
        recommendedTier = BossTier.HEROIC,
        dreadSide = setOf(VillainId.IRONFANG, VillainId.ASH_MONARCH),
        heroSide = emptySet()
    ),
    FULL_COUNCIL(
        label = "Full Council",
        emoji = "☠️",
        recommendedTier = BossTier.MYTHIC,
        dreadSide = setOf(VillainId.VOLT_TYRANT, VillainId.RUIN_TITAN, VillainId.MIRROR_WRAITH),
        heroSide = emptySet()
    )
}

data class CouncilDifficultySummary(
    val dreadAllies: List<VillainDefinition>,
    val heroAllies: List<VillainDefinition>,
    val effectiveHpMultiplier: Float,
    val effectiveAtkMultiplier: Float,
    val effectiveRewardMultiplier: Float,
    val threatScore: Int,
    val threatLabel: String,
    val threatColor: Color
)

object WarCouncilRules {
    const val MAX_DREAD_ALLIES = 3
    const val MAX_HERO_ALLIES = 2

    fun summarize(
        tier: BossTier,
        assignments: Map<VillainId, VillainSide>
    ): CouncilDifficultySummary {
        val dreadAllies = VILLAIN_ROSTER.filter { assignments[it.id] == VillainSide.DREAD_SIDE }
            .take(MAX_DREAD_ALLIES)
        val heroAllies = VILLAIN_ROSTER.filter { assignments[it.id] == VillainSide.HERO_SIDE }
            .take(MAX_HERO_ALLIES)

        val dreadHpBoost = dreadAllies.sumOf { it.dreadHpBonus.toDouble() }.toFloat()
        val dreadAtkBoost = dreadAllies.sumOf { it.dreadAtkBonus.toDouble() }.toFloat()
        val heroRelief = heroAllies.size * 0.05f

        val hpMult = (tier.hpMultiplier * (1f + dreadHpBoost - heroRelief)).coerceIn(0.75f, 2.25f)
        val atkMult = (tier.atkMultiplier * (1f + dreadAtkBoost - heroRelief * 0.6f)).coerceIn(0.75f, 1.95f)

        val dreadWeight = dreadAllies.sumOf { it.threatWeight }
        val heroWeight = heroAllies.sumOf { it.threatWeight }
        val rawReward = tier.rewardMultiplier + dreadAllies.size * 0.25f + dreadWeight * 0.05f - heroAllies.size * 0.15f
        val rewardMult = ((rawReward.coerceIn(0.70f, 3.25f)) * 100f).roundToInt() / 100f

        val tierScore = when (tier) {
            BossTier.NORMAL -> 1
            BossTier.HEROIC -> 3
            BossTier.MYTHIC -> 5
        }
        val threatScore = (tierScore + dreadWeight - (heroWeight / 2)).coerceIn(1, 10)
        val (label, color) = when {
            threatScore >= 9 -> "APOCALYPSE" to DoomViolet
            threatScore >= 7 -> "NIGHTMARE" to ActionCrimson
            threatScore >= 5 -> "DANGEROUS" to DoomAmber
            threatScore >= 3 -> "ELEVATED" to ActionGold
            else -> "STANDARD" to DoomEmerald
        }

        return CouncilDifficultySummary(
            dreadAllies = dreadAllies,
            heroAllies = heroAllies,
            effectiveHpMultiplier = hpMult,
            effectiveAtkMultiplier = atkMult,
            effectiveRewardMultiplier = rewardMult,
            threatScore = threatScore,
            threatLabel = label,
            threatColor = color
        )
    }
}
