package com.example.model

import kotlin.random.Random

enum class ReactionMood {
    IDLE,
    SMIRK,
    ATTACK,
    HURT,
    LAUGH,
    FLEX,
    PANIC,
    RAGE,
    SHOCK,
    CRY,
    COOL
}

data class HeroBangerPack(
    val attacks: List<String>,
    val specials: List<String>,
    val defends: List<String>
)

/**
 * 100% original, copyright-free offline banger vault and signature lines.
 * Powers instant post-attack mocks, low-network/offline taunt replies, and offline
 * Reversed Insanity post-fight roasts so the game stays hilarious even with zero signal.
 */
object CharacterBangers {

    private val heroPacks: Map<HeroId, HeroBangerPack> = mapOf(
        HeroId.ALLOY_KNIGHT to HeroBangerPack(
            attacks = listOf(
                "Suit calibrated. You're obsolete!",
                "Billionaire-grade voltage, free of charge.",
                "Tell your drones to take notes!",
                "Hehehe, didn't even crease the paint."
            ),
            specials = listOf(
                "All power to the chest—lights out, Dread!",
                "Peak engineering beats ancient drama!",
                "Headline act coming right through!"
            ),
            defends = listOf(
                "Polish that dent—it's designer alloy.",
                "Cute laser. Did it come with batteries?"
            )
        ),
        HeroId.AEGIS_SENTINEL to HeroBangerPack(
            attacks = listOf(
                "I can do this all night!",
                "Stand tall, hit harder!",
                "That disc always returns with interest!",
                "Still standing—what's your excuse?"
            ),
            specials = listOf(
                "Wrong side of the shield, tyrant!",
                "One throw, zero excuses!",
                "Try conquering this angle!"
            ),
            defends = listOf(
                "Steady feet, unbreakable wall.",
                "Nice swing—missed the whole era."
            )
        ),
        HeroId.JARL_VOLT to HeroBangerPack(
            attacks = listOf(
                "The sky holds a grudge today!",
                "Feel the forecast personally!",
                "Thunder never knocks twice!",
                "Oops—charged your ego to zero."
            ),
            specials = listOf(
                "Bring me a bigger crown to crack!",
                "Storm's verdict: guilty!",
                "Listen—even your fortress shook!"
            ),
            defends = listOf(
                "Lightning refuses to bow!",
                "Just static fuzz on my cloak."
            )
        ),
        HeroId.TITAN_SMASH to HeroBangerPack(
            attacks = listOf(
                "Smash first, math never!",
                "Oops—did I dent your ego?",
                "Tiny metal man bounce real far!",
                "Heh, softer than warm butter!"
            ),
            specials = listOf(
                "BIG CLAP! BAD DAY FOR DREAD!",
                "Earth shook—your turn to cry!",
                "Nobody stronger! Nobody louder!"
            ),
            defends = listOf(
                "Barely a tickle!",
                "Green skin tougher than iron!"
            )
        ),
        HeroId.NIGHT_RECLUSE to HeroBangerPack(
            attacks = listOf(
                "Blink and lose your turn.",
                "Clean form, messy impact.",
                "Your armor's got blind spots!",
                "Too loud, monarch. Way too slow."
            ),
            specials = listOf(
                "Zero sound. Maximum sting!",
                "Consider that plan sabotaged.",
                "You're wide open, Your Highness."
            ),
            defends = listOf(
                "Reading you was too easy.",
                "Try hitting where I actually am."
            )
        ),
        HeroId.SILK_STRIKER to HeroBangerPack(
            attacks = listOf(
                "Watch the ceiling, boss!",
                "Friendly knock—hard landing!",
                "Is that cape dry-clean only?",
                "Wait, did my shoe scuff your ego?"
            ),
            specials = listOf(
                "Gravity called—you owe it rent!",
                "Zip, flip, smack! Five stars!",
                "Wait till my group chat hears this!"
            ),
            defends = listOf(
                "Whoa, close shave! Still handsome!",
                "My reflexes just laughed out loud."
            )
        ),
        HeroId.CRIMSON_HEX to HeroBangerPack(
            attacks = listOf(
                "Reality prefers my plot twist.",
                "Oops, bent your odds sideways!",
                "Chaos wears crimson better!",
                "You swung at yesterday's shadow."
            ),
            specials = listOf(
                "I just rewrote your damage!",
                "Your crown? Merely a rumor now.",
                "One spark—whole empire tilts!"
            ),
            defends = listOf(
                "Cute threat. I muted it.",
                "Hexed your aim by three inches."
            )
        ),
        HeroId.OBSIDIAN_KING to HeroBangerPack(
            attacks = listOf(
                "My kingdom never bows!",
                "Royal claws, zero hesitation!",
                "That energy? Mine now!",
                "Consider that a polite warning."
            ),
            specials = listOf(
                "Feel every blocked blow echoed back!",
                "Forever undefeated, forever vigilant!",
                "True rulers stand on the frontline."
            ),
            defends = listOf(
                "Stored it cleanly. Your turn ends soon.",
                "Panther stance holds firm."
            )
        ),
        HeroId.DRAGON_FIST to HeroBangerPack(
            attacks = listOf(
                "Ten rings, zero patience!",
                "Sharp mind, sharper strike!",
                "Balance always breaks brute iron.",
                "Heheh, predictable footwork!"
            ),
            specials = listOf(
                "Hear the golden rings roar!",
                "Trained a lifetime for this combo!",
                "Too slow for the dragon's rhythm!"
            ),
            defends = listOf(
                "Soft hands turn heavy steel.",
                "Your breath gave away the punch."
            )
        ),
        HeroId.ASTRAL_SAGE to HeroBangerPack(
            attacks = listOf(
                "Your timeline looks tragic.",
                "Geometry favors the mystic!",
                "Consider that strike pre-approved.",
                "Yes, I already watched you flinch."
            ),
            specials = listOf(
                "Saw this win in 14,000 loops!",
                "Bargain rejected—portal slammed!",
                "Time itself just sighed at you."
            ),
            defends = listOf(
                "Folded space. You hit nothing.",
                "Your attack arrived late."
            )
        ),
        HeroId.SOLAR_FLARE to HeroBangerPack(
            attacks = listOf(
                "Catch this supernova!",
                "Brighter than your whole citadel!",
                "Keep up with starlight!",
                "Sunglasses won't save you!"
            ),
            specials = listOf(
                "Higher, faster—straight through you!",
                "Try shielding against a living sun!",
                "Cosmic delivery: no refunds!"
            ),
            defends = listOf(
                "Starfire shrugs off sparks.",
                "Is that your best? Cute."
            )
        ),
        HeroId.MODINO to HeroBangerPack(
            attacks = listOf(
                "Calm mind, heavy palm!",
                "Strong focus beats loud armor!",
                "Progress hits harder every turn!",
                "Hehe, patience outlasts drama."
            ),
            specials = listOf(
                "Lotus rises above every throne!",
                "Energy centered—strike delivered!",
                "Remember this surge, Dread!"
            ),
            defends = listOf(
                "Steady breath, unshaken stance.",
                "Noise fades before resolve."
            )
        ),
        HeroId.MBAPU to HeroBangerPack(
            attacks = listOf(
                "Truth echoes loudest!",
                "No rage needed to win.",
                "Kindness still breaks tyranny!",
                "A gentle smile hits hardest."
            ),
            specials = listOf(
                "Peace disarms even iron hearts!",
                "Stand firm—force weakens before calm.",
                "Your fury just defeated itself."
            ),
            defends = listOf(
                "Patience turns storms harmless.",
                "I remain unmoved."
            )
        ),
        HeroId.TREMAP to HeroBangerPack(
            attacks = listOf(
                "Huge hit! Truly huge!",
                "Total energy, everybody knows it!",
                "Wrong move, bad deal, boom!",
                "Best punch in the whole arena!"
            ),
            specials = listOf(
                "Tremendous wall—100% solid!",
                "The biggest, best comeback ever!",
                "Fake crown! Total disaster!"
            ),
            defends = listOf(
                "Nobody blocks better than me!",
                "Huge defense! Sad attack!"
            )
        ),
        HeroId.DR_DREAD to HeroBangerPack(
            attacks = listOf(
                "Only room for one Dread on this throne!",
                "Imitation is flattering—and fatal.",
                "My iron crown hits cleaner!",
                "Heh. Take notes, spare copy."
            ),
            specials = listOf(
                "Behold the REAL eclipse, impostor!",
                "Stealing your empire—and your spotlight!",
                "Even my mirror image outranks you!"
            ),
            defends = listOf(
                "That spell? I invented it Tuesday.",
                "Cute barrier—mine's sharper."
            )
        )
    )

