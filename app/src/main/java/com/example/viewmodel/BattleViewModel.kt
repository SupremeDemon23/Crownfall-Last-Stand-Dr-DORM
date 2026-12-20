package com.example.viewmodel

import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BattleTauntContext
import com.example.ai.BossTauntRepository
import com.example.ai.CharacterLoungeRepository
import com.example.ai.PostFightContext
import com.example.ai.TauntMessage
import com.example.ai.TauntUiState
import com.example.audio.SoundEngine
import com.example.model.BattleInventory
import com.example.model.BattleLogEntry
import com.example.model.BattleMutator
import com.example.model.BattleReward
import com.example.model.BattleStats
import com.example.model.BossBattleState
import com.example.model.BossIntent
import com.example.model.BossPhase
import com.example.model.BossTier
import com.example.model.CharacterBangers
import com.example.model.CharacterLoungeRoster
import com.example.model.ComicBurst
import com.example.model.CouncilPreset
import com.example.model.DailyMutatorSchedule
import com.example.model.EndVerdictState
import com.example.model.LoungeChatMessage
import com.example.model.LoungeUiState
import com.example.model.ReactionMood
import com.example.model.SMUG_STICKERS
import com.example.model.StickerId
import com.example.model.FloatingPopup
import com.example.model.GameScreen
import com.example.model.GameUiState
import com.example.model.HERO_ROSTER
import com.example.model.HeroId
import com.example.model.LogTone
import com.example.model.PlayerBattleState
import com.example.model.PopupTarget
import com.example.model.ProjectileSide
import com.example.model.RpgItem
import com.example.model.SHOP_WEAPONS
import com.example.model.ShopTonicOffer
import com.example.model.ShopWeaponId
import com.example.model.VILLAIN_ROSTER
import com.example.model.VillainAssistKind
import com.example.model.VillainId
import com.example.model.VillainSide
import com.example.model.WarCouncilRules
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.ActionGold
import com.example.ui.theme.DoomAmber
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.DoomShieldCyan
import com.example.ui.theme.DoomViolet
import com.example.ui.theme.HpGreen
import com.example.ui.theme.HpRed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

private const val TAG = "BattleViewModel"

