package com.antigravity.montagnedellafollia.engine

import com.antigravity.montagnedellafollia.model.*
import kotlin.random.Random

object GameEngine {

    fun createGame(playerNames: List<String>, random: Random = Random.Default): GameState {
        require(playerNames.size in 3..5) { "Servono da 3 a 5 giocatori." }

        val standardDeck = GameCatalog.createStandardMaterialDeck().shuffled(random).toMutableList()
        val injuries = GameCatalog.createInjuryDeck().toMutableList()
        val arcane = GameCatalog.createArcaneSupply()
        val relics = GameCatalog.createRelicDeck().shuffled(random)
        val lv1 = GameCatalog.createMadnessDeck(1).shuffled(random).toMutableList()
        val lv2 = GameCatalog.createMadnessDeck(2).shuffled(random)
        val lv3 = GameCatalog.createMadnessDeck(3).shuffled(random)

        // Setup: N injuries go into material discard
        val initialDiscard = mutableListOf<EquipmentCard>()
        repeat(playerNames.size) {
            if (injuries.isNotEmpty()) initialDiscard.add(injuries.removeAt(0))
        }

        val initialCardsPerPlayer = when (playerNames.size) {
            3 -> 5
            4 -> 4
            else -> 3
        }

        val players = playerNames.mapIndexed { idx, name ->
            val hand = mutableListOf<EquipmentCard>()
            repeat(initialCardsPerPlayer) {
                if (standardDeck.isNotEmpty()) hand.add(standardDeck.removeAt(0))
            }
            val madness = when (playerNames.size) {
                4 -> if (idx != 0 && lv1.isNotEmpty()) lv1.removeAt(0) else null
                5 -> if (lv1.isNotEmpty()) lv1.removeAt(0) else null
                else -> null
            }
            val (charName, charRole) = GameCatalog.characters[idx % GameCatalog.characters.size]
            Player(
                id = "p_${idx + 1}",
                name = name.ifBlank { "Esploratore ${idx + 1}" },
                characterName = charName,
                characterRole = charRole,
                hand = hand,
                madness = madness
            )
        }

        // Populate board with shuffled tiles per zone
        val allTiles = GameCatalog.createEncounterTiles()
        val byZone = allTiles.groupBy { it.zone }.mapValues { (_, list) -> list.shuffled(random).toMutableList() }
        val boardNodes = GameCatalog.createMountainBoard().map { node ->
            val pool = byZone[node.zone]
            val tile = if (!pool.isNullOrEmpty()) pool.removeAt(0) else null
            node.copy(tile = tile)
        }

        return GameState(
            players = players,
            leaderIndex = 0,
            turnNumber = 1,
            phase = GamePhase.MOVEMENT,
            boardNodes = boardNodes,
            airplaneNodeId = null,
            leadershipOnSled = 6,
            leadershipDiscarded = 0,
            leadershipInBox = 0,
            materialDeck = standardDeck,
            materialDiscard = initialDiscard,
            injuryDeck = injuries,
            arcaneSupply = arcane,
            relicDeck = relics,
            madnessDeckLv1 = lv1,
            madnessDeckLv2 = lv2,
            madnessDeckLv3 = lv3,
            logMessages = listOf("Spedizione iniziata! ${players[0].name} è il primo Leader.")
        )
    }

    fun getAvailableMoves(state: GameState): List<BoardNode> {
        if (state.phase != GamePhase.MOVEMENT) return emptyList()
        val currentId = state.airplaneNodeId
        if (currentId == null) {
            return state.boardNodes.filter { it.id in listOf("C1", "C2", "C3", "C4", "C5", "C6") }
        }
        val currentNode = state.boardNodes.find { it.id == currentId } ?: return emptyList()
        // At Edge of Madness or Escape, cannot descend!
        if (currentNode.zone == ZoneType.EDGE_OF_MADNESS) {
            return state.boardNodes.filter { it.id == "ESC1" }
        }
        if (currentNode.zone == ZoneType.ESCAPE) {
            return state.boardNodes.filter { it.id in currentNode.adjacentIds }
        }
        return state.boardNodes.filter { it.id in currentNode.adjacentIds }
    }

