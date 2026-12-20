package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ai.TauntMessage
import com.example.ai.TauntUiState
import com.example.ui.theme.AstralAccent
import com.example.ui.theme.AstralGlow
import com.example.ui.theme.AstralPrimary
import com.example.ui.theme.CapAccent
import com.example.ui.theme.CapGlow
import com.example.ui.theme.CapPrimary
import com.example.ui.theme.DoomAmber
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.DoomViolet
import com.example.ui.theme.DragonAccent
import com.example.ui.theme.DragonGlow
import com.example.ui.theme.DragonPrimary
import com.example.ui.theme.HexAccent
import com.example.ui.theme.HexGlow
import com.example.ui.theme.HexPrimary
import com.example.ui.theme.HulkAccent
import com.example.ui.theme.HulkGlow
import com.example.ui.theme.HulkPrimary
import com.example.ui.theme.IronManAccent
import com.example.ui.theme.IronManGlow
import com.example.ui.theme.IronManPrimary
import com.example.ui.theme.MBapuAccent
import com.example.ui.theme.MBapuGlow
import com.example.ui.theme.MBapuPrimary
import com.example.ui.theme.ModinoAccent
import com.example.ui.theme.ModinoGlow
import com.example.ui.theme.ModinoPrimary
import com.example.ui.theme.ObsidianAccent
import com.example.ui.theme.ObsidianGlow
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.SolarAccent
import com.example.ui.theme.SolarGlow
import com.example.ui.theme.SolarPrimary
import com.example.ui.theme.SpideyAccent
import com.example.ui.theme.SpideyGlow
import com.example.ui.theme.SpideyPrimary
import com.example.ui.theme.ThorAccent
import com.example.ui.theme.ThorGlow
import com.example.ui.theme.ThorPrimary
import com.example.ui.theme.TremapAccent
import com.example.ui.theme.TremapGlow
import com.example.ui.theme.TremapPrimary
import com.example.ui.theme.WidowAccent
import com.example.ui.theme.WidowGlow
import com.example.ui.theme.WidowPrimary

enum class HeroId {
    ALLOY_KNIGHT,
    AEGIS_SENTINEL,
    JARL_VOLT,
    TITAN_SMASH,
    NIGHT_RECLUSE,
    SILK_STRIKER,
    CRIMSON_HEX,
    OBSIDIAN_KING,
    DRAGON_FIST,
    ASTRAL_SAGE,
    SOLAR_FLARE,
    MODINO,
    MBAPU,
    TREMAP,
    DR_DREAD
}

data class HeroDefinition(
    val id: HeroId,
    val name: String,
    val alias: String,
    val emoji: String,
    val maxHp: Int,
    val attack: Int,
    val defense: Int,
    val specialName: String,
    val specialShort: String,
    val specialDescription: String,
    val specialCooldown: Int,
    val specialMultiplier: Float,
    val specialSoundWord: String,
    val primaryColor: Color,
    val accentColor: Color,
    val glowColor: Color,
    val attackName: String
)

