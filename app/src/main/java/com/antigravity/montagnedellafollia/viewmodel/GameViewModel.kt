package com.antigravity.montagnedellafollia.viewmodel

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.montagnedellafollia.engine.GameEngine
import com.antigravity.montagnedellafollia.model.GamePhase
import com.antigravity.montagnedellafollia.model.GameState
import com.antigravity.montagnedellafollia.network.GameStateSerializer
import com.antigravity.montagnedellafollia.network.LocalMultiplayerManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

enum class PlayMode {
    SINGLE_DEVICE,
    WIFI_HOST,
    WIFI_CLIENT
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    val multiplayer = LocalMultiplayerManager(application)

    private val _playMode = MutableStateFlow(PlayMode.SINGLE_DEVICE)
    val playMode: StateFlow<PlayMode> = _playMode

    private val _localPlayerName = MutableStateFlow("Esploratore 1")
    val localPlayerName: StateFlow<String> = _localPlayerName

    private val _viewingPlayerId = MutableStateFlow<String?>(null)
    val viewingPlayerId: StateFlow<String?> = _viewingPlayerId

    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState

    private val _uiError = MutableStateFlow<String?>(null)
    val uiError: StateFlow<String?> = _uiError

    private val _isCentralTable = MutableStateFlow(false)
    val isCentralTable: StateFlow<Boolean> = _isCentralTable

    private val _devModeEnabled = MutableStateFlow(false)
    val devModeEnabled: StateFlow<Boolean> = _devModeEnabled

    private var timerJob: Job? = null
    private var researchJob: Job? = null

    init {
        multiplayer.onStateReceivedFromHost = { stateJson ->
            val parsed = GameStateSerializer.fromJson(stateJson)
            _gameState.value = parsed
            if (_viewingPlayerId.value == null) {
                _viewingPlayerId.value = parsed.players.find { it.name == _localPlayerName.value }?.id
                    ?: parsed.players.firstOrNull()?.id
            }
        }

        multiplayer.onActionReceivedFromClient = { actionJson ->
            handleRemoteAction(actionJson)
        }
        multiplayer.currentGameStateProvider = { _gameState.value }
        multiplayer.currentGameStateJsonProvider = { _gameState.value?.let { GameStateSerializer.toJson(it) } }
    }

    fun clearError() {
        _uiError.value = null
    }

    fun setDevMode(enabled: Boolean) {
        _devModeEnabled.value = enabled
    }

    fun startSingleDeviceGame(playerNames: List<String>) {
        multiplayer.stopAll()
        _isCentralTable.value = false
        _playMode.value = PlayMode.SINGLE_DEVICE
        val state = GameEngine.createGame(playerNames)
        _gameState.value = state
        _viewingPlayerId.value = state.players.first().id
        startOrStopTimerIfNeeded(state)
    }

    fun hostWifiGame(hostName: String) {
        _isCentralTable.value = false
        _playMode.value = PlayMode.WIFI_HOST
        _localPlayerName.value = hostName
        multiplayer.startHost(hostName)
    }

    fun startWifiHostedMatch() {
        val names = multiplayer.lobbyPlayers.value
        if (names.size !in 3..5) {
            _uiError.value = "Servono da 3 a 5 giocatori nella stanza (attuali: ${names.size})."
            return
        }
        val state = GameEngine.createGame(names)
        _viewingPlayerId.value = state.players.first().id
        updateHostState(state)
    }

    fun startDiscovery(playerName: String) {
        _playMode.value = PlayMode.WIFI_CLIENT
        _localPlayerName.value = playerName
        multiplayer.startDiscovery()
    }

    fun connectToWifiHost(host: String, port: Int, playerName: String, asCentralTable: Boolean = false) {
        _isCentralTable.value = asCentralTable
        _playMode.value = PlayMode.WIFI_CLIENT
        _localPlayerName.value = playerName
        multiplayer.connectToHost(host, port, playerName, asCentralTable)
    }

    fun devGiveMadness(targetPlayerId: String) {
        val current = _gameState.value ?: return
        updateHostState(GameEngine.giveMadnessToPlayer(current, targetPlayerId))
    }

    fun switchViewingPlayer(playerId: String) {
        if (_playMode.value == PlayMode.SINGLE_DEVICE) {
            _viewingPlayerId.value = playerId
        }
    }

    fun moveAirplane(nodeId: String) {
        dispatchAction(
            hostAction = { GameEngine.moveAirplane(it, nodeId) },
            remotePayload = JSONObject().apply {
                put("action", "MOVE")
                put("nodeId", nodeId)
            }
        )
    }

    fun blockMadness(targetPlayerId: String) {
        dispatchAction(
            hostAction = { GameEngine.blockMadnessWithLeadership(it, targetPlayerId) },
            remotePayload = JSONObject().apply {
                put("action", "BLOCK_MADNESS")
                put("targetPlayerId", targetPlayerId)
            }
        )
    }