    fun blockMadnessWithLeadership(state: GameState, targetPlayerId: String): GameState {
        if (state.phase != GamePhase.MOVEMENT || state.leadershipOnSled <= 0) return state
        val target = state.players.find { it.id == targetPlayerId } ?: return state
        if (target.madness == null || target.madnessBlockedThisTurn) return state

        val updatedPlayers = state.players.map {
            if (it.id == targetPlayerId) it.copy(madnessBlockedThisTurn = true) else it
        }
        return state.copy(
            players = updatedPlayers,
            leadershipOnSled = state.leadershipOnSled - 1,
            leadershipDiscarded = state.leadershipDiscarded + 1,
            logMessages = state.logMessages + "Il Leader blocca la follia di ${target.name} per questo turno (-1 Gettone Leader)."
        )
    }

    fun moveAirplane(state: GameState, targetNodeId: String): GameState {
        if (state.phase != GamePhase.MOVEMENT) return state
        val validIds = getAvailableMoves(state).map { it.id }
        if (targetNodeId !in validIds) return state

        val targetNode = state.boardNodes.find { it.id == targetNodeId } ?: return state
        val tile = targetNode.tile ?: EncounterTile(
            id = "fallback_${targetNode.id}",
            zone = targetNode.zone,
            title = "${targetNode.label} (Già Esplorata)",
            req1 = targetNode.fallbackReq1,
            req2 = targetNode.fallbackReq2,
            reward = RewardType.PRAISE // Ignored because fallback gives no reward
        )

        val updatedNodes = state.boardNodes.map {
            if (it.id == targetNodeId) it.copy(tile = null, isVisited = true) else it
        }

        val leader = state.currentLeader
        val timerPenalty = if (leader?.relics?.any { it.constraintType == RelicConstraintType.TIMER_MINUS_5S_ON_LEADER } == true) 5 else 0
        val startSeconds = (30 - timerPenalty).coerceAtLeast(10)

        return state.copy(
            boardNodes = updatedNodes,
            airplaneNodeId = targetNodeId,
            activeTile = tile,
            phase = GamePhase.ENCOUNTER,
            sledCards = emptyList(),
            timerSecondsLeft = startSeconds,
            timerRunning = true,
            silenceBrokenBySled = false,
            players = state.players.map { it.copy(hasPlayedOnSled = false) },
            logMessages = state.logMessages + "L'aereo si sposta su ${targetNode.label}. Clessidra avviata (${startSeconds}s)!"
        )
    }

    fun tickTimer(state: GameState): GameState {
        if (state.phase != GamePhase.ENCOUNTER || !state.timerRunning) return state
        val next = (state.timerSecondsLeft - 1).coerceAtLeast(0)
        return state.copy(
            timerSecondsLeft = next,
            timerRunning = next > 0
        )
    }

    fun canPlayCardOnSled(state: GameState, playerId: String, card: EquipmentCard): String? {
        if (state.phase != GamePhase.ENCOUNTER) return "Non sei in Fase 2."
        val player = state.players.find { it.id == playerId } ?: return "Giocatore non trovato."
        val leader = state.currentLeader
        if (player.id == leader?.id) {
            if (card.isArcane && leader.relics.any { it.constraintType == RelicConstraintType.CANNOT_PLAY_ARCANE_ON_LEADER }) {
                return "Vincolo Reliquia: da Leader non puoi giocare Materiale Arcano."
            }
        }
        if (leader != null && leader.id != playerId && state.sledCards.isEmpty()) {
            if (leader.relics.any { it.constraintType == RelicConstraintType.MUST_PLAY_FIRST_ON_LEADER }) {
                return "Vincolo Reliquia: il Leader deve posare la prima carta sulla slitta."
            }
        }
        return null
    }

    fun playCardOnSled(state: GameState, playerId: String, cardId: String): GameState {
        val player = state.players.find { it.id == playerId } ?: return state
        val card = player.hand.find { it.id == cardId } ?: return state
        if (canPlayCardOnSled(state, playerId, card) != null) return state

        val updatedPlayers = state.players.map {
            if (it.id == playerId) {
                it.copy(hand = it.hand.filterNot { c -> c.id == cardId }, hasPlayedOnSled = true)
            } else it
        }
        val firstCard = state.sledCards.isEmpty()
        val extraLog = if (firstCard) " SILENZIO! Prima carta posata sulla slitta." else ""

        return state.copy(
            players = updatedPlayers,
            sledCards = state.sledCards + SledCard(player.id, player.name, card),
            silenceBrokenBySled = true,
            logMessages = if (firstCard) state.logMessages + "${player.name} posa una carta.$extraLog" else state.logMessages
        )
    }