val HERO_ROSTER: List<HeroDefinition> = listOf(
    HeroDefinition(
        id = HeroId.ALLOY_KNIGHT,
        name = "Nova Armor",
        alias = "Skyline Armor",
        emoji = "🤖",
        maxHp = 110,
        attack = 25,
        defense = 10,
        specialName = "Core Beam",
        specialShort = "CORE BEAM",
        specialDescription = "Massive piercing plasma lance that burns through 65% of shields.",
        specialCooldown = 3,
        specialMultiplier = 2.05f,
        specialSoundWord = "ZAP!",
        primaryColor = IronManPrimary,
        accentColor = IronManAccent,
        glowColor = IronManGlow,
        attackName = "Arc Lancer"
    ),
    HeroDefinition(
        id = HeroId.AEGIS_SENTINEL,
        name = "Star Shield",
        alias = "Bastion Vanguard",
        emoji = "🛡️",
        maxHp = 135,
        attack = 21,
        defense = 14,
        specialName = "Star Ricochet",
        specialShort = "RICOCHET",
        specialDescription = "Disc bounce strike that also braces you against Dread's next hit.",
        specialCooldown = 3,
        specialMultiplier = 1.75f,
        specialSoundWord = "CLANG!",
        primaryColor = CapPrimary,
        accentColor = CapAccent,
        glowColor = CapGlow,
        attackName = "Shield Bash"
    ),
    HeroDefinition(
        id = HeroId.JARL_VOLT,
        name = "Storm Lord",
        alias = "Thunder Sovereign",
        emoji = "⚡",
        maxHp = 128,
        attack = 27,
        defense = 10,
        specialName = "Thunderfall",
        specialShort = "THUNDER",
        specialDescription = "Sky-cracking volt slam that deals +28 bonus shield damage.",
        specialCooldown = 3,
        specialMultiplier = 2.15f,
        specialSoundWord = "KRAAK!",
        primaryColor = ThorPrimary,
        accentColor = ThorAccent,
        glowColor = ThorGlow,
        attackName = "Storm Strike"
    ),
    HeroDefinition(
        id = HeroId.TITAN_SMASH,
        name = "Green Titan",
        alias = "Emerald Juggernaut",
        emoji = "💪",
        maxHp = 158,
        attack = 30,
        defense = 8,
        specialName = "Shockwave Clap",
        specialShort = "SMASH!",
        specialDescription = "Earth-shattering shockwave with colossal raw impact damage.",
        specialCooldown = 4,
        specialMultiplier = 2.35f,
        specialSoundWord = "SMASH!",
        primaryColor = HulkPrimary,
        accentColor = HulkAccent,
        glowColor = HulkGlow,
        attackName = "Quake Fist"
    ),
    HeroDefinition(
        id = HeroId.NIGHT_RECLUSE,
        name = "Red Shadow",
        alias = "Phantom Agent",
        emoji = "🗡️",
        maxHp = 102,
        attack = 26,
        defense = 8,
        specialName = "Volt Sting",
        specialShort = "STING",
        specialDescription = "Fast shock combo that weakens Dread's attack by 25% for 2 turns.",
        specialCooldown = 2,
        specialMultiplier = 1.65f,
        specialSoundWord = "BZZT!",
        primaryColor = WidowPrimary,
        accentColor = WidowAccent,
        glowColor = WidowGlow,
        attackName = "Pulse Baton"
    ),
    HeroDefinition(
        id = HeroId.SILK_STRIKER,
        name = "Silk Runner",
        alias = "Rooftop Acrobat",
        emoji = "🕸️",
        maxHp = 108,
        attack = 23,
        defense = 10,
        specialName = "Line Slam",
        specialShort = "SILK SLAM",
        specialDescription = "Grapple slam that lets you evade 60% of Dread's next attack.",
        specialCooldown = 2,
        specialMultiplier = 1.72f,
        specialSoundWord = "ZIP!",
        primaryColor = SpideyPrimary,
        accentColor = SpideyAccent,
        glowColor = SpideyGlow,
        attackName = "Vault Kick"
    ),
    HeroDefinition(
        id = HeroId.CRIMSON_HEX,
        name = "Crimson Hex",
        alias = "Chaos Weaver",
        emoji = "🔮",
        maxHp = 106,
        attack = 29,
        defense = 8,
        specialName = "Chaos Hex",
        specialShort = "HEX!",
        specialDescription = "Reality-warping hex blast that pierces 55% of shields and weakens Dread.",
        specialCooldown = 3,
        specialMultiplier = 2.08f,
        specialSoundWord = "HEX!",
        primaryColor = HexPrimary,
        accentColor = HexAccent,
        glowColor = HexGlow,
        attackName = "Crimson Bolt"
    ),
    HeroDefinition(
        id = HeroId.OBSIDIAN_KING,
        name = "Obsidian King",
        alias = "Royal Protector",
        emoji = "🐆",
        maxHp = 130,
        attack = 25,
        defense = 13,
        specialName = "Kinetic Roar",
        specialShort = "ROAR!",
        specialDescription = "Kinetic claw surge that unleashes stored power and raises guard.",
        specialCooldown = 3,
        specialMultiplier = 1.88f,
        specialSoundWord = "SLASH!",
        primaryColor = ObsidianPrimary,
        accentColor = ObsidianAccent,
        glowColor = ObsidianGlow,
        attackName = "Royal Claw"
    ),
    HeroDefinition(
        id = HeroId.DRAGON_FIST,
        name = "Dragon Fist",
        alias = "Ring Master",
        emoji = "🐉",
        maxHp = 124,
        attack = 27,
        defense = 11,
        specialName = "Ten Rings",
        specialShort = "RINGS!",
        specialDescription = "Blazing golden-ring flurry with high impact on a fast 2-turn cooldown.",
        specialCooldown = 2,
        specialMultiplier = 1.82f,
        specialSoundWord = "WHOOSH!",
        primaryColor = DragonPrimary,
        accentColor = DragonAccent,
        glowColor = DragonGlow,
        attackName = "Jade Palm"
    ),
    HeroDefinition(
        id = HeroId.ASTRAL_SAGE,
        name = "Astral Sage",
        alias = "Time Mystic",
        emoji = "🌀",
        maxHp = 114,
        attack = 24,
        defense = 11,
        specialName = "Portal Rift",
        specialShort = "RIFT!",
        specialDescription = "Mystic rift strike that restores 18 HP and weakens Dread for 2 turns.",
        specialCooldown = 3,
        specialMultiplier = 1.72f,
        specialSoundWord = "WARP!",
        primaryColor = AstralPrimary,
        accentColor = AstralAccent,
        glowColor = AstralGlow,
        attackName = "Rune Whip"
    ),
    HeroDefinition(
        id = HeroId.SOLAR_FLARE,
        name = "Solar Flare",
        alias = "Cosmic Striker",
        emoji = "☄️",
        maxHp = 126,
        attack = 28,
        defense = 10,
        specialName = "Nova Burst",
        specialShort = "NOVA!",
        specialDescription = "Blazing cosmic dive that pierces 50% of shields with searing force.",
        specialCooldown = 3,
        specialMultiplier = 2.02f,
        specialSoundWord = "KABOOM!",
        primaryColor = SolarPrimary,
        accentColor = SolarAccent,
        glowColor = SolarGlow,
        attackName = "Star Punch"
    ),
    HeroDefinition(
        id = HeroId.MODINO,
        name = "Modino",
        alias = "Bonus Champion",
        emoji = "🪷",
        maxHp = 122,
        attack = 23,
        defense = 11,
        specialName = "Lotus Surge",
        specialShort = "LOTUS",
        specialDescription = "Focused saffron blast that also restores 16 HP.",
        specialCooldown = 3,
        specialMultiplier = 1.78f,
        specialSoundWord = "OM!",
        primaryColor = ModinoPrimary,
        accentColor = ModinoAccent,
        glowColor = ModinoGlow,
        attackName = "Radiant Palm"
    ),
    HeroDefinition(
        id = HeroId.MBAPU,
        name = "mBapu",
        alias = "Bonus Champion",
        emoji = "🕊️",
        maxHp = 142,
        attack = 19,
        defense = 15,
        specialName = "Peace Shield",
        specialShort = "PEACE",
        specialDescription = "Weakens Dread for 2 turns, braces guard, and heals 12 HP.",
        specialCooldown = 3,
        specialMultiplier = 1.45f,
        specialSoundWord = "CALM!",
        primaryColor = MBapuPrimary,
        accentColor = MBapuAccent,
        glowColor = MBapuGlow,
        attackName = "Truth Wave"
    ),
    HeroDefinition(
        id = HeroId.TREMAP,
        name = "Tremap",
        alias = "Bonus Champion",
        emoji = "🏛️",
        maxHp = 136,
        attack = 25,
        defense = 12,
        specialName = "Golden Wall",
        specialShort = "WALL!",
        specialDescription = "Towering impact strike that raises a heavy wall guard.",
        specialCooldown = 3,
        specialMultiplier = 1.82f,
        specialSoundWord = "HUGE!",
        primaryColor = TremapPrimary,
        accentColor = TremapAccent,
        glowColor = TremapGlow,
        attackName = "Tower Slam"
    ),
    HeroDefinition(
        id = HeroId.DR_DREAD,
        name = "Dr. Dread",
        alias = "Rogue Sovereign",
        emoji = "👑",
        maxHp = 132,
        attack = 28,
        defense = 12,
        specialName = "Dread Eclipse",
        specialShort = "ECLIPSE",
        specialDescription = "Mirror-sorcerer blast that pierces 55% of shields, weakens Dread, and heals 14 HP.",
        specialCooldown = 3,
        specialMultiplier = 2.04f,
        specialSoundWord = "CROWN!",
        primaryColor = DoomEmerald,
        accentColor = DoomAmber,
        glowColor = DoomViolet,
        attackName = "Iron Hex"
    )
)

