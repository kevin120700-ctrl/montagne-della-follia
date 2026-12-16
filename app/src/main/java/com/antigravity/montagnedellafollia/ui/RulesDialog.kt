package com.antigravity.montagnedellafollia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.window.Dialog
import com.antigravity.montagnedellafollia.model.MaterialType
import com.antigravity.montagnedellafollia.ui.theme.*

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Obiettivo", "Turno (5 Fasi)", "Icone & Dado", "Esempi")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateIce),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .border(1.5.dp, BrassGold, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "COME SI GIOCA",
                        color = BrassGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Chiudi", tint = TextMuted)
                    }
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = GlacialCyan,
                    edgePadding = 0.dp,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    title,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        0 -> GoalAndSetupTab()
                        1 -> TurnPhasesTab()
                        2 -> IconsAndDieTab()
                        3 -> ExamplesTab()
                    }
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
                ) {
                    Text("Ho capito, torniamo al gioco", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GoalAndSetupTab() {
    RuleBox(
        title = "LO SCOPO DEL GIOCO",
        accent = GlacialCyan,
        body = "Siete una spedizione antartica (3–5 giocatori, tutti insieme contro il gioco).\n" +
            "Dovete scalare la montagna dalla COSTA fino alla CIMA (Limite della Pazzia) e poi completare le 3 caselle di FUGA in alto."
    )
    RuleBox(
        title = "COME SI VINCE O SI PERDE",
        accent = BrassGold,
        body = "SI VINCE se, dopo aver completato la 3ª casella di Fuga, avete:\n" +
            "  Reliquie raccolte  ≥  Carte Ferita totali (nel mazzo + scarti + mani).\n\n" +
            "SI PERDE SUBITO se:\n" +
            "• Finiscono tutti i 6 Gettoni Leader nella scatola.\n" +
            "• Dovete pescare una Carta Ferita ma il mazzo Ferite è vuoto.\n" +
            "• Alla 3ª casella di Fuga avete più Ferite che Reliquie."
    )
    RuleBox(
        title = "PREPARAZIONE AUTOMATICA",
        accent = PistolGreen,
        body = "L'app prepara tutto da sola:\n" +
            "• 3 giocatori: 5 carte a testa, 0 Follie iniziali.\n" +
            "• 4 giocatori: 4 carte a testa, 1 Follia Liv.1 a tutti tranne al 1° Leader.\n" +
            "• 5 giocatori: 3 carte a testa, 1 Follia Liv.1 a tutti.\n" +
            "• Ferite negli scarti iniziali = numero di giocatori."
    )
}

@Composable
private fun TurnPhasesTab() {
    PhaseCard(1, "MOVIMENTO", GlacialCyan,
        "Il Leader sposta l'aereo su 1 casella adiacente (al 1° turno: una casella Costa in basso).\n" +
            "• Non si può restare fermi. Arrivati al Limite della Pazzia, non si può più scendere.\n" +
            "• Opzionale: il Leader può scartare 1 Gettone Leader per bloccare la Follia di un giocatore per questo turno."
    )
    PhaseCard(2, "INCONTRI (30 SECONDI!)", CrimsonBlood,
        "1. Parte la clessidra da 30 secondi.\n" +
            "2. Chi ha una Follia DEVE recitarla/seguirla (senza mai dirla agli altri!).\n" +
            "3. Il Leader legge ad alta voce i 2 materiali richiesti dalla tessera.\n" +
            "4. Tutti parlano e si accordano su cosa giocare.\n" +
            "5. APPENA QUALCUNO POSA LA 1ª CARTA SULLA SLITTA: SILENZIO ASSOLUTO! Gli altri giocano in silenzio. Chi parla tira il Dado Penalità.\n" +
            "6. A fine tempo, il Leader può spendere 1 Gettone per rigirare la clessidra."
    )
    PhaseCard(3, "RISOLUZIONE", BrassGold,
        "Si controllano le somme sulla slitta per ciascuna delle 2 richieste:\n" +
            "• Se almeno 1 richiesta su 2 è soddisfatta → SUCCESSO! Ottieni la ricompensa della tessera.\n" +
            "• Per ogni richiesta NON soddisfatta → FALLIMENTO! Il Leader sceglie:\n" +
            "  A) Dai 1 Follia a un giocatore (Liv.1 → Liv.2 → Liv.3).\n" +
            "  B) Tira il Dado Penalità (può rilanciare pagando 1 Gettone)."
    )
    PhaseCard(4, "PRENDERE CARTE", PistolGreen,
        "Si pesca fino al limite di mano (5/4/3 carte). Il Leader può spendere Gettoni per dare +1 limite di mano."
    )
    PhaseCard(5, "RIPOSO (OPZIONALE)", TextMuted,
        "Il Leader può scegliere di Riposare (se restano almeno 2 gettoni in gioco):\n" +
            "• 1 Gettone va nella scatola per sempre.\n" +
            "• Tutti i gettoni scartati tornano sulla slitta.\n" +
            "• Gli scarti dei materiali vengono rimescolati nel mazzo.\n" +
            "Poi il ruolo di Leader passa al giocatore successivo."
    )
}

@Composable
private fun IconsAndDieTab() {
    RuleBox(
        title = "I 4 MATERIALI + ARCANO + FERITE",
        accent = GlacialCyan,
        body = ""
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        IconLegend(MaterialType.CRATE, "Casse\n(2–6)")
        IconLegend(MaterialType.PICKAXE, "Picconi\n(2–6)")
        IconLegend(MaterialType.PISTOL, "Pistole\n(2–6)")
        IconLegend(MaterialType.BOOK, "Libri\n(2–6)")
    }
    RuleBox(
        title = "CARTE SPECIALI",
        accent = ArcanePurple,
        body = "• Materiale Arcano (viola): vale 10 del suo simbolo.\n" +
            "• Carta Ferita (rossa, valore 0): non dà punti, ma puoi posarla sulla slitta durante l'incontro per togliertela dalla mano.\n" +
            "• Reliquie: contano per vincere alla fine, ma applicano un malus a chi le possiede quando diventa Leader!"
    )
    RuleBox(
        title = "DADO PENALITÀ (3 ESITI)",
        accent = CrimsonBlood,
        body = "• Incidente (Mano con sangue): +2 Ferite negli scarti.\n" +
            "• Confusione (???): scarti dal mazzo materiali tante carte quanta è la differenza dal valore richiesto.\n" +
            "• Vortice (Perdita di fiducia): scarti 2 Gettoni Leader dalla slitta."
    )
}

@Composable
private fun ExamplesTab() {
    RuleBox(
        title = "ESEMPIO PRATICO DI INCONTRO",
        accent = PistolGreen,
        body = "La tessera chiede: Casse 6-8  e  Libri 5.\n" +
            "• Nei 30s, Marco dice 'Ho un 4 rosso e un 2 azzurro', Luca dice 'Ho un 3 rosso e un 3 azzurro'.\n" +
            "• Marco posa la prima carta → DA ORA SILENZIO!\n" +
            "• Alla fine sulla slitta ci sono: Casse = 7 (tra 6 e 8 → OK!) e Libri = 6 (doveva essere esattamente 5 → FALLIMENTO!).\n" +
            "• Risultato: 1 Successo (prendete la ricompensa!) E 1 Fallimento (scegliete tra Follia o Dado)."
    )
    RuleBox(
        title = "ATTENZIONE AI NUMERI!",
        accent = BrassGold,
        body = "• Intervallo (es. 8-10): il totale deve essere 8, 9 o 10. Se fai 11 è FALLIMENTO!\n" +
            "• Numero fisso (es. 7): il totale deve essere ESATTAMENTE 7. Né 6 né 8!\n" +
            "• Le carte di tipo diverso sulla slitta vengono ignorate (puoi giocare una Ferita da 0 per liberartene!)."
    )
}

@Composable
private fun RuleBox(title: String, accent: Color, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSlate, RoundedCornerShape(10.dp))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(title, color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        if (body.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(body, color = TextIce, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun PhaseCard(num: Int, title: String, color: Color, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSlate, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(color)
        ) {
            Text("$num", color = DeepArctic, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(2.dp))
            Text(body, color = TextIce, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun IconLegend(type: MaterialType, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(DeepArctic, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        MaterialIcon(type, isArcane = false, isInjury = false, size = 24)
        Spacer(Modifier.height(4.dp))
        Text(label, color = TextIce, fontSize = 10.sp, lineHeight = 12.sp)
    }
}