    fun playCardOnSled(playerId: String, cardId: String) {
        val current = _gameState.value ?: return
        val player = current.players.find { it.id == playerId } ?: return
        val card = player.hand.find { it.id == cardId } ?: return
        val error = GameEngine.canPlayCardOnSled(current, playerId, card)
        if (error != null) {
            _uiError.value = error
            return
        }
        val wasEmpty = current.sledCards.isEmpty()
        dispatchAction(
            hostAction = { GameEngine.playCardOnSled(it, playerId, cardId) },
            remotePayload = JSONObject().apply {
                put("action", "PLAY_CARD")
                put("playerId", playerId)
                put("cardId", cardId)
            }
        )
        if (wasEmpty) {
            playBeep(ToneGenerator.TONE_PROP_BEEP2)
        }
    }

    fun penalizeSpeech(violatorName: String) {
        dispatchAction(
            hostAction = { GameEngine.penalizeSpeechViolation(it, violatorName) },
            remotePayload = JSONObject().apply {
                put("action", "PENALIZE_SPEECH")
                put("violatorName", violatorName)
            }
        )
        playBeep(ToneGenerator.TONE_SUP_ERROR)
    }

    fun restartEncounterTimer() {
        dispatchAction(
            hostAction = { GameEngine.restartEncounterTimer(it) },
            remotePayload = JSONObject().apply { put("action", "RESTART_TIMER") }
        )
    }

    fun finishEncounter() {
        dispatchAction(
            hostAction = { GameEngine.finishEncounter(it) },
            remotePayload = JSONObject().apply { put("action", "FINISH_ENCOUNTER") }
        )
    }

    fun claimReward(targetPlayerId: String? = null, researchNodeId: String? = null) {
        dispatchAction(
            hostAction = { GameEngine.claimReward(it, targetPlayerId, researchNodeId) },
            remotePayload = JSONObject().apply {
                put("action", "CLAIM_REWARD")
                if (targetPlayerId != null) put("targetPlayerId", targetPlayerId)
                if (researchNodeId != null) put("researchNodeId", researchNodeId)
            }
        )
    }

    fun resolveFailureWithMadness(targetPlayerId: String) {
        dispatchAction(
            hostAction = { GameEngine.resolveFailureWithMadness(it, targetPlayerId) },
            remotePayload = JSONObject().apply {
                put("action", "FAIL_MADNESS")
                put("targetPlayerId", targetPlayerId)
            }
        )
    }

    fun rollPenaltyDie(isReroll: Boolean = false) {
        dispatchAction(
            hostAction = { GameEngine.rollPenaltyDie(it, isReroll) },
            remotePayload = JSONObject().apply {
                put("action", "ROLL_DIE")
                put("isReroll", isReroll)
            }
        )
    }

    fun confirmPenaltyDie() {
        dispatchAction(
            hostAction = { GameEngine.confirmPenaltyDie(it) },
            remotePayload = JSONObject().apply { put("action", "CONFIRM_DIE") }
        )
    }

    fun finishResolution() {
        dispatchAction(
            hostAction = { GameEngine.finishResolution(it) },
            remotePayload = JSONObject().apply { put("action", "FINISH_RESOLUTION") }
        )
    }

    fun spendLeadershipForHandLimit(targetPlayerId: String) {
        dispatchAction(
            hostAction = { GameEngine.spendLeadershipForHandLimit(it, targetPlayerId) },
            remotePayload = JSONObject().apply {
                put("action", "HAND_LIMIT_BONUS")
                put("targetPlayerId", targetPlayerId)
            }
        )
    }

    fun dealOneCardToPlayer(targetPlayerId: String) {
        dispatchAction(
            hostAction = { GameEngine.dealOneCardToPlayer(it, targetPlayerId) },
            remotePayload = JSONObject().apply {
                put("action", "DEAL_ONE")
                put("targetPlayerId", targetPlayerId)
            }
        )
    }

    fun finishDrawPhase() {
        dispatchAction(
            hostAction = { GameEngine.finishDrawPhase(it) },
            remotePayload = JSONObject().apply { put("action", "FINISH_DRAW") }
        )
    }

    fun restAndEndTurn(doRest: Boolean) {
        dispatchAction(
            hostAction = { GameEngine.restAndEndTurn(it, doRest) },
            remotePayload = JSONObject().apply {
                put("action", "REST_AND_END")
                put("doRest", doRest)
            }
        )
    }

    fun exitToMenu() {
        timerJob?.cancel()
        researchJob?.cancel()
        multiplayer.stopAll()
        _gameState.value = null
        _viewingPlayerId.value = null
    }