enum class BossPhase(
    val number: Int,
    val arcLabel: String,
    val location: String,
    val title: String,
    val arcStory: String,
    val bannerLine: String,
    val accentColor: Color,
    val dialogues: List<String>
) {
    PHASE_1(
        number = 1,
        arcLabel = "ARC I",
        location = "World Capitals",
        title = "MONARCH OF DRAKONIA",
        arcStory = "Armored drones silenced every city sky. Lord Dread claims Earth's throne.",
        bannerLine = "All kneel before the iron crown!",
        accentColor = DoomEmerald,
        dialogues = listOf(
            "\"Every capital already bowed. Why stand alone?\"",
            "\"Your strength is loud—mine is absolute.\"",
            "\"This throne was forged in silence and steel.\""
        )
    ),
    PHASE_2(
        number = 2,
        arcLabel = "ARC II",
        location = "Iron Citadel",
        title = "RUNEFORGED ARMOR",
        arcStory = "At 66% HP, Lord Dread retreats into his storming citadel and raises runic wards.",
        bannerLine = "DRAKONIAN BARRIER & BOLTS UNLOCKED!",
        accentColor = DoomAmber,
        dialogues = listOf(
            "\"Enough games! Behold the citadel's barrier!\"",
            "\"Runes and plasma obey one sovereign—me!\"",
            "\"My shields have outlived fallen kingdoms.\""
        )
    ),
    PHASE_3(
        number = 3,
        arcLabel = "ARC III",
        location = "Sky Fortress",
        title = "EMPEROR DREAD",
        arcStory = "At 33% HP, the sky splits crimson-violet as Dread unleashes his final decree.",
        bannerLine = "ECLIPSE BEAM & AEGIS BARRIER!",
        accentColor = DoomViolet,
        dialogues = listOf(
            "\"If I fall, the heavens tremble with me!\"",
            "\"Witness the final arc of your resistance!\"",
            "\"No shield, no hero, no dawn stops this beam!\""
        )
    )
}

