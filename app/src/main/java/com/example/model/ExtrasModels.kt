package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionGold
import com.example.ui.theme.DoomAmber
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.DoomShieldCyan
import com.example.ui.theme.DoomViolet
import java.time.LocalDate
import kotlin.math.abs

enum class AudioStingKind(val label: String) {
    SMUG_CHIME("Smug Chime"),
    RIMSHOT("Rimshot"),
    AIRHORN("Airhorn"),
    WHOOSH_LAUGH("Maniac Laugh"),
    BOING_FAIL("Clunk Boing"),
    GONG_FLEX("Champion Gong")
}

enum class StickerId {
    FREE_SMIRK,
    CLOWNED,
    TOO_EASY,
    BIG_BRAIN,
    NO_CAP,
    CRY_HARDER,
    CROWN_GAP
}

data class SmugSticker(
    val id: StickerId,
    val name: String,
    val popupWord: String,
    val emoji: String,
    val costGold: Int,
    val mood: ReactionMood,
    val sting: AudioStingKind,
    val accentColor: Color,
    val tagline: String
)

val SMUG_STICKERS: List<SmugSticker> = listOf(
    SmugSticker(
        id = StickerId.FREE_SMIRK,
        name = "Classic Smirk",
        popupWord = "HEH!",
        emoji = "😏",
        costGold = 0,
        mood = ReactionMood.SMIRK,
        sting = AudioStingKind.SMUG_CHIME,
        accentColor = DoomEmerald,
        tagline = "Starter smug snicker pose with subtle chime."
    ),
    SmugSticker(
        id = StickerId.CLOWNED,
        name = "Clowned!",
        popupWord = "CLOWNED!",
        emoji = "🤡",
        costGold = 45,
        mood = ReactionMood.LAUGH,
        sting = AudioStingKind.BOING_FAIL,
        accentColor = ActionCrimson,
        tagline = "Comic boing sting when Dread whiffs hard."
    ),
    SmugSticker(
        id = StickerId.TOO_EASY,
        name = "Too Easy",
        popupWord = "TOO EASY!",
        emoji = "😎",
        costGold = 60,
        mood = ReactionMood.COOL,
        sting = AudioStingKind.AIRHORN,
        accentColor = ActionGold,
        tagline = "Hype airhorn pop-up on crits and specials."
    ),
    SmugSticker(
        id = StickerId.BIG_BRAIN,
        name = "Big Brain",
        popupWord = "4D CHESS!",
        emoji = "🧠",
        costGold = 70,
        mood = ReactionMood.SMIRK,
        sting = AudioStingKind.RIMSHOT,
        accentColor = DoomShieldCyan,
        tagline = "Snappy rimshot cue for genius shield breaks."
    ),
    SmugSticker(
        id = StickerId.NO_CAP,
        name = "No Mercy",
        popupWord = "OUTPLAYED!",
        emoji = "🔥",
        costGold = 85,
        mood = ReactionMood.RAGE,
        sting = AudioStingKind.WHOOSH_LAUGH,
        accentColor = DoomAmber,
        tagline = "Mischievous laugh wave over glowing comic burst."
    ),
    SmugSticker(
        id = StickerId.CRY_HARDER,
        name = "Drama Queen",
        popupWord = "CRY HARDER!",
        emoji = "😭",
        costGold = 95,
        mood = ReactionMood.CRY,
        sting = AudioStingKind.BOING_FAIL,
        accentColor = DoomViolet,
        tagline = "Maximum emotional damage sticker pop-up."
    ),
    SmugSticker(
        id = StickerId.CROWN_GAP,
        name = "Crown Gap",
        popupWord = "CROWN GAP!",
        emoji = "👑",
        costGold = 120,
        mood = ReactionMood.FLEX,
        sting = AudioStingKind.GONG_FLEX,
        accentColor = ActionCobalt,
        tagline = "Royal gong resonance fit for the final boss."
    )
)

