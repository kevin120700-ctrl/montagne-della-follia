package com.antigravity.montagnedellafollia.model

object GameCatalog {

    val characters = listOf(
        "Dott. William Dyer" to "Geologo & Capo Spedizione",
        "Prof.ssa Lake" to "Biologa & Paleontologa",
        "Prof. Atwood" to "Meteorologo & Biologo",
        "Frank Pabodie" to "Ingegnere Meccanico",
        "Danforth" to "Studente & Cartografo"
    )

    fun createStandardMaterialDeck(): List<EquipmentCard> {
        val cards = mutableListOf<EquipmentCard>()
        val valuesPerSuit = listOf(2, 2, 3, 3, 4, 4, 5, 5, 6, 6)
        val suitNames = mapOf(
            MaterialType.CRATE to "Cassa di Rifornimenti",
            MaterialType.PICKAXE to "Piccone da Ghiaccio",
            MaterialType.PISTOL to "Pistola Lanciarazzi",
            MaterialType.BOOK to "Diario di Spedizione"
        )
        MaterialType.entries.forEach { type ->
            valuesPerSuit.forEachIndexed { idx, value ->
                cards.add(
                    EquipmentCard(
                        id = "eq_${type.name.lowercase()}_$idx",
                        name = suitNames[type] ?: type.displayName,
                        type = type,
                        value = value
                    )
                )
            }
        }
        return cards
    }

    fun createArcaneSupply(): List<EquipmentCard> {
        val types = listOf(
            MaterialType.CRATE, MaterialType.CRATE,
            MaterialType.PICKAXE, MaterialType.PICKAXE,
            MaterialType.PISTOL, MaterialType.PISTOL,
            MaterialType.BOOK, MaterialType.BOOK
        )
        return types.mapIndexed { idx, type ->
            EquipmentCard(
                id = "arcane_$idx",
                name = "Materiale Arcano (${type.shortName})",
                type = type,
                value = 10,
                isArcane = true
            )
        }
    }

    fun createInjuryDeck(): List<EquipmentCard> = (1..15).map { idx ->
        EquipmentCard(
            id = "injury_$idx",
            name = "Ferita Grave",
            type = null,
            value = 0,
            isInjury = true
        )
    }

    fun createRelicDeck(): List<RelicCard> = listOf(
        RelicCard("rel_1", "Fossile di Antico", RelicCategory.SPECIMEN, 3, "Da Leader: il tuo limite di mano è ridotto di 1.", RelicConstraintType.HAND_LIMIT_MINUS_ONE_ON_LEADER),
        RelicCard("rel_2", "Tessuto Criogenico", RelicCategory.SPECIMEN, 2, "Da Leader: non puoi rilanciare il dado penalità.", RelicConstraintType.NO_REROLL_ON_LEADER),
        RelicCard("rel_3", "Frammento di Shoggoth", RelicCategory.SPECIMEN, 1, "Da Leader: la clessidra dura 5 secondi in meno.", RelicConstraintType.TIMER_MINUS_5S_ON_LEADER),
        RelicCard("rel_4", "Spore Pietrificate", RelicCategory.SPECIMEN, 2, "Da Leader: non puoi giocare Materiale Arcano.", RelicConstraintType.CANNOT_PLAY_ARCANE_ON_LEADER),
        RelicCard("rel_5", "Bassorilievo Ciclopico", RelicCategory.RUIN, 3, "Da Leader: devi giocare per primo sulla slitta.", RelicConstraintType.MUST_PLAY_FIRST_ON_LEADER),
        RelicCard("rel_6", "Stele Pentagonale", RelicCategory.RUIN, 2, "Da Leader: il tuo limite di mano è ridotto di 1.", RelicConstraintType.HAND_LIMIT_MINUS_ONE_ON_LEADER),
        RelicCard("rel_7", "Monolite di Basalto", RelicCategory.RUIN, 3, "Da Leader: non puoi rilanciare il dado penalità.", RelicConstraintType.NO_REROLL_ON_LEADER),
        RelicCard("rel_8", "Arco Non-Euclideo", RelicCategory.RUIN, 1, "Da Leader: la clessidra dura 5 secondi in meno.", RelicConstraintType.TIMER_MINUS_5S_ON_LEADER),
        RelicCard("rel_9", "Necronomicon Incompleto", RelicCategory.KNOWLEDGE, 3, "Da Leader: non puoi giocare Materiale Arcano.", RelicConstraintType.CANNOT_PLAY_ARCANE_ON_LEADER),
        RelicCard("rel_10", "Mappa delle Stelle Antiche", RelicCategory.KNOWLEDGE, 2, "Da Leader: devi giocare per primo sulla slitta.", RelicConstraintType.MUST_PLAY_FIRST_ON_LEADER),
        RelicCard("rel_11", "Glifi degli Abissi", RelicCategory.KNOWLEDGE, 1, "Da Leader: scarti 1 carta casuale a fine turno.", RelicConstraintType.DISCARD_RANDOM_ON_LEADER)
    )

