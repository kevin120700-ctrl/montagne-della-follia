package com.antigravity.montagnedellafollia.network

import com.antigravity.montagnedellafollia.model.*
import org.json.JSONArray
import org.json.JSONObject

object GameStateSerializer {

    fun toJson(state: GameState): String {
        val root = JSONObject()
        root.put("leaderIndex", state.leaderIndex)
        root.put("turnNumber", state.turnNumber)
        root.put("phase", state.phase.name)
        root.put("airplaneNodeId", state.airplaneNodeId ?: JSONObject.NULL)
        root.put("leadershipOnSled", state.leadershipOnSled)
        root.put("leadershipDiscarded", state.leadershipDiscarded)
        root.put("leadershipInBox", state.leadershipInBox)
        root.put("timerSecondsLeft", state.timerSecondsLeft)
        root.put("timerRunning", state.timerRunning)
        root.put("silenceBrokenBySled", state.silenceBrokenBySled)
        root.put("escapeCompletedCount", state.escapeCompletedCount)
        root.put("outcome", state.outcome.name)

        root.put("players", JSONArray().apply {
            state.players.forEach { put(playerToJson(it)) }
        })
        root.put("boardNodes", JSONArray().apply {
            state.boardNodes.forEach { put(nodeToJson(it)) }
        })
        root.put("activeTile", state.activeTile?.let { tileToJson(it) } ?: JSONObject.NULL)
        root.put("sledCards", JSONArray().apply {
            state.sledCards.forEach { sc ->
                put(JSONObject().apply {
                    put("playerId", sc.playerId)
                    put("playerName", sc.playerName)
                    put("card", cardToJson(sc.card))
                })
            }
        })
        root.put("materialDeckCount", state.materialDeck.size)
        root.put("materialDiscardCount", state.materialDiscard.size)
        root.put("injuryDeckCount", state.injuryDeck.size)
        root.put("materialDiscardInjuries", state.materialDiscard.count { it.isInjury })
        root.put("totalInjuriesInCirculation", state.totalInjuriesInCirculation())
        root.put("resolution", JSONObject().apply {
            put("req1Met", state.resolution.req1Met)
            put("req2Met", state.resolution.req2Met)
            put("rewardClaimed", state.resolution.rewardClaimed)
            put("failuresRemaining", state.resolution.failuresRemaining)
            put("lastDieRoll", state.resolution.lastDieRoll?.name ?: JSONObject.NULL)
            put("lastDieMessage", state.resolution.lastDieMessage ?: JSONObject.NULL)
            put("canReroll", state.resolution.canReroll)
            put("researchTileId", state.resolution.researchTileId ?: JSONObject.NULL)
            put("researchSecondsLeft", state.resolution.researchSecondsLeft)
        })
        root.put("logMessages", JSONArray().apply {
            state.logMessages.takeLast(20).forEach { put(it) }
        })
        return root.toString()
    }

