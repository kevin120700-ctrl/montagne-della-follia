package com.antigravity.montagnedellafollia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.montagnedellafollia.model.GamePhase
import com.antigravity.montagnedellafollia.model.GameState
import com.antigravity.montagnedellafollia.ui.theme.*
import com.antigravity.montagnedellafollia.viewmodel.GameViewModel

@Composable
fun TableBoardScreen(viewModel: GameViewModel, state: GameState) {
    var showRules by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepArctic)
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header for Central Table
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSlate, RoundedCornerShape(12.dp))
                .border(1.dp, BrassGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "TAVOLO CENTRALE • TURNO ${state.turnNumber}",
                    color = BrassGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                Text(
                    "${state.phase.title} • Leader: ${state.currentLeader?.name ?: "-"}",
                    color = GlacialCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Row {
                IconButton(onClick = { showRules = true }) {
                    Icon(Icons.Default.MenuBook, contentDescription = "Regolamento", tint = BrassGold)
                }
                IconButton(onClick = { viewModel.exitToMenu() }) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Esci", tint = TextMuted)
                }
            }
        }

        // Giant Mountain Board
        MountainBoardView(
            nodes = state.boardNodes,
            airplaneNodeId = state.airplaneNodeId,
            availableMoveIds = emptySet(),
            researchMode = false,
            onNodeClick = {},
            modifier = Modifier.height(340.dp)
        )

        // Giant Sand Timer during Encounter
        if (state.phase == GamePhase.ENCOUNTER) {
            SandTimerBar(
                secondsLeft = state.timerSecondsLeft,
                silenceBroken = state.silenceBrokenBySled,
                maxSeconds = 30
            )
        }

        // Sled & Leadership Tokens
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateIce),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BrassGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SLITTA DELLA SPEDIZIONE", color = BrassGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Text(
                        "Reliquie ${state.totalRelicsOwned()} vs Ferite ${state.totalInjuriesInCirculation()}",
                        color = GlacialCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // 6 Leadership Tokens visual
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Gettoni Leader:", color = TextMuted, fontSize = 12.sp)
                    repeat(6) { idx ->
                        val active = idx < state.leadershipOnSled
                        val inBox = idx >= (6 - state.leadershipInBox)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active -> BrassGold
                                        inBox -> CrimsonBlood.copy(alpha = 0.35f)
                                        else -> CardSlate
                                    }
                                )
                                .border(1.dp, if (active) Color.White else TextMuted, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (inBox) Icons.Default.Close else Icons.Default.Construction,
                                contentDescription = null,
                                tint = if (active) DeepArctic else TextMuted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Text(
                    "Carte posate sulla Slitta: ${state.sledCards.size}",
                    color = TextIce,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }

        // Public status of all players (NO secret madness or hand values)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.players) { p ->
                val isLeader = p.id == state.currentLeader?.id
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    modifier = Modifier
                        .width(145.dp)
                        .border(1.dp, if (isLeader) BrassGold else GlacialCyan.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            (if (isLeader) "★ " else "") + p.name,
                            color = if (isLeader) BrassGold else TextIce,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(p.characterName, color = TextMuted, fontSize = 10.sp)
                        Text("Carte: ${p.hand.size} • Reliquie: ${p.relics.size}", color = GlacialCyan, fontSize = 11.sp)
                        Text(
                            text = if (p.madness == null) "Lucido" else "Follia Liv.${p.madness.level}",
                            color = if (p.madness == null) PistolGreen else CrimsonBlood,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    if (showRules) {
        RulesDialog(onDismiss = { showRules = false })
    }
}
