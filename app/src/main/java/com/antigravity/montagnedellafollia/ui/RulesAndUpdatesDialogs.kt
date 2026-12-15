package com.antigravity.montagnedellafollia.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.antigravity.montagnedellafollia.BuildConfig
import com.antigravity.montagnedellafollia.ui.theme.*
import com.antigravity.montagnedellafollia.update.AppUpdater
import com.antigravity.montagnedellafollia.update.UpdateCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateIce),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .border(1.5.dp, BrassGold, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    text = "REGOLAMENTO (Ver. 2.0)",
                    color = BrassGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RuleSection(
                        title = "PREPARAZIONE",
                        body = "• 6 Gettoni Leader sulla slitta.\n" +
                            "• Ferite negli scarti iniziali = numero di giocatori.\n" +
                            "• Distribuzione iniziale:\n" +
                            "  - 3 giocatori: 5 carte a testa | 0 follie\n" +
                            "  - 4 giocatori: 4 carte a testa | 1 follia liv.1 a tutti tranne al 1° Leader\n" +
                            "  - 5 giocatori: 3 carte a testa | 1 follia liv.1 a tutti"
                    )
                    RuleSection(
                        title = "FASE 1: MOVIMENTO",
                        body = "• Il Leader sposta l'aereo in 1 spazio adiacente (al 1° turno: qualsiasi casella di Costa alla base). Non si può restare fermi.\n" +
                            "• Arrivati al Limite della Pazzia non si può più scendere: si prosegue verso la Fuga.\n" +
                            "• Il Leader può scartare 1 o più Gettoni Leader per bloccare la propria o altrui Follia per questo turno."
                    )
                    RuleSection(
                        title = "FASE 2: INCONTRI (30 secondi)",
                        body = "• Gira la clessidra. Chi ha una Follia deve metterla in atto (senza mai rivelarla agli altri!).\n" +
                            "• Il Leader legge i 2 materiali richiesti (Casse rosse, Picconi gialli, Pistole verdi, Libri azzurri). Un intervallo (es. 10-12) richiede un totale compreso; un numero singolo va raggiunto esattamente.\n" +
                            "• Finché scorre la clessidra si può parlare. Appena viene posata la 1ª carta sulla slitta: SILENZIO ASSOLUTO! Chi parla tira il Dado Penalità.\n" +
                            "• Puoi posare una Ferita (valore 0) sulla slitta per toglierla dalla mano.\n" +
                            "• A fine tempo, il Leader può scartare 1 Gettone Leader per rigirare la clessidra."
                    )
                    RuleSection(
                        title = "FASE 3: RISOLUZIONE",
                        body = "Si risolvono prima i SUCCESSI e poi i FALLIMENTI:\n" +
                            "• SUCCESSO (almeno 1 richiesta su 2 soddisfatta): ottieni la ricompensa della tessera.\n" +
                            "• FALLIMENTO (per ogni richiesta mancata), il Leader sceglie:\n" +
                            "  A) Dai 1 Follia a un giocatore (Liv.1 → Liv.2 → Liv.3; mai oltre Liv.3).\n" +
                            "  B) Tira il Dado Penalità:\n" +
                            "     - Incidente: +2 Ferite negli scarti.\n" +
                            "     - Confusione: scarta dal mazzo carte pari alla differenza (se mancano, 1 Gettone nella scatola).\n" +
                            "     - Vortice: scarta 2 Gettoni Leader (se mancano, dalla riserva scarti nella scatola).\n" +
                            "• Rilancio dado: costa 1 Gettone Leader."
                    )
                    RuleSection(
                        title = "FASE 4: PRENDERE CARTE",
                        body = "• Si pesca fino al limite di mano (5 / 4 / 3 carte per 3 / 4 / 5 giocatori).\n" +
                            "• Il Leader può spendere Gettoni Leader per aumentare di +1 il limite di mano di un giocatore fino alla prossima Fase 4."
                    )
                    RuleSection(
                        title = "FASE 5: RIPOSO (OPZIONALE)",
                        body = "• Se ci sono almeno 2 gettoni tra slitta e scarti, il Leader può riposare:\n" +
                            "  1. Rimuovi 1 Gettone Leader nella scatola.\n" +
                            "  2. Riprendi tutti i gettoni scartati sulla slitta.\n" +
                            "  3. Rimescola tutti gli scarti in un nuovo mazzo materiali.\n" +
                            "• A fine turno, il Leader passa al giocatore a sinistra."
                    )
                    RuleSection(
                        title = "RICOMPENSE & FINE GIOCO",
                        body = "• Reliquia: consegna a un giocatore (+1 Follia immediata, o -1 Gettone se già Liv.3).\n" +
                            "• Ricerca: guarda 1 tessera coperta per 30 secondi.\n" +
                            "• Materiale Arcano: aggiungi 1 carta da 10 agli scarti.\n" +
                            "• Cura: rimuovi 1 Ferita dagli scarti o dalla slitta.\n" +
                            "• Elogio: recupera fino a 2 Gettoni Leader dagli scarti.\n\n" +
                            "VITTORIA: completata la 3ª casella di Fuga con Reliquie >= Ferite totali in circolazione.\n" +
                            "SCONFITTA: finiscono i Gettoni Leader nella scatola, finisce il mazzo Ferite, o alla 3ª Fuga Ferite > Reliquie."
                    )
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
                ) {
                    Text("Chiudi Regolamento", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RuleSection(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSlate, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(title, color = GlacialCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        Text(body, color = TextIce, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
fun UpdateDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("updater_prefs", Context.MODE_PRIVATE) }
    var tokenInput by remember {
        mutableStateOf(prefs.getString("gh_token", "") ?: "")
    }
    var checking by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateIce),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, GlacialCyan, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Aggiornamenti App", color = GlacialCyan, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "Versione installata: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                    color = BrassGold,
                    fontSize = 13.sp
                )
                Text(
                    "Repository: ${BuildConfig.UPDATE_REPO}",
                    color = TextMuted,
                    fontSize = 11.sp
                )

                if (BuildConfig.UPDATE_TOKEN.isEmpty()) {
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = {
                            tokenInput = it
                            prefs.edit().putString("gh_token", it).apply()
                        },
                        label = { Text("Token GitHub (opzionale per repo privato)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val effectiveToken = BuildConfig.UPDATE_TOKEN.ifEmpty { tokenInput }

                if (checking) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = GlacialCyan)
                    Text("Controllo release su GitHub...", color = TextMuted, fontSize = 12.sp)
                }

                if (downloading) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = PistolGreen
                    )
                    Text("Download APK: $progress%", color = PistolGreen, fontSize = 12.sp)
                }

                result?.let { res ->
                    if (res.error != null) {
                        Text(res.error, color = CrimsonBlood, fontSize = 12.sp)
                    } else if (res.hasUpdate) {
                        Text(
                            "Nuova versione disponibile: v${res.latestVersion}!",
                            color = PistolGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (!res.notes.isNullOrBlank()) {
                            Text(res.notes, color = TextIce, fontSize = 12.sp, maxLines = 5)
                        }
                    } else {
                        Text("Hai già l'ultima versione disponibile (v${res.latestVersion}).", color = TextIce, fontSize = 13.sp)
                    }
                }

                statusMsg?.let {
                    Text(it, color = CrimsonBlood, fontSize = 12.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Chiudi")
                    }
                    if (result?.hasUpdate == true && result?.downloadUrl != null) {
                        Button(
                            onClick = {
                                downloading = true
                                statusMsg = null
                                scope.launch {
                                    val dl = withContext(Dispatchers.IO) {
                                        AppUpdater.downloadAndInstallApk(
                                            context = context,
                                            apkUrl = result!!.downloadUrl!!,
                                            token = effectiveToken,
                                            onProgress = { progress = it }
                                        )
                                    }
                                    downloading = false
                                    dl.onFailure { statusMsg = it.message }
                                }
                            },
                            enabled = !downloading,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PistolGreen, contentColor = DeepArctic)
                        ) { Text("Installa v${result?.latestVersion}", fontWeight = FontWeight.Bold) }
                    } else {
                        Button(
                            onClick = {
                                checking = true
                                statusMsg = null
                                scope.launch {
                                    result = withContext(Dispatchers.IO) {
                                        AppUpdater.checkLatestRelease(
                                            repo = BuildConfig.UPDATE_REPO,
                                            token = effectiveToken
                                        )
                                    }
                                    checking = false
                                }
                            },
                            enabled = !checking,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
                        ) { Text("Verifica", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}