    fun createMadnessDeck(level: Int): List<MadnessCard> = when (level) {
        1 -> listOf(
            MadnessCard("m1_1", 1, "Disorientato", "Tengo le carte al contrario, così solo gli altri giocatori possono vederle. Nessuno tranne me può toccarle (ma possono dirmi quali giocare)."),
            MadnessCard("m1_2", 1, "Incoraggiamento", "All'inizio della clessidra, do il cinque a tutti gli altri giocatori."),
            MadnessCard("m1_3", 1, "Goffo", "Non uso i pollici, né per tenere né per giocare le carte."),
            MadnessCard("m1_4", 1, "Freddo", "Tremo continuamente."),
            MadnessCard("m1_5", 1, "Curioso", "Non parlo a meno che non stia accarezzando il viso di qualcun altro."),
            MadnessCard("m1_6", 1, "Stranieri", "Parlo con un accento straniero."),
            MadnessCard("m1_7", 1, "Smemorato", "Posso tenere in mano solo una carta alla volta."),
            MadnessCard("m1_8", 1, "Allucinazioni", "Penso di avere insetti in testa. Mi gratto mentre parlo."),
            MadnessCard("m1_9", 1, "Odio i Miei Denti", "Non lascio che nessuno veda la mia bocca quando parlo. La copro o mi volto."),
            MadnessCard("m1_10", 1, "Leggero come una Piuma", "Tengo le mie carte sopra la testa."),
            MadnessCard("m1_11", 1, "Orrore in Agguato", "Potrebbe esserci qualcosa sotto il tavolo. Devo controllare prima di giocare qualsiasi carta."),
            MadnessCard("m1_12", 1, "Niente Silenzio", "Non riesco a stare zitto. Riempio i silenzi nei miei discorsi con 'uhhh'."),
            MadnessCard("m1_13", 1, "Senza Ragione", "Parlo solo in rima."),
            MadnessCard("m1_14", 1, "Dall'Alto", "Resto in piedi e guardo tutti dall'alto (non posso barare guardando le carte degli altri)."),
            MadnessCard("m1_15", 1, "Orecchio Assoluto", "Canto mentre parlo (anche stonando)."),
            MadnessCard("m1_16", 1, "Educato", "Alzo la mano e aspetto che qualcuno mi dia la parola prima di parlare."),
            MadnessCard("m1_17", 1, "Stanno Arrivando!", "Parlo solo sussurrando."),
            MadnessCard("m1_18", 1, "Troppo Silenzio Qui", "Urlo mentre parlo."),
            MadnessCard("m1_19", 1, "Chi Se Ne Importa?", "Chiudo gli occhi e scrollo le spalle quando parlo."),
            MadnessCard("m1_20", 1, "Lavorare Insieme", "All'inizio della clessidra, stringo la mano a tutti gli altri giocatori.")
        )
        2 -> listOf(
            MadnessCard("m2_1", 2, "Dietro la Rimessa", "Quando qualcuno dice 'Piccone' (o 'Attrezzo'), urlo e poi resto in silenzio fino alla fine della clessidra."),
            MadnessCard("m2_2", 2, "Baffi Finti", "Uso un dito come baffo e comunico solo con chi ha un dito come baffo."),
            MadnessCard("m2_3", 2, "Camera dell'Eco", "Ripeto ogni mia frase una seconda volta."),
            MadnessCard("m2_4", 2, "Concentrato", "La persona alla mia destra è l'unica al mondo. Vedo, sento e interagisco solo con lei."),
            MadnessCard("m2_5", 2, "Confuso", "Rispondo solo se qualcuno usa il nome del mio personaggio all'inizio della frase o domanda."),
            MadnessCard("m2_6", 2, "Furia Cieca", "Posso parlare solo con la persona che sto toccando fisicamente. Posso toccare una sola persona alla volta."),
            MadnessCard("m2_7", 2, "Mantieni le Distanze", "Sto ad almeno 3 metri dal tavolo il più possibile. Torno solo quando gioco le carte."),
            MadnessCard("m2_8", 2, "Bisogno di un'Ancora", "Parlo solo se qualcuno mi guarda negli occhi."),
            MadnessCard("m2_9", 2, "Nervoso", "Indico quali carte giocare dalla mia mano (posso parlare dopo averle mostrate), ma non le poso sulla slitta: un altro giocatore deve prenderle e giocarle per me."),
            MadnessCard("m2_10", 2, "Fuori dagli Schemi", "Quando qualcuno dice 'Cassa', urlo e poi resto in silenzio fino alla fine della clessidra."),
            MadnessCard("m2_11", 2, "Estraneo", "Guardo lontano dal tavolo e mi volto verso il tavolo solo per giocare le carte."),
            MadnessCard("m2_12", 2, "Pacifista", "Quando qualcuno dice 'Pistola' (o 'Arma'), urlo e poi resto in silenzio fino alla fine della clessidra."),
            MadnessCard("m2_13", 2, "Pensieroso", "Non posso parlare (i tuoi amici saranno sollevati per 30 secondi)."),
            MadnessCard("m2_14", 2, "Irrequieto", "Cammino intorno al tavolo per 30 secondi senza barare."),
            MadnessCard("m2_15", 2, "Linguaggio dei Segni", "Non dico mai un numero a voce: uso invece le dita."),
            MadnessCard("m2_16", 2, "Così Stanco...", "Resto seduto per terra."),
            MadnessCard("m2_17", 2, "Super Timido", "Do le carte al Leader solo se tutti gli altri giocatori hanno chiuso gli occhi o si sono voltati."),
            MadnessCard("m2_18", 2, "Timido", "Parlo solo facendo domande."),
            MadnessCard("m2_19", 2, "Troppo Furbo", "Quando voglio dire un numero, dico invece una semplice addizione (es. '2+1' invece di 3). Non posso usare lo 0."),
            MadnessCard("m2_20", 2, "Dov'è la Mia Mente", "La mano che non tiene le carte è un burattino attraverso cui parlo durante la clessidra. Non guardo negli occhi gli altri giocatori.")
        )
        else -> listOf(
            MadnessCard("m3_1", 3, "Solo la Foresta", "Quando descrivo le mie carte, posso usare solo il titolo o la descrizione, mai il tipo o il numero. Capisco però tipo e numero degli altri."),
            MadnessCard("m3_2", 3, "Calendario", "Sostituisco i numeri con il mese dell'anno corrispondente (es. 2=Febbraio, 5=Maggio)."),
            MadnessCard("m3_3", 3, "Non Mi Concentro", "Non posso mai dire il tipo di carte. Dico invece 'cosa' (es. 'Ho 3 cose')."),
            MadnessCard("m3_4", 3, "Non Posso Guardare", "Tengo gli occhi chiusi e li apro solo quando gioco le carte."),
            MadnessCard("m3_5", 3, "Chiarimenti", "Quando qualcuno mi fa una domanda, la ripeto e chiedo 'È così?'. Rispondo solo se conferma."),
            MadnessCard("m3_6", 3, "Compulsivo", "Ogni volta che sento qualcuno dire un numero, dico il numero successivo (es. se dice 4, io dico 5)."),
            MadnessCard("m3_7", 3, "Sconfitto", "Non parlo se qualcun altro sta parlando."),
            MadnessCard("m3_8", 3, "Diretto", "Uso solo 'sì' o 'no' quando parlo."),
            MadnessCard("m3_9", 3, "Entusiasta", "Se qualcuno mi fa una domanda, rispondo 'Ho un'idea!' ma non dico nulla mentre conto fino a 5 nella mia testa."),
            MadnessCard("m3_10", 3, "Vago", "Non dico numeri, ma posso dire 'di più' o 'di meno'."),
            MadnessCard("m3_11", 3, "Impreciso", "Non dico mai il tipo di carta (pistola, piccone, ...) né sinonimi."),
            MadnessCard("m3_12", 3, "Imprinting", "Imito tutto ciò che fa la persona alla mia destra, tranne il giocare le carte."),
            MadnessCard("m3_13", 3, "Inattivo", "Non uso verbi quando parlo."),
            MadnessCard("m3_14", 3, "Metodico", "Conto le parole che dico sulle dita di una mano, ripetendo le dita se necessario."),
            MadnessCard("m3_15", 3, "Tic Nervoso", "Tamburello incessantemente le dita di una mano e non mi fermo mai, nemmeno quando passo le carte."),
            MadnessCard("m3_16", 3, "Nessun 'Io'", "Parlo in seconda persona singolare ('tu' invece di 'io')."),
            MadnessCard("m3_17", 3, "Lingua Bloccata", "Tengo la lingua premuta contro il palato mentre parlo."),
            MadnessCard("m3_18", 3, "Altruista", "Uso 'lui/lei' invece di 'tu'."),
            MadnessCard("m3_19", 3, "Giocatore di Squadra", "Rispondo affermativamente a qualsiasi domanda a cui si possa rispondere sì o no."),
            MadnessCard("m3_20", 3, "Insicuro", "Ogni volta che qualcuno mi parla, chiedo 'Sei sicuro?' finché non conferma.")
        )
    }