    fun restartEncounterTimer(state: GameState): GameState {
        if (state.phase != GamePhase.ENCOUNTER || state.leadershipOnSled <= 0) return state
        val leader = state.currentLeader
        val timerPenalty = if (leader?.relics?.any { it.constraintType == RelicConstraintType.TIMER_MINUS_5S_ON_LEADER } == true) 5 else 0
        val startSeconds = (30 - timerPenalty).coerceAtLeast(10)

        return state.copy(
            leadershipOnSled = state.leadershipOnSled - 1,
            leadershipDiscarded = state.leadershipDiscarded + 1,
            timerSecondsLeft = startSeconds,
            timerRunning = true,
            logMessages = state.logMessages + "Il Leader spende 1 Gettone per riavviare la clessidra!"
        )
    }

    fun finishEncounter(state: GameState): GameState {
        if (state.phase != GamePhase.ENCOUNTER) return state
        val tile = state.activeTile ?: return state

        val sum1 = state.sledCards.filter { it.card.type == tile.req1.type }.sumOf { it.card.value }
        val sum2 = state.sledCards.filter { it.card.type == tile.req2.type }.sumOf { it.card.value }

        val met1 = tile.req1.isSatisfiedBy(sum1)
        val met2 = tile.req2.isSatisfiedBy(sum2)
        val isFallback = tile.id.startsWith("fallback_")
        val hasSuccess = (met1 || met2) && !isFallback
        val failures = (if (!met1) 1 else 0) + (if (!met2) 1 else 0)

        return state.copy(
            phase = GamePhase.RESOLUTION,
            timerRunning = false,
            resolution = ResolutionState(
                req1Met = met1,
                req2Met = met2,
                rewardClaimed = !hasSuccess,
                failuresRemaining = failures
            ),
            logMessages = state.logMessages + "Risoluzione: ${tile.req1.type.shortName} $sum1/${tile.req1.formatValue()} (${if (met1) "OK" else "NO"}), ${tile.req2.type.shortName} $sum2/${tile.req2.formatValue()} (${if (met2) "OK" else "NO"})."
        )
    }