enum class GameScreen {
    CHARACTER_SELECT,
    BOSS_RUSH,
    STICKER_VAULT,
    CHARACTER_LOUNGE,
    BATTLE,
    VICTORY,
    DEFEAT
}

enum class LogTone {
    PLAYER_ATTACK,
    PLAYER_SPECIAL,
    PLAYER_DEFEND,
    PLAYER_ITEM,
    BOSS_ATTACK,
    BOSS_SHIELD,
    BOSS_DIALOGUE,
    PHASE_SHIFT,
    SYSTEM
}

enum class BossTier(
    val label: String,
    val hpMultiplier: Float,
    val atkMultiplier: Float,
    val rewardMultiplier: Float
) {
    NORMAL("NORMAL", 1.0f, 1.0f, 1.0f),
    HEROIC("HEROIC", 1.25f, 1.18f, 1.45f),
    MYTHIC("MYTHIC", 1.55f, 1.35f, 2.0f)
}

enum class BossIntent(
    val label: String,
    val emoji: String
) {
    STRIKE("STRIKE", "⚔️"),
    HEAVY("HEAVY!", "💥"),
    BARRIER("SHIELD", "🛡️"),
    DRAIN("DRAIN", "🩸")
}

enum class RpgItem(
    val label: String,
    val shortEffect: String,
    val emoji: String
) {
    MEDKIT("Medkit", "+38% HP", "🧪"),
    ENERGY_CELL("Cell", "Special Ready", "⚡"),
    POWER_TONIC("Tonic", "+30% ATK 2T", "🔥")
}

data class BattleInventory(
    val medkits: Int = 2,
    val energyCells: Int = 1,
    val powerTonics: Int = 1
) {
    val totalItems: Int get() = medkits + energyCells + powerTonics

    fun countOf(item: RpgItem): Int = when (item) {
        RpgItem.MEDKIT -> medkits
        RpgItem.ENERGY_CELL -> energyCells
        RpgItem.POWER_TONIC -> powerTonics
    }

    fun consume(item: RpgItem): BattleInventory = when (item) {
        RpgItem.MEDKIT -> copy(medkits = (medkits - 1).coerceAtLeast(0))
        RpgItem.ENERGY_CELL -> copy(energyCells = (energyCells - 1).coerceAtLeast(0))
        RpgItem.POWER_TONIC -> copy(powerTonics = (powerTonics - 1).coerceAtLeast(0))
    }

    fun addBundle(
        addMedkits: Int = 0,
        addCells: Int = 0,
        addTonics: Int = 0,
        maxPerItem: Int = 9
    ): BattleInventory = copy(
        medkits = (medkits + addMedkits).coerceIn(0, maxPerItem),
        energyCells = (energyCells + addCells).coerceIn(0, maxPerItem),
        powerTonics = (powerTonics + addTonics).coerceIn(0, maxPerItem)
    )
}

