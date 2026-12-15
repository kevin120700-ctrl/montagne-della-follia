package com.antigravity.montagnedellafollia.model

enum class MaterialType(val displayName: String, val shortName: String) {
    CRATE("Casse", "Casse"),
    PICKAXE("Picconi", "Picconi"),
    PISTOL("Pistole", "Pistole"),
    BOOK("Libri", "Libri")
}

data class EquipmentCard(
    val id: String,
    val name: String,
    val type: MaterialType?, // null for Injury
    val value: Int,
    val isArcane: Boolean = false,
    val isInjury: Boolean = false
)

data class MadnessCard(
    val id: String,
    val level: Int, // 1, 2, 3
    val title: String,
    val instruction: String
)

enum class RelicCategory(val displayName: String) {
    SPECIMEN("Esemplare"),
    RUIN("Rovina"),
    KNOWLEDGE("Conoscenza")
}

enum class RelicConstraintType {
    DISCARD_RANDOM_ON_LEADER,
    NO_REROLL_ON_LEADER,
    TIMER_MINUS_5S_ON_LEADER,
    HAND_LIMIT_MINUS_ONE_ON_LEADER,
    CANNOT_PLAY_ARCANE_ON_LEADER,
    MUST_PLAY_FIRST_ON_LEADER
}

data class RelicCard(
    val id: String,
    val name: String,
    val category: RelicCategory,
    val tokenSize: Int, // 1=piccolo, 2=medio, 3=grande
    val constraintDescription: String,
    val constraintType: RelicConstraintType
)

enum class ZoneType(val displayName: String) {
    COAST("Costa"),
    MOUNTAIN("Montagna"),
    CITY("Città"),
    EDGE_OF_MADNESS("Limite della Pazzia"),
    ESCAPE("Fuga")
}

data class Requirement(
    val type: MaterialType,
    val min: Int,
    val max: Int
) {
    fun isSatisfiedBy(total: Int): Boolean = total in min..max

    fun distanceTo(total: Int): Int = when {
        total < min -> min - total
        total > max -> total - max
        else -> 0
    }

    fun formatValue(): String = if (min == max) "$min" else "$min-$max"
}

enum class RewardType(val displayName: String, val description: String) {
    RELIC("Reliquia", "Ottieni una Carta Reliquia (e 1 Follia)."),
    RESEARCH("Ricerca", "Osserva 1 tessera coperta per 30 secondi."),
    ARCANE_MATERIAL("Materiale Arcano", "Aggiungi 1 Materiale Arcano (10) agli scarti."),
    CURE("Cura", "Rimuovi 1 Ferita dagli scarti o dalla slitta."),
    PRAISE("Elogio", "Recupera fino a 2 gettoni Leader dagli scarti.")
}

data class EncounterTile(
    val id: String,
    val zone: ZoneType,
    val title: String,
    val req1: Requirement,
    val req2: Requirement,
    val reward: RewardType,
    val relicCategory: RelicCategory? = null
)

data class BoardNode(
    val id: String,
    val zone: ZoneType,
    val label: String,
    val colNormalized: Float, // 0f..1f for Canvas X
    val rowNormalized: Float, // 0f..1f for Canvas Y (1f = bottom Coast, 0f = top Escape)
    val adjacentIds: List<String>,
    val fallbackReq1: Requirement,
    val fallbackReq2: Requirement,
    val tile: EncounterTile? = null,
    val isVisited: Boolean = false
)

enum class PenaltyDieFace(val title: String, val description: String) {
    ACCIDENT("Incidente (Mano con Sangue)", "Pesca 2 carte Ferita e mettile negli scarti dei materiali."),
    CONFUSION("Confusione (???)", "Scarta dal mazzo materiali carte pari alla differenza dal valore richiesto."),
    VORTEX("Perdita di Fiducia (Vortice)", "Scarta 2 gettoni Leader dalla slitta (o dagli scarti nella scatola).")
}