    fun claimReward(
        state: GameState,
        targetPlayerId: String? = null,
        researchNodeId: String? = null,
        random: Random = Random.Default
    ): GameState {
        if (state.phase != GamePhase.RESOLUTION || state.resolution.rewardClaimed) return state
        val tile = state.activeTile ?: return state

        var nextState = state.copy(resolution = state.resolution.copy(rewardClaimed = true))

        when (tile.reward) {
            RewardType.RELIC -> {
                val recipientId = targetPlayerId ?: state.currentLeader?.id ?: return state
                val relic = nextState.relicDeck.firstOrNull { it.category == tile.relicCategory }
                    ?: nextState.relicDeck.firstOrNull()
                if (relic != null) {
                    val remainingRelics = nextState.relicDeck.filterNot { it.id == relic.id }
                    val updatedPlayers = nextState.players.map { p ->
                        if (p.id == recipientId) {
                            val newTokens = if (relic.category.name in p.relicTokenIds) p.relicTokenIds else p.relicTokenIds + relic.category.name
                            p.copy(relics = p.relics + relic, relicTokenIds = newTokens)
                        } else p
                    }
                    nextState = nextState.copy(
                        relicDeck = remainingRelics,
                        players = updatedPlayers,
                        logMessages = nextState.logMessages + "Reliquia '${relic.name}' consegnata!"
                    )
                    // Recipient immediately takes 1 Madness (or loses 1 Leadership if already lv3)
                    val recipient = nextState.players.find { it.id == recipientId }
                    if (recipient?.madness?.level == 3) {
                        nextState = discardLeadershipToken(nextState, "Follia già a livello 3 alla consegna Reliquia")
                    } else {
                        nextState = giveMadnessToPlayer(nextState, recipientId, random)
                    }
                }
            }
            RewardType.RESEARCH -> {
                nextState = nextState.copy(
                    resolution = nextState.resolution.copy(researchTileId = researchNodeId, researchSecondsLeft = 30),
                    logMessages = nextState.logMessages + "Ricerca: tessera osservata per 30 secondi."
                )
            }
            RewardType.ARCANE_MATERIAL -> {
                val arcane = nextState.arcaneSupply.firstOrNull()
                if (arcane != null) {
                    nextState = nextState.copy(
                        arcaneSupply = nextState.arcaneSupply.drop(1),
                        materialDiscard = nextState.materialDiscard + arcane,
                        logMessages = nextState.logMessages + "Materiale Arcano (10) aggiunto agli scarti."
                    )
                }
            }
            RewardType.CURE -> {
                val injuryInDiscard = nextState.materialDiscard.firstOrNull { it.isInjury }
                val injuryOnSled = nextState.sledCards.firstOrNull { it.card.isInjury }
                when {
                    injuryInDiscard != null -> {
                        nextState = nextState.copy(
                            materialDiscard = nextState.materialDiscard - injuryInDiscard,
                            injuryDeck = nextState.injuryDeck + injuryInDiscard,
                            logMessages = nextState.logMessages + "Cura: 1 Ferita rimossa dagli scarti."
                        )
                    }
                    injuryOnSled != null -> {
                        nextState = nextState.copy(
                            sledCards = nextState.sledCards - injuryOnSled,
                            injuryDeck = nextState.injuryDeck + injuryOnSled.card,
                            logMessages = nextState.logMessages + "Cura: 1 Ferita rimossa dalla slitta."
                        )
                    }
                    else -> {
                        nextState = nextState.copy(logMessages = nextState.logMessages + "Cura: nessuna Ferita da rimuovere.")
                    }
                }
            }
            RewardType.PRAISE -> {
                val recovered = minOf(2, nextState.leadershipDiscarded)
                nextState = nextState.copy(
                    leadershipDiscarded = nextState.leadershipDiscarded - recovered,
                    leadershipOnSled = nextState.leadershipOnSled + recovered,
                    logMessages = nextState.logMessages + "Elogio: recuperati $recovered gettoni Leader."
                )
            }
        }
        return checkImmediateDefeat(nextState)
    }

    fun giveMadnessToPlayer(state: GameState, targetPlayerId: String, random: Random = Random.Default): GameState {
        val player = state.players.find { it.id == targetPlayerId } ?: return state
        val currentLevel = player.madness?.level ?: 0
        if (currentLevel >= 3) return state

        val nextLevel = currentLevel + 1
        var lv1 = state.madnessDeckLv1
        var lv2 = state.madnessDeckLv2
        var lv3 = state.madnessDeckLv3

        val newMadness: MadnessCard? = when (nextLevel) {
            1 -> lv1.firstOrNull()?.also { lv1 = lv1.drop(1) }
            2 -> lv2.firstOrNull()?.also { lv2 = lv2.drop(1) }
            else -> lv3.firstOrNull()?.also { lv3 = lv3.drop(1) }
        }

        val updatedPlayers = state.players.map {
            if (it.id == targetPlayerId) it.copy(madness = newMadness) else it
        }
        return state.copy(
            players = updatedPlayers,
            madnessDeckLv1 = lv1,
            madnessDeckLv2 = lv2,
            madnessDeckLv3 = lv3,
            logMessages = state.logMessages + "${player.name} riceve una Follia di Livello $nextLevel."
        )
    }

    fun resolveFailureWithMadness(state: GameState, targetPlayerId: String, random: Random = Random.Default): GameState {
        if (state.phase != GamePhase.RESOLUTION || !state.resolution.rewardClaimed || state.resolution.failuresRemaining <= 0) return state
        val target = state.players.find { it.id == targetPlayerId } ?: return state
        if ((target.madness?.level ?: 0) >= 3) return state

        val withMadness = giveMadnessToPlayer(state, targetPlayerId, random)
        return withMadness.copy(
            resolution = withMadness.resolution.copy(
                failuresRemaining = withMadness.resolution.failuresRemaining - 1,
                lastDieRoll = null,
                lastDieMessage = null,
                canReroll = false
            )
        )
    }

