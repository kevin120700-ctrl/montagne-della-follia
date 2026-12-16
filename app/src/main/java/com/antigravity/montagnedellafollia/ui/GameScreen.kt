package com.antigravity.montagnedellafollia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.montagnedellafollia.engine.GameEngine
import com.antigravity.montagnedellafollia.model.*
import com.antigravity.montagnedellafollia.ui.theme.*
import com.antigravity.montagnedellafollia.viewmodel.GameViewModel
import com.antigravity.montagnedellafollia.viewmodel.PlayMode

@Composable
fun GameScreen(viewModel: GameViewModel, state: GameState) {
    val viewingPlayerId by viewModel.viewingPlayerId.collectAsState()
    val playMode by viewModel.playMode.collectAsState()
    val uiError by viewModel.uiError.collectAsState()
    val devModeEnabled by viewModel.devModeEnabled.collectAsState()
    var showRules by remember { mutableStateOf(false) }
    var showDevCatalog by remember { mutableStateOf(false) }

    val currentPlayer = state.players.find { it.id == viewingPlayerId } ?: state.players.firstOrNull()
    val isLeader = currentPlayer?.id == state.currentLeader?.id
    val availableMoves = remember(state.phase, state.airplaneNodeId) {
        GameEngine.getAvailableMoves(state).map { it.id }.toSet()
    }
    val researchMode = state.phase == GamePhase.RESOLUTION &&
        !state.resolution.rewardClaimed &&
        state.activeTile?.reward == RewardType.RESEARCH

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepArctic)
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TopExpeditionHud(
            state = state,
            viewingPlayerId = currentPlayer?.id,
            isSingleDevice = playMode == PlayMode.SINGLE_DEVICE,
            onSwitchPlayer = { viewModel.switchViewingPlayer(it) },
            onOpenRules = { showRules = true },
            onExit = { viewModel.exitToMenu() }
        )

        if (uiError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CrimsonBlood.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth().border(1.dp, CrimsonBlood, RoundedCornerShape(10.dp))
            ) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(uiError!!, color = TextIce, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.clearError() }) { Text("OK", color = BrassGold) }
                }
            }
        }

        // Mountain Board
        MountainBoardView(
            nodes = state.boardNodes,
            airplaneNodeId = state.airplaneNodeId,
            availableMoveIds = if (isLeader) availableMoves else emptySet(),
            researchMode = isLeader && researchMode,
            onNodeClick = { node ->
                if (state.phase == GamePhase.MOVEMENT && isLeader) {
                    viewModel.moveAirplane(node.id)
                } else if (researchMode && isLeader) {
                    viewModel.claimReward(researchNodeId = node.id)
                }
            }
        )

        // Guided "What to do now" banner
        val (guideTitle, guideDesc, actionMine) = when (state.phase) {
            GamePhase.MOVEMENT -> if (isLeader) {
                Triple("COSA DEVI FARE ORA (Sei il Leader)", "Tocca una casella azzurra sulla plancia per spostare l'aereo (opzionale: puoi bloccare una Follia).", true)
            } else {
                Triple("IN ATTESA DEL LEADER", "${state.currentLeader?.name ?: "Il Leader"} sta scegliendo dove spostare l'aereo sulla plancia.", false)
            }
            GamePhase.ENCOUNTER -> if (state.silenceBrokenBySled) {
                Triple("SILENZIO ASSOLUTO!", "Qualcuno ha posato una carta: non si può più parlare! Tocca le carte in mano da aggiungere alla slitta.", true)
            } else {
                Triple("COSA DEVI FARE ORA (30s di discussione)", "Parla con gli altri (recitando la tua eventuale Follia!) e accordatevi. Appena qualcuno tocca una carta, scatta il silenzio!", true)
            }
            GamePhase.RESOLUTION -> if (isLeader) {
                Triple("COSA DEVI FARE ORA (Sei il Leader)", "Risolvi prima l'eventuale Ricompensa (Successo) e poi gli eventuali Fallimenti (Follia o Dado Penalità).", true)
            } else {
                Triple("RISOLUZIONE IN CORSO", "${state.currentLeader?.name ?: "Il Leader"} sta controllando le carte sulla slitta e applicando i risultati.", false)
            }
            GamePhase.DRAW_CARDS -> if (isLeader) {
                Triple("COSA DEVI FARE ORA (Sei il Leader)", "Distribuisci le carte dal mazzo per riportare tutti al limite di mano e prosegui.", true)
            } else {
                Triple("PESCA CARTE", "Il Leader sta distribuendo le nuove carte Materiale ai giocatori.", false)
            }
            GamePhase.REST -> if (isLeader) {
                Triple("COSA DEVI FARE ORA (Sei il Leader)", "Scegli se passare al turno successivo o Riposare (rimetti 1 Gettone Leader nella scatola, recuperi gli scarti e rimescoli il mazzo).", true)
            } else {
                Triple("FASE RIPOSO", "Il Leader sta decidendo se riposare o passare la slitta al prossimo giocatore.", false)
            }
            else -> Triple("FINE SPEDIZIONE", "Controlla il risultato finale della spedizione.", false)
        }
        GuideActionBanner(title = guideTitle, instruction = guideDesc, isYourTurn = actionMine)

        // Phase panel
        when (state.phase) {
            GamePhase.MOVEMENT -> MovementPhasePanel(state, isLeader, viewModel)
            GamePhase.ENCOUNTER -> EncounterPhasePanel(state, currentPlayer, isLeader, viewModel)
            GamePhase.RESOLUTION -> ResolutionPhasePanel(state, isLeader, viewModel)
            GamePhase.DRAW_CARDS -> DrawPhasePanel(state, isLeader, viewModel)
            GamePhase.REST -> RestPhasePanel(state, isLeader, viewModel)
            GamePhase.GAME_OVER -> GameOverPanel(state, viewModel)
            GamePhase.LOBBY -> Unit
        }

        // Private Player Area: Madness + Relics + Hand
        if (currentPlayer != null && state.phase != GamePhase.GAME_OVER) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateIce),
                modifier = Modifier.fillMaxWidth().border(1.dp, CardSlate, RoundedCornerShape(12.dp))
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CharacterAvatar(characterName = currentPlayer.characterName, size = 46.dp)
                        Column {
                            Text(
                                text = "${currentPlayer.name} (${currentPlayer.characterName})",
                                color = TextIce,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Reliquie: ${currentPlayer.relics.size} • Limite mano: ${state.effectiveHandLimit(currentPlayer)}",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    HoldToRevealMadnessCard(
                        madness = currentPlayer.madness,
                        blockedThisTurn = currentPlayer.madnessBlockedThisTurn
                    )

                    if (currentPlayer.relics.isNotEmpty()) {
                        currentPlayer.relics.forEach { relic ->
                            Text(
                                text = "Reliquia [${relic.name}]: ${relic.constraintDescription}",
                                color = PistolGreen,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Text("La tua Mano (${currentPlayer.hand.size}):", color = BrassGold, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(currentPlayer.hand) { card ->
                            val canPlay = state.phase == GamePhase.ENCOUNTER &&
                                GameEngine.canPlayCardOnSled(state, currentPlayer.id, card) == null
                            EquipmentCardView(
                                card = card,
                                enabled = canPlay,
                                onClick = { viewModel.playCardOnSled(currentPlayer.id, card.id) }
                            )
                        }
                    }
                }
            }
        }

        // Recent Log
        if (state.logMessages.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(10.dp)) {
                    Text("Diario di Bordo", color = TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    state.logMessages.takeLast(4).reversed().forEach { msg ->
                        Text("• $msg", color = TextIce.copy(alpha = 0.85f), fontSize = 11.sp)
                    }
                }
            }
        }

        if (devModeEnabled) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArcanePurple.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth().border(1.dp, ArcanePurple, RoundedCornerShape(10.dp))
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("DEBUG SVILUPPATORE", color = ArcanePurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        TextButton(onClick = { showDevCatalog = true }) {
                            Text("Catalogo Carte", color = GlacialCyan, fontSize = 11.sp)
                        }
                    }
                    state.players.forEach { p ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${p.name}: ${p.madness?.let { "Liv.${it.level} ${it.title}" } ?: "Lucido"}",
                                color = TextIce,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.devGiveMadness(p.id) }) {
                                Text("+Follia", color = BrassGold, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRules) {
        RulesDialog(onDismiss = { showRules = false })
    }
    if (showDevCatalog) {
        DevCatalogDialog(
            devModeEnabled = devModeEnabled,
            onToggleDevMode = { viewModel.setDevMode(it) },
            onDismiss = { showDevCatalog = false }
        )
    }
}