enum class GamePhase(val title: String) {
    LOBBY("Preparazione"),
    MOVEMENT("Fase 1: Movimento"),
    ENCOUNTER("Fase 2: Incontri"),
    RESOLUTION("Fase 3: Risoluzione"),
    DRAW_CARDS("Fase 4: Prendere Carte"),
    REST("Fase 5: Riposo"),
    GAME_OVER("Fine Spedizione")
}

data class SledCard(
    val playerId: String,
    val playerName: String,
    val card: EquipmentCard
)

data class Player(
    val id: String,
    val name: String,
    val characterName: String,
    val characterRole: String,
    val hand: List<EquipmentCard> = emptyList(),
    val madness: MadnessCard? = null,
    val madnessBlockedThisTurn: Boolean = false,
    val relics: List<RelicCard> = emptyList(),
    val relicTokenIds: List<String> = emptyList(), // unique categories or relic ids for display
    val handLimitBonus: Int = 0,
    val hasPlayedOnSled: Boolean = false
)

data class ResolutionState(
    val req1Met: Boolean = false,
    val req2Met: Boolean = false,
    val rewardClaimed: Boolean = false,
    val failuresRemaining: Int = 0,
    val lastDieRoll: PenaltyDieFace? = null,
    val lastDieMessage: String? = null,
    val canReroll: Boolean = false,
    val researchTileId: String? = null,
    val researchSecondsLeft: Int = 0
)

enum class GameOutcome {
    ONGOING,
    VICTORY,
    DEFEAT_NO_LEADERSHIP,
    DEFEAT_NO_INJURIES,
    DEFEAT_TOO_MANY_INJURIES
}

data class GameState(
    val players: List<Player> = emptyList(),
    val leaderIndex: Int = 0,
    val turnNumber: Int = 1,
    val phase: GamePhase = GamePhase.LOBBY,
    val boardNodes: List<BoardNode> = emptyList(),
    val airplaneNodeId: String? = null,
    val activeTile: EncounterTile? = null,
    val leadershipOnSled: Int = 6,
    val leadershipDiscarded: Int = 0,
    val leadershipInBox: Int = 0,
    val materialDeck: List<EquipmentCard> = emptyList(),
    val materialDiscard: List<EquipmentCard> = emptyList(),
    val injuryDeck: List<EquipmentCard> = emptyList(),
    val arcaneSupply: List<EquipmentCard> = emptyList(),
    val relicDeck: List<RelicCard> = emptyList(),
    val madnessDeckLv1: List<MadnessCard> = emptyList(),
    val madnessDeckLv2: List<MadnessCard> = emptyList(),
    val madnessDeckLv3: List<MadnessCard> = emptyList(),
    val sledCards: List<SledCard> = emptyList(),
    val timerSecondsLeft: Int = 30,
    val timerRunning: Boolean = false,
    val silenceBrokenBySled: Boolean = false,
    val resolution: ResolutionState = ResolutionState(),
    val escapeCompletedCount: Int = 0,
    val outcome: GameOutcome = GameOutcome.ONGOING,
    val logMessages: List<String> = emptyList()
) {
    val currentLeader: Player?
        get() = players.getOrNull(leaderIndex)

    fun baseHandLimit(): Int = when (players.size) {
        3 -> 5
        4 -> 4
        5 -> 3
        else -> 4
    }

    fun effectiveHandLimit(player: Player): Int {
        val relicPenalty = if (player.id == currentLeader?.id &&
            player.relics.any { it.constraintType == RelicConstraintType.HAND_LIMIT_MINUS_ONE_ON_LEADER }
        ) 1 else 0
        return (baseHandLimit() + player.handLimitBonus - relicPenalty).coerceAtLeast(1)
    }

    fun totalInjuriesInCirculation(): Int {
        val inDeck = materialDeck.count { it.isInjury }
        val inDiscard = materialDiscard.count { it.isInjury }
        val inHands = players.sumOf { p -> p.hand.count { it.isInjury } }
        val onSled = sledCards.count { it.card.isInjury }
        return inDeck + inDiscard + inHands + onSled
    }

    fun totalRelicsOwned(): Int = players.sumOf { it.relics.size }
}
