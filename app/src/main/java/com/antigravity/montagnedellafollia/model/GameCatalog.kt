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
            MadnessCard("m1_1", 1, "Etichetta Artica", "Devi stringere la mano a chiunque prima di parlargli."),
            MadnessCard("m1_2", 1, "Poeta Gelato", "Ogni tua frase deve finire in rima con la parola precedente."),
            MadnessCard("m1_3", 1, "Rispetto Militare", "Chiama tutti i compagni 'Capitano' o 'Signore'."),
            MadnessCard("m1_4", 1, "Eco del Vento", "Ripeti l'ultima parola di chi ha appena parlato prima di rispondere."),
            MadnessCard("m1_5", 1, "Sussurro Polare", "Puoi parlare solo sussurrando molto piano."),
            MadnessCard("m1_6", 1, "Sguardo Fisso", "Non puoi sbattere le palpebre mentre parli."),
            MadnessCard("m1_7", 1, "Brivido Costante", "Devi battere i denti o tremare mentre annunci i tuoi numeri."),
            MadnessCard("m1_8", 1, "Ottimista Folle", "Inizia ogni frase dicendo 'Va tutto benissimo!'."),
            MadnessCard("m1_9", 1, "Conteggio Inverso", "Prima di dire un numero, conta velocemente da 3 a 1."),
            MadnessCard("m1_10", 1, "Mani sui Fianchi", "Tieni una mano appoggiata sulla testa per tutta la fase."),
            MadnessCard("m1_11", 1, "Accento Straniero", "Parla usando un accento esagerato a tua scelta."),
            MadnessCard("m1_12", 1, "Tocco Rassicurante", "Tocca la spalla di un compagno ogni volta che nomini un materiale."),
            MadnessCard("m1_13", 1, "Dimenticanza", "Fingi di non ricordare il nome di nessuno al tavolo."),
            MadnessCard("m1_14", 1, "Entusiasmo Eccessivo", "Urla ogni numero come se avessi vinto alla lotteria."),
            MadnessCard("m1_15", 1, "Pessimismo", "Ogni frase deve finire con '...e moriremo tutti qui.'"),
            MadnessCard("m1_16", 1, "Gesto dell'Aereo", "Fai il rumore di un'elica con la bocca ogni 5 secondi."),
            MadnessCard("m1_17", 1, "In Piedi!", "Devi stare in piedi per tutta la durata della clessidra."),
            MadnessCard("m1_18", 1, "Senza 'Sì' né 'No'", "Non puoi pronunciare le parole 'Sì' o 'No'."),
            MadnessCard("m1_19", 1, "Saluto Solenne", "Fai il saluto militare ogni volta che qualcuno ti guarda."),
            MadnessCard("m1_20", 1, "Freddo Estremo", "Soffia sulle mani tra una parola e l'altra.")
        )
        2 -> listOf(
            MadnessCard("m2_1", 2, "Timido", "Puoi parlare SOLO facendo domande."),
            MadnessCard("m2_2", 2, "Aritmetica Folle", "Esprimi i numeri SOLO come somme di due numeri (es. '2+3' invece di 5)."),
            MadnessCard("m2_3", 2, "Sotto il Tavolo", "Devi abbassarti sotto il livello del tavolo mentre parli."),
            MadnessCard("m2_4", 2, "Parole Contate", "Puoi dire al massimo 2 parole alla volta, poi devi aspettare che parli un altro."),
            MadnessCard("m2_5", 2, "Mimo Silenzioso", "Non puoi dire i nomi dei materiali: devi mimarli a gesti!"),
            MadnessCard("m2_6", 2, "Scherzo o Verità?", "Devi dire una bugia evidente dopo ogni informazione vera."),
            MadnessCard("m2_7", 2, "Solo Terza Persona", "Parla di te stesso solo in terza persona (es. 'Dyer ha un 4')."),
            MadnessCard("m2_8", 2, "Gira su Te Stesso", "Fai un giro completo prima di poter rispondere a qualcuno."),
            MadnessCard("m2_9", 2, "Fobia dei Numeri Pari", "Non puoi pronunciare numeri pari (usa 'circa 3' o 'più di 5')."),
            MadnessCard("m2_10", 2, "Occhi Chiusi", "Tieni gli occhi chiusi per tutta la durata della fase Incontri."),
            MadnessCard("m2_11", 2, "Solo Cose Negative", "Nega tutto: se hai un 5 rosso, di' 'Sicuramente non ho un 5 verde'."),
            MadnessCard("m2_12", 2, "Cantastorie", "Devi cantare tutto ciò che vuoi comunicare."),
            MadnessCard("m2_13", 2, "Risata Incontrollabile", "Ridi istericamente ogni volta che qualcuno nomina le Casse o i Libri."),
            MadnessCard("m2_14", 2, "Di Spalle", "Gira la sedia o voltati di spalle rispetto al tavolo mentre parli."),
            MadnessCard("m2_15", 2, "Solo Nomi di Animali", "Sostituisci i materiali con animali (es. Casse=Pinguini, Picconi=Foche)."),
            MadnessCard("m2_16", 2, "Applauso", "Batti le mani 3 volte prima di poter pronunciare qualsiasi numero."),
            MadnessCard("m2_17", 2, "Sospettoso", "Accusa un compagno di essere un impostore ogni volta che parli."),
            MadnessCard("m2_18", 2, "Lentezza", "Parla al rallentatore estremo."),
            MadnessCard("m2_19", 2, "Solo Colori", "Puoi dire i colori delle carte ma MAI i numeri."),
            MadnessCard("m2_20", 2, "Solo Numeri", "Puoi dire SOLO numeri, mai parole o nomi di materiali.")
        )
        else -> listOf(
            MadnessCard("m3_1", 3, "Sguardo Proibito", "Puoi parlare SOLO a chi NON ti sta guardando."),
            MadnessCard("m3_2", 3, "Senza Parole", "Sei completamente muto: puoi comunicare solo a gesti e versi."),
            MadnessCard("m3_3", 3, "Devozione Totale", "Rispondi sempre 'Sì, mio signore!' e fai ciò che chiede il Leader."),
            MadnessCard("m3_4", 3, "Invertito", "Scambia tutti i valori: se hai 6 di' 2, se hai 2 di' 6!"),
            MadnessCard("m3_5", 3, "Paranoia Totale", "Copri il telefono con entrambe le mani e allontanati di 2 metri dal tavolo."),
            MadnessCard("m3_6", 3, "Lingua degli Antichi", "Inserisci 'Tekeli-li!' ogni due parole che pronunci."),
            MadnessCard("m3_7", 3, "Confusione Totale", "Non puoi parlare finché qualcuno non ti tocca il braccio."),
            MadnessCard("m3_8", 3, "Amnesia", "Guarda le tue carte per 3 secondi all'inizio, poi gira il telefono e parla a memoria."),
            MadnessCard("m3_9", 3, "Ordine Alfabetico", "Puoi parlare solo se la tua frase inizia con la lettera successiva del turno."),
            MadnessCard("m3_10", 3, "Sabotatore Inconsapevole", "Devi convincere tutti che hai carte altissime anche se hai valori bassi."),
            MadnessCard("m3_11", 3, "Contatto Visivo Obbligatorio", "Puoi parlare SOLO fissando negli occhi il Leader senza mai staccare lo sguardo."),
            MadnessCard("m3_12", 3, "Solo Sillabe", "Parla dividendo ogni parola in sillabe staccate con un battito sul tavolo."),
            MadnessCard("m3_13", 3, "Fobia del Silenzio", "Non puoi smettere di parlare finché non viene posata la prima carta sulla slitta."),
            MadnessCard("m3_14", 3, "Traduttore", "Non puoi parlare direttamente: sussurra all'orecchio di un vicino ciò che vuoi dire."),
            MadnessCard("m3_15", 3, "Specchio", "Ripeti esattamente le stesse parole e numeri del giocatore alla tua sinistra."),
            MadnessCard("m3_16", 3, "Gelo Mortale", "Tieni le mani dietro la schiena finché non è il momento di giocare."),
            MadnessCard("m3_17", 3, "Rivelazione Proibita", "Non puoi dare nessuna informazione sulle tue carte, solo consigliare gli altri."),
            MadnessCard("m3_18", 3, "Urlo Primordiale", "Comunica solo urlando versi incomprensibili mentre indichi i compagni."),
            MadnessCard("m3_19", 3, "Giuramento", "Puoi dire solo 'Prometto!' o 'Giuro!' in risposta a qualsiasi domanda."),
            MadnessCard("m3_20", 3, "L'Abisso Chiama", "Fissa un punto vuoto nel soffitto e parla come se stessi ricevendo ordini dallo spazio.")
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