    fun rollPenaltyDie(state: GameState, isReroll: Boolean = false, random: Random = Random.Default): GameState {
        if (state.phase != GamePhase.RESOLUTION || !state.resolution.rewardClaimed || state.resolution.failuresRemaining <= 0) return state
        var nextState = state
        if (isReroll) {
            val leader = state.currentLeader
            if (leader?.relics?.any { it.constraintType == RelicConstraintType.NO_REROLL_ON_LEADER } == true) return state
            if (state.leadershipOnSled <= 0) return state
            nextState = state.copy(
                leadershipOnSled = state.leadershipOnSled - 1,
                leadershipDiscarded = state.leadershipDiscarded + 1,
                logMessages = state.logMessages + "Il Leader spende 1 Gettone per rilanciare il Dado Penalità."
            )
        }

        val faces = listOf(
            PenaltyDieFace.ACCIDENT, PenaltyDieFace.ACCIDENT,
            PenaltyDieFace.CONFUSION, PenaltyDieFace.CONFUSION,
            PenaltyDieFace.VORTEX, PenaltyDieFace.VORTEX
        )
        val rolled = faces[random.nextInt(faces.size)]
        val leaderCanReroll = nextState.leadershipOnSled > 0 &&
            nextState.currentLeader?.relics?.none { it.constraintType == RelicConstraintType.NO_REROLL_ON_LEADER } == true

        return nextState.copy(
            resolution = nextState.resolution.copy(
                lastDieRoll = rolled,
                lastDieMessage = rolled.description,
                canReroll = leaderCanReroll
            ),
            logMessages = nextState.logMessages + "Dado Penalità: ${rolled.title}!"
        )
    }

    fun confirmPenaltyDie(state: GameState): GameState {
        val rolled = state.resolution.lastDieRoll ?: return state
        var nextState = applyPenaltyDieEffect(state, rolled)
        nextState = nextState.copy(
            resolution = nextState.resolution.copy(
                failuresRemaining = (nextState.resolution.failuresRemaining - 1).coerceAtLeast(0),
                lastDieRoll = null,
                lastDieMessage = null,
                canReroll = false
            )
        )
        return checkImmediateDefeat(nextState)
    }

    fun penalizeSpeechViolation(state: GameState, violatorName: String, random: Random = Random.Default): GameState {
        val faces = listOf(PenaltyDieFace.ACCIDENT, PenaltyDieFace.CONFUSION, PenaltyDieFace.VORTEX)
        val rolled = faces[random.nextInt(faces.size)]
        val logged = state.copy(logMessages = state.logMessages + "Infrazione silenzio ($violatorName)! Dado Penalità: ${rolled.title}")
        return checkImmediateDefeat(applyPenaltyDieEffect(logged, rolled))
    }

    private fun applyPenaltyDieEffect(state: GameState, face: PenaltyDieFace): GameState {
        return when (face) {
            PenaltyDieFace.ACCIDENT -> {
                if (state.injuryDeck.size < 2) {
                    return state.copy(
                        injuryDeck = emptyList(),
                        outcome = GameOutcome.DEFEAT_NO_INJURIES,
                        phase = GamePhase.GAME_OVER,
                        logMessages = state.logMessages + "Incidente: mazzo Ferite esaurito! SCONFITTA!"
                    )
                }
                val drawn = state.injuryDeck.take(2)
                state.copy(
                    injuryDeck = state.injuryDeck.drop(2),
                    materialDiscard = state.materialDiscard + drawn,
                    logMessages = state.logMessages + "Incidente: 2 carte Ferita aggiunte agli scarti."
                )
            }
            PenaltyDieFace.CONFUSION -> {
                val tile = state.activeTile
                val diff = if (tile != null) {
                    val s1 = state.sledCards.filter { it.card.type == tile.req1.type }.sumOf { it.card.value }
                    val s2 = state.sledCards.filter { it.card.type == tile.req2.type }.sumOf { it.card.value }
                    val d1 = tile.req1.distanceTo(s1)
                    val d2 = tile.req2.distanceTo(s2)
                    maxOf(d1, d2).coerceAtLeast(1)
                } else 2

                if (state.materialDeck.size >= diff) {
                    val discarded = state.materialDeck.take(diff)
                    state.copy(
                        materialDeck = state.materialDeck.drop(diff),
                        materialDiscard = state.materialDiscard + discarded,
                        logMessages = state.logMessages + "Confusione: scartate $diff carte dal mazzo materiali."
                    )
                } else {
                    val cleared = state.copy(
                        materialDiscard = state.materialDiscard + state.materialDeck,
                        materialDeck = emptyList(),
                        logMessages = state.logMessages + "Confusione: mazzo insufficiente ($diff), 1 gettone Leader nella scatola!"
                    )
                    sendLeadershipToBox(cleared)
                }
            }
            PenaltyDieFace.VORTEX -> {
                var next = state
                repeat(2) {
                    next = discardLeadershipToken(next, "Vortice (Perdita di fiducia)")
                }
                next
            }
        }
    }

