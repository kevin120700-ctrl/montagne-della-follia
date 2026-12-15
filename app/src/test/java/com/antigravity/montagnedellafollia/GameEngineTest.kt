package com.antigravity.montagnedellafollia

import com.antigravity.montagnedellafollia.engine.GameEngine
import com.antigravity.montagnedellafollia.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    @Test
    fun setupFor3_4_5PlayersFollowsOfficialRules() {
        val g3 = GameEngine.createGame(listOf("A", "B", "C"), Random(42))
        assertEquals(3, g3.players.size)
        assertTrue(g3.players.all { it.hand.size == 5 })
        assertTrue(g3.players.all { it.madness == null })
        assertEquals(3, g3.materialDiscard.count { it.isInjury })
        assertEquals(6, g3.leadershipOnSled)

        val g4 = GameEngine.createGame(listOf("A", "B", "C", "D"), Random(42))
        assertTrue(g4.players.all { it.hand.size == 4 })
        assertNull(g4.players[0].madness)
        assertTrue(g4.players.drop(1).all { it.madness?.level == 1 })
        assertEquals(4, g4.materialDiscard.count { it.isInjury })

        val g5 = GameEngine.createGame(listOf("A", "B", "C", "D", "E"), Random(42))
        assertTrue(g5.players.all { it.hand.size == 3 })
        assertTrue(g5.players.all { it.madness?.level == 1 })
        assertEquals(5, g5.materialDiscard.count { it.isInjury })
    }

    @Test
    fun movementEncounterResolutionDrawRestCycle() {
        var state = GameEngine.createGame(listOf("Dyer", "Lake", "Douglas"), Random(1))
        assertEquals(GamePhase.MOVEMENT, state.phase)

        val moves = GameEngine.getAvailableMoves(state)
        assertEquals(6, moves.size) // C1..C6 on turn 1
        assertTrue(moves.all { it.zone == ZoneType.COAST })

        state = GameEngine.moveAirplane(state, moves.first().id)
        assertEquals(GamePhase.ENCOUNTER, state.phase)
        assertFalse(state.silenceBrokenBySled)

        // Play first card -> silenceBrokenBySled = true
        val p1 = state.players[0]
        state = GameEngine.playCardOnSled(state, p1.id, p1.hand.first().id)
        assertTrue(state.silenceBrokenBySled)
        assertEquals(1, state.sledCards.size)

        state = GameEngine.finishEncounter(state)
        assertEquals(GamePhase.RESOLUTION, state.phase)

        // Resolve any reward & failures
        if (!state.resolution.rewardClaimed) {
            state = GameEngine.claimReward(state, targetPlayerId = p1.id, researchNodeId = "C2", random = Random(1))
        }
        while (state.resolution.failuresRemaining > 0 && state.phase == GamePhase.RESOLUTION) {
            state = GameEngine.resolveFailureWithMadness(state, p1.id, Random(1))
        }

        state = GameEngine.finishResolution(state)
        assertEquals(GamePhase.DRAW_CARDS, state.phase)
        assertTrue(state.players.all { it.hand.size == 5 })

        state = GameEngine.finishDrawPhase(state)
        assertEquals(GamePhase.REST, state.phase)

        state = GameEngine.restAndEndTurn(state, doRest = true, random = Random(1))
        assertEquals(GamePhase.MOVEMENT, state.phase)
        assertEquals(2, state.turnNumber)
        assertEquals(1, state.leaderIndex)
        assertEquals(1, state.leadershipInBox)
    }

    @Test
    fun edgeOfMadnessCannotDescend() {
        val state = GameEngine.createGame(listOf("A", "B", "C"), Random(7))
            .copy(airplaneNodeId = "EDGE", phase = GamePhase.MOVEMENT)
        val moves = GameEngine.getAvailableMoves(state)
        assertEquals(listOf("ESC1"), moves.map { it.id })
    }

    @Test
    fun victoryAtThirdEscapeWhenRelicsGreaterOrEqualInjuries() {
        val base = GameEngine.createGame(listOf("A", "B", "C"), Random(3))
        val relic = GameCatalog.createRelicDeck().first()
        val withEnoughRelics = base.copy(
            airplaneNodeId = "ESC3",
            phase = GamePhase.RESOLUTION,
            materialDiscard = listOf(EquipmentCard("inj_test", "Ferita", null, 0, isInjury = true)),
            players = base.players.mapIndexed { idx, p ->
                if (idx == 0) p.copy(relics = listOf(relic)) else p
            },
            resolution = ResolutionState(req1Met = true, req2Met = true, rewardClaimed = true, failuresRemaining = 0)
        )
        val ended = GameEngine.finishResolution(withEnoughRelics)
        assertEquals(GamePhase.GAME_OVER, ended.phase)
        assertEquals(GameOutcome.VICTORY, ended.outcome)
    }
}