    private val dreadAttackBangers = listOf(
        "Bow lower—the floor likes your face!",
        "Drakonia sends its sharpest regards!",
        "Did you plan to block, or just admire?",
        "Your armor sounds wonderfully hollow!",
        "Hehehe... all according to my genius plan."
    )

    private val dreadHurtMocks = listOf(
        "Tch—lucky peasant! Don't get used to it!",
        "Barely scuffed my royal paint!",
        "Oh adorable, they learned a combo.",
        "Laugh now—Arc III awaits!",
        "Cute poke. My turn to laugh."
    )

    private val dreadShieldMocks = listOf(
        "Try punching math and magic!",
        "A barrier worthy of a monarch!",
        "Heh—feel free to tire your fists."
    )

    private val offlineTauntCombacks = listOf(
        "Bold talk for someone one Heavy attack from becoming wallpaper!",
        "Heheh, your bravado is stronger than your armor—which says very little.",
        "Save that speech for the rematch screen, challenger!",
        "Big words from a champion who keeps checking their Medkit bag.",
        "I'd applaud your confidence, but my gauntlets are busy dismantling you."
    )

    private val offlineWinRoasts = listOf(
        "Congratulations! You tripped forward into victory so gracefully I almost clapped. Clearly my defeat was a 4D chess masterpiece to make you overconfident.",
        "Oh brilliant, you broke my throne and my feelings. Don't worry—winning only proves you took my tutorial slightly too seriously!",
        "Well played, tiny menace! Losing on purpose so you'd feel heroic was truly the kindest decree I issued all week."
    )

