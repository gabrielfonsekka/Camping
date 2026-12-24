package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CampingViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = CampingPreferences(application)

    private val _uiState = MutableStateFlow(CampingUiState())
    val uiState: StateFlow<CampingUiState> = _uiState.asStateFlow()

    private var botJob: Job? = null
    private var localPlayerName: String = "Campista 1"

    private val lanSession = LocalLanSession(
        context = application,
        scope = viewModelScope,
        onEvent = ::handleLanEvent,
    )
    val lanState: StateFlow<LanConnectionState> = lanSession.state

    init {
        viewModelScope.launch {
            preferences.quickTapPlayFlow.collect { enabled ->
                _uiState.update { it.copy(quickTapPlay = enabled) }
            }
        }
    }

    fun selectMode(mode: GameMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun setQuickTapPlay(enabled: Boolean) {
        _uiState.update { it.copy(quickTapPlay = enabled, selectedCardId = if (enabled) null else it.selectedCardId) }
        viewModelScope.launch {
            preferences.setQuickTapPlay(enabled)
        }
    }

    fun startGame(mode: GameMode = _uiState.value.mode) {
        botJob?.cancel()
        if (mode == GameMode.LOCAL_LAN) {
            lanSession.refreshLocalIp()
            _uiState.update {
                it.copy(
                    mode = GameMode.LOCAL_LAN,
                    phase = GamePhase.LAN_LOBBY,
                    selectedCardId = null,
                    discardSelectionIds = emptySet(),
                    showRestartConfirm = false,
                )
            }
            return
        }
        lanSession.sendLeaveAndStop()
        val current = _uiState.value
        _uiState.value = CampingGameEngine.createNewMatch(
            mode = mode,
            scoreP1 = current.scoreP1,
            scoreP2 = current.scoreP2,
            quickTapPlay = current.quickTapPlay,
        )
    }

    fun hostLanRoom(displayName: String) {
        localPlayerName = displayName.trim().ifEmpty { "Campista 1" }.take(20)
        lanSession.startHosting(localPlayerName)
    }

    fun discoverLanRooms() {
        lanSession.startDiscovery()
    }

    fun joinLanRoom(hostIp: String, port: Int, displayName: String) {
        val safeName = displayName.trim().ifEmpty { "Campista 2" }.take(20)
        localPlayerName = safeName
        lanSession.connectToHost(hostIp, port, safeName)
    }

    fun leaveLanLobby() {
        lanSession.sendLeaveAndStop()
        _uiState.update {
            it.copy(
                phase = GamePhase.START_MENU,
                selectedCardId = null,
                discardSelectionIds = emptySet(),
                showRestartConfirm = false,
            )
        }
    }

    fun restartMatch() {
        botJob?.cancel()
        val current = _uiState.value
        if (current.mode == GameMode.LOCAL_LAN) {
            if (lanSession.state.value.role == LanRole.GUEST) {
                lanSession.sendGuestAction("RESTART")
                _uiState.update { it.copy(showRestartConfirm = false) }
                return
            }
            val peer = lanSession.state.value.peerName ?: "Campista 2"
            val next = CampingGameEngine.createNewMatch(
                mode = GameMode.LOCAL_LAN,
                scoreP1 = current.scoreP1,
                scoreP2 = current.scoreP2,
                p1Name = localPlayerName,
                p2Name = peer,
                quickTapPlay = current.quickTapPlay,
            ).copy(showRestartConfirm = false)
            _uiState.value = next
            lanSession.sendGameState(next)
            return
        }
        _uiState.value = CampingGameEngine.createNewMatch(
            mode = current.mode,
            scoreP1 = current.scoreP1,
            scoreP2 = current.scoreP2,
            quickTapPlay = current.quickTapPlay,
        ).copy(showRestartConfirm = false)
    }

    fun returnToMenu() {
        botJob?.cancel()
        lanSession.sendLeaveAndStop()
        _uiState.update {
            CampingUiState(
                mode = it.mode,
                phase = GamePhase.START_MENU,
                scoreP1 = it.scoreP1,
                scoreP2 = it.scoreP2,
                quickTapPlay = it.quickTapPlay,
            )
        }
    }

    fun onCardLongClicked(cardId: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYER_TURN) return
        if (state.activePlayerIndex != state.bottomPlayerIndex) return
        val inHand = state.bottomPlayer?.hand?.any { it.id == cardId } == true
        if (!inHand) return

        _uiState.update { current ->
            val updated = if (cardId in current.discardSelectionIds) {
                current.discardSelectionIds - cardId
            } else {
                current.discardSelectionIds + cardId
            }
            current.copy(
                selectedCardId = null,
                discardSelectionIds = updated,
            )
        }
    }

    fun onCardClicked(cardId: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYER_TURN) return
        if (state.activePlayerIndex != state.bottomPlayerIndex) return

        // While in multi-discard mode, tapping toggles cards in/out of the discard selection!
        if (state.discardSelectionIds.isNotEmpty()) {
            val inHand = state.bottomPlayer?.hand?.any { it.id == cardId } == true
            if (!inHand) return
            _uiState.update { current ->
                val updated = if (cardId in current.discardSelectionIds) {
                    current.discardSelectionIds - cardId
                } else {
                    current.discardSelectionIds + cardId
                }
                current.copy(
                    selectedCardId = null,
                    discardSelectionIds = updated,
                )
            }
            return
        }

        // Optional quick-tap auto-play mode: tapping a playable card plays it immediately!
        if (state.quickTapPlay) {
            val actor = state.bottomPlayer ?: return
            val rival = state.topPlayer ?: return
            val card = actor.hand.firstOrNull { it.id == cardId } ?: return
            val canAutoPlay = when (card.kind.category) {
                CardCategory.GEAR -> CampingGameEngine.canPlayGearOnSelf(actor, card)
                CardCategory.DEFENSE -> CampingGameEngine.validProtectionTargets(actor, card).isNotEmpty()
                CardCategory.ATTACK -> CampingGameEngine.canAttackRival(rival, card)
                CardCategory.STEAL -> CampingGameEngine.validStealTargets(rival, card).isNotEmpty()
            }
            if (canAutoPlay) {
                playCardDirectly(cardId, null)
                return
            }
        }

        _uiState.update { current ->
            val toggled = if (current.selectedCardId == cardId) null else cardId
            current.copy(selectedCardId = toggled)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedCardId = null) }
    }

    fun clearDiscardSelection() {
        _uiState.update { it.copy(discardSelectionIds = emptySet()) }
    }

    fun confirmDiscardSelection() {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYER_TURN) return
        if (state.activePlayerIndex != state.bottomPlayerIndex) return
        val ids = state.discardSelectionIds.toList()
        if (ids.isEmpty()) return

        if (state.mode == GameMode.LOCAL_LAN && lanSession.state.value.role == LanRole.GUEST) {
            lanSession.sendGuestAction("DISCARD_BATCH", cardIds = ids)
            _uiState.update { it.copy(selectedCardId = null, discardSelectionIds = emptySet()) }
            return
        }

        val next = CampingGameEngine.discardCards(state, state.activePlayerIndex, ids)
        _uiState.value = next
        syncIfLanHost(next)
        maybeScheduleBotTurn(next)
    }

    fun playSelectedCard(targetGear: GearType? = null) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYER_TURN) return
        if (state.activePlayerIndex != state.bottomPlayerIndex) return
        val cardId = state.selectedCardId ?: return
        playCardDirectly(cardId, targetGear)
    }

    fun playCardDirectly(cardId: Int, targetGear: GearType? = null) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYER_TURN) return
        if (state.activePlayerIndex != state.bottomPlayerIndex) return

        if (state.mode == GameMode.LOCAL_LAN && lanSession.state.value.role == LanRole.GUEST) {
            lanSession.sendGuestAction("PLAY", cardId = cardId, targetGear = targetGear)
            _uiState.update { it.copy(selectedCardId = null, discardSelectionIds = emptySet()) }
            return
        }

        val next = CampingGameEngine.playCard(state, state.activePlayerIndex, cardId, targetGear)
        _uiState.value = next
        syncIfLanHost(next)
        maybeScheduleBotTurn(next)
    }

    fun discardSelectedCard() {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYER_TURN) return
        if (state.activePlayerIndex != state.bottomPlayerIndex) return
        val cardId = state.selectedCardId ?: return
        discardCardDirectly(cardId)
    }

    fun discardCardDirectly(cardId: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYER_TURN) return
        if (state.activePlayerIndex != state.bottomPlayerIndex) return

        if (state.mode == GameMode.LOCAL_LAN && lanSession.state.value.role == LanRole.GUEST) {
            lanSession.sendGuestAction("DISCARD", cardId = cardId)
            _uiState.update { it.copy(selectedCardId = null, discardSelectionIds = emptySet()) }
            return
        }

        val next = CampingGameEngine.discardCard(state, state.activePlayerIndex, cardId)
        _uiState.value = next
        syncIfLanHost(next)
        maybeScheduleBotTurn(next)
    }

    fun passTurn() {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYER_TURN) return
        if (state.activePlayerIndex != state.bottomPlayerIndex) return

        if (state.mode == GameMode.LOCAL_LAN && lanSession.state.value.role == LanRole.GUEST) {
            lanSession.sendGuestAction("PASS")
            _uiState.update { it.copy(selectedCardId = null, discardSelectionIds = emptySet()) }
            return
        }

        val next = CampingGameEngine.passTurn(state, state.activePlayerIndex)
        _uiState.value = next
        syncIfLanHost(next)
        maybeScheduleBotTurn(next)
    }

    fun drawIfPossible() {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYER_TURN) return
        if (state.activePlayerIndex != state.bottomPlayerIndex) return
        val actor = state.activePlayer ?: return
        if (actor.hand.size >= CampingDeck.MAX_HAND_SIZE) return

        if (state.mode == GameMode.LOCAL_LAN && lanSession.state.value.role == LanRole.GUEST) {
            lanSession.sendGuestAction("DRAW")
            return
        }

        val next = CampingGameEngine.drawOne(state, state.activePlayerIndex, logDraw = true)
        _uiState.value = next
        syncIfLanHost(next)
    }

    fun confirmHandoffReady() {
        val state = _uiState.value
        if (state.phase != GamePhase.HANDOFF_CURTAIN) return
        _uiState.update { it.copy(phase = GamePhase.PLAYER_TURN) }
    }

    fun setRulesSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showRulesSheet = visible) }
    }

    fun setLogSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showLogSheet = visible) }
    }

    fun setRestartConfirmVisible(visible: Boolean) {
        _uiState.update { it.copy(showRestartConfirm = visible) }
    }

    private fun handleLanEvent(event: LanIncomingEvent) {
        when (event) {
            is LanIncomingEvent.PeerJoined -> {
                if (lanSession.state.value.role == LanRole.HOST) {
                    val current = _uiState.value
                    val match = CampingGameEngine.createNewMatch(
                        mode = GameMode.LOCAL_LAN,
                        scoreP1 = 0,
                        scoreP2 = 0,
                        p1Name = localPlayerName,
                        p2Name = event.peerName,
                        quickTapPlay = current.quickTapPlay,
                    )
                    _uiState.value = match
                    lanSession.sendGameState(match)
                }
            }

            is LanIncomingEvent.StateReceived -> {
                _uiState.update { cur ->
                    val handIds = event.state.bottomPlayer?.hand?.map { it.id }?.toSet().orEmpty()
                    val isGuestTurn = event.state.phase == GamePhase.PLAYER_TURN &&
                        event.state.activePlayerIndex == 1
                    val stillInHand = cur.selectedCardId?.takeIf { isGuestTurn && it in handIds }
                    val keptDiscardIds = if (isGuestTurn) cur.discardSelectionIds.intersect(handIds) else emptySet()
                    event.state.copy(
                        localPlayerIndex = 1,
                        selectedCardId = stillInHand,
                        discardSelectionIds = keptDiscardIds,
                        quickTapPlay = cur.quickTapPlay,
                        showRulesSheet = cur.showRulesSheet,
                        showLogSheet = cur.showLogSheet,
                        showRestartConfirm = cur.showRestartConfirm,
                    )
                }
            }

            is LanIncomingEvent.GuestAction -> {
                val cur = _uiState.value
                if (cur.mode != GameMode.LOCAL_LAN) return
                if (event.action == "RESTART") {
                    val peer = lanSession.state.value.peerName ?: "Campista 2"
                    val restarted = CampingGameEngine.createNewMatch(
                        mode = GameMode.LOCAL_LAN,
                        scoreP1 = cur.scoreP1,
                        scoreP2 = cur.scoreP2,
                        p1Name = localPlayerName,
                        p2Name = peer,
                        quickTapPlay = cur.quickTapPlay,
                    )
                    _uiState.value = restarted
                    lanSession.sendGameState(restarted)
                    return
                }
                if (cur.phase != GamePhase.PLAYER_TURN || cur.activePlayerIndex != 1) return
                val next = when (event.action) {
                    "PLAY" -> event.cardId?.let { id ->
                        CampingGameEngine.playCard(cur, 1, id, event.targetGear)
                    } ?: cur
                    "DISCARD" -> event.cardId?.let { id ->
                        CampingGameEngine.discardCard(cur, 1, id)
                    } ?: cur
                    "DISCARD_BATCH" -> CampingGameEngine.discardCards(cur, 1, event.cardIds)
                    "PASS" -> CampingGameEngine.passTurn(cur, 1)
                    "DRAW" -> CampingGameEngine.drawOne(cur, 1, logDraw = true)
                    else -> cur
                }
                _uiState.value = next
                lanSession.sendGameState(next)
            }

            is LanIncomingEvent.Disconnected -> {
                _uiState.update { cur ->
                    if (cur.mode == GameMode.LOCAL_LAN && cur.phase != GamePhase.START_MENU) {
                        cur.copy(
                            phase = GamePhase.LAN_LOBBY,
                            lastBanner = FeedbackBanner(
                                id = (cur.lastBanner?.id ?: 0) + 1,
                                text = event.reason,
                                tone = LogTone.ATTACK,
                            ),
                        )
                    } else cur
                }
            }
        }
    }

    private fun syncIfLanHost(state: CampingUiState) {
        if (state.mode == GameMode.LOCAL_LAN && lanSession.state.value.role == LanRole.HOST) {
            lanSession.sendGameState(state)
        }
    }

    private fun maybeScheduleBotTurn(state: CampingUiState) {
        if (state.phase != GamePhase.BOT_THINKING) return
        botJob?.cancel()
        val delayMs = if (state.discardedThisTurn > 0) 600L else 950L
        botJob = viewModelScope.launch {
            delay(delayMs)
            val current = _uiState.value
            if (current.phase != GamePhase.BOT_THINKING) return@launch
            val botIndex = current.activePlayerIndex
            val next = when (val move = CampingGameEngine.chooseBotMove(current, botIndex)) {
                is CampingGameEngine.BotMove.Play ->
                    CampingGameEngine.playCard(current, botIndex, move.cardId, move.targetGear)
                is CampingGameEngine.BotMove.Discard ->
                    CampingGameEngine.discardCard(current, botIndex, move.cardId)
                CampingGameEngine.BotMove.Pass ->
                    CampingGameEngine.passTurn(current, botIndex)
            }
            _uiState.value = next
            if (next.phase == GamePhase.BOT_THINKING) {
                maybeScheduleBotTurn(next)
            }
        }
    }

    override fun onCleared() {
        botJob?.cancel()
        lanSession.sendLeaveAndStop()
        super.onCleared()
    }
}
