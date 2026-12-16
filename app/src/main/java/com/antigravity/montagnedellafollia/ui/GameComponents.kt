package com.antigravity.montagnedellafollia.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.montagnedellafollia.R
import com.antigravity.montagnedellafollia.model.*
import com.antigravity.montagnedellafollia.ui.theme.*

@DrawableRes
fun characterDrawable(characterName: String): Int = when {
    characterName.contains("Dyer", ignoreCase = true) -> R.drawable.char_dyer
    characterName.contains("Lake", ignoreCase = true) -> R.drawable.char_lake
    characterName.contains("Pabodie", ignoreCase = true) -> R.drawable.char_pabodie
    characterName.contains("Danforth", ignoreCase = true) -> R.drawable.char_danforth
    else -> R.drawable.char_atwood
}

@Composable
fun CharacterAvatar(characterName: String, size: Dp = 44.dp) {
    Image(
        painter = painterResource(id = characterDrawable(characterName)),
        contentDescription = characterName,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, BrassGold, CircleShape)
    )
}

@Composable
fun LeadershipTokenIcon(active: Boolean, inBox: Boolean, size: Dp = 26.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = 1.dp,
                color = when {
                    active -> Color.White
                    inBox -> CrimsonBlood
                    else -> TextMuted
                },
                shape = CircleShape
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.token_leader),
            contentDescription = "Gettone Leader",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (active) 1f else if (inBox) 0.25f else 0.45f)
        )
        if (inBox) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Nella scatola",
                tint = CrimsonBlood,
                modifier = Modifier.size(size * 0.65f)
            )
        }
    }
}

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
    val artRes = when {
        card.isInjury -> R.drawable.card_injury
        card.type == MaterialType.CRATE -> when (card.value) {
            2 -> R.drawable.eq_crate_2
            3 -> R.drawable.eq_crate_3
            4 -> R.drawable.eq_crate_4
            5 -> R.drawable.eq_crate_5
            6 -> R.drawable.eq_crate_6
            else -> R.drawable.eq_crate_10
        }
        card.type == MaterialType.PICKAXE -> when (card.value) {
            2 -> R.drawable.eq_pickaxe_2
            3 -> R.drawable.eq_pickaxe_3
            4 -> R.drawable.eq_pickaxe_4
            5 -> R.drawable.eq_pickaxe_5
            6 -> R.drawable.eq_pickaxe_6
            else -> R.drawable.eq_pickaxe_10
        }
        card.type == MaterialType.PISTOL -> when (card.value) {
            2 -> R.drawable.eq_pistol_2
            3 -> R.drawable.eq_pistol_3
            4 -> R.drawable.eq_pistol_4
            5 -> R.drawable.eq_pistol_5
            6 -> R.drawable.eq_pistol_6
            else -> R.drawable.eq_pistol_10
        }
        card.type == MaterialType.BOOK -> when (card.value) {
            2 -> R.drawable.eq_book_2
            3 -> R.drawable.eq_book_3
            4 -> R.drawable.eq_book_4
            5 -> R.drawable.eq_book_5
            6 -> R.drawable.eq_book_6
            else -> R.drawable.eq_book_10
        }
        else -> R.drawable.card_back_equipment
    }

    Box(
        modifier = Modifier
            .width(90.dp)
            .height(126.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(2.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = artRes),
            contentDescription = card.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (enabled) 1f else 0.45f)
        )
        // Top & bottom gradient scrims for crisp readability of value and Italian name
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepArctic.copy(alpha = 0.85f),
                            DeepArctic.copy(alpha = 0.25f),
                            DeepArctic.copy(alpha = 0.88f)
                        )
                    )
                )
        )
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
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .background(DeepArctic.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (card.isInjury) "0" else "${card.value}",
                        color = if (card.isArcane) ArcanePurple else Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = card.name,
                    color = TextIce,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = when {
                        card.isInjury -> "FERITA"
                        card.isArcane -> "ARCANO"
                        else -> card.type?.shortName?.uppercase() ?: ""
                    },
                    color = borderColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp
                )
            }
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

    var revealed by remember(madness.id) { mutableStateOf(true) }
    val lvColor = when (madness.level) {
        1 -> PickaxeYellow
        2 -> Color(0xFFFF7043)
        else -> CrimsonBlood
    }
    val madnessBackRes = when (madness.level) {
        1 -> R.drawable.card_back_madness_1
        2 -> R.drawable.card_back_madness_2
        else -> R.drawable.card_back_madness_3
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (blockedThisTurn) SlateIce else lvColor.copy(alpha = 0.18f))
            .border(1.dp, if (blockedThisTurn) TextMuted else lvColor, RoundedCornerShape(10.dp))
            .clickable { revealed = !revealed }
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = madnessBackRes),
                contentDescription = "Follia Livello ${madness.level}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(40.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, lvColor.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (blockedThisTurn) "FOLLIA LIV. ${madness.level} (BLOCCATA)" else "LA TUA FOLLIA • LIV. ${madness.level}",
                        color = if (blockedThisTurn) TextMuted else lvColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (revealed) "Tocca per nascondere" else "Tocca per mostrare",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                        Icon(
                            imageVector = if (revealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = lvColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                if (revealed) {
                    Text(madness.title, color = TextIce, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(madness.instruction, color = Parchment, fontSize = 13.sp, lineHeight = 17.sp)
                } else {
                    Text("Follia nascosta (tocca qui per rileggerla).", color = TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun GuideActionBanner(
    title: String,
    instruction: String,
    isYourTurn: Boolean
) {
    val accent = if (isYourTurn) BrassGold else GlacialCyan
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(accent.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (isYourTurn) Icons.Default.DirectionsRun else Icons.Default.Info,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(title, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            Text(instruction, color = TextIce, fontSize = 12.5.sp, lineHeight = 16.sp)
        }
    }
}