    fun fromJson(jsonStr: String): GameState {
        val root = JSONObject(jsonStr)
        val players = mutableListOf<Player>()
        val pArr = root.getJSONArray("players")
        for (i in 0 until pArr.length()) players.add(jsonToPlayer(pArr.getJSONObject(i)))

        val nodes = mutableListOf<BoardNode>()
        val nArr = root.getJSONArray("boardNodes")
        for (i in 0 until nArr.length()) nodes.add(jsonToNode(nArr.getJSONObject(i)))

        val sledCards = mutableListOf<SledCard>()
        val sArr = root.getJSONArray("sledCards")
        for (i in 0 until sArr.length()) {
            val o = sArr.getJSONObject(i)
            sledCards.add(SledCard(o.getString("playerId"), o.getString("playerName"), jsonToCard(o.getJSONObject("card"))))
        }

        val logs = mutableListOf<String>()
        val lArr = root.getJSONArray("logMessages")
        for (i in 0 until lArr.length()) logs.add(lArr.getString(i))

        val resObj = root.getJSONObject("resolution")
        val resolution = ResolutionState(
            req1Met = resObj.getBoolean("req1Met"),
            req2Met = resObj.getBoolean("req2Met"),
            rewardClaimed = resObj.getBoolean("rewardClaimed"),
            failuresRemaining = resObj.getInt("failuresRemaining"),
            lastDieRoll = if (resObj.isNull("lastDieRoll")) null else PenaltyDieFace.valueOf(resObj.getString("lastDieRoll")),
            lastDieMessage = if (resObj.isNull("lastDieMessage")) null else resObj.getString("lastDieMessage"),
            canReroll = resObj.getBoolean("canReroll"),
            researchTileId = if (resObj.isNull("researchTileId")) null else resObj.getString("researchTileId"),
            researchSecondsLeft = resObj.getInt("researchSecondsLeft")
        )

        // Dummy placeholders for deck counts on client UI
        val deckCount = root.optInt("materialDeckCount", 0)
        val discardCount = root.optInt("materialDiscardCount", 0)
        val injuryCount = root.optInt("injuryDeckCount", 0)
        val discardInjuries = root.optInt("materialDiscardInjuries", 0)

        val dummyDiscard = (0 until discardCount).map { idx ->
            EquipmentCard("d_$idx", "Scarto", if (idx < discardInjuries) null else MaterialType.CRATE, 0, isInjury = idx < discardInjuries)
        }
        val dummyDeck = (0 until deckCount).map { EquipmentCard("m_$it", "Mazzo", MaterialType.CRATE, 0) }
        val dummyInjuries = (0 until injuryCount).map { EquipmentCard("inj_$it", "Ferita", null, 0, isInjury = true) }

        return GameState(
            players = players,
            leaderIndex = root.getInt("leaderIndex"),
            turnNumber = root.getInt("turnNumber"),
            phase = GamePhase.valueOf(root.getString("phase")),
            boardNodes = nodes,
            airplaneNodeId = if (root.isNull("airplaneNodeId")) null else root.getString("airplaneNodeId"),
            activeTile = if (root.isNull("activeTile")) null else jsonToTile(root.getJSONObject("activeTile")),
            leadershipOnSled = root.getInt("leadershipOnSled"),
            leadershipDiscarded = root.getInt("leadershipDiscarded"),
            leadershipInBox = root.getInt("leadershipInBox"),
            materialDeck = dummyDeck,
            materialDiscard = dummyDiscard,
            injuryDeck = dummyInjuries,
            sledCards = sledCards,
            timerSecondsLeft = root.getInt("timerSecondsLeft"),
            timerRunning = root.getBoolean("timerRunning"),
            silenceBrokenBySled = root.getBoolean("silenceBrokenBySled"),
            resolution = resolution,
            escapeCompletedCount = root.getInt("escapeCompletedCount"),
            outcome = GameOutcome.valueOf(root.getString("outcome")),
            logMessages = logs
        )
    }

