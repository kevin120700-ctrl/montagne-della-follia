package com.antigravity.montagnedellafollia.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.montagnedellafollia.R
import com.antigravity.montagnedellafollia.ui.theme.*
import com.antigravity.montagnedellafollia.viewmodel.GameViewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

private enum class LobbyTab { MENU, SINGLE_DEVICE, HOST_WIFI, JOIN_WIFI }

@Composable
fun LobbyScreen(viewModel: GameViewModel) {
    var tab by remember { mutableStateOf(LobbyTab.MENU) }
    var showRules by remember { mutableStateOf(false) }
    var showUpdates by remember { mutableStateOf(false) }
    var showDevCatalog by remember { mutableStateOf(false) }
    var joinAsCentralTable by remember { mutableStateOf(false) }
    val devModeEnabled by viewModel.devModeEnabled.collectAsState()
    var playerName by remember { mutableStateOf("Dyer") }
    var playerCount by remember { mutableIntStateOf(3) }
    val singleNames = remember { mutableStateListOf("Dyer", "Lake", "Douglas", "Pabodie", "Danforth") }
    var manualIp by remember { mutableStateOf("192.168.43.1:7777") }

    val hostAddress by viewModel.multiplayer.hostAddressText.collectAsState()
    val webUrl by viewModel.multiplayer.webUrlText.collectAsState()
    val lobbyPlayers by viewModel.multiplayer.lobbyPlayers.collectAsState()
    val discoveredRooms by viewModel.multiplayer.discoveredRooms.collectAsState()
    val connectionStatus by viewModel.multiplayer.connectionStatus.collectAsState()
    val uiError by viewModel.uiError.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DeepArctic, SlateIce, DeepArctic)
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, BrassGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_cover),
                    contentDescription = "Le Montagne della Follia",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DeepArctic.copy(alpha = 0.15f),
                                    DeepArctic.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "LE MONTAGNE DELLA FOLLIA",
                        color = TextIce,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tavolo Digitale Cooperativo • 3–5 Giocatori",
                        color = BrassGold,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            if (uiError != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CrimsonBlood.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .border(1.dp, CrimsonBlood, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(uiError!!, color = TextIce, modifier = Modifier.weight(1f), fontSize = 13.sp)
                        IconButton(onClick = { viewModel.clearError() }) {
                            Icon(Icons.Default.Close, contentDescription = "Chiudi", tint = TextIce)
                        }
                    }
                }
            }

            when (tab) {
                LobbyTab.MENU -> {
                    ModeCard(
                        title = "Crea Tavolo Wi-Fi (Host)",
                        subtitle = "Ospita la partita sul tuo telefono. Gli altri si collegano via Wi-Fi o Hotspot.",
                        icon = Icons.Default.WifiTethering,
                        accent = GlacialCyan,
                        onClick = {
                            tab = LobbyTab.HOST_WIFI
                            viewModel.hostWifiGame(playerName)
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    ModeCard(
                        title = "Unisciti a un Tavolo Wi-Fi",
                        subtitle = "Cerca automaticamente una stanza aperta sullo stesso Wi-Fi.",
                        icon = Icons.Default.WifiFind,
                        accent = BrassGold,
                        onClick = {
                            tab = LobbyTab.JOIN_WIFI
                            viewModel.startDiscovery(playerName)
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    ModeCard(
                        title = "Partita Rapida (1 Dispositivo)",
                        subtitle = "Gioca o prova tutte le 5 fasi su un solo telefono (Pass & Play).",
                        icon = Icons.Default.Smartphone,
                        accent = PistolGreen,
                        onClick = { tab = LobbyTab.SINGLE_DEVICE }
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showRules = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Regolamento")
                        }
                        OutlinedButton(
                            onClick = { showUpdates = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Aggiorna (v${com.antigravity.montagnedellafollia.BuildConfig.VERSION_NAME})")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showDevCatalog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.BugReport, contentDescription = null, tint = ArcanePurple, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (devModeEnabled) "Modalità Sviluppatore (ATTIVA) • Carte & Follie"
                            else "Modalità Sviluppatore • Vedi Tutte le Carte",
                            color = ArcanePurple
                        )
                    }
                }

                LobbyTab.SINGLE_DEVICE -> {
                    SectionCard(title = "Partita su 1 Dispositivo") {
                        Text("Numero di giocatori:", color = TextMuted, fontSize = 13.sp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            listOf(3, 4, 5).forEach { count ->
                                FilterChip(
                                    selected = playerCount == count,
                                    onClick = { playerCount = count },
                                    label = { Text("$count Giocatori") }
                                )
                            }
                        }
                        for (i in 0 until playerCount) {
                            OutlinedTextField(
                                value = singleNames[i],
                                onValueChange = { singleNames[i] = it },
                                label = { Text("Giocatore ${i + 1}") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { tab = LobbyTab.MENU }, modifier = Modifier.weight(1f)) {
                                Text("Indietro")
                            }
                            Button(
                                onClick = { viewModel.startSingleDeviceGame(singleNames.take(playerCount)) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
                            ) {
                                Text("Inizia Spedizione", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                LobbyTab.HOST_WIFI -> {
                    SectionCard(title = "Stanza Wi-Fi (Host)") {
                        Text(
                            text = "App: ${hostAddress ?: "Avvio in corso..."}",
                            color = GlacialCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (webUrl != null) {
                            Spacer(Modifier.height(8.dp))
                            val qrBitmap = remember(webUrl) { generateQrImageBitmap(webUrl!!, 380) }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DeepArctic.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                    .border(1.dp, BrassGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    "GIOCA DA BROWSER (Senza App!)",
                                    color = BrassGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    "I tuoi amici possono inquadrare il QR o aprire: $webUrl",
                                    color = TextIce,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                if (qrBitmap != null) {
                                    Image(
                                        bitmap = qrBitmap,
                                        contentDescription = "QR Code Browser",
                                        modifier = Modifier
                                            .size(165.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Collega gli altri telefoni allo stesso Wi-Fi (o al tuo Hotspot) e inquadra il QR oppure usa l'app.",
                            color = TextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
                        )
                        Text("Giocatori connessi (${lobbyPlayers.size}/5):", color = BrassGold, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        lobbyPlayers.forEachIndexed { idx, name ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .background(DeepArctic.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = GlacialCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("${idx + 1}. $name", color = TextIce, fontSize = 14.sp)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.exitToMenu()
                                    tab = LobbyTab.MENU
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Annulla") }
                            Button(
                                onClick = { viewModel.startWifiHostedMatch() },
                                enabled = lobbyPlayers.size in 3..5,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
                            ) { Text("Avvia (${lobbyPlayers.size}/3+)", fontWeight = FontWeight.Bold) }
                        }
                    }
                }

                LobbyTab.JOIN_WIFI -> {
                    SectionCard(title = "Unisciti al Tavolo") {
                        OutlinedTextField(
                            value = playerName,
                            onValueChange = { playerName = it },
                            label = { Text("Il tuo Nome") },
                            singleLine = true,
                            enabled = !joinAsCentralTable,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Checkbox(
                                checked = joinAsCentralTable,
                                onCheckedChange = { joinAsCentralTable = it }
                            )
                            Text("Connetti come Tavolo Centrale (Plancia su Tablet)", color = BrassGold, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Stato: $connectionStatus", color = GlacialCyan, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))

                        if (lobbyPlayers.isNotEmpty()) {
                            Text("In attesa che l'Host avvii (${lobbyPlayers.size} connessi):", color = BrassGold, fontSize = 13.sp)
                            lobbyPlayers.forEach { Text("• $it", color = TextIce, fontSize = 13.sp) }
                            Spacer(Modifier.height(10.dp))
                        }

                        Text("Stanze trovate in rete:", color = TextMuted, fontSize = 13.sp)
                        if (discoveredRooms.isEmpty()) {
                            Text("Ricerca automatica in corso...", color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
                        } else {
                            discoveredRooms.forEach { room ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(DeepArctic)
                                        .clickable { viewModel.connectToWifiHost(room.host, room.port, playerName, joinAsCentralTable) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Router, contentDescription = null, tint = BrassGold)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(room.name, color = TextIce, fontWeight = FontWeight.Bold)
                                        Text("${room.host}:${room.port}", color = TextMuted, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = TextMuted.copy(alpha = 0.3f))
                        Text("Oppure inserisci IP manualmente:", color = TextMuted, fontSize = 12.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            OutlinedTextField(
                                value = manualIp,
                                onValueChange = { manualIp = it },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                val parts = manualIp.split(":")
                                val ip = parts.getOrNull(0)?.trim() ?: return@Button
                                val port = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 7777
                                viewModel.connectToWifiHost(ip, port, playerName, joinAsCentralTable)
                            }) { Text("Connetti") }
                        }

                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                viewModel.exitToMenu()
                                tab = LobbyTab.MENU
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Indietro") }
                    }
                }
            }
        }
    }

    if (showRules) {
        RulesDialog(onDismiss = { showRules = false })
    }
    if (showUpdates) {
        UpdateDialog(onDismiss = { showUpdates = false })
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
private fun ModeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(34.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = TextIce, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, color = TextMuted, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GlacialCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = BrassGold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

private fun generateQrImageBitmap(text: String, sizePx: Int): ImageBitmap? {
    return try {
        val bitMatrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bmp.setPixel(x, y, if (bitMatrix[x, y]) 0xFF07131D.toInt() else 0xFFEAF4FB.toInt())
            }
        }
        bmp.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}