class BattleViewModel(
    private val enableAudio: Boolean = true,
    private val enableAi: Boolean = true,
    private val delayScale: Float = 1f,
    private val random: Random = Random.Default,
    private val tauntRepository: BossTauntRepository = BossTauntRepository(),
    private val loungeRepository: CharacterLoungeRepository = CharacterLoungeRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var eventSeq = 1L
    private var verdictRollSeed = 1
    private var turnJob: Job? = null
    private var tauntJob: Job? = null
    private var verdictJob: Job? = null
    private var loungeJob: Job? = null
    private val soundEngine: SoundEngine? = if (enableAudio) SoundEngine() else null

    override fun onCleared() {
        super.onCleared()
        turnJob?.cancel()
        tauntJob?.cancel()
        verdictJob?.cancel()
        loungeJob?.cancel()
        soundEngine?.release()
    }

    fun onAppPaused() {
        soundEngine?.onAppPaused()
    }

    fun onAppResumed() {
        soundEngine?.onAppResumed(_uiState.value.screen == GameScreen.BATTLE)
    }

    fun toggleSfx() {
        val next = !_uiState.value.sfxEnabled
        soundEngine?.sfxEnabled = next
        _uiState.update { it.copy(sfxEnabled = next) }
        if (next) soundEngine?.playSelect()
    }

    fun toggleMusic() {
        val next = !_uiState.value.musicEnabled
        soundEngine?.musicEnabled = next
        _uiState.update { it.copy(musicEnabled = next) }
        if (next && _uiState.value.screen == GameScreen.BATTLE) {
            soundEngine?.startBattleMusic()
        } else {
            soundEngine?.stopMusic()
        }
    }

    fun selectHero(heroId: HeroId) {
        soundEngine?.playSelect()
        _uiState.update { it.copy(selectedHeroId = heroId) }
    }

    fun selectBossTier(tier: BossTier) {
        soundEngine?.playSelect()
        _uiState.update { it.copy(selectedTier = tier) }
    }

    fun navigateToHub(screen: GameScreen) {
        if (screen !in listOf(
                GameScreen.CHARACTER_SELECT,
                GameScreen.BOSS_RUSH,
                GameScreen.STICKER_VAULT,
                GameScreen.CHARACTER_LOUNGE
            )
        ) return
        turnJob?.cancel()
        tauntJob?.cancel()
        verdictJob?.cancel()
        soundEngine?.stopMusic()
        soundEngine?.playSelect()
        _uiState.update { state ->
            val nextHistories = if (screen == GameScreen.CHARACTER_LOUNGE) {
                ensureLoungeGreeting(state.loungeHistories, state.loungeSelectedCharId)
            } else {
                state.loungeHistories
            }
            state.copy(
                screen = screen,
                loungeHistories = nextHistories,
                showItemPouch = false,
                showTauntDialog = false,
                showShopDialog = false,
                showCouncilDialog = false,
                stickerFeedback = if (screen != GameScreen.STICKER_VAULT) null else state.stickerFeedback,
                isAnimating = false,
                isPlayerTurn = true
            )
        }
    }

    fun toggleDailyMutator(enabled: Boolean) {
        soundEngine?.playSelect()
        _uiState.update { it.copy(todayMutatorEnabled = enabled) }
    }

    fun buySticker(stickerId: StickerId) {
        val sticker = SMUG_STICKERS.firstOrNull { it.id == stickerId } ?: return
        val state = _uiState.value
        if (stickerId in state.ownedStickers) {
            equipSticker(stickerId)
            return
        }
        if (state.totalGold < sticker.costGold) {
            _uiState.update {
                it.copy(stickerFeedback = "Need ${sticker.costGold - state.totalGold} more gold for ${sticker.name}!")
            }
            return
        }
        soundEngine?.playSting(sticker.sting)
        _uiState.update {
            it.copy(
                totalGold = it.totalGold - sticker.costGold,
                ownedStickers = it.ownedStickers + stickerId,
                equippedStickerId = stickerId,
                stickerPreviewMood = sticker.mood,
                stickerPreviewPopup = sticker.popupWord,
                stickerFeedback = "Unlocked & equipped ${sticker.name} (${sticker.popupWord})!"
            )
        }
    }

    fun equipSticker(stickerId: StickerId) {
        val state = _uiState.value
        if (stickerId !in state.ownedStickers) return
        val sticker = SMUG_STICKERS.firstOrNull { it.id == stickerId } ?: return
        soundEngine?.playSting(sticker.sting)
        _uiState.update {
            it.copy(
                equippedStickerId = stickerId,
                stickerPreviewMood = sticker.mood,
                stickerPreviewPopup = sticker.popupWord,
                stickerFeedback = "Equipped ${sticker.name}!"
            )
        }
    }

    fun previewSticker(stickerId: StickerId) {
        val sticker = SMUG_STICKERS.firstOrNull { it.id == stickerId } ?: return
        soundEngine?.playSting(sticker.sting)
        _uiState.update {
            it.copy(
                stickerPreviewMood = sticker.mood,
                stickerPreviewPopup = sticker.popupWord,
                stickerFeedback = "Preview: ${sticker.popupWord} • ${sticker.sting.label}"
            )
        }
    }

    fun triggerEquippedStickerInBattle() {
        val state = _uiState.value
        if (state.screen != GameScreen.BATTLE || state.isAnimating) return
        val sticker = state.equippedSticker
        soundEngine?.playSting(sticker.sting)
        _uiState.update {
            it.copy(
                playerMood = sticker.mood,
                bossMood = ReactionMood.PANIC,
                activeBurst = newBurst(sticker.popupWord, sticker.accentColor, PopupTarget.PLAYER),
                playerBanger = "${sticker.emoji} \"${sticker.popupWord}\"",
                log = prependLog(it.log, "${state.selectedHero.name} flexes sticker: ${sticker.popupWord}!", LogTone.SYSTEM)
            )
        }
    }

    fun selectLoungeCharacter(charId: String) {
        loungeJob?.cancel()
        soundEngine?.playSelect()
        _uiState.update { state ->
            state.copy(
                loungeSelectedCharId = charId,
                loungeHistories = ensureLoungeGreeting(state.loungeHistories, charId),
                loungeUiState = LoungeUiState.Idle,
                loungeMood = ReactionMood.SMIRK,
                loungePatternLabel = "READY TO CHAT"
            )
        }
    }

    fun dismissLoungeError() {
        _uiState.update {
            if (it.loungeUiState is LoungeUiState.Error) it.copy(loungeUiState = LoungeUiState.Idle) else it
        }
    }

    fun sendLoungeMessage(rawMessage: String) {
        val message = com.example.ai.sanitizeTauntInput(rawMessage)
        if (message.isEmpty()) return
        val state = _uiState.value
        if (state.loungeUiState is LoungeUiState.Streaming) return
        val character = state.selectedLoungeCharacter
        val existing = ensureLoungeGreeting(state.loungeHistories, character.id)[character.id].orEmpty()
        val pattern = com.example.ai.analyzeChatPattern(existing, message)
        val userMsg = LoungeChatMessage(id = eventSeq++, isCharacter = false, text = message)
        val updatedHistory = (existing + userMsg).takeLast(24)

        soundEngine?.playSelect()
        _uiState.update {
            it.copy(
                loungeHistories = it.loungeHistories + (character.id to updatedHistory),
                loungeUiState = if (enableAi) LoungeUiState.Streaming("") else LoungeUiState.Idle,
                loungeMood = pattern.mood,
                loungePatternLabel = "${pattern.emoji} ${pattern.label}"
            )
        }

        if (!enableAi) return

        loungeJob?.cancel()
        loungeJob = viewModelScope.launch {
            try {
                val reply = loungeRepository.sendMessageStream(
                    character = character,
                    playerMessage = message,
                    recentHistory = existing
                ) { partial ->
                    _uiState.update { current ->
                        current.copy(loungeUiState = LoungeUiState.Streaming(partial))
                    }
                }
                if (reply.isNotBlank()) {
                    val replyMsg = LoungeChatMessage(id = eventSeq++, isCharacter = true, text = reply)
                    _uiState.update { current ->
                        val currList = current.loungeHistories[character.id].orEmpty()
                        current.copy(
                            loungeHistories = current.loungeHistories + (character.id to (currList + replyMsg).takeLast(24)),
                            loungeUiState = LoungeUiState.Idle
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(loungeUiState = LoungeUiState.Error("${character.displayName} stayed quiet. Try again or tap Offline."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Lounge chat timed out", e)
                _uiState.update {
                    it.copy(loungeUiState = LoungeUiState.Error("Connection timed out. Tap Offline Reply to keep chatting."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lounge chat failed", e)
                _uiState.update {
                    it.copy(loungeUiState = LoungeUiState.Error(e.localizedMessage ?: "Could not reach ${character.displayName}."))
                }
            }
        }
    }

    fun useOfflineLoungeReply(promptHint: String = "Give me a hype line") {
        val state = _uiState.value
        val character = state.selectedLoungeCharacter
        loungeJob?.cancel()
        soundEngine?.playSelect()
        val offlineText = CharacterBangers.offlineLoungeReply(character, promptHint, random)
        val existing = ensureLoungeGreeting(state.loungeHistories, character.id)[character.id].orEmpty()
        val msg = LoungeChatMessage(id = eventSeq++, isCharacter = true, text = offlineText)
        _uiState.update {
            it.copy(
                loungeHistories = it.loungeHistories + (character.id to (existing + msg).takeLast(24)),
                loungeUiState = LoungeUiState.Idle
            )
        }
    }

    private fun ensureLoungeGreeting(
        histories: Map<String, List<LoungeChatMessage>>,
        charId: String
    ): Map<String, List<LoungeChatMessage>> {
        if (!histories[charId].isNullOrEmpty()) return histories
        val ch = CharacterLoungeRoster.findById(charId)
        val greeting = LoungeChatMessage(id = eventSeq++, isCharacter = true, text = ch.greeting)
        return histories + (charId to listOf(greeting))
    }

    fun toggleCouncilDialog(show: Boolean) {
        soundEngine?.playSelect()
        _uiState.update {
            it.copy(
                showCouncilDialog = show,
                councilFeedback = if (!show) null else it.councilFeedback,
                showShopDialog = if (show) false else it.showShopDialog
            )
        }
    }

    fun assignVillain(villainId: VillainId, side: VillainSide) {
        val state = _uiState.value
        val villain = VILLAIN_ROSTER.firstOrNull { it.id == villainId } ?: return
        val currentMap = state.councilAssignments.toMutableMap()
        if (side == VillainSide.OFF) {
            currentMap.remove(villainId)
            soundEngine?.playSelect()
            _uiState.update {
                it.copy(
                    councilAssignments = currentMap,
                    councilFeedback = "${villain.name} benched."
                )
            }
            return
        }

        if (side == VillainSide.DREAD_SIDE && currentMap[villainId] != VillainSide.DREAD_SIDE) {
            val dreadCount = currentMap.values.count { it == VillainSide.DREAD_SIDE }
            if (dreadCount >= WarCouncilRules.MAX_DREAD_ALLIES) {
                _uiState.update {
                    it.copy(councilFeedback = "Lord Dread's council is full (max ${WarCouncilRules.MAX_DREAD_ALLIES}). Bench one first.")
                }
                return
            }
        }

        if (side == VillainSide.HERO_SIDE && currentMap[villainId] != VillainSide.HERO_SIDE) {
            val heroCount = currentMap.values.count { it == VillainSide.HERO_SIDE }
            if (heroCount >= WarCouncilRules.MAX_HERO_ALLIES) {
                _uiState.update {
                    it.copy(councilFeedback = "Your rogue squad is full (max ${WarCouncilRules.MAX_HERO_ALLIES}). Bench one first.")
                }
                return
            }
        }

        currentMap[villainId] = side
        soundEngine?.playSelect()
        val msg = if (side == VillainSide.DREAD_SIDE) {
            "${villain.name} joined Lord Dread's Council!"
        } else {
            "${villain.name} defected to your side!"
        }
        _uiState.update {
            it.copy(
                councilAssignments = currentMap,
                councilFeedback = msg
            )
        }
    }

    fun applyCouncilPreset(preset: CouncilPreset) {
        soundEngine?.playSelect()
        val nextMap = mutableMapOf<VillainId, VillainSide>()
        preset.dreadSide.take(WarCouncilRules.MAX_DREAD_ALLIES).forEach { nextMap[it] = VillainSide.DREAD_SIDE }
        preset.heroSide.take(WarCouncilRules.MAX_HERO_ALLIES).forEach { nextMap[it] = VillainSide.HERO_SIDE }
        _uiState.update {
            it.copy(
                selectedTier = preset.recommendedTier,
                councilAssignments = nextMap,
                councilFeedback = "Preset applied: ${preset.label} (${preset.recommendedTier.label})!"
            )
        }
    }

    fun toggleItemPouch() {
        val state = _uiState.value
        if (state.screen != GameScreen.BATTLE || !state.isPlayerTurn || state.isAnimating) return
        soundEngine?.playSelect()
        _uiState.update { it.copy(showItemPouch = !it.showItemPouch) }
    }

    fun toggleTauntDialog(show: Boolean) {
        if (_uiState.value.screen != GameScreen.BATTLE) return
        soundEngine?.playSelect()
        _uiState.update {
            it.copy(
                showTauntDialog = show,
                showItemPouch = if (show) false else it.showItemPouch
            )
        }
    }

    fun dismissTauntError() {
        _uiState.update {
            if (it.tauntUiState is TauntUiState.Error) it.copy(tauntUiState = TauntUiState.Idle) else it
        }
    }

    fun sendTaunt(rawMessage: String) {
        val message = com.example.ai.sanitizeTauntInput(rawMessage)
        if (message.isEmpty()) return
        val state = _uiState.value
        val player = state.player ?: return
        if (state.screen != GameScreen.BATTLE || state.tauntUiState is TauntUiState.Streaming) return

        soundEngine?.playSelect()
        val userEntry = TauntMessage(id = eventSeq++, isBoss = false, text = message)
        val historyBeforeSend = state.tauntMessages

        _uiState.update {
            it.copy(
                tauntMessages = (it.tauntMessages + userEntry).takeLast(18),
                tauntUiState = if (enableAi) TauntUiState.Streaming("") else TauntUiState.Idle
            )
        }

        if (!enableAi) return

        val context = BattleTauntContext(
            heroName = player.hero.name,
            heroAlias = player.hero.alias,
            heroLevel = player.level,
            heroHp = player.hp,
            heroMaxHp = player.maxHp,
            bossHp = state.boss.hp,
            bossMaxHp = state.boss.maxHp,
            bossShield = state.boss.shield,
            bossPhaseLabel = state.boss.phase.arcLabel,
            bossPhaseTitle = state.boss.phase.title,
            bossLocation = state.boss.phase.location,
            bossTierLabel = state.boss.tier.label,
            bossIntentLabel = state.boss.nextIntent.label,
            bossWeakened = state.boss.weakenedTurns > 0,
            lastPlayerMove = player.lastMoveName,
            lastBossMove = state.boss.lastMoveName,
            dreadAllies = state.boss.dreadAllies.map { it.name },
            heroAllies = state.boss.heroAllies.map { it.name },
            turnNumber = state.stats.turnsTaken + 1
        )

        tauntJob?.cancel()
        tauntJob = viewModelScope.launch {
            try {
                val reply = tauntRepository.sendTauntStream(
                    playerMessage = message,
                    battleContext = context,
                    recentHistory = historyBeforeSend,
                    onChunk = { partial ->
                        _uiState.update { current ->
                            current.copy(tauntUiState = TauntUiState.Streaming(partial))
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    val quoted = if (reply.startsWith("\"")) reply else "\"$reply\""
                    val bossEntry = TauntMessage(id = eventSeq++, isBoss = true, text = reply)
                    _uiState.update { current ->
                        current.copy(
                            tauntMessages = (current.tauntMessages + bossEntry).takeLast(18),
                            tauntUiState = TauntUiState.Idle,
                            bossDialogue = quoted,
                            log = prependLog(current.log, "Lord Dread: $quoted", LogTone.BOSS_DIALOGUE)
                        )
                    }
                } else {
                    _uiState.update { current ->
                        current.copy(tauntUiState = TauntUiState.Error("Lord Dread remained silent. Try again."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Taunt chat timed out after fallback", e)
                _uiState.update { current ->
                    current.copy(
                        tauntUiState = TauntUiState.Error("Connection timed out waiting for Lord Dread. Please try again.")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to stream Lord Dread taunt", e)
                _uiState.update { current ->
                    current.copy(
                        tauntUiState = TauntUiState.Error(
                            e.localizedMessage ?: "Failed to reach Lord Dread."
                        )
                    )
                }
            }
        }
    }

    fun roastLastTurn() {
        val player = _uiState.value.player ?: return
        val last = player.lastMoveName.ifBlank { "just stared at me" }
        sendTaunt("I just used $last. What do you have to say about that, Lord Dread?")
    }

    fun useOfflineTaunt() {
        val state = _uiState.value
        if (state.screen != GameScreen.BATTLE) return
        tauntJob?.cancel()
        soundEngine?.playSelect()
        val lastPlayerMsg = state.tauntMessages.lastOrNull { !it.isBoss }?.text.orEmpty()
        val bossHpPct = if (state.boss.maxHp > 0) (state.boss.hp * 100 / state.boss.maxHp) else 100
        val line = CharacterBangers.offlineTauntReply(lastPlayerMsg, bossHpPct, random)
        val entry = TauntMessage(id = eventSeq++, isBoss = true, text = "[Offline Vault] $line")
        _uiState.update { current ->
            current.copy(
                tauntMessages = (current.tauntMessages + entry).takeLast(18),
                tauntUiState = TauntUiState.Idle,
                bossDialogue = "\"$line\"",
                bossMood = ReactionMood.SMIRK,
                log = prependLog(current.log, "Lord Dread (Offline): \"$line\"", LogTone.BOSS_DIALOGUE)
            )
        }
    }

    fun toggleShopDialog(show: Boolean) {
        soundEngine?.playSelect()
        _uiState.update {
            it.copy(
                showShopDialog = show,
                shopFeedback = if (!show) null else it.shopFeedback
            )
        }
    }

    fun buyWeapon(weaponId: ShopWeaponId) {
        val state = _uiState.value
        val weapon = SHOP_WEAPONS.firstOrNull { it.id == weaponId } ?: return
        if (weaponId in state.ownedWeapons || state.totalGold < weapon.cost) return
        soundEngine?.playLevelUp()
        _uiState.update { current ->
            current.copy(
                totalGold = current.totalGold - weapon.cost,
                ownedWeapons = current.ownedWeapons + weaponId,
                equippedWeaponId = weaponId,
                shopFeedback = "Unlocked & equipped ${weapon.name}!"
            )
        }
    }

    fun equipWeapon(weaponId: ShopWeaponId?) {
        val state = _uiState.value
        if (weaponId != null && weaponId !in state.ownedWeapons) return
        soundEngine?.playSelect()
        val label = weaponId?.let { id -> SHOP_WEAPONS.firstOrNull { it.id == id }?.name }
        _uiState.update {
            it.copy(
                equippedWeaponId = weaponId,
                shopFeedback = if (label != null) "Equipped $label!" else "Unequipped weapon."
            )
        }
    }

    fun buyTonic(offer: ShopTonicOffer) {
        val state = _uiState.value
        if (state.totalGold < offer.cost) return
        soundEngine?.playItem()
        _uiState.update { current ->
            val updatedStash = current.stashedInventory.addBundle(
                addMedkits = offer.medkits,
                addCells = offer.energyCells,
                addTonics = offer.powerTonics
            )
            current.copy(
                totalGold = current.totalGold - offer.cost,
                stashedInventory = updatedStash,
                shopFeedback = "Added ${offer.name} to your battle pouch!"
            )
        }
    }

    fun startBattle(heroId: HeroId = _uiState.value.selectedHeroId) {
        startBattleInternal(heroId = heroId, isBossRush = false, rushWave = 1, carryHpRatio = 1f)
    }

    fun startBossRush(heroId: HeroId = _uiState.value.selectedHeroId) {
        startBattleInternal(heroId = heroId, isBossRush = true, rushWave = 1, carryHpRatio = 1f)
    }

    fun continueBossRush() {
        val state = _uiState.value
        val nextWave = state.rushWave + 1
        val recoverRatio = (state.rushCarryHpRatio + 0.40f).coerceIn(0.45f, 1.0f)
        startBattleInternal(
            heroId = state.selectedHeroId,
            isBossRush = true,
            rushWave = nextWave,
            carryHpRatio = recoverRatio
        )
    }

    private fun startBattleInternal(
        heroId: HeroId,
        isBossRush: Boolean,
        rushWave: Int,
        carryHpRatio: Float
    ) {
        turnJob?.cancel()
        tauntJob?.cancel()
        verdictJob?.cancel()
        loungeJob?.cancel()
        soundEngine?.playPhaseHorn()
        val prev = _uiState.value
        val hero = HERO_ROSTER.firstOrNull { it.id == heroId } ?: HERO_ROSTER.first()
        val progress = prev.progressOf(hero.id)
        val weapon = prev.equippedWeapon
        val tier = prev.selectedTier
        val council = prev.councilSummary

        val mutator = when {
            isBossRush -> DailyMutatorSchedule.rushWaveMutator(rushWave)
            prev.todayMutatorEnabled -> prev.todayMutator
            else -> BattleMutator.NONE
        }
        val rushScale = if (isBossRush) 1f + (rushWave - 1) * 0.14f else 1f
        val streakMult = if (isBossRush) DailyMutatorSchedule.rushStreakMultiplier(rushWave) else 1f
        val effectiveRewardMult = council.effectiveRewardMultiplier * mutator.rewardBonusMultiplier * streakMult

        val maxHp = (hero.maxHp + progress.bonusHp + (weapon?.bonusHp ?: 0)).coerceAtLeast(1)
        val startHp = (maxHp * carryHpRatio).roundToInt().coerceIn(1, maxHp)
        val effAtk = (hero.attack + progress.bonusAttack + (weapon?.bonusAtk ?: 0)).coerceAtLeast(1)
        val effDef = (hero.defense + progress.bonusDefense + (weapon?.bonusDef ?: 0)).coerceAtLeast(0)
        val bossMaxHp = (BossBattleState.MAX_HP * council.effectiveHpMultiplier * rushScale)
            .roundToInt()
            .coerceAtLeast(100)

        val freshPlayer = PlayerBattleState(
            hero = hero,
            level = progress.level,
            equippedWeapon = weapon,
            effectiveAttack = effAtk,
            effectiveDefense = effDef,
            hp = startHp,
            maxHp = maxHp,
            inventory = prev.stashedInventory,
            lastMoveName = ""
        )
        val freshBoss = BossBattleState(
            name = if (isBossRush) "Lord Dread W$rushWave" else "Lord Dread",
            tier = tier,
            hp = bossMaxHp,
            maxHp = bossMaxHp,
            dreadAllies = council.dreadAllies,
            heroAllies = council.heroAllies,
            activeMutator = mutator,
            isBossRush = isBossRush,
            rushWave = rushWave,
            rewardMultiplier = effectiveRewardMult,
            nextIntent = BossIntent.STRIKE
        )
        val openingLine = BossPhase.PHASE_1.dialogues.first()
        val squadLogs = buildList {
            if (isBossRush) {
                add(newLog("ENDLESS BOSS RUSH — Wave $rushWave (Streak x${"%.2f".format(streakMult)})!", LogTone.PHASE_SHIFT))
            }
            if (mutator != BattleMutator.NONE) {
                add(newLog("${mutator.emoji} MUTATOR ACTIVE: ${mutator.title} — ${mutator.description}", LogTone.SYSTEM))
            }
            add(newLog("${BossPhase.PHASE_1.arcLabel} — ${BossPhase.PHASE_1.location}: ${BossPhase.PHASE_1.arcStory}", LogTone.PHASE_SHIFT))
            if (council.dreadAllies.isNotEmpty() || council.heroAllies.isNotEmpty()) {
                val dreadNames = council.dreadAllies.joinToString(", ") { it.name }.ifBlank { "None" }
                val heroNames = council.heroAllies.joinToString(", ") { it.name }.ifBlank { "None" }
                add(newLog("War Council (${council.threatLabel} • x${"%.2f".format(effectiveRewardMult)}) — Dread: $dreadNames | Yours: $heroNames", LogTone.SYSTEM))
            }
            add(newLog("Lv.${progress.level} ${hero.name} challenges ${freshBoss.name} ($bossMaxHp HP)!", LogTone.SYSTEM))
            add(newLog("Lord Dread: $openingLine", LogTone.BOSS_DIALOGUE))
        }
        _uiState.value = prev.copy(
            screen = GameScreen.BATTLE,
            selectedHeroId = hero.id,
            isBossRushActive = isBossRush,
            rushWave = rushWave,
            lastReward = null,
            showItemPouch = false,
            showTauntDialog = false,
            showShopDialog = false,
            showCouncilDialog = false,
            endVerdictState = EndVerdictState.Idle,
            tauntMessages = listOf(
                TauntMessage(
                    id = eventSeq++,
                    isBoss = true,
                    text = openingLine.trim('"')
                )
            ),
            tauntUiState = TauntUiState.Idle,
            player = freshPlayer,
            boss = freshBoss,
            bossDialogue = openingLine,
            playerBanger = "\"Let's end this tyranny!\"",
            playerMood = ReactionMood.FLEX,
            bossMood = ReactionMood.SMIRK,
            phaseBanner = null,
            activeBurst = null,
            activePopup = null,
            projectileSide = ProjectileSide.NONE,
            log = squadLogs,
            isPlayerTurn = true,
            isAnimating = false,
            stats = BattleStats(turnsTaken = 0, highestPhaseReached = 1)
        )
        if (prev.musicEnabled) {
            soundEngine?.startBattleMusic()
        }
    }

    fun returnToCharacterSelect() {
        turnJob?.cancel()
        tauntJob?.cancel()
        verdictJob?.cancel()
        soundEngine?.stopMusic()
        soundEngine?.playSelect()
        _uiState.update {
            it.copy(
                screen = GameScreen.CHARACTER_SELECT,
                isAnimating = false,
                isPlayerTurn = true,
                showItemPouch = false,
                showTauntDialog = false,
                showShopDialog = false,
                showCouncilDialog = false,
                tauntUiState = TauntUiState.Idle,
                endVerdictState = EndVerdictState.Idle,
                phaseBanner = null,
                activeBurst = null,
                activePopup = null,
                playerBanger = null,
                bossDialogue = null,
                playerMood = ReactionMood.IDLE,
                bossMood = ReactionMood.IDLE,
                projectileSide = ProjectileSide.NONE
            )
        }
    }

    fun useItem(item: RpgItem) {
        val state = _uiState.value
        if (state.screen != GameScreen.BATTLE || !state.isPlayerTurn || state.isAnimating) return
        val player = state.player ?: return
        if (player.inventory.countOf(item) <= 0) return

        soundEngine?.playItem()
        val updatedInventory = player.inventory.consume(item)

        val (updatedPlayer, popupText, burstWord, logText) = when (item) {
            RpgItem.MEDKIT -> {
                val healBoost = 1f + (player.equippedWeapon?.healBoostRatio ?: 0f)
                val heal = max(24, (player.maxHp * 0.38f * healBoost).roundToInt())
                val nextHp = (player.hp + heal).coerceAtMost(player.maxHp)
                val actual = nextHp - player.hp
                ItemOutcome(
                    player = player.copy(hp = nextHp, inventory = updatedInventory),
                    popup = "+$actual HP",
                    burst = "HEAL!",
                    log = "${player.hero.name} uses Medkit and restores +$actual HP!"
                )
            }
            RpgItem.ENERGY_CELL -> {
                ItemOutcome(
                    player = player.copy(
                        specialCooldownRemaining = 0,
                        attackBuffTurns = max(player.attackBuffTurns, 1),
                        inventory = updatedInventory
                    ),
                    popup = "SPECIAL READY!",
                    burst = "CHARGE!",
                    log = "${player.hero.name} uses Energy Cell! Special recharged + ATK boosted!"
                )
            }
            RpgItem.POWER_TONIC -> {
                ItemOutcome(
                    player = player.copy(
                        attackBuffTurns = max(player.attackBuffTurns + 2, 2),
                        inventory = updatedInventory
                    ),
                    popup = "+30% ATK (2T)",
                    burst = "BOOST!",
                    log = "${player.hero.name} drinks Power Tonic! Attack boosted by 30% for 2 turns!"
                )
            }
        }

        _uiState.update { current ->
            current.copy(
                player = updatedPlayer.copy(lastMoveName = item.label),
                showItemPouch = false,
                activeBurst = newBurst(burstWord, HpGreen, PopupTarget.PLAYER),
                activePopup = newPopup(popupText, HpGreen, PopupTarget.PLAYER),
                log = prependLog(current.log, logText, LogTone.PLAYER_ITEM),
                stats = current.stats.copy(itemsUsed = current.stats.itemsUsed + 1)
            )
        }
    }

    fun onAttack() {
        val state = _uiState.value
        if (state.screen != GameScreen.BATTLE || !state.isPlayerTurn || state.isAnimating) return
        val player = state.player ?: return

        val skippedSpecial = player.isSpecialReady
        val slammedShield = state.boss.shield > 0
        val recklessLowHp = player.hp < player.maxHp * 0.35f && player.inventory.medkits > 0

        turnJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnimating = true,
                    isPlayerTurn = false,
                    showItemPouch = false,
                    showTauntDialog = false,
                    player = player.copy(isDefending = false, lastMoveName = player.hero.attackName),
                    stats = it.stats.copy(
                        unusedSpecialTurns = it.stats.unusedSpecialTurns + if (skippedSpecial) 1 else 0,
                        hitsIntoShieldWithoutSpecial = it.stats.hitsIntoShieldWithoutSpecial + if (slammedShield) 1 else 0,
                        attackedAtLowHpWithMedkit = it.stats.attackedAtLowHpWithMedkit + if (recklessLowHp) 1 else 0
                    )
                )
            }

            val mutator = state.boss.activeMutator
            val variance = random.nextFloat() * 0.22f + 0.90f
            val baseCritChance = 0.16f + (player.equippedWeapon?.critBonus ?: 0f)
            val critChance = if (mutator == BattleMutator.CRIT_ONLY) 0.50f else baseCritChance
            val isCrit = random.nextFloat() < critChance
            val critMult = when {
                isCrit && mutator == BattleMutator.CRIT_ONLY -> 1.85f
                isCrit -> 1.45f
                mutator == BattleMutator.CRIT_ONLY -> 0.75f
                else -> 1f
            }
            val speedMult = if (mutator == BattleMutator.DOUBLE_SPEED) 1.35f else 1f
            val buffMult = if (player.attackBuffTurns > 0) 1.30f else 1f
            val baseDmg = (player.effectiveAttack * buffMult * speedMult * variance * critMult).roundToInt()

            executePlayerStrike(
                moveName = player.hero.attackName,
                rawDamage = baseDmg.coerceAtLeast(1),
                isSpecial = false,
                isCrit = isCrit,
                soundWord = if (isCrit) state.equippedSticker.popupWord else "POW!",
                burstColor = if (isCrit) state.equippedSticker.accentColor else player.hero.primaryColor,
                pierceShieldRatio = (player.equippedWeapon?.shieldPierceBonus ?: 0f).coerceAtMost(0.65f),
                bonusShieldDmg = 0,
                shakePower = if (isCrit) 1.35f else 0.95f
            )
        }
    }

    fun onDefend() {
        val state = _uiState.value
        if (state.screen != GameScreen.BATTLE || !state.isPlayerTurn || state.isAnimating) return
        val player = state.player ?: return

        turnJob = viewModelScope.launch {
            soundEngine?.playDefend()
            val healAmount = max(5, (player.maxHp * 0.06f).roundToInt())
            val newHp = (player.hp + healAmount).coerceAtMost(player.maxHp)
            val actualHeal = newHp - player.hp

            val defendBanger = "\"${CharacterBangers.heroDefendLine(player.hero.id, random)}\""
            _uiState.update { current ->
                current.copy(
                    isAnimating = true,
                    isPlayerTurn = false,
                    showItemPouch = false,
                    showTauntDialog = false,
                    playerBanger = defendBanger,
                    playerMood = ReactionMood.SMIRK,
                    bossMood = ReactionMood.IDLE,
                    bossDialogue = null,
                    player = player.copy(
                        hp = newHp,
                        isDefending = true,
                        lastMoveName = "Defend"
                    ),
                    activeBurst = newBurst("GUARD!", ActionCobalt, PopupTarget.PLAYER),
                    activePopup = newPopup(
                        if (actualHeal > 0) "BLOCK +$actualHeal HP" else "BRACE!",
                        ActionCobalt,
                        PopupTarget.PLAYER
                    ),
                    log = prependLog(
                        current.log,
                        "${player.hero.name} raises guard! Incoming damage reduced" +
                            if (actualHeal > 0) " and recovers $actualHeal HP." else ".",
                        LogTone.PLAYER_DEFEND
                    ),
                    stats = current.stats.copy(
                        turnsTaken = current.stats.turnsTaken + 1,
                        unusedSpecialTurns = current.stats.unusedSpecialTurns + if (player.isSpecialReady && state.boss.shield > 0) 1 else 0
                    )
                )
            }

            pauseMs(660)
            _uiState.update { it.copy(activeBurst = null, activePopup = null) }
            runBossTurn()
        }
    }

    fun onSpecial() {
        val state = _uiState.value
        if (state.screen != GameScreen.BATTLE || !state.isPlayerTurn || state.isAnimating) return
        val player = state.player ?: return
        if (!player.isSpecialReady) return

        turnJob = viewModelScope.launch {
            val grantsGuard = player.hero.id == HeroId.AEGIS_SENTINEL ||
                player.hero.id == HeroId.OBSIDIAN_KING ||
                player.hero.id == HeroId.TREMAP ||
                player.hero.id == HeroId.MBAPU
            val healBonus = when (player.hero.id) {
                HeroId.MODINO -> 16 + (player.level - 1) * 2
                HeroId.MBAPU -> 12 + (player.level - 1) * 2
                HeroId.ASTRAL_SAGE -> 18 + (player.level - 1) * 2
                HeroId.DR_DREAD -> 14 + (player.level - 1) * 2
                else -> 0
            }
            val healedHp = (player.hp + healBonus).coerceAtMost(player.maxHp)
            val actualHeal = healedHp - player.hp

            _uiState.update {
                it.copy(
                    isAnimating = true,
                    isPlayerTurn = false,
                    showItemPouch = false,
                    showTauntDialog = false,
                    bossDialogue = null,
                    player = player.copy(
                        hp = healedHp,
                        isDefending = false,
                        specialCooldownRemaining = player.hero.specialCooldown + 1,
                        hasGuardBuff = grantsGuard,
                        dodgeBuffActive = player.hero.id == HeroId.SILK_STRIKER,
                        lastMoveName = player.hero.specialName
                    ),
                    stats = it.stats.copy(specialsUsed = it.stats.specialsUsed + 1)
                )
            }

            val speedMult = if (state.boss.activeMutator == BattleMutator.DOUBLE_SPEED) 1.35f else 1f
            val variance = random.nextFloat() * 0.16f + 0.94f
            val buffMult = if (player.attackBuffTurns > 0) 1.30f else 1f
            val rawDamage = (player.effectiveAttack * buffMult * speedMult * player.hero.specialMultiplier * variance).roundToInt()

            val basePierce = when (player.hero.id) {
                HeroId.ALLOY_KNIGHT -> 0.65f
                HeroId.CRIMSON_HEX -> 0.55f
                HeroId.SOLAR_FLARE -> 0.50f
                HeroId.DR_DREAD -> 0.55f
                else -> 0f
            }
            val pierceRatio = (basePierce + (player.equippedWeapon?.shieldPierceBonus ?: 0f)).coerceAtMost(0.90f)
            val bonusShield = if (player.hero.id == HeroId.JARL_VOLT) 28 else 0

            executePlayerStrike(
                moveName = player.hero.specialName,
                rawDamage = rawDamage.coerceAtLeast(1),
                isSpecial = true,
                isCrit = false,
                soundWord = player.hero.specialSoundWord,
                burstColor = player.hero.accentColor,
                pierceShieldRatio = pierceRatio,
                bonusShieldDmg = bonusShield,
                healAmount = actualHeal,
                shakePower = when (player.hero.id) {
                    HeroId.TITAN_SMASH -> 1.9f
                    HeroId.DRAGON_FIST -> 1.7f
                    else -> 1.55f
                }
            )
        }
    }

    private suspend fun executePlayerStrike(
        moveName: String,
        rawDamage: Int,
        isSpecial: Boolean,
        isCrit: Boolean = false,
        soundWord: String,
        burstColor: Color,
        pierceShieldRatio: Float,
        bonusShieldDmg: Int,
        healAmount: Int = 0,
        shakePower: Float
    ) {
        val hero = _uiState.value.player?.hero ?: return

        _uiState.update {
            it.copy(
                player = it.player?.copy(isLunging = true),
                projectileSide = ProjectileSide.PLAYER_TO_BOSS,
                projectileColor = if (isSpecial) hero.accentColor else hero.glowColor
            )
        }
        pauseMs(210)

        val currentBoss = _uiState.value.boss
        var shieldBefore = currentBoss.shield
        var shieldAbsorbed = 0
        var hpDamage = rawDamage.coerceAtLeast(0)
        var shieldBroken = false

        if (shieldBefore > 0) {
            val shieldEffectiveDamage = rawDamage + bonusShieldDmg
            val directPierce = (rawDamage * pierceShieldRatio).roundToInt()
            val hitToShield = (shieldEffectiveDamage - directPierce).coerceAtLeast(0)
            shieldAbsorbed = hitToShield.coerceAtMost(shieldBefore)
            shieldBefore = (shieldBefore - shieldAbsorbed).coerceAtLeast(0)
            val spillover = (hitToShield - shieldAbsorbed).coerceAtLeast(0)
            hpDamage = (directPierce + spillover).coerceAtLeast(0)
            shieldBroken = shieldBefore == 0 && currentBoss.shield > 0
        }

        val newBossHp = (currentBoss.hp - hpDamage).coerceAtLeast(0)
        val appliesWeaken = isSpecial && (
            hero.id == HeroId.NIGHT_RECLUSE ||
                hero.id == HeroId.MBAPU ||
                hero.id == HeroId.CRIMSON_HEX ||
                hero.id == HeroId.ASTRAL_SAGE ||
                hero.id == HeroId.DR_DREAD
            )
        val weakenedNow = if (appliesWeaken) 2 else currentBoss.weakenedTurns
        val totalImpact = hpDamage + shieldAbsorbed

        val activeSticker = _uiState.value.equippedSticker
        when {
            shieldBroken -> {
                soundEngine?.playShieldBreak()
                soundEngine?.playSting(activeSticker.sting)
            }
            isSpecial -> soundEngine?.playSpecial()
            isCrit -> {
                soundEngine?.playCrit()
                soundEngine?.playSting(activeSticker.sting)
            }
            else -> soundEngine?.playAttack()
        }

        val vampireHeal = if (currentBoss.activeMutator == BattleMutator.VAMPIRE_ECHO && hpDamage > 0) {
            max(2, (hpDamage * 0.15f).roundToInt())
        } else 0
        val totalHeal = healAmount + vampireHeal

        val logText = buildString {
            append("${hero.name} uses $moveName")
            if (isSpecial) append("!") else append(".")
            if (shieldAbsorbed > 0) {
                append(" ($shieldAbsorbed absorbed by shield")
                if (shieldBroken) append(" — SHIELD SHATTERED!")
                append(")")
            }
            if (hpDamage > 0) append(" Deals $hpDamage damage!")
            if (healAmount > 0) append(" Restores +$healAmount HP!")
            if (isSpecial && (hero.id == HeroId.AEGIS_SENTINEL || hero.id == HeroId.OBSIDIAN_KING || hero.id == HeroId.MBAPU)) append(" Guard braced!")
            if (isSpecial && hero.id == HeroId.TREMAP) append(" Wall guard raised!")
            if (isSpecial && hero.id == HeroId.SILK_STRIKER) append(" Evade ready!")
            if (appliesWeaken) append(" Dread weakened!")
        }

        val popupText = when {
            shieldBroken && hpDamage > 0 -> "-$hpDamage BREAK!"
            shieldBroken -> "SHIELD BREAK!"
            shieldAbsorbed > 0 && hpDamage == 0 -> "SHIELD -$shieldAbsorbed"
            healAmount > 0 -> "-$hpDamage (+$healAmount HP)"
            else -> "-$hpDamage"
        }

        val popupColor = when {
            shieldBroken -> ActionGold
            shieldAbsorbed > 0 && hpDamage == 0 -> DoomShieldCyan
            isSpecial -> hero.accentColor
            else -> HpRed
        }

        val heroLine = "\"${if (isSpecial) CharacterBangers.heroSpecialLine(hero.id, random) else CharacterBangers.heroAttackLine(hero.id, isCrit, random)}\""
        val bossHurtLine = "\"${CharacterBangers.dreadHurtLine(random)}\""

        _uiState.update { state ->
            val currentPlayer = state.player
            val healedPlayer = if (currentPlayer != null && vampireHeal > 0) {
                currentPlayer.copy(
                    hp = (currentPlayer.hp + vampireHeal).coerceAtMost(currentPlayer.maxHp),
                    isLunging = false
                )
            } else {
                currentPlayer?.copy(isLunging = false)
            }
            state.copy(
                player = healedPlayer,
                boss = state.boss.copy(
                    hp = newBossHp,
                    shield = shieldBefore,
                    maxShield = if (shieldBefore == 0) 0 else state.boss.maxShield,
                    weakenedTurns = weakenedNow,
                    hitFlash = true
                ),
                playerBanger = heroLine,
                bossDialogue = bossHurtLine,
                playerMood = when {
                    isSpecial || shieldBroken -> state.equippedSticker.mood
                    isCrit -> ReactionMood.COOL
                    else -> ReactionMood.ATTACK
                },
                bossMood = when {
                    shieldBroken -> ReactionMood.SHOCK
                    isSpecial -> ReactionMood.RAGE
                    else -> ReactionMood.HURT
                },
                projectileSide = ProjectileSide.NONE,
                shakeCounter = state.shakeCounter + 1,
                shakeIntensity = if (shieldBroken) max(shakePower, 1.7f) else shakePower,
                activeBurst = newBurst(
                    if (shieldBroken) state.equippedSticker.popupWord else soundWord,
                    if (shieldBroken) state.equippedSticker.accentColor else burstColor,
                    PopupTarget.BOSS
                ),
                activePopup = newPopup(
                    if (totalHeal > 0 && healAmount == 0) "-$hpDamage (+$totalHeal SIPHON)" else popupText,
                    popupColor,
                    PopupTarget.BOSS
                ),
                log = prependLog(
                    prependLog(
                        state.log,
                        logText,
                        if (isSpecial) LogTone.PLAYER_SPECIAL else LogTone.PLAYER_ATTACK
                    ),
                    "${hero.name}: $heroLine",
                    LogTone.SYSTEM
                ),
                stats = state.stats.copy(
                    turnsTaken = state.stats.turnsTaken + 1,
                    totalDamageDealt = state.stats.totalDamageDealt + totalImpact,
                    shieldsBroken = state.stats.shieldsBroken + if (shieldBroken) 1 else 0,
                    critsLanded = state.stats.critsLanded + if (isCrit) 1 else 0
                )
            )
        }

        pauseMs(230)
        _uiState.update { it.copy(boss = it.boss.copy(hitFlash = false)) }
        pauseMs(390)
        _uiState.update { it.copy(activeBurst = null, activePopup = null) }

        if (newBossHp <= 0) {
            finalizeBattle(won = true)
            return
        }

        val transitionTriggered = maybeTriggerPhaseTransition(newBossHp)
        if (transitionTriggered) {
            pauseMs(1100)
            _uiState.update { it.copy(phaseBanner = null, activeBurst = null) }
        }

        runBossTurn()
    }

    private fun maybeTriggerPhaseTransition(bossHp: Int): Boolean {
        val boss = _uiState.value.boss
        val targetPhase = when {
            bossHp <= boss.phase3Threshold && boss.phase != BossPhase.PHASE_3 -> BossPhase.PHASE_3
            bossHp <= boss.phase2Threshold && boss.phase == BossPhase.PHASE_1 -> BossPhase.PHASE_2
            else -> null
        } ?: return false

        val baseShield = when (targetPhase) {
            BossPhase.PHASE_2 -> 50
            BossPhase.PHASE_3 -> 75
            else -> 0
        }
        val fragileMult = if (boss.activeMutator == BattleMutator.FRAGILE_SHIELDS) 0.55f else 1f
        val shieldGrant = (baseShield * boss.tier.hpMultiplier * fragileMult).roundToInt().coerceAtLeast(15)

        soundEngine?.playPhaseHorn()
        val arcDialogue = targetPhase.dialogues.first()

        _uiState.update { state ->
            state.copy(
                boss = state.boss.copy(
                    phase = targetPhase,
                    shield = max(state.boss.shield, shieldGrant),
                    maxShield = max(state.boss.maxShield, shieldGrant),
                    shieldCooldown = 3,
                    nextIntent = if (targetPhase == BossPhase.PHASE_3) BossIntent.HEAVY else BossIntent.STRIKE
                ),
                phaseBanner = targetPhase,
                bossDialogue = arcDialogue,
                bossMood = ReactionMood.RAGE,
                shakeCounter = state.shakeCounter + 1,
                shakeIntensity = if (targetPhase == BossPhase.PHASE_3) 2.1f else 1.65f,
                activeBurst = newBurst("${targetPhase.arcLabel}!", targetPhase.accentColor, PopupTarget.BOSS),
                log = prependLog(
                    state.log,
                    "⚠ ${targetPhase.arcLabel} — ${targetPhase.location}: ${targetPhase.arcStory} (+$shieldGrant Shield) Dread: $arcDialogue",
                    LogTone.PHASE_SHIFT
                ),
                stats = state.stats.copy(
                    highestPhaseReached = max(state.stats.highestPhaseReached, targetPhase.number)
                )
            )
        }
        return true
    }

    private suspend fun runBossTurn() {
        val state = _uiState.value
        val boss = state.boss
        val player = state.player ?: return

        pauseMs(200)

        // Follow the telegraphed intent when valid so RPG counter-play feels fair and strategic!
        val executeShield = boss.nextIntent == BossIntent.BARRIER &&
            boss.phase != BossPhase.PHASE_1 &&
            boss.shield == 0 &&
            boss.shieldCooldown == 0

        if (executeShield) {
            soundEngine?.playShieldCast()
            val baseShield = if (boss.phase == BossPhase.PHASE_3) 75 else 50
            val fragileMult = if (boss.activeMutator == BattleMutator.FRAGILE_SHIELDS) 0.55f else 1f
            val shieldAmount = (baseShield * boss.tier.hpMultiplier * fragileMult).roundToInt().coerceAtLeast(15)
            val moveName = if (boss.phase == BossPhase.PHASE_3) "Aegis Barrier" else "Drakonian Barrier"
            val line = "\"${CharacterBangers.dreadShieldLine(random)}\""
            _uiState.update { current ->
                current.copy(
                    boss = current.boss.copy(
                        shield = shieldAmount,
                        maxShield = shieldAmount,
                        shieldCooldown = 4,
                        lastMoveName = moveName
                    ),
                    bossDialogue = line,
                    bossMood = ReactionMood.SMIRK,
                    playerMood = ReactionMood.IDLE,
                    activeBurst = newBurst("SHIELD!", DoomShieldCyan, PopupTarget.BOSS),
                    activePopup = newPopup("+$shieldAmount SHIELD", DoomShieldCyan, PopupTarget.BOSS),
                    log = prependLog(
                        current.log,
                        "Lord Dread casts $moveName! (+$shieldAmount Shield) $line",
                        LogTone.BOSS_SHIELD
                    )
                )
            }
            pauseMs(720)
            finishRound()
            return
        }

        val move = selectBossMove(boss.phase, boss.nextIntent)
        val councilMap = buildMap {
            boss.dreadAllies.forEach { put(it.id, VillainSide.DREAD_SIDE) }
            boss.heroAllies.forEach { put(it.id, VillainSide.HERO_SIDE) }
        }
        val tierAtk = WarCouncilRules.summarize(boss.tier, councilMap).effectiveAtkMultiplier

        _uiState.update {
            it.copy(
                boss = it.boss.copy(isLunging = true, lastMoveName = move.name),
                projectileSide = ProjectileSide.BOSS_TO_PLAYER,
                projectileColor = move.color
            )
        }
        pauseMs(210)

        val variance = random.nextFloat() * 0.20f + 0.90f
        val mutSpeed = if (boss.activeMutator == BattleMutator.DOUBLE_SPEED) 1.35f else 1f
        val rushAtkScale = if (boss.isBossRush) 1f + (boss.rushWave - 1) * 0.10f else 1f
        var rawDmg = (move.damage * tierAtk * mutSpeed * rushAtkScale * variance).roundToInt()
        if (boss.weakenedTurns > 0) {
            rawDmg = (rawDmg * 0.75f).roundToInt()
        }

        val defenseMitigation = (player.effectiveDefense * 0.65f).roundToInt()
        var finalDmg = max(5, rawDmg - defenseMitigation)
        var blocked = (rawDmg - finalDmg).coerceAtLeast(0)

        val activeDefend = player.isDefending
        val activeGuard = player.hasGuardBuff
        val activeDodge = player.dodgeBuffActive

        val note = when {
            activeDodge -> {
                val reduced = max(3, (finalDmg * 0.40f).roundToInt())
                blocked += (finalDmg - reduced)
                finalDmg = reduced
                " (Silk-dodged!)"
            }
            activeDefend || activeGuard -> {
                val reduced = max(4, (finalDmg * 0.44f).roundToInt())
                blocked += (finalDmg - reduced)
                finalDmg = reduced
                if (activeDefend) " (Blocked!)" else " (Guard!)"
            }
            else -> ""
        }

        val newPlayerHp = (player.hp - finalDmg).coerceAtLeast(0)
        val vampireBossHeal = if (boss.activeMutator == BattleMutator.VAMPIRE_ECHO) (finalDmg * 0.15f).roundToInt() else 0
        val newBossHp = (boss.hp + move.drain + vampireBossHeal).coerceAtMost(boss.maxHp)
        val actualHeal = newBossHp - boss.hp

        val logText = buildString {
            append("Lord Dread fires ${move.name} for $finalDmg dmg$note")
            if (boss.weakenedTurns > 0) append(" [Weakened]")
            if (actualHeal > 0) append(" and drains +$actualHeal HP!")
            else append("!")
        }

        if (activeDefend || activeGuard || activeDodge) {
            soundEngine?.playDefend()
        } else {
            soundEngine?.playBossAttack()
        }
        val tauntLine = "\"${CharacterBangers.dreadAttackLine(random)}\""

        _uiState.update { current ->
            current.copy(
                player = player.copy(
                    hp = newPlayerHp,
                    hitFlash = true,
                    hasGuardBuff = false,
                    dodgeBuffActive = false
                ),
                boss = current.boss.copy(
                    hp = newBossHp,
                    isLunging = false
                ),
                bossDialogue = tauntLine,
                bossMood = if (move.drain > 0 || boss.nextIntent == BossIntent.HEAVY) ReactionMood.LAUGH else ReactionMood.ATTACK,
                playerMood = if (activeDefend || activeGuard || activeDodge) ReactionMood.SMIRK else ReactionMood.HURT,
                projectileSide = ProjectileSide.NONE,
                shakeCounter = current.shakeCounter + 1,
                shakeIntensity = if (activeDefend || activeDodge) move.shakePower * 0.65f else move.shakePower,
                activeBurst = newBurst(
                    if (activeDodge) "DODGE!" else if (activeDefend) "BLOCK!" else move.soundWord,
                    if (activeDefend || activeDodge) ActionCobalt else move.color,
                    PopupTarget.PLAYER
                ),
                activePopup = newPopup(
                    "-$finalDmg${if (actualHeal > 0) " (DRAIN +$actualHeal)" else ""}",
                    if (activeDefend || activeDodge) ActionCobalt else HpRed,
                    PopupTarget.PLAYER
                ),
                log = prependLog(current.log, logText, LogTone.BOSS_ATTACK),
                stats = current.stats.copy(
                    totalDamageBlocked = current.stats.totalDamageBlocked + blocked
                )
            )
        }

        pauseMs(220)
        _uiState.update { it.copy(player = it.player?.copy(hitFlash = false)) }
        pauseMs(410)

        if (newPlayerHp <= 0) {
            finalizeBattle(won = false)
            return
        }

        // Fire War Council villain assists (Dread's lieutenants, then Player's defectors)
        if (resolveCouncilAssists()) {
            return
        }

        finishRound()
    }

    private fun resolveCouncilAssists(): Boolean {
        val state = _uiState.value
        val boss = state.boss
        val player = state.player ?: return false
        if (boss.dreadAllies.isEmpty() && boss.heroAllies.isEmpty()) return false

        var pHp = player.hp
        var bHp = boss.hp
        var bShield = boss.shield
        var bMaxShield = boss.maxShield
        var logs = state.log
        var dmgDealtDelta = 0
        var blockedDelta = 0

        for (villain in boss.dreadAllies) {
            when (villain.dreadAssistKind) {
                VillainAssistKind.STRIKE -> {
                    val dmg = if (player.isDefending || player.hasGuardBuff) {
                        val reduced = max(2, villain.dreadAssistPower / 2)
                        blockedDelta += (villain.dreadAssistPower - reduced)
                        reduced
                    } else {
                        villain.dreadAssistPower
                    }
                    pHp = (pHp - dmg).coerceAtLeast(0)
                    logs = prependLog(logs, "${villain.emoji} ${villain.name} uses ${villain.dreadAssistName} for $dmg dmg!", LogTone.BOSS_ATTACK)
                }
                VillainAssistKind.SHIELD -> {
                    bShield += villain.dreadAssistPower
                    bMaxShield = max(bMaxShield, bShield)
                    logs = prependLog(logs, "${villain.emoji} ${villain.name} fortifies Dread with ${villain.dreadAssistName} (+${villain.dreadAssistPower} Shield)!", LogTone.BOSS_SHIELD)
                }
                VillainAssistKind.HEAL -> {
                    val nextB = (bHp + villain.dreadAssistPower).coerceAtMost(boss.maxHp)
                    val healed = nextB - bHp
                    bHp = nextB
                    if (healed > 0) {
                        logs = prependLog(logs, "${villain.emoji} ${villain.name} mends Dread via ${villain.dreadAssistName} (+$healed HP)!", LogTone.BOSS_SHIELD)
                    }
                }
            }
        }

        if (pHp <= 0) {
            _uiState.update { current ->
                current.copy(
                    player = player.copy(hp = 0),
                    boss = current.boss.copy(hp = bHp, shield = bShield, maxShield = bMaxShield),
                    log = logs,
                    stats = current.stats.copy(totalDamageBlocked = current.stats.totalDamageBlocked + blockedDelta)
                )
            }
            finalizeBattle(won = false)
            return true
        }

        for (ally in boss.heroAllies) {
            when (ally.heroAssistKind) {
                VillainAssistKind.STRIKE -> {
                    val dmg = ally.heroAssistPower
                    val absorbed = minOf(bShield, dmg)
                    bShield -= absorbed
                    val hpHit = dmg - absorbed
                    bHp = (bHp - hpHit).coerceAtLeast(0)
                    dmgDealtDelta += dmg
                    logs = prependLog(logs, "${ally.emoji} ${ally.name} assists with ${ally.heroAssistName} for $dmg dmg!", LogTone.PLAYER_ATTACK)
                }
                VillainAssistKind.HEAL, VillainAssistKind.SHIELD -> {
                    val nextP = (pHp + ally.heroAssistPower).coerceAtMost(player.maxHp)
                    val healed = nextP - pHp
                    pHp = nextP
                    if (healed > 0) {
                        logs = prependLog(logs, "${ally.emoji} ${ally.name} backs you up with ${ally.heroAssistName} (+$healed HP)!", LogTone.PLAYER_ITEM)
                    }
                }
            }
        }

        _uiState.update { current ->
            current.copy(
                player = player.copy(hp = pHp),
                boss = current.boss.copy(hp = bHp, shield = bShield, maxShield = bMaxShield),
                log = logs,
                stats = current.stats.copy(
                    totalDamageDealt = current.stats.totalDamageDealt + dmgDealtDelta,
                    totalDamageBlocked = current.stats.totalDamageBlocked + blockedDelta
                )
            )
        }

        if (bHp <= 0) {
            finalizeBattle(won = true)
            return true
        }
        return false
    }

    private fun finishRound() {
        _uiState.update { current ->
            val p = current.player
            val cdTick = if (current.boss.activeMutator == BattleMutator.DOUBLE_SPEED) 2 else 1
            val nextCd = p?.let { (it.specialCooldownRemaining - cdTick).coerceAtLeast(0) } ?: 0
            val nextAtkBuff = p?.let { (it.attackBuffTurns - 1).coerceAtLeast(0) } ?: 0
            val nextBossWeak = (current.boss.weakenedTurns - 1).coerceAtLeast(0)
            val nextBossShieldCd = (current.boss.shieldCooldown - 1).coerceAtLeast(0)
            val justReady = (p != null && p.specialCooldownRemaining > 0 && nextCd == 0)

            val nextIntent = rollBossIntent(
                phase = current.boss.phase,
                shield = current.boss.shield,
                shieldCooldown = nextBossShieldCd
            )

            current.copy(
                player = p?.copy(
                    specialCooldownRemaining = nextCd,
                    attackBuffTurns = nextAtkBuff,
                    isDefending = false
                ),
                boss = current.boss.copy(
                    weakenedTurns = nextBossWeak,
                    shieldCooldown = nextBossShieldCd,
                    nextIntent = nextIntent
                ),
                isPlayerTurn = true,
                isAnimating = false,
                playerMood = ReactionMood.IDLE,
                bossMood = if (current.boss.weakenedTurns > 0) ReactionMood.PANIC else ReactionMood.IDLE,
                activeBurst = null,
                activePopup = if (justReady) {
                    newPopup("${p.hero.specialShort} READY!", HpGreen, PopupTarget.PLAYER)
                } else {
                    null
                }
            )
        }
    }

    private fun finalizeBattle(won: Boolean) {
        soundEngine?.stopMusic()
        val current = _uiState.value
        val hero = current.player?.hero ?: current.selectedHero
        val stats = current.stats
        val tierMult = current.boss.rewardMultiplier

        val baseXp = if (won) {
            110 + max(0, (16 - stats.turnsTaken) * 6)
        } else {
            25 + stats.highestPhaseReached * 18 + (stats.totalDamageDealt / 15)
        }
        val xpEarned = (baseXp * tierMult).roundToInt().coerceAtLeast(20)
        val rank = when {
            won && stats.turnsTaken <= 9 -> "S"
            won && stats.turnsTaken <= 13 -> "A"
            won -> "B"
            stats.highestPhaseReached >= 3 -> "B"
            stats.highestPhaseReached >= 2 -> "C"
            else -> "D"
        }

        val baseGold = if (won) 110 else 35
        val rankBonus = when (rank) {
            "S" -> 65
            "A" -> 40
            "B" -> 20
            "C" -> 10
            else -> 0
        }
        val breakPerShield = if (current.boss.activeMutator == BattleMutator.FRAGILE_SHIELDS) 43 else 18
        val breakBonus = stats.shieldsBroken * breakPerShield
        val blockBonus = (stats.totalDamageBlocked * 0.35f).roundToInt()
        val rushBonus = if (won && current.boss.isBossRush) current.boss.rushWave * 20 else 0
        val goldEarned = ((baseGold + rankBonus + breakBonus + blockBonus + rushBonus) * tierMult).roundToInt()
        val breakdown = buildString {
            append("Base $baseGold")
            if (rankBonus > 0) append(" + Rank $rank $rankBonus")
            if (breakBonus > 0) append(" + Breaks $breakBonus")
            if (blockBonus > 0) append(" + Block $blockBonus")
            if (rushBonus > 0) append(" + Rush $rushBonus")
            if (tierMult > 1f) append(" ×${"%.2f".format(tierMult)}")
        }

        val prevProgress = current.progressOf(hero.id)
        val (newProgress, leveledUp) = prevProgress.addXp(xpEarned)
        val updatedMap = current.heroProgress.toMutableMap().apply {
            put(hero.id, newProgress)
        }
        val nextBestStreak = if (won && current.boss.isBossRush) {
            max(current.rushBestStreak, current.boss.rushWave)
        } else {
            current.rushBestStreak
        }
        val carryHpRatio = current.player?.hpRatio ?: 1f

        if (won) {
            if (leveledUp) soundEngine?.playLevelUp() else soundEngine?.playVictory()
        } else {
            soundEngine?.playDefeat()
        }

        val reward = BattleReward(
            xpEarned = xpEarned,
            goldEarned = goldEarned,
            goldBreakdown = breakdown,
            leveledUp = leveledUp,
            newLevel = newProgress.level,
            rank = rank,
            rushWaveCleared = if (won && current.boss.isBossRush) current.boss.rushWave else 0,
            mutatorBadge = if (current.boss.activeMutator != BattleMutator.NONE) current.boss.activeMutator.title else null
        )

        _uiState.update { state ->
            state.copy(
                screen = if (won) GameScreen.VICTORY else GameScreen.DEFEAT,
                heroProgress = updatedMap,
                totalGold = state.totalGold + goldEarned,
                rushBestStreak = nextBestStreak,
                rushCarryHpRatio = carryHpRatio,
                lastReward = reward,
                showItemPouch = false,
                showTauntDialog = false,
                showShopDialog = false,
                showCouncilDialog = false,
                isAnimating = false,
                isPlayerTurn = false,
                playerMood = if (won) ReactionMood.COOL else ReactionMood.CRY,
                bossMood = if (won) ReactionMood.CRY else ReactionMood.LAUGH,
                bossDialogue = if (won) null else state.bossDialogue,
                endVerdictState = if (enableAi) EndVerdictState.Streaming("") else EndVerdictState.Idle,
                activeBurst = newBurst(
                    if (won) "K.O.!" else "DEFEATED!",
                    if (won) ActionGold else HpRed,
                    if (won) PopupTarget.BOSS else PopupTarget.PLAYER
                ),
                log = prependLog(
                    state.log,
                    if (won) {
                        "VICTORY! Rank $rank • +$xpEarned XP, +$goldEarned Gold" +
                            if (leveledUp) " — LEVEL UP to Lv.${newProgress.level}!" else "!"
                    } else {
                        "${hero.name} fell in ${state.boss.phase.arcLabel}. Earned +$xpEarned XP & +$goldEarned Gold."
                    },
                    LogTone.PHASE_SHIFT
                )
            )
        }

        if (enableAi) {
            streamEndVerdict(won = won, reward = reward)
        }
    }

    fun refreshEndVerdict() {
        val state = _uiState.value
        if (state.screen != GameScreen.VICTORY && state.screen != GameScreen.DEFEAT) return
        val reward = state.lastReward ?: return
        if (!enableAi || state.endVerdictState is EndVerdictState.Streaming) return
        soundEngine?.playSelect()
        verdictRollSeed++
        streamEndVerdict(won = state.screen == GameScreen.VICTORY, reward = reward)
    }

    fun useOfflineVerdict() {
        val state = _uiState.value
        if (state.screen != GameScreen.VICTORY && state.screen != GameScreen.DEFEAT) return
        verdictJob?.cancel()
        soundEngine?.playSelect()
        verdictRollSeed++
        val stats = state.stats
        val hasBlunders = stats.unusedSpecialTurns > 0 ||
            stats.hitsIntoShieldWithoutSpecial > 0 ||
            stats.attackedAtLowHpWithMedkit > 0
        val offlineQuote = CharacterBangers.offlinePostFightVerdict(
            won = state.screen == GameScreen.VICTORY,
            hasBlunders = hasBlunders,
            rollSeed = verdictRollSeed,
            random = random
        )
        _uiState.update { it.copy(endVerdictState = EndVerdictState.Success(offlineQuote)) }
    }

    private fun streamEndVerdict(won: Boolean, reward: BattleReward) {
        val state = _uiState.value
        val player = state.player
        val stats = state.stats
        val context = PostFightContext(
            won = won,
            heroName = player?.hero?.name ?: state.selectedHero.name,
            weaponName = player?.equippedWeapon?.name,
            tierLabel = state.boss.tier.label,
            rank = reward.rank,
            turnsTaken = stats.turnsTaken,
            damageDealt = stats.totalDamageDealt,
            damageBlocked = stats.totalDamageBlocked,
            shieldsBroken = stats.shieldsBroken,
            highestPhase = stats.highestPhaseReached,
            unusedSpecialTurns = stats.unusedSpecialTurns,
            hitsIntoShieldWithoutSpecial = stats.hitsIntoShieldWithoutSpecial,
            attackedAtLowHpWithMedkit = stats.attackedAtLowHpWithMedkit,
            itemsUsed = stats.itemsUsed,
            dreadAllies = state.boss.dreadAllies.map { it.name },
            heroAllies = state.boss.heroAllies.map { it.name },
            rerollSeed = verdictRollSeed
        )

        verdictJob?.cancel()
        _uiState.update { it.copy(endVerdictState = EndVerdictState.Streaming("")) }
        verdictJob = viewModelScope.launch {
            try {
                val reply = tauntRepository.generatePostFightVerdictStream(context) { partial ->
                    _uiState.update { current ->
                        current.copy(endVerdictState = EndVerdictState.Streaming(partial))
                    }
                }
                if (reply.isNotBlank()) {
                    _uiState.update { it.copy(endVerdictState = EndVerdictState.Success(reply)) }
                } else {
                    _uiState.update {
                        it.copy(endVerdictState = EndVerdictState.Error("Lord Dread choked on his own ego. Tap New Roast."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Post-fight verdict timed out after fallback", e)
                _uiState.update {
                    it.copy(endVerdictState = EndVerdictState.Error("Verdict timed out. Tap New Roast to retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Post-fight verdict failed", e)
                _uiState.update {
                    it.copy(
                        endVerdictState = EndVerdictState.Error(
                            e.localizedMessage ?: "Couldn't reach Lord Dread for his verdict."
                        )
                    )
                }
            }
        }
    }

    private fun rollBossIntent(
        phase: BossPhase,
        shield: Int,
        shieldCooldown: Int
    ): BossIntent {
        if (phase != BossPhase.PHASE_1 && shield == 0 && shieldCooldown == 0 && random.nextFloat() < 0.36f) {
            return BossIntent.BARRIER
        }
        return when (phase) {
            BossPhase.PHASE_1 -> if (random.nextFloat() < 0.30f) BossIntent.HEAVY else BossIntent.STRIKE
            BossPhase.PHASE_2 -> when (random.nextInt(3)) {
                0 -> BossIntent.HEAVY
                1 -> BossIntent.DRAIN
                else -> BossIntent.STRIKE
            }
            BossPhase.PHASE_3 -> when (random.nextInt(3)) {
                0 -> BossIntent.HEAVY
                1 -> BossIntent.DRAIN
                else -> BossIntent.HEAVY
            }
        }
    }

    private fun selectBossMove(phase: BossPhase, intent: BossIntent): BossMove = when (phase) {
        BossPhase.PHASE_1 -> when (intent) {
            BossIntent.HEAVY -> BossMove("Sovereign Rebuke", 28, 0, "BAM!", DoomEmerald, 1.2f)
            else -> if (random.nextBoolean()) {
                BossMove("Dreadbolt Blast", 21, 0, "PEW!", DoomEmerald, 0.95f)
            } else {
                BossMove("Dread Gauntlet", 25, 0, "WHAM!", DoomEmerald, 1.1f)
            }
        }
        BossPhase.PHASE_2 -> when (intent) {
            BossIntent.DRAIN -> BossMove("Void Crush", 28, 12, "CRUSH!", DoomAmber, 1.35f)
            BossIntent.HEAVY -> BossMove("Citadel Beam", 33, 0, "ZAP!", DoomAmber, 1.4f)
            else -> BossMove("Runic Bolt", 30, 0, "FZZT!", DoomAmber, 1.3f)
        }
        BossPhase.PHASE_3 -> when (intent) {
            BossIntent.DRAIN -> BossMove("Sovereign Drain", 34, 22, "DRAIN!", DoomViolet, 1.55f)
            BossIntent.HEAVY -> BossMove("Eclipse Beam", 40, 0, "DREAD!", DoomViolet, 1.85f)
            else -> BossMove("Final Decree", 37, 0, "BOOM!", DoomViolet, 1.75f)
        }
    }

    private suspend fun pauseMs(durationMs: Long) {
        val scaled = (durationMs * delayScale).toLong()
        if (scaled > 0L) delay(scaled)
    }

    private fun newLog(text: String, tone: LogTone) = BattleLogEntry(eventSeq++, text, tone)

    private fun prependLog(list: List<BattleLogEntry>, text: String, tone: LogTone): List<BattleLogEntry> {
        return (listOf(newLog(text, tone)) + list).take(24)
    }

    private fun newPopup(text: String, color: Color, target: PopupTarget) =
        FloatingPopup(eventSeq++, text, color, target)

    private fun newBurst(word: String, color: Color, target: PopupTarget) =
        ComicBurst(eventSeq++, word, color, target)

    private data class ItemOutcome(
        val player: PlayerBattleState,
        val popup: String,
        val burst: String,
        val log: String
    )

    private data class BossMove(
        val name: String,
        val damage: Int,
        val drain: Int,
        val soundWord: String,
        val color: Color,
        val shakePower: Float
    )
}