enum class BattleMutator(
    val title: String,
    val emoji: String,
    val shortBadge: String,
    val description: String,
    val rewardBonusMultiplier: Float,
    val accentColor: Color
) {
    NONE(
        title = "Classic Rules",
        emoji = "⚔️",
        shortBadge = "STD",
        description = "Pure turn-based duel against Lord Dread with standard rules.",
        rewardBonusMultiplier = 1.0f,
        accentColor = DoomEmerald
    ),
    DOUBLE_SPEED(
        title = "Double Speed",
        emoji = "⚡",
        shortBadge = "2X SPD",
        description = "Both fighters strike +35% harder and Special cooldowns recharge faster!",
        rewardBonusMultiplier = 1.35f,
        accentColor = ActionGold
    ),
    FRAGILE_SHIELDS(
        title = "Fragile Shields",
        emoji = "🧊",
        shortBadge = "GLASS",
        description = "Boss barriers are 45% weaker—shatter them for +25 bonus gold each!",
        rewardBonusMultiplier = 1.25f,
        accentColor = DoomShieldCyan
    ),
    CRIT_ONLY(
        title = "Crit Frenzy",
        emoji = "🎯",
        shortBadge = "CRITS",
        description = "50% crit chance with massive 1.85x crits, but non-crits hit 25% softer.",
        rewardBonusMultiplier = 1.45f,
        accentColor = ActionCrimson
    ),
    VAMPIRE_ECHO(
        title = "Vampire Echo",
        emoji = "🩸",
        shortBadge = "SIPHON",
        description = "Both hero and Lord Dread drain 15% of every hit back as HP.",
        rewardBonusMultiplier = 1.30f,
        accentColor = DoomViolet
    )
}

object DailyMutatorSchedule {
    private val rotatingMutators = listOf(
        BattleMutator.DOUBLE_SPEED,
        BattleMutator.FRAGILE_SHIELDS,
        BattleMutator.CRIT_ONLY,
        BattleMutator.VAMPIRE_ECHO
    )

    fun mutatorForDay(epochDay: Long): BattleMutator {
        val index = abs(epochDay % rotatingMutators.size).toInt()
        return rotatingMutators[index]
    }

    fun todayMutator(): BattleMutator = mutatorForDay(LocalDate.now().toEpochDay())

    fun rushWaveMutator(wave: Int): BattleMutator {
        if (wave <= 1) return BattleMutator.NONE
        val index = (wave - 2) % rotatingMutators.size
        return rotatingMutators[index]
    }

    fun rushStreakMultiplier(wave: Int): Float = (1f + (wave - 1).coerceAtLeast(0) * 0.25f)
}

data class LoungeCharacter(
    val id: String,
    val displayName: String,
    val roleLabel: String,
    val emoji: String,
    val isVillain: Boolean,
    val heroId: HeroId?,
    val primaryColor: Color,
    val accentColor: Color,
    val greeting: String,
    val personaStyle: String,
    val quickPrompts: List<String>
)

data class LoungeChatMessage(
    val id: Long,
    val isCharacter: Boolean,
    val text: String
)

sealed interface LoungeUiState {
    data object Idle : LoungeUiState
    data class Streaming(val partialText: String) : LoungeUiState
    data class Error(val message: String) : LoungeUiState
}

object CharacterLoungeRoster {
    val ALL: List<LoungeCharacter> by lazy {
        val lordDread = LoungeCharacter(
            id = "lord_dread",
            displayName = "Lord Dread",
            roleLabel = "Boss • Drakonia Monarch",
            emoji = "👑",
            isVillain = true,
            heroId = null,
            primaryColor = DoomEmerald,
            accentColor = ActionGold,
            greeting = "Ah, another brave challenger knocking on my throne room door. Impress me before I turn you into a footstool.",
            personaStyle = "Theatrical, arrogant, razor-witted sorcerer-monarch who respects clever comebacks and mocks weak excuses.",
            quickPrompts = listOf(
                "Why do you wear a metal mask?",
                "Rate my fighting style honestly.",
                "Any chance you'll surrender?"
            )
        )

        val heroes = HERO_ROSTER.map { hero ->
            LoungeCharacter(
                id = hero.id.name.lowercase(),
                displayName = hero.name,
                roleLabel = "Hero • ${hero.alias}",
                emoji = hero.emoji,
                isVillain = false,
                heroId = hero.id,
                primaryColor = hero.primaryColor,
                accentColor = hero.accentColor,
                greeting = defaultGreetingFor(hero),
                personaStyle = defaultPersonaFor(hero),
                quickPrompts = listOf(
                    "Give me your best hype talk!",
                    "How do I beat Lord Dread?",
                    "Tell me a secret about your powers."
                )
            )
        }

        val councilVillains = VILLAIN_ROSTER.take(3).map { v ->
            LoungeCharacter(
                id = "villain_${v.id.name.lowercase()}",
                displayName = v.name,
                roleLabel = "Council Villain • ${v.title}",
                emoji = v.emoji,
                isVillain = true,
                heroId = null,
                primaryColor = v.accentColor,
                accentColor = ActionGold,
                greeting = "Keep your voice down. Do you want a deal with Lord Dread, or are you recruiting me to betray him?",
                personaStyle = "Sly, mercenary comic-book villain (${v.title}) who treats battles like business and loves witty banter.",
                quickPrompts = listOf(
                    "Why would you betray Lord Dread?",
                    "What's your deadliest trick?",
                    "Give me a battle tip."
                )
            )
        }

        listOf(lordDread) + heroes + councilVillains
    }