    private fun discardLeadershipToken(state: GameState, reason: String): GameState {
        return when {
            state.leadershipOnSled > 0 -> state.copy(
                leadershipOnSled = state.leadershipOnSled - 1,
                leadershipDiscarded = state.leadershipDiscarded + 1,
                logMessages = state.logMessages + "$reason: -1 gettone sulla slitta."
            )
            state.leadershipDiscarded > 0 -> state.copy(
                leadershipDiscarded = state.leadershipDiscarded - 1,
                leadershipInBox = state.leadershipInBox + 1,
                logMessages = state.logMessages + "$reason: 1 gettone dagli scarti rimesso nella scatola."
            )
            else -> state.copy(
                outcome = GameOutcome.DEFEAT_NO_LEADERSHIP,
                phase = GamePhase.GAME_OVER,
                logMessages = state.logMessages + "Nessun gettone Leader rimasto! SCONFITTA!"
            )
        }
    }

    private fun sendLeadershipToBox(state: GameState): GameState {
        val next = when {
            state.leadershipOnSled > 0 -> state.copy(
                leadershipOnSled = state.leadershipOnSled - 1,
                leadershipInBox = state.leadershipInBox + 1
            )
            state.leadershipDiscarded > 0 -> state.copy(
                leadershipDiscarded = state.leadershipDiscarded - 1,
                leadershipInBox = state.leadershipInBox + 1
            )
            else -> state
        }
        return checkImmediateDefeat(next)
    }

    fun checkImmediateDefeat(state: GameState): GameState {
        if (state.outcome != GameOutcome.ONGOING) return state
        if (state.leadershipOnSled + state.leadershipDiscarded <= 0) {
            return state.copy(
                outcome = GameOutcome.DEFEAT_NO_LEADERSHIP,
                phase = GamePhase.GAME_OVER,
                logMessages = state.logMessages + "Tutti i gettoni Leader sono nella scatola! SCONFITTA!"
            )
        }
        return state
    }

    fun finishResolution(state: GameState): GameState {
        if (state.phase != GamePhase.RESOLUTION) return state
        if (!state.resolution.rewardClaimed || state.resolution.failuresRemaining > 0) return state

        val discardedSled = state.sledCards.map { it.card }
        val isEscape = state.activeTile?.zone == ZoneType.ESCAPE
        val newEscapeCount = if (isEscape) state.escapeCompletedCount + 1 else state.escapeCompletedCount

        var nextState = state.copy(
            materialDiscard = state.materialDiscard + discardedSled,
            sledCards = emptyList(),
            activeTile = null,
            escapeCompletedCount = newEscapeCount
        )

        // Check end of expedition on 3rd Escape space
        if (state.airplaneNodeId == "ESC3") {
            val relics = nextState.totalRelicsOwned()
            val injuries = nextState.totalInjuriesInCirculation()
            val won = relics >= injuries
            return nextState.copy(
                phase = GamePhase.GAME_OVER,
                outcome = if (won) GameOutcome.VICTORY else GameOutcome.DEFEAT_TOO_MANY_INJURIES,
                logMessages = nextState.logMessages + if (won) {
                    "FUGA RIUSCITA! Reliquie ($relics) >= Ferite ($injuries). VITTORIA!"
                } else {
                    "Fuga fallita: Reliquie ($relics) < Ferite ($injuries). SCONFITTA!"
                }
            )
        }

        // Auto-refill hands if deck has enough cards
        nextState = nextState.copy(phase = GamePhase.DRAW_CARDS)
        return autoDrawIfEnough(nextState)
    }