data class HeroProgress(
    val level: Int = 1,
    val xp: Int = 0
) {
    val xpToNextLevel: Int get() = 80 + (level - 1) * 45
    val bonusHp: Int get() = (level - 1) * 12
    val bonusAttack: Int get() = (level - 1) * 3
    val bonusDefense: Int get() = (level - 1) * 1

    val xpRatio: Float get() = (xp.toFloat() / xpToNextLevel.toFloat()).coerceIn(0f, 1f)

    fun addXp(amount: Int): Pair<HeroProgress, Boolean> {
        var currLevel = level
        var currXp = xp + amount.coerceAtLeast(0)
        var leveledUp = false
        while (currLevel < MAX_LEVEL) {
            val need = 80 + (currLevel - 1) * 45
            if (currXp >= need) {
                currXp -= need
                currLevel++
                leveledUp = true
            } else {
                break
            }
        }
        return HeroProgress(currLevel, currXp) to leveledUp
    }

    companion object {
        const val MAX_LEVEL = 20
    }
}

data class BattleReward(
    val xpEarned: Int,
    val goldEarned: Int,
    val goldBreakdown: String = "",
    val leveledUp: Boolean,
    val newLevel: Int,
    val rank: String,
    val rushWaveCleared: Int = 0,
    val mutatorBadge: String? = null
)

data class BattleLogEntry(
    val id: Long,
    val text: String,
    val tone: LogTone
)

enum class PopupTarget {
    PLAYER,
    BOSS
}

data class FloatingPopup(
    val id: Long,
    val text: String,
    val color: Color,
    val target: PopupTarget
)

data class ComicBurst(
    val id: Long,
    val word: String,
    val color: Color,
    val target: PopupTarget
)

enum class ProjectileSide {
    NONE,
    PLAYER_TO_BOSS,
    BOSS_TO_PLAYER
}

data class PlayerBattleState(
    val hero: HeroDefinition,
    val level: Int = 1,
    val equippedWeapon: ShopWeapon? = null,
    val effectiveAttack: Int = hero.attack,
    val effectiveDefense: Int = hero.defense,
    val hp: Int,
    val maxHp: Int,
    val specialCooldownRemaining: Int = 0,
    val isDefending: Boolean = false,
    val hasGuardBuff: Boolean = false,
    val dodgeBuffActive: Boolean = false,
    val attackBuffTurns: Int = 0,
    val inventory: BattleInventory = BattleInventory(),
    val isLunging: Boolean = false,
    val hitFlash: Boolean = false,
    val lastMoveName: String = ""
) {
    val isSpecialReady: Boolean get() = specialCooldownRemaining == 0
    val hpRatio: Float get() = if (maxHp > 0) (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f) else 0f
}

data class BossBattleState(
    val name: String = "Lord Dread",
    val tier: BossTier = BossTier.NORMAL,
    val hp: Int = MAX_HP,
    val maxHp: Int = MAX_HP,
    val shield: Int = 0,
    val maxShield: Int = 0,
    val phase: BossPhase = BossPhase.PHASE_1,
    val nextIntent: BossIntent = BossIntent.STRIKE,
    val weakenedTurns: Int = 0,
    val shieldCooldown: Int = 0,
    val dreadAllies: List<VillainDefinition> = emptyList(),
    val heroAllies: List<VillainDefinition> = emptyList(),
    val activeMutator: BattleMutator = BattleMutator.NONE,
    val isBossRush: Boolean = false,
    val rushWave: Int = 1,
    val rewardMultiplier: Float = tier.rewardMultiplier,
    val isLunging: Boolean = false,
    val hitFlash: Boolean = false,
    val lastMoveName: String = ""
) {
    val hpRatio: Float get() = if (maxHp > 0) (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f) else 0f
    val phase2Threshold: Int get() = (maxHp * 0.66f).toInt()
    val phase3Threshold: Int get() = (maxHp * 0.33f).toInt()
    val shieldRatio: Float
        get() = if (maxShield > 0) (shield.toFloat() / maxShield.toFloat()).coerceIn(0f, 1f) else 0f

    companion object {
        const val MAX_HP = 360
        const val PHASE_2_THRESHOLD = 237 // 66% of base 360 HP
        const val PHASE_3_THRESHOLD = 118 // 33% of base 360 HP
    }
}