    fun findById(id: String): LoungeCharacter = ALL.firstOrNull { it.id == id } ?: ALL.first()

    private fun defaultGreetingFor(hero: HeroDefinition): String = when (hero.id) {
        HeroId.ALLOY_KNIGHT -> "Suit's humming, coffee's hot, ego's maxed. What's the play, boss?"
        HeroId.AEGIS_SENTINEL -> "Shield's strapped and ready. Pull up a chair—strategy wins fights before the first punch."
        HeroId.JARL_VOLT -> "By the roaring clouds! Speak quickly, mortal—the storm is itching for a worthy duel!"
        HeroId.TITAN_SMASH -> "Me sit down? Fine... but chair better be strong. Wanna talk smash tactics?"
        HeroId.NIGHT_RECLUSE -> "You noticed I was here. Good instincts. Keep talking—what do you need?"
        HeroId.SILK_STRIKER -> "Hey! Hanging upside down from the rafters—mind if we chat before Dread throws another speech?"
        HeroId.CRIMSON_HEX -> "Careful with your wishes around me. Hexes listen closer than people do."
        HeroId.OBSIDIAN_KING -> "Welcome, ally. A calm mind strikes sharper than any royal claw."
        HeroId.DRAGON_FIST -> "Breathe steady. Every combo begins with balance—what's on your mind?"
        HeroId.ASTRAL_SAGE -> "I already checked 400 timelines of this chat. Good news: you picked the fun one."
        HeroId.SOLAR_FLARE -> "Ready to go cosmic? Ask fast before I launch into orbit!"
        HeroId.MODINO -> "Strength without focus scatters like dust. Tell me what you aim to achieve!"
        HeroId.MBAPU -> "A calm spirit disarms even the loudest tyrant. Walk with me in thought, friend."
        HeroId.TREMAP -> "Tremendous meeting! Nobody talks strategy better than me—believe me, everybody says so!"
        HeroId.DR_DREAD -> "Heh... finally someone smart enough to talk to the REAL mastermind. Go on, dazzle me."
    }

    private fun defaultPersonaFor(hero: HeroDefinition): String = when (hero.id) {
        HeroId.ALLOY_KNIGHT -> "Snarky, confident tech-genius pilot in high-tech armor who loves sharp jokes and upgrades."
        HeroId.AEGIS_SENTINEL -> "Steady, inspiring tactician with old-school grit and dry humor."
        HeroId.JARL_VOLT -> "Boisterous, joyful thunder sovereign who speaks dramatically and loves thunder metaphors."
        HeroId.TITAN_SMASH -> "Short-sentence powerhouse who's surprisingly funny, blunt, and obsessed with smashing."
        HeroId.NIGHT_RECLUSE -> "Cool, dry-witted stealth operative who drops sharp tactical observations."
        HeroId.SILK_STRIKER -> "Quick-talking, playful rooftop acrobat who jokes constantly under pressure."
        HeroId.CRIMSON_HEX -> "Intense, mystical chaos mage with smug confidence and reality-bending metaphors."
        HeroId.OBSIDIAN_KING -> "Regal, composed warrior-king with sharp tactical wisdom and quiet wit."
        HeroId.DRAGON_FIST -> "Disciplined yet playful martial arts champion who loves ring/balance metaphors."
        HeroId.ASTRAL_SAGE -> "Sarcastic time-traveling mystic who teases people about alternate timelines."
        HeroId.SOLAR_FLARE -> "Bold, energetic cosmic pilot who loves bold dares and starlight puns."
        HeroId.MODINO -> "Energetic, focused champion speaking with inspiring rhythm and calm confidence."
        HeroId.MBAPU -> "Gentle, witty pacifist strategist who disarms arrogance with peaceful irony."
        HeroId.TREMAP -> "Over-the-top boastful showman who calls everything 'tremendous', 'huge', and 'the best'."
        HeroId.DR_DREAD -> "Playful smug rival sorcerer-tactician with sharp manhua-style confidence and :3 humor."
    }
}