    fun createEncounterTiles(): List<EncounterTile> {
        val list = mutableListOf<EncounterTile>()
        // 12 Coast tiles
        val coastRewards = listOf(
            RewardType.PRAISE, RewardType.CURE, RewardType.RESEARCH, RewardType.ARCANE_MATERIAL,
            RewardType.PRAISE, RewardType.CURE, RewardType.RESEARCH, RewardType.RELIC,
            RewardType.PRAISE, RewardType.RESEARCH, RewardType.CURE, RewardType.RELIC
        )
        val coastPairs = listOf(
            MaterialType.CRATE to MaterialType.PICKAXE,
            MaterialType.PICKAXE to MaterialType.BOOK,
            MaterialType.CRATE to MaterialType.PISTOL,
            MaterialType.BOOK to MaterialType.PISTOL
        )
        for (i in 0 until 12) {
            val (t1, t2) = coastPairs[i % coastPairs.size]
            val min1 = 4 + (i % 3) * 2
            val min2 = 4 + ((i + 1) % 3) * 2
            list.add(
                EncounterTile(
                    id = "tile_coast_$i",
                    zone = ZoneType.COAST,
                    title = "Sbarco sulla Banchisa #${i + 1}",
                    req1 = Requirement(t1, min1, min1 + 2),
                    req2 = Requirement(t2, min2, min2 + 2),
                    reward = coastRewards[i],
                    relicCategory = if (coastRewards[i] == RewardType.RELIC) RelicCategory.SPECIMEN else null
                )
            )
        }
        // 8 Mountain tiles
        val mountainRewards = listOf(
            RewardType.RELIC, RewardType.ARCANE_MATERIAL, RewardType.CURE, RewardType.PRAISE,
            RewardType.RELIC, RewardType.RESEARCH, RewardType.ARCANE_MATERIAL, RewardType.CURE
        )
        for (i in 0 until 8) {
            val (t1, t2) = coastPairs[(i + 1) % coastPairs.size]
            val v1 = 6 + (i % 3) * 2
            val v2 = 7 + (i % 2) * 2
            list.add(
                EncounterTile(
                    id = "tile_mountain_$i",
                    zone = ZoneType.MOUNTAIN,
                    title = "Cresta Ghiacciata #${i + 1}",
                    req1 = Requirement(t1, v1, v1 + 2),
                    req2 = Requirement(t2, v2, v2 + 1),
                    reward = mountainRewards[i],
                    relicCategory = if (mountainRewards[i] == RewardType.RELIC) RelicCategory.SPECIMEN else null
                )
            )
        }
        // 4 City tiles
        val cityRewards = listOf(RewardType.RELIC, RewardType.RELIC, RewardType.ARCANE_MATERIAL, RewardType.RELIC)
        for (i in 0 until 4) {
            val (t1, t2) = coastPairs[(i + 2) % coastPairs.size]
            list.add(
                EncounterTile(
                    id = "tile_city_$i",
                    zone = ZoneType.CITY,
                    title = "Rovine Ciclopiche #${i + 1}",
                    req1 = Requirement(t1, 8 + i, 10 + i),
                    req2 = Requirement(t2, 8 + i, 9 + i),
                    reward = cityRewards[i],
                    relicCategory = if (cityRewards[i] == RewardType.RELIC) RelicCategory.RUIN else null
                )
            )
        }
        // 4 Edge of Madness tiles
        for (i in 0 until 4) {
            list.add(
                EncounterTile(
                    id = "tile_edge_$i",
                    zone = ZoneType.EDGE_OF_MADNESS,
                    title = "Soglia dell'Abisso #${i + 1}",
                    req1 = Requirement(MaterialType.BOOK, 10 + i, 11 + i),
                    req2 = Requirement(MaterialType.PISTOL, 10 + i, 10 + i),
                    reward = RewardType.RELIC,
                    relicCategory = RelicCategory.KNOWLEDGE
                )
            )
        }
        // 8 Escape tiles
        val escapeRewards = listOf(
            RewardType.CURE, RewardType.PRAISE, RewardType.RELIC, RewardType.CURE,
            RewardType.PRAISE, RewardType.ARCANE_MATERIAL, RewardType.CURE, RewardType.RELIC
        )
        for (i in 0 until 8) {
            val (t1, t2) = coastPairs[i % coastPairs.size]
            list.add(
                EncounterTile(
                    id = "tile_escape_$i",
                    zone = ZoneType.ESCAPE,
                    title = "Volo di Fuga #${i + 1}",
                    req1 = Requirement(t1, 9 + (i % 3), 11 + (i % 3)),
                    req2 = Requirement(t2, 8 + (i % 3), 10 + (i % 3)),
                    reward = escapeRewards[i],
                    relicCategory = if (escapeRewards[i] == RewardType.RELIC) RelicCategory.KNOWLEDGE else null
                )
            )
        }
        return list
    }