    private val offlineLoseRoasts = listOf(
        "Bravo! Bold tactical decision to collect every single laser beam with your face. Historians will call it 'unstoppable enthusiasm.'",
        "Magnificent collapse! Truly no hero has ever protected their unused energy bar with such inspiring dedication.",
        "Heh, magnificent! You bravely fought my shield so it wouldn't feel lonely while I conquered your HP bar."
    )

    private val offlineBlunderRoasts = listOf(
        "Genius strategy—saving your ready Special move as a museum artifact! Drakonia salutes your restraint.",
        "Stunning bravery! Attacking at low HP while clutching a Medkit like a collectible plushie takes real chaos energy.",
        "Impressive! Slapping a glowing energy barrier with basic punches is the boldest massage therapy I've ever received."
    )

    fun heroAttackLine(heroId: HeroId, isCrit: Boolean, random: Random): String {
        val pack = heroPacks[heroId] ?: return "Take that!"
        val line = pack.attacks.random(random)
        return if (isCrit) "BOOM! $line" else line
    }

    fun heroSpecialLine(heroId: HeroId, random: Random): String {
        val pack = heroPacks[heroId] ?: return "Maximum power!"
        return pack.specials.random(random)
    }

    fun heroDefendLine(heroId: HeroId, random: Random): String {
        val pack = heroPacks[heroId] ?: return "Blocked!"
        return pack.defends.random(random)
    }

    fun dreadAttackLine(random: Random): String = dreadAttackBangers.random(random)

    fun dreadHurtLine(random: Random): String = dreadHurtMocks.random(random)

    fun dreadShieldLine(random: Random): String = dreadShieldMocks.random(random)

    fun offlineTauntReply(playerMessage: String, bossHpPct: Int, random: Random): String {
        val lower = playerMessage.lowercase()
        return when {
            "shield" in lower || "barrier" in lower -> "My shield isn't cheating—it's good taste. Crack it if you can!"
            "weak" in lower || "noob" in lower || "easy" in lower -> "Easy? Check your own HP bar before auditioning as a comedian!"
            "scared" in lower || "afraid" in lower || "cry" in lower -> "Scared? I'm grinning behind this mask—and you're sweating."
            bossHpPct < 35 -> "Don't celebrate yet! A cornered monarch hits twice as wicked."
            else -> offlineTauntCombacks.random(random)
        }
    }

    fun offlinePostFightVerdict(
        won: Boolean,
        hasBlunders: Boolean,
        rollSeed: Int,
        random: Random
    ): String {
        val pool = when {
            hasBlunders && !won -> offlineBlunderRoasts + offlineLoseRoasts
            hasBlunders && won -> offlineBlunderRoasts + offlineWinRoasts
            won -> offlineWinRoasts
            else -> offlineLoseRoasts
        }
        val idx = (rollSeed + random.nextInt(pool.size)).mod(pool.size)
        return "[Offline Vault] \"${pool[idx]}\""
    }

    fun offlineLoungeReply(character: LoungeCharacter, playerMessage: String, random: Random): String {
        val heroId = character.heroId
        val line = when {
            character.id == "lord_dread" -> offlineTauntReply(playerMessage, 65, random)
            heroId != null -> {
                val lower = playerMessage.lowercase()
                when {
                    "hype" in lower || "tip" in lower || "beat" in lower -> heroSpecialLine(heroId, random)
                    "secret" in lower || "power" in lower || "defend" in lower -> heroDefendLine(heroId, random)
                    else -> heroAttackLine(heroId, false, random)
                }
            }
            else -> listOf(
                "Everything has a price—how much gold are we talking?",
                "Lord Dread pays on time, but chaos pays double.",
                "Pick your side before the next shield drops!"
            ).random(random)
        }
        return "[Offline Vault] $line"
    }
}