    fun spendLeadershipForHandLimit(state: GameState, targetPlayerId: String): GameState {
        if (state.phase != GamePhase.DRAW_CARDS || state.leadershipOnSled <= 0) return state
        val updatedPlayers = state.players.map {
            if (it.id == targetPlayerId) it.copy(handLimitBonus = it.handLimitBonus + 1) else it
        }
        val name = state.players.find { it.id == targetPlayerId }?.name ?: ""
        return state.copy(
            players = updatedPlayers,
            leadershipOnSled = state.leadershipOnSled - 1,
            leadershipDiscarded = state.leadershipDiscarded + 1,
            logMessages = state.logMessages + "Limite di mano +1 per $name (-1 gettone Leader)."
        )
    }

    fun autoDrawIfEnough(state: GameState): GameState {
        if (state.phase != GamePhase.DRAW_CARDS) return state
        val deck = state.materialDeck.toMutableList()
        val updatedPlayers = state.players.map { player ->
            val limit = state.effectiveHandLimit(player)
            val needed = (limit - player.hand.size).coerceAtLeast(0)
            val drawn = mutableListOf<EquipmentCard>()
            repeat(needed) {
                if (deck.isNotEmpty()) drawn.add(deck.removeAt(0))
            }
            player.copy(hand = player.hand + drawn)
        }
        return state.copy(
            players = updatedPlayers,
            materialDeck = deck
        )
    }

    fun dealOneCardToPlayer(state: GameState, targetPlayerId: String): GameState {
        if (state.phase != GamePhase.DRAW_CARDS || state.materialDeck.isEmpty()) return state
        val player = state.players.find { it.id == targetPlayerId } ?: return state
        if (player.hand.size >= state.effectiveHandLimit(player)) return state

        val card = state.materialDeck.first()
        return state.copy(
            materialDeck = state.materialDeck.drop(1),
            players = state.players.map {
                if (it.id == targetPlayerId) it.copy(hand = it.hand + card) else it
            }
        )
    }

    fun finishDrawPhase(state: GameState): GameState {
        if (state.phase != GamePhase.DRAW_CARDS) return state
        return state.copy(phase = GamePhase.REST)
    }

    fun restAndEndTurn(state: GameState, doRest: Boolean, random: Random = Random.Default): GameState {
        if (state.phase != GamePhase.REST) return state
        var nextState = state

        // Apply DISCARD_RANDOM_ON_LEADER relic constraint if leader owns it
        val leader = nextState.currentLeader
        if (leader != null && leader.relics.any { it.constraintType == RelicConstraintType.DISCARD_RANDOM_ON_LEADER } && leader.hand.isNotEmpty()) {
            val idx = random.nextInt(leader.hand.size)
            val discarded = leader.hand[idx]
            nextState = nextState.copy(
                players = nextState.players.map {
                    if (it.id == leader.id) it.copy(hand = it.hand - discarded) else it
                },
                materialDiscard = nextState.materialDiscard + discarded,
                logMessages = nextState.logMessages + "Vincolo Reliquia: ${leader.name} scarta 1 carta casuale."
            )
        }

        if (doRest && (nextState.leadershipOnSled + nextState.leadershipDiscarded) > 1) {
            val newDeck = (nextState.materialDeck + nextState.materialDiscard).shuffled(random)
            val totalRecovered = nextState.leadershipOnSled + nextState.leadershipDiscarded - 1
            nextState = nextState.copy(
                leadershipOnSled = totalRecovered,
                leadershipDiscarded = 0,
                leadershipInBox = nextState.leadershipInBox + 1,
                materialDeck = newDeck,
                materialDiscard = emptyList(),
                logMessages = nextState.logMessages + "Riposo: 1 gettone nella scatola, gettoni recuperati ($totalRecovered), mazzo materiali rimescolato!"
            )
        }

        val nextLeaderIdx = (nextState.leaderIndex + 1) % nextState.players.size
        val resetPlayers = nextState.players.map {
            it.copy(
                madnessBlockedThisTurn = false,
                hasPlayedOnSled = false,
                handLimitBonus = 0
            )
        }

        return nextState.copy(
            players = resetPlayers,
            leaderIndex = nextLeaderIdx,
            turnNumber = nextState.turnNumber + 1,
            phase = GamePhase.MOVEMENT,
            logMessages = nextState.logMessages + "Turno ${nextState.turnNumber + 1}: ${resetPlayers[nextLeaderIdx].name} è il nuovo Leader!"
        )
    }
}
