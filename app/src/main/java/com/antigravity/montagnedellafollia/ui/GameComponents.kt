package com.antigravity.montagnedellafollia.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.montagnedellafollia.model.*
import com.antigravity.montagnedellafollia.ui.theme.*

fun MaterialType?.color(): Color = when (this) {
    MaterialType.CRATE -> CrateRed
    MaterialType.PICKAXE -> PickaxeYellow
    MaterialType.PISTOL -> PistolGreen
    MaterialType.BOOK -> BookBlue
    null -> CrimsonBlood
}

@Composable
fun MaterialIcon(type: MaterialType?, isArcane: Boolean, isInjury: Boolean, size: Int = 20) {
    val icon = when {
        isInjury -> Icons.Default.Bloodtype
        type == MaterialType.CRATE -> Icons.Default.Inventory2
        type == MaterialType.PICKAXE -> Icons.Default.Construction
        type == MaterialType.PISTOL -> Icons.Default.GpsFixed
        type == MaterialType.BOOK -> Icons.Default.MenuBook
        else -> Icons.Default.Help
    }
    Icon(
        imageVector = icon,
        contentDescription = type?.displayName ?: "Ferita",
        tint = if (isArcane) ArcanePurple else type.color(),
        modifier = Modifier.size(size.dp)
    )
}

@Composable
fun TopExpeditionHud(
    state: GameState,
    viewingPlayerId: String?,
    isSingleDevice: Boolean,
    onSwitchPlayer: (String) -> Unit,
    onOpenRules: () -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSlate, RoundedCornerShape(12.dp))
            .border(1.dp, GlacialCyan.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "TURNO ${state.turnNumber} • ${state.phase.title.uppercase()}",
                    color = GlacialCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "Leader: ${state.currentLeader?.name ?: "-"}",
                    color = BrassGold,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
            Row {
                IconButton(onClick = onOpenRules, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.MenuBook, contentDescription = "Regolamento", tint = BrassGold)
                }
                IconButton(onClick = onExit, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Esci", tint = TextMuted)
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HudBadge("Gettoni", "${state.leadershipOnSled} (Sc:${state.leadershipDiscarded} Box:${state.leadershipInBox})", BrassGold)
            HudBadge("Reliquie / Ferite", "${state.totalRelicsOwned()} / ${state.totalInjuriesInCirculation()}", GlacialCyan)
            HudBadge("Mazzo", "${state.materialDeck.size}", TextIce)
        }

        if (isSingleDevice && state.players.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(state.players) { p ->
                    val selected = p.id == viewingPlayerId
                    val isLeader = p.id == state.currentLeader?.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSwitchPlayer(p.id) },
                        label = {
                            Text(
                                text = (if (isLeader) "★ " else "") + p.name,
                                fontSize = 11.sp
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HudBadge(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextMuted, fontSize = 10.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun SandTimerBar(
    secondsLeft: Int,
    silenceBroken: Boolean,
    maxSeconds: Int = 30
) {
    val urgentColor by animateColorAsState(
        targetValue = when {
            silenceBroken -> CrimsonBlood
            secondsLeft <= 5 -> CrimsonBlood
            else -> GlacialCyan
        },
        label = "timerColor"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepArctic, RoundedCornerShape(12.dp))
            .border(1.5.dp, urgentColor, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (silenceBroken) Icons.Default.VolumeOff else Icons.Default.HourglassBottom,
                    contentDescription = null,
                    tint = urgentColor
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (silenceBroken) "SILENZIO ASSOLUTO! (Carta posata)" else "CLESSIDRA IN CORSO",
                    color = urgentColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
            Text(
                text = "${secondsLeft}s",
                color = urgentColor,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (secondsLeft.toFloat() / maxSeconds.toFloat()).coerceIn(0f, 1f) },
            color = urgentColor,
            trackColor = CardSlate,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
fun EquipmentCardView(
    card: EquipmentCard,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        card.isInjury -> CrimsonBlood
        card.isArcane -> ArcanePurple
        else -> card.type.color()
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) Parchment else Parchment.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .width(84.dp)
            .height(114.dp)
            .border(2.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MaterialIcon(card.type, card.isArcane, card.isInjury, size = 18)
                Text(
                    text = if (card.isInjury) "0" else "${card.value}",
                    color = borderColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            }
            Text(
                text = card.name,
                color = DeepArctic,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 3
            )
            Text(
                text = when {
                    card.isInjury -> "FERITA"
                    card.isArcane -> "ARCANO"
                    else -> card.type?.shortName?.uppercase() ?: ""
                },
                color = borderColor,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
fun HoldToRevealMadnessCard(
    madness: MadnessCard?,
    blockedThisTurn: Boolean
) {
    if (madness == null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSlate.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Text("Nessuna Follia attiva: sei ancora lucido.", color = TextMuted, fontSize = 12.sp)
        }
        return
    }

    var revealed by remember { mutableStateOf(false) }
    val lvColor = when (madness.level) {
        1 -> PickaxeYellow
        2 -> Color(0xFFFF7043)
        else -> CrimsonBlood
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (blockedThisTurn) SlateIce else lvColor.copy(alpha = 0.18f))
            .border(1.dp, if (blockedThisTurn) TextMuted else lvColor, RoundedCornerShape(10.dp))
            .pointerInput(madness.id) {
                detectTapGestures(
                    onPress = {
                        revealed = true
                        tryAwaitRelease()
                        revealed = false
                    }
                )
            }
            .padding(12.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (blockedThisTurn) "FOLLIA LIV. ${madness.level} (BLOCCATA QUESTO TURNO)" else "FOLLIA SEGRETA • LIV. ${madness.level}",
                    color = if (blockedThisTurn) TextMuted else lvColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Icon(Icons.Default.Visibility, contentDescription = null, tint = lvColor, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(4.dp))
            if (revealed) {
                Text(madness.title, color = TextIce, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(madness.instruction, color = Parchment, fontSize = 13.sp, lineHeight = 17.sp)
            } else {
                Text("Tieni premuto qui per leggere la tua follia senza farla vedere agli altri.", color = TextMuted, fontSize = 12.sp)
            }
        }
    }
}