data class BattleStats(
    val turnsTaken: Int = 0,
    val totalDamageDealt: Int = 0,
    val totalDamageBlocked: Int = 0,
    val specialsUsed: Int = 0,
    val itemsUsed: Int = 0,
    val shieldsBroken: Int = 0,
    val critsLanded: Int = 0,
    val unusedSpecialTurns: Int = 0,
    val hitsIntoShieldWithoutSpecial: Int = 0,
    val attackedAtLowHpWithMedkit: Int = 0,
    val highestPhaseReached: Int = 1
)

data class GameUiState(
    val screen: GameScreen = GameScreen.CHARACTER_SELECT,
    val selectedHeroId: HeroId = HeroId.ALLOY_KNIGHT,
    val selectedTier: BossTier = BossTier.NORMAL,
    val councilAssignments: Map<VillainId, VillainSide> = emptyMap(),
    val showCouncilDialog: Boolean = false,
    val councilFeedback: String? = null,
    val heroProgress: Map<HeroId, HeroProgress> = emptyMap(),
    val totalGold: Int = 100,
    val ownedWeapons: Set<ShopWeaponId> = emptySet(),
    val equippedWeaponId: ShopWeaponId? = null,
    val ownedStickers: Set<StickerId> = setOf(StickerId.FREE_SMIRK),
    val equippedStickerId: StickerId = StickerId.FREE_SMIRK,
    val stickerFeedback: String? = null,
    val stickerPreviewMood: ReactionMood = ReactionMood.SMIRK,
    val stickerPreviewPopup: String? = null,
    val todayMutatorEnabled: Boolean = false,
    val todayMutator: BattleMutator = DailyMutatorSchedule.todayMutator(),
    val isBossRushActive: Boolean = false,
    val rushWave: Int = 1,
    val rushBestStreak: Int = 0,
    val rushCarryHpRatio: Float = 1f,
    val loungeSelectedCharId: String = "lord_dread",
    val loungeHistories: Map<String, List<LoungeChatMessage>> = emptyMap(),
    val loungeUiState: LoungeUiState = LoungeUiState.Idle,
    val loungeMood: ReactionMood = ReactionMood.SMIRK,
    val loungePatternLabel: String = "READY TO CHAT",
    val stashedInventory: BattleInventory = BattleInventory(),
    val showShopDialog: Boolean = false,
    val shopFeedback: String? = null,
    val lastReward: BattleReward? = null,
    val endVerdictState: EndVerdictState = EndVerdictState.Idle,
    val showItemPouch: Boolean = false,
    val showTauntDialog: Boolean = false,
    val tauntMessages: List<TauntMessage> = emptyList(),
    val tauntUiState: TauntUiState = TauntUiState.Idle,
    val player: PlayerBattleState? = null,
    val boss: BossBattleState = BossBattleState(),
    val log: List<BattleLogEntry> = emptyList(),
    val isPlayerTurn: Boolean = true,
    val isAnimating: Boolean = false,
    val shakeCounter: Int = 0,
    val shakeIntensity: Float = 1f,
    val activePopup: FloatingPopup? = null,
    val activeBurst: ComicBurst? = null,
    val phaseBanner: BossPhase? = null,
    val projectileSide: ProjectileSide = ProjectileSide.NONE,
    val projectileColor: Color = IronManGlow,
    val playerBanger: String? = null,
    val bossDialogue: String? = null,
    val playerMood: ReactionMood = ReactionMood.IDLE,
    val bossMood: ReactionMood = ReactionMood.IDLE,
    val sfxEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val stats: BattleStats = BattleStats()
) {
    val selectedHero: HeroDefinition
        get() = HERO_ROSTER.first { it.id == selectedHeroId }

    val equippedWeapon: ShopWeapon?
        get() = equippedWeaponId?.let { id -> SHOP_WEAPONS.firstOrNull { it.id == id } }

    val equippedSticker: SmugSticker
        get() = SMUG_STICKERS.firstOrNull { it.id == equippedStickerId } ?: SMUG_STICKERS.first()

    val selectedLoungeCharacter: LoungeCharacter
        get() = CharacterLoungeRoster.findById(loungeSelectedCharId)

    val councilSummary: CouncilDifficultySummary
        get() = WarCouncilRules.summarize(selectedTier, councilAssignments)

    fun progressOf(heroId: HeroId): HeroProgress = heroProgress[heroId] ?: HeroProgress()
}