@Composable
private fun MovementPhasePanel(state: GameState, isLeader: Boolean, viewModel: GameViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        modifier = Modifier.fillMaxWidth().border(1.dp, GlacialCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (isLeader) "Tocca una casella azzurra sulla mappa per muovere l'aereo."
                else "In attesa che il Leader (${state.currentLeader?.name}) scelga la prossima destinazione...",
                color = TextIce,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            val afflicted = state.players.filter { it.madness != null && !it.madnessBlockedThisTurn }
            if (isLeader && afflicted.isNotEmpty() && state.leadershipOnSled > 0) {
                Text("Blocca una Follia per questo turno (-1 Gettone Leader):", color = BrassGold, fontSize = 12.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(afflicted) { p ->
                        OutlinedButton(onClick = { viewModel.blockMadness(p.id) }) {
                            Text("Blocca ${p.name}", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EncounterPhasePanel(state: GameState, currentPlayer: Player?, isLeader: Boolean, viewModel: GameViewModel) {
    val tile = state.activeTile ?: return
    val leaderPenalty = if (state.currentLeader?.relics?.any { it.constraintType == RelicConstraintType.TIMER_MINUS_5S_ON_LEADER } == true) 5 else 0

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SandTimerBar(
            secondsLeft = state.timerSecondsLeft,
            silenceBroken = state.silenceBrokenBySled,
            maxSeconds = 30 - leaderPenalty
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            modifier = Modifier.fillMaxWidth().border(1.dp, BrassGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tile.title, color = BrassGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                if (isLeader) {
                    Text("Richieste della Tessera (solo per te Leader):", color = TextMuted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RequirementBadge(tile.req1)
                        RequirementBadge(tile.req2)
                    }
                    if (!tile.id.startsWith("fallback_")) {
                        Text("Ricompensa: ${tile.reward.displayName} — ${tile.reward.description}", color = PistolGreen, fontSize = 12.sp)
                    } else {
                        Text("Spazio già visitato: nessuna ricompensa.", color = TextMuted, fontSize = 12.sp)
                    }
                } else {
                    Text("Ascolta il Leader! Tocca le carte nella tua mano per posarle sulla Slitta.", color = TextIce, fontSize = 12.sp)
                }

                HorizontalDivider(color = TextMuted.copy(alpha = 0.25f))
                Text("Carte sulla Slitta: ${state.sledCards.size}", color = GlacialCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (isLeader && state.leadershipOnSled > 0) {
                        OutlinedButton(
                            onClick = { viewModel.restartEncounterTimer() },
                            modifier = Modifier.weight(1f)
                        ) { Text("Rigira Clessidra (-1)", fontSize = 11.sp) }
                    }
                    if (isLeader) {
                        Button(
                            onClick = { viewModel.finishEncounter() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
                        ) { Text("Risolvi Incontro", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    }
                }

                if (state.silenceBrokenBySled && currentPlayer != null) {
                    TextButton(
                        onClick = { viewModel.penalizeSpeech(currentPlayer.name) },
                        colors = ButtonDefaults.textButtonColors(contentColor = CrimsonBlood)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Qualcuno ha parlato! Tira Dado Penalità", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun RequirementBadge(req: Requirement) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(DeepArctic, RoundedCornerShape(8.dp))
            .border(1.dp, req.type.color(), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        MaterialIcon(req.type, isArcane = false, isInjury = false, size = 18)
        Spacer(Modifier.width(6.dp))
        Text("${req.type.shortName}: ${req.formatValue()}", color = TextIce, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun ResolutionPhasePanel(state: GameState, isLeader: Boolean, viewModel: GameViewModel) {
    val tile = state.activeTile
    val res = state.resolution
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        modifier = Modifier.fillMaxWidth().border(1.dp, GlacialCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Risoluzione Incontro", color = BrassGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)

            if (tile != null) {
                val sum1 = state.sledCards.filter { it.card.type == tile.req1.type }.sumOf { it.card.value }
                val sum2 = state.sledCards.filter { it.card.type == tile.req2.type }.sumOf { it.card.value }
                Text(
                    text = "${tile.req1.type.shortName}: $sum1 / ${tile.req1.formatValue()} -> ${if (res.req1Met) "SUCCESSO" else "FALLIMENTO"}",
                    color = if (res.req1Met) PistolGreen else CrimsonBlood,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "${tile.req2.type.shortName}: $sum2 / ${tile.req2.formatValue()} -> ${if (res.req2Met) "SUCCESSO" else "FALLIMENTO"}",
                    color = if (res.req2Met) PistolGreen else CrimsonBlood,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            // Research peek display
            if (res.researchTileId != null && res.researchSecondsLeft > 0) {
                val peeked = state.boardNodes.find { it.id == res.researchTileId }?.tile
                if (peeked != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArcanePurple.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth().border(1.dp, ArcanePurple, RoundedCornerShape(8.dp))
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text("RICERCA (${res.researchSecondsLeft}s): ${peeked.title}", color = TextIce, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${peeked.req1.type.shortName}: ${peeked.req1.formatValue()} | ${peeked.req2.type.shortName}: ${peeked.req2.formatValue()}", color = GlacialCyan, fontSize = 12.sp)
                        }
                    }
                }
            }

            if (isLeader) {
                if (!res.rewardClaimed && tile != null) {
                    Text("1. Riscatta Ricompensa: ${tile.reward.displayName}", color = PistolGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    when (tile.reward) {
                        RewardType.RELIC -> {
                            Text("Scegli a chi consegnare la Reliquia:", color = TextMuted, fontSize = 12.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(state.players) { p ->
                                    Button(onClick = { viewModel.claimReward(targetPlayerId = p.id) }) {
                                        Text(p.name, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        RewardType.RESEARCH -> {
                            Text("Tocca una tessera coperta (viola) sulla mappa per osservarla 30s!", color = GlacialCyan, fontSize = 12.sp)
                        }
                        else -> {
                            Button(onClick = { viewModel.claimReward() }) {
                                Text("Applica ${tile.reward.displayName}")
                            }
                        }
                    }
                } else if (res.failuresRemaining > 0) {
                    Text("2. Fallimenti da risolvere: ${res.failuresRemaining}", color = CrimsonBlood, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (res.lastDieRoll != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CrimsonBlood.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth().border(1.dp, CrimsonBlood, RoundedCornerShape(8.dp))
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(res.lastDieRoll.title, color = TextIce, fontWeight = FontWeight.Bold)
                                Text(res.lastDieMessage ?: "", color = Parchment, fontSize = 12.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (res.canReroll) {
                                        OutlinedButton(onClick = { viewModel.rollPenaltyDie(isReroll = true) }) {
                                            Text("Rilancia (-1 Gettone)", fontSize = 11.sp)
                                        }
                                    }
                                    Button(onClick = { viewModel.confirmPenaltyDie() }) {
                                        Text("Applica Effetto", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        val eligibleForMadness = state.players.filter { (it.madness?.level ?: 0) < 3 }
                        if (eligibleForMadness.isNotEmpty()) {
                            Text("Opzione A — Dai 1 Follia a:", color = TextMuted, fontSize = 12.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(eligibleForMadness) { p ->
                                    OutlinedButton(onClick = { viewModel.resolveFailureWithMadness(p.id) }) {
                                        Text("${p.name} (Liv.${p.madness?.level ?: 0})", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = { viewModel.rollPenaltyDie(isReroll = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonBlood)
                        ) {
                            Text("Opzione B — Tira Dado Penalità", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Button(
                        onClick = { viewModel.finishResolution() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
                    ) {
                        Text("Completa Risoluzione", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text("Il Leader sta risolvendo l'incontro...", color = TextMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun DrawPhasePanel(state: GameState, isLeader: Boolean, viewModel: GameViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        modifier = Modifier.fillMaxWidth().border(1.dp, GlacialCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Fase 4: Prendere Carte", color = BrassGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            state.players.forEach { p ->
                val limit = state.effectiveHandLimit(p)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${p.name}: ${p.hand.size}/$limit carte", color = TextIce, fontSize = 13.sp)
                    if (isLeader) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (state.leadershipOnSled > 0) {
                                OutlinedButton(onClick = { viewModel.spendLeadershipForHandLimit(p.id) }) {
                                    Text("+1 Limite (-1)", fontSize = 10.sp)
                                }
                            }
                            if (p.hand.size < limit && state.materialDeck.isNotEmpty()) {
                                Button(onClick = { viewModel.dealOneCardToPlayer(p.id) }) {
                                    Text("Dai 1", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
            if (isLeader) {
                Button(
                    onClick = { viewModel.finishDrawPhase() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
                ) { Text("Vai a Fase 5: Riposo", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun RestPhasePanel(state: GameState, isLeader: Boolean, viewModel: GameViewModel) {
    val canRest = (state.leadershipOnSled + state.leadershipDiscarded) > 1
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        modifier = Modifier.fillMaxWidth().border(1.dp, BrassGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Fase 5: Riposo (Opzionale)", color = BrassGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(
                "Riposare rimuove 1 gettone Leader nella scatola, recupera tutti i gettoni scartati e rimescola gli scarti.",
                color = TextMuted,
                fontSize = 12.sp
            )
            if (isLeader) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.restAndEndTurn(true) },
                        enabled = canRest,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = DeepArctic)
                    ) { Text("Riposa & Passa", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    OutlinedButton(
                        onClick = { viewModel.restAndEndTurn(false) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Non Riposare", fontSize = 12.sp) }
                }
            } else {
                Text("In attesa della decisione del Leader...", color = TextMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun GameOverPanel(state: GameState, viewModel: GameViewModel) {
    val won = state.outcome == GameOutcome.VICTORY
    Card(
        colors = CardDefaults.cardColors(containerColor = if (won) PistolGreen.copy(alpha = 0.25f) else CrimsonBlood.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth().border(2.dp, if (won) PistolGreen else CrimsonBlood, RoundedCornerShape(14.dp))
    ) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (won) "SPEDIZIONE SALVA!" else "INGHIOTTITI DALLA FOLLIA",
                color = if (won) PistolGreen else CrimsonBlood,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = when (state.outcome) {
                    GameOutcome.VICTORY -> "Siete fuggiti dalle Montagne della Follia con ${state.totalRelicsOwned()} Reliquie contro ${state.totalInjuriesInCirculation()} Ferite!"
                    GameOutcome.DEFEAT_NO_LEADERSHIP -> "Tutti i gettoni Leader sono finiti nella scatola."
                    GameOutcome.DEFEAT_NO_INJURIES -> "Il mazzo delle Ferite si è esaurito."
                    GameOutcome.DEFEAT_TOO_MANY_INJURIES -> "Siete fuggiti, ma le Ferite (${state.totalInjuriesInCirculation()}) superano le Reliquie (${state.totalRelicsOwned()})."
                    GameOutcome.ONGOING -> ""
                },
                color = TextIce,
                textAlign = TextAlign.Center,
                fontSize = 14.sp
            )
            Button(
                onClick = { viewModel.exitToMenu() },
                colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
            ) { Text("Torna al Menu Principale", fontWeight = FontWeight.Bold) }
        }
    }
}