    private fun playerToJson(p: Player) = JSONObject().apply {
        put("id", p.id)
        put("name", p.name)
        put("characterName", p.characterName)
        put("characterRole", p.characterRole)
        put("hand", JSONArray().apply { p.hand.forEach { put(cardToJson(it)) } })
        put("madness", p.madness?.let {
            JSONObject().apply {
                put("id", it.id); put("level", it.level); put("title", it.title); put("instruction", it.instruction)
            }
        } ?: JSONObject.NULL)
        put("madnessBlockedThisTurn", p.madnessBlockedThisTurn)
        put("relics", JSONArray().apply {
            p.relics.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id); put("name", r.name); put("category", r.category.name)
                    put("tokenSize", r.tokenSize); put("constraintDescription", r.constraintDescription)
                    put("constraintType", r.constraintType.name)
                })
            }
        })
        put("relicTokenIds", JSONArray().apply { p.relicTokenIds.forEach { put(it) } })
        put("handLimitBonus", p.handLimitBonus)
        put("hasPlayedOnSled", p.hasPlayedOnSled)
    }

    private fun jsonToPlayer(o: JSONObject): Player {
        val hand = mutableListOf<EquipmentCard>()
        val hArr = o.getJSONArray("hand")
        for (i in 0 until hArr.length()) hand.add(jsonToCard(hArr.getJSONObject(i)))

        val madness = if (o.isNull("madness")) null else o.getJSONObject("madness").let {
            MadnessCard(it.getString("id"), it.getInt("level"), it.getString("title"), it.getString("instruction"))
        }

        val relics = mutableListOf<RelicCard>()
        val rArr = o.getJSONArray("relics")
        for (i in 0 until rArr.length()) {
            val r = rArr.getJSONObject(i)
            relics.add(
                RelicCard(
                    r.getString("id"), r.getString("name"), RelicCategory.valueOf(r.getString("category")),
                    r.getInt("tokenSize"), r.getString("constraintDescription"),
                    RelicConstraintType.valueOf(r.getString("constraintType"))
                )
            )
        }

        val tokens = mutableListOf<String>()
        val tArr = o.getJSONArray("relicTokenIds")
        for (i in 0 until tArr.length()) tokens.add(tArr.getString(i))

        return Player(
            id = o.getString("id"),
            name = o.getString("name"),
            characterName = o.getString("characterName"),
            characterRole = o.getString("characterRole"),
            hand = hand,
            madness = madness,
            madnessBlockedThisTurn = o.getBoolean("madnessBlockedThisTurn"),
            relics = relics,
            relicTokenIds = tokens,
            handLimitBonus = o.getInt("handLimitBonus"),
            hasPlayedOnSled = o.getBoolean("hasPlayedOnSled")
        )
    }

    private fun cardToJson(c: EquipmentCard) = JSONObject().apply {
        put("id", c.id); put("name", c.name)
        put("type", c.type?.name ?: JSONObject.NULL)
        put("value", c.value); put("isArcane", c.isArcane); put("isInjury", c.isInjury)
    }

    private fun jsonToCard(o: JSONObject) = EquipmentCard(
        id = o.getString("id"),
        name = o.getString("name"),
        type = if (o.isNull("type")) null else MaterialType.valueOf(o.getString("type")),
        value = o.getInt("value"),
        isArcane = o.getBoolean("isArcane"),
        isInjury = o.getBoolean("isInjury")
    )

    private fun reqToJson(r: Requirement) = JSONObject().apply {
        put("type", r.type.name); put("min", r.min); put("max", r.max)
    }

    private fun jsonToReq(o: JSONObject) = Requirement(
        MaterialType.valueOf(o.getString("type")), o.getInt("min"), o.getInt("max")
    )

    private fun tileToJson(t: EncounterTile) = JSONObject().apply {
        put("id", t.id); put("zone", t.zone.name); put("title", t.title)
        put("req1", reqToJson(t.req1)); put("req2", reqToJson(t.req2))
        put("reward", t.reward.name)
        put("relicCategory", t.relicCategory?.name ?: JSONObject.NULL)
    }

    private fun jsonToTile(o: JSONObject) = EncounterTile(
        id = o.getString("id"),
        zone = ZoneType.valueOf(o.getString("zone")),
        title = o.getString("title"),
        req1 = jsonToReq(o.getJSONObject("req1")),
        req2 = jsonToReq(o.getJSONObject("req2")),
        reward = RewardType.valueOf(o.getString("reward")),
        relicCategory = if (o.isNull("relicCategory")) null else RelicCategory.valueOf(o.getString("relicCategory"))
    )

    private fun nodeToJson(n: BoardNode) = JSONObject().apply {
        put("id", n.id); put("zone", n.zone.name); put("label", n.label)
        put("colNormalized", n.colNormalized.toDouble())
        put("rowNormalized", n.rowNormalized.toDouble())
        put("adjacentIds", JSONArray().apply { n.adjacentIds.forEach { put(it) } })
        put("fallbackReq1", reqToJson(n.fallbackReq1))
        put("fallbackReq2", reqToJson(n.fallbackReq2))
        put("tile", n.tile?.let { tileToJson(it) } ?: JSONObject.NULL)
        put("isVisited", n.isVisited)
    }

    private fun jsonToNode(o: JSONObject): BoardNode {
        val adj = mutableListOf<String>()
        val aArr = o.getJSONArray("adjacentIds")
        for (i in 0 until aArr.length()) adj.add(aArr.getString(i))
        return BoardNode(
            id = o.getString("id"),
            zone = ZoneType.valueOf(o.getString("zone")),
            label = o.getString("label"),
            colNormalized = o.getDouble("colNormalized").toFloat(),
            rowNormalized = o.getDouble("rowNormalized").toFloat(),
            adjacentIds = adj,
            fallbackReq1 = jsonToReq(o.getJSONObject("fallbackReq1")),
            fallbackReq2 = jsonToReq(o.getJSONObject("fallbackReq2")),
            tile = if (o.isNull("tile")) null else jsonToTile(o.getJSONObject("tile")),
            isVisited = o.getBoolean("isVisited")
        )
    }
}