    fun createMountainBoard(): List<BoardNode> {
        // Pyramid/Mountain layout:
        // Coast (5 nodes at bottom), Mountain (4 nodes), City (3 nodes), Edge (1 node), Escape (3 sequential nodes at top)
        // Total = 11+7+3+1+3? Wait: in setup: 11 Coast? Let's provide 11 Coast, 7 Mountain, 3 City, 1 Edge, 3 Escape = 25 nodes!
        val nodes = mutableListOf<BoardNode>()
        // Row 5 (y=0.90): 6 Coast nodes
        val coastRow1 = listOf("C1", "C2", "C3", "C4", "C5", "C6")
        coastRow1.forEachIndexed { idx, id ->
            val adj = mutableListOf<String>()
            if (idx > 0) adj.add(coastRow1[idx - 1])
            if (idx < coastRow1.lastIndex) adj.add(coastRow1[idx + 1])
            val upper = "C${7 + (idx * 5 / 6)}"
            adj.add(upper)
            if (idx > 0 && idx < 5) adj.add("C${7 + idx - 1}")
            nodes.add(
                BoardNode(
                    id = id,
                    zone = ZoneType.COAST,
                    label = "Costa ${idx + 1}",
                    colNormalized = 0.102f + idx * 0.129f,
                    rowNormalized = 0.875f,
                    adjacentIds = adj.distinct(),
                    fallbackReq1 = Requirement(MaterialType.CRATE, 5, 7),
                    fallbackReq2 = Requirement(MaterialType.PICKAXE, 4, 6)
                )
            )
        }
        // Row 4 (y=0.75): 5 Coast nodes (C7..C11) -> total 11 Coast!
        val coastRow2 = listOf("C7", "C8", "C9", "C10", "C11")
        coastRow2.forEachIndexed { idx, id ->
            val adj = mutableListOf<String>()
            if (idx > 0) adj.add(coastRow2[idx - 1])
            if (idx < coastRow2.lastIndex) adj.add(coastRow2[idx + 1])
            adj.add(coastRow1[idx])
            adj.add(coastRow1[idx + 1])
            if (idx < 4) adj.add("M${idx + 1}")
            if (idx > 0) adj.add("M$idx")
            nodes.add(
                BoardNode(
                    id = id,
                    zone = ZoneType.COAST,
                    label = "Costa ${idx + 7}",
                    colNormalized = 0.166f + idx * 0.129f,
                    rowNormalized = 0.745f,
                    adjacentIds = adj.distinct(),
                    fallbackReq1 = Requirement(MaterialType.CRATE, 6, 8),
                    fallbackReq2 = Requirement(MaterialType.BOOK, 5, 7)
                )
            )
        }
        // Row 3 (y=0.61): 4 Mountain nodes (M1..M4)
        val mtnRow1 = listOf("M1", "M2", "M3", "M4")
        mtnRow1.forEachIndexed { idx, id ->
            val adj = mutableListOf<String>()
            if (idx > 0) adj.add(mtnRow1[idx - 1])
            if (idx < mtnRow1.lastIndex) adj.add(mtnRow1[idx + 1])
            adj.add(coastRow2[idx])
            adj.add(coastRow2[idx + 1])
            if (idx <= 1) adj.add("M5")
            if (idx in 1..2) adj.add("M6")
            if (idx >= 2) adj.add("M7")
            nodes.add(
                BoardNode(
                    id = id,
                    zone = ZoneType.MOUNTAIN,
                    label = "Montagna ${idx + 1}",
                    colNormalized = 0.231f + idx * 0.129f,
                    rowNormalized = 0.610f,
                    adjacentIds = adj.distinct(),
                    fallbackReq1 = Requirement(MaterialType.PICKAXE, 7, 9),
                    fallbackReq2 = Requirement(MaterialType.PISTOL, 6, 8)
                )
            )
        }
        // Row 2.5 (y=0.485): 3 Mountain nodes (M5..M7) -> total 7 Mountain!
        val mtnRow2 = listOf("M5", "M6", "M7")
        mtnRow2.forEachIndexed { idx, id ->
            val adj = mutableListOf<String>()
            if (idx > 0) adj.add(mtnRow2[idx - 1])
            if (idx < mtnRow2.lastIndex) adj.add(mtnRow2[idx + 1])
            adj.add(mtnRow1[idx])
            adj.add(mtnRow1[idx + 1])
            if (idx <= 1) adj.add("CT1")
            if (idx >= 1) adj.add("CT2")
            nodes.add(
                BoardNode(
                    id = id,
                    zone = ZoneType.MOUNTAIN,
                    label = "Montagna ${idx + 5}",
                    colNormalized = 0.295f + idx * 0.129f,
                    rowNormalized = 0.485f,
                    adjacentIds = adj.distinct(),
                    fallbackReq1 = Requirement(MaterialType.PICKAXE, 8, 10),
                    fallbackReq2 = Requirement(MaterialType.BOOK, 7, 9)
                )
            )
        }
        // Row 2 (y=0.365 & 0.245): 3 City nodes (CT1..CT3 matching official pyramid)
        nodes.add(
            BoardNode(
                id = "CT1",
                zone = ZoneType.CITY,
                label = "Città 1",
                colNormalized = 0.360f,
                rowNormalized = 0.365f,
                adjacentIds = listOf("M5", "M6", "CT2", "CT3"),
                fallbackReq1 = Requirement(MaterialType.BOOK, 9, 11),
                fallbackReq2 = Requirement(MaterialType.PISTOL, 8, 10)
            )
        )
        nodes.add(
            BoardNode(
                id = "CT2",
                zone = ZoneType.CITY,
                label = "Città 2",
                colNormalized = 0.489f,
                rowNormalized = 0.365f,
                adjacentIds = listOf("M6", "M7", "CT1", "CT3"),
                fallbackReq1 = Requirement(MaterialType.PISTOL, 9, 11),
                fallbackReq2 = Requirement(MaterialType.PICKAXE, 8, 10)
            )
        )
        nodes.add(
            BoardNode(
                id = "CT3",
                zone = ZoneType.CITY,
                label = "Città 3",
                colNormalized = 0.424f,
                rowNormalized = 0.245f,
                adjacentIds = listOf("CT1", "CT2", "EDGE"),
                fallbackReq1 = Requirement(MaterialType.BOOK, 10, 12),
                fallbackReq2 = Requirement(MaterialType.CRATE, 9, 11)
            )
        )
        // Edge of Madness (y=0.125): 1 node
        nodes.add(
            BoardNode(
                id = "EDGE",
                zone = ZoneType.EDGE_OF_MADNESS,
                label = "Limite Pazzia",
                colNormalized = 0.424f,
                rowNormalized = 0.125f,
                adjacentIds = listOf("CT3", "ESC1"),
                fallbackReq1 = Requirement(MaterialType.BOOK, 10, 12),
                fallbackReq2 = Requirement(MaterialType.PISTOL, 10, 10)
            )
        )
        // Escape: 3 sequential nodes (ESC1 -> ESC2 -> ESC3)
        nodes.add(
            BoardNode(
                id = "ESC1",
                zone = ZoneType.ESCAPE,
                label = "Fuga 1",
                colNormalized = 0.590f,
                rowNormalized = 0.188f,
                adjacentIds = listOf("ESC2"),
                fallbackReq1 = Requirement(MaterialType.CRATE, 9, 11),
                fallbackReq2 = Requirement(MaterialType.PISTOL, 9, 11)
            )
        )
        nodes.add(
            BoardNode(
                id = "ESC2",
                zone = ZoneType.ESCAPE,
                label = "Fuga 2",
                colNormalized = 0.740f,
                rowNormalized = 0.215f,
                adjacentIds = listOf("ESC3"),
                fallbackReq1 = Requirement(MaterialType.PICKAXE, 10, 12),
                fallbackReq2 = Requirement(MaterialType.BOOK, 9, 11)
            )
        )
        nodes.add(
            BoardNode(
                id = "ESC3",
                zone = ZoneType.ESCAPE,
                label = "Fuga 3",
                colNormalized = 0.890f,
                rowNormalized = 0.228f,
                adjacentIds = emptyList(),
                fallbackReq1 = Requirement(MaterialType.PISTOL, 10, 12),
                fallbackReq2 = Requirement(MaterialType.CRATE, 10, 12)
            )
        )
        return nodes
    }
}
