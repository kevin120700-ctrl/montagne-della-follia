package com.antigravity.montagnedellafollia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.antigravity.montagnedellafollia.model.GameCatalog
import com.antigravity.montagnedellafollia.model.ZoneType
import com.antigravity.montagnedellafollia.ui.theme.*

@Composable
fun DevCatalogDialog(
    devModeEnabled: Boolean,
    onToggleDevMode: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var madnessLevelFilter by remember { mutableIntStateOf(0) } // 0 = all, 1/2/3
    var zoneFilter by remember { mutableStateOf<ZoneType?>(null) }

    val tabs = listOf("Follie (60)", "Reliquie (11)", "Materiali (48+15)", "Tessere (36)")

    val allMadness = remember {
        GameCatalog.createMadnessDeck(1) + GameCatalog.createMadnessDeck(2) + GameCatalog.createMadnessDeck(3)
    }
    val allRelics = remember { GameCatalog.createRelicDeck() }
    val allMaterials = remember {
        GameCatalog.createStandardMaterialDeck() + GameCatalog.createArcaneSupply() + GameCatalog.createInjuryDeck()
    }
    val allTiles = remember { GameCatalog.createEncounterTiles() }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateIce),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .border(1.5.dp, ArcanePurple, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BugReport, contentDescription = null, tint = ArcanePurple)
                        Spacer(Modifier.width(6.dp))
                        Text("MODALITÀ SVILUPPATORE", color = ArcanePurple, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Chiudi", tint = TextMuted)
                    }
                }

                // In-game dev mode toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(CardSlate, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Debug in Partita", color = TextIce, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Vedi tutte le mani/follie, forza esiti o salta fasi.", color = TextMuted, fontSize = 11.sp)
                    }
                    Switch(checked = devModeEnabled, onCheckedChange = onToggleDevMode)
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = GlacialCyan,
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                when (selectedTab) {
                    0 -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0 to "Tutte", 1 to "Liv.1", 2 to "Liv.2", 3 to "Liv.3").forEach { (lv, label) ->
                                FilterChip(
                                    selected = madnessLevelFilter == lv,
                                    onClick = { madnessLevelFilter = lv },
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }
                        val filtered = allMadness.filter { madnessLevelFilter == 0 || it.level == madnessLevelFilter }
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(filtered) { m ->
                                val lvColor = when (m.level) {
                                    1 -> PickaxeYellow
                                    2 -> Color(0xFFFF7043)
                                    else -> CrimsonBlood
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CardSlate, RoundedCornerShape(8.dp))
                                        .border(1.dp, lvColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Text("LIV.${m.level} • ${m.title}", color = lvColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(m.instruction, color = TextIce, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    1 -> {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allRelics) { r ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CardSlate, RoundedCornerShape(8.dp))
                                        .border(1.dp, PistolGreen.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Text("${r.name} (${r.category.displayName} • Gettone ${r.tokenSize})", color = PistolGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(r.constraintDescription, color = TextIce, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    2 -> {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allMaterials) { c ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CardSlate, RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        MaterialIcon(c.type, c.isArcane, c.isInjury, size = 18)
                                        Spacer(Modifier.width(8.dp))
                                        Text(c.name, color = TextIce, fontSize = 12.sp)
                                    }
                                    Text(
                                        text = if (c.isInjury) "FERITA (0)" else if (c.isArcane) "ARCANO (10)" else "Valore ${c.value}",
                                        color = BrassGold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                    3 -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilterChip(selected = zoneFilter == null, onClick = { zoneFilter = null }, label = { Text("Tutte", fontSize = 10.sp) })
                            ZoneType.entries.forEach { z ->
                                FilterChip(
                                    selected = zoneFilter == z,
                                    onClick = { zoneFilter = z },
                                    label = { Text(z.displayName.take(6), fontSize = 10.sp) }
                                )
                            }
                        }
                        val filteredTiles = allTiles.filter { zoneFilter == null || it.zone == zoneFilter }
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(filteredTiles) { t ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CardSlate, RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Text("${t.zone.displayName} • ${t.title}", color = BrassGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("${t.req1.type.shortName} ${t.req1.formatValue()}  |  ${t.req2.type.shortName} ${t.req2.formatValue()}", color = GlacialCyan, fontSize = 12.sp)
                                    Text("Ricompensa: ${t.reward.displayName}", color = PistolGreen, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