    private fun dispatchAction(hostAction: (GameState) -> GameState, remotePayload: JSONObject) {
        if (_playMode.value == PlayMode.WIFI_CLIENT) {
            multiplayer.sendActionToHost(remotePayload)
            return
        }
        val current = _gameState.value ?: return
        val next = hostAction(current)
        updateHostState(next)
    }

    private fun handleRemoteAction(obj: JSONObject) {
        val current = _gameState.value ?: return
        val next = when (obj.optString("action")) {
            "MOVE" -> GameEngine.moveAirplane(current, obj.getString("nodeId"))
            "BLOCK_MADNESS" -> GameEngine.blockMadnessWithLeadership(current, obj.getString("targetPlayerId"))
            "PLAY_CARD" -> GameEngine.playCardOnSled(current, obj.getString("playerId"), obj.getString("cardId"))
            "PENALIZE_SPEECH" -> GameEngine.penalizeSpeechViolation(current, obj.getString("violatorName"))
            "RESTART_TIMER" -> GameEngine.restartEncounterTimer(current)
            "FINISH_ENCOUNTER" -> GameEngine.finishEncounter(current)
            "CLAIM_REWARD" -> GameEngine.claimReward(
                current,
                if (obj.has("targetPlayerId")) obj.getString("targetPlayerId") else null,
                if (obj.has("researchNodeId")) obj.getString("researchNodeId") else null
            )
            "FAIL_MADNESS" -> GameEngine.resolveFailureWithMadness(current, obj.getString("targetPlayerId"))
            "ROLL_DIE" -> GameEngine.rollPenaltyDie(current, obj.optBoolean("isReroll", false))
            "CONFIRM_DIE" -> GameEngine.confirmPenaltyDie(current)
            "FINISH_RESOLUTION" -> GameEngine.finishResolution(current)
            "HAND_LIMIT_BONUS" -> GameEngine.spendLeadershipForHandLimit(current, obj.getString("targetPlayerId"))
            "DEAL_ONE" -> GameEngine.dealOneCardToPlayer(current, obj.getString("targetPlayerId"))
            "FINISH_DRAW" -> GameEngine.finishDrawPhase(current)
            "REST_AND_END" -> GameEngine.restAndEndTurn(current, obj.getBoolean("doRest"))
            else -> current
        }
        viewModelScope.launch { updateHostState(next) }
    }

    private fun updateHostState(next: GameState) {
        _gameState.value = next
        if (_playMode.value == PlayMode.WIFI_HOST) {
            multiplayer.broadcastState(GameStateSerializer.toJson(next))
        }
        startOrStopTimerIfNeeded(next)
    }

    private fun startOrStopTimerIfNeeded(state: GameState) {
        if (state.phase == GamePhase.ENCOUNTER && state.timerRunning) {
            if (timerJob?.isActive != true) {
                timerJob = viewModelScope.launch {
                    while (true) {
                        delay(1000L)
                        val cur = _gameState.value ?: break
                        if (cur.phase != GamePhase.ENCOUNTER || !cur.timerRunning) break
                        val ticked = GameEngine.tickTimer(cur)
                        _gameState.value = ticked
                        if (_playMode.value == PlayMode.WIFI_HOST) {
                            multiplayer.broadcastState(GameStateSerializer.toJson(ticked))
                        }
                        if (ticked.timerSecondsLeft == 0) {
                            playBeep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD)
                            break
                        } else if (ticked.timerSecondsLeft <= 5) {
                            playBeep(ToneGenerator.TONE_PROP_BEEP)
                        }
                    }
                }
            }
        } else {
            timerJob?.cancel()
        }

        if (state.phase == GamePhase.RESOLUTION && state.resolution.researchSecondsLeft > 0) {
            if (researchJob?.isActive != true) {
                researchJob = viewModelScope.launch {
                    while (true) {
                        delay(1000L)
                        val cur = _gameState.value ?: break
                        val left = cur.resolution.researchSecondsLeft
                        if (cur.phase != GamePhase.RESOLUTION || left <= 0) break
                        val next = cur.copy(
                            resolution = cur.resolution.copy(
                                researchSecondsLeft = left - 1,
                                researchTileId = if (left - 1 <= 0) null else cur.resolution.researchTileId
                            )
                        )
                        _gameState.value = next
                        if (_playMode.value == PlayMode.WIFI_HOST) {
                            multiplayer.broadcastState(GameStateSerializer.toJson(next))
                        }
                    }
                }
            }
        } else {
            researchJob?.cancel()
        }
    }

    private fun playBeep(toneType: Int) {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
            toneGen.startTone(toneType, 180)
        } catch (_: Exception) {}
    }

    override fun onCleared() {
        super.onCleared()
        multiplayer.stopAll()
    }
}
