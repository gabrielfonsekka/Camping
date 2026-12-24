package com.example.game

import kotlin.random.Random

/**
 * Pure game rules engine for Camping with Virus-inspired -2 .. 0 .. +2 gear stacking:
 * - Deal 4 cards initially; max hand size: 4 cards per player
 * - You may discard ANY number of cards during your turn and refill up to 4 when ending your turn
 * - 2 Protections on a gear = INMUNE (attacks bounce off with zero effect!)
 * - 1 Protection already on the table + 1 Attack = Cancel each other (both discarded -> 0)
 * - 0 + 1 Attack = Gear becomes damaged (-1, attack stays stacked on rival's gear!)
 * - NO instant reactive cancellation from hand: traps must be cleared on a later turn
 * - -1 Attack + 1 Protection (on your turn) = Repairs gear (both discarded -> 0)
 * - -1 Attack + 2nd Attack = DESTROYED (gear + both attacks discarded!)
 * - MAPACHE (Pequeño ladrón): steals ANY rival gear WITH its entire stack (immunity, protections, or traps).
 *   If the thief already owns that gear, the thief's own stack is discarded and replaced by the stolen stack!
 * - Attacks and Mapache can ONLY be played on the rival's gear!
 */
object CampingGameEngine {

    fun createNewMatch(
        mode: GameMode,
        scoreP1: Int = 0,
        scoreP2: Int = 0,
        p1Name: String = "Campista 1",
        p2Name: String? = null,
        quickTapPlay: Boolean = false,
        random: Random = Random.Default,
    ): CampingUiState {
        val fullDeck = CampingDeck.createShuffledDeck(random).toMutableList()
        val p1Hand = mutableListOf<CampingCard>()
        val p2Hand = mutableListOf<CampingCard>()
        repeat(CampingDeck.INITIAL_HAND_SIZE) {
            p1Hand.add(fullDeck.removeAt(0))
            p2Hand.add(fullDeck.removeAt(0))
        }
        val resolvedP2Name = p2Name ?: when (mode) {
            GameMode.VS_BOT -> "Bot Oso"
            GameMode.PASS_AND_PLAY -> "Campista 2"
            GameMode.LOCAL_LAN -> "Rival local"
        }
        val players = listOf(
            PlayerBoard(id = 0, name = p1Name, isBot = false, hand = p1Hand),
            PlayerBoard(
                id = 1,
                name = resolvedP2Name,
                isBot = mode == GameMode.VS_BOT,
                hand = p2Hand,
            ),
        )
        return CampingUiState(
            mode = mode,
            phase = GamePhase.PLAYER_TURN,
            players = players,
            activePlayerIndex = 0,
            localPlayerIndex = 0,
            deck = fullDeck,
            discardPile = emptyList(),
            turnNumber = 1,
            log = listOf(
                GameLogEntry(
                    id = 1,
                    turnNumber = 1,
                    message = "¡Mesa lista! Máx. 4 cartas · 2 protecciones = INMUNE · Las trampas se quitan en otro turno.",
                    tone = LogTone.SYSTEM,
                )
            ),
            lastBanner = FeedbackBanner(1, "Turno de $p1Name", LogTone.SYSTEM),
            scoreP1 = scoreP1,
            scoreP2 = scoreP2,
            quickTapPlay = quickTapPlay,
        )
    }

    fun drawOne(
        state: CampingUiState,
        playerIndex: Int,
        random: Random = Random.Default,
        logDraw: Boolean = false,
    ): CampingUiState {
        val player = state.players.getOrNull(playerIndex) ?: return state
        if (player.hand.size >= CampingDeck.MAX_HAND_SIZE) return state

        var deck = state.deck
        var discard = state.discardPile
        var reshuffled = false
        if (deck.isEmpty()) {
            if (discard.isEmpty()) return state
            val keepTop = if (discard.size > 1) listOf(discard.last()) else emptyList()
            val toShuffle = if (discard.size > 1) discard.dropLast(1) else discard
            deck = toShuffle.shuffled(random)
            discard = keepTop
            reshuffled = true
        }
        val drawn = deck.first()
        val remainingDeck = deck.drop(1)
        val updatedPlayers = state.players.toMutableList()
        updatedPlayers[playerIndex] = player.copy(hand = player.hand + drawn)

        var nextState = state.copy(
            players = updatedPlayers,
            deck = remainingDeck,
            discardPile = discard,
            deckReshuffledTick = if (reshuffled) state.deckReshuffledTick + 1 else state.deckReshuffledTick,
        ).appendMotion(
            card = drawn,
            actorIndex = playerIndex,
            kind = CardMotionKind.DRAW_FROM_DECK,
        )
        if (reshuffled) {
            nextState = nextState.appendLog("El descarte se barajó en el mazo.", LogTone.SYSTEM)
        }
        if (logDraw && !player.isBot) {
            nextState = nextState.withBanner(
                if (nextState.mode == GameMode.PASS_AND_PLAY) {
                    "${player.name} robó una carta"
                } else {
                    "Robaste: ${drawn.kind.shortTitle}"
                },
                LogTone.NEUTRAL,
            )
        }
        return nextState
    }

    fun canPlayGearOnSelf(player: PlayerBoard, card: CampingCard): Boolean {
        val gearType = card.kind.gearType ?: return false
        return !player.hasGear(gearType)
    }

    /**
     * Valid gear slots on [player] where protection [card] can be played:
     * - Either to repair a damaged gear (attacks > 0), OR
     * - To shield/immunize a placed gear with fewer than 2 protections.
     */
    fun validProtectionTargets(player: PlayerBoard, card: CampingCard): List<GearType> {
        if (card.kind.category != CardCategory.DEFENSE) return emptyList()
        val specific = card.kind.protectsGear
        val candidates = if (specific != null) listOf(specific) else GearType.entries
        return candidates.filter { gt ->
            player.hasGear(gt) &&
                !player.isImmune(gt) &&
                (player.isDamaged(gt) || player.protectionsFor(gt).size < CampingDeck.IMMUNE_PROTECTION_COUNT)
        }
    }

    /**
     * Harmful cards can ONLY target the rival's matching placed gear when it is NOT immune!
     */
    fun canAttackRival(rival: PlayerBoard, card: CampingCard): Boolean {
        if (card.kind.category != CardCategory.ATTACK) return false
        val targetGear = card.kind.targetsGear ?: return false
        return rival.hasGear(targetGear) && !rival.isImmune(targetGear)
    }

    /**
     * Mapache (Pequeño ladrón) can target ANY gear placed on the rival's table,
     * ignoring immunity, protections, and negative trap effects!
     */
    fun validStealTargets(rival: PlayerBoard, card: CampingCard): List<GearType> {
        if (card.kind.category != CardCategory.STEAL) return emptyList()
        return GearType.entries.filter { rival.hasGear(it) }
    }

    fun chooseBestStealTarget(actor: PlayerBoard, rival: PlayerBoard): GearType? {
        val placed = GearType.entries.filter { rival.hasGear(it) }
        if (placed.isEmpty()) return null
        val missing = placed.filter { !actor.hasGear(it) }
        val pool = missing.ifEmpty { placed }
        // Prioritize immune gear first, then protected, then clean, then damaged
        // When swapping duplicates, favor upgrading a weaker own stack with a stronger rival stack.
        return pool.maxByOrNull { gt ->
            val rivalScore = when {
                rival.isImmune(gt) -> 40
                rival.protectionsFor(gt).isNotEmpty() -> 30
                !rival.isDamaged(gt) -> 20
                else -> 10
            }
            val upgradeBonus = if (actor.hasGear(gt)) {
                val actorScore = when {
                    actor.isImmune(gt) -> 40
                    actor.protectionsFor(gt).isNotEmpty() -> 30
                    !actor.isDamaged(gt) -> 20
                    else -> 10
                }
                (rivalScore - actorScore) / 2
            } else 0
            rivalScore + upgradeBonus
        }
    }

    fun attackTargetGear(attackKind: CardKind, defender: PlayerBoard): GearType? {
        val gt = attackKind.targetsGear ?: return null
        return if (defender.hasGear(gt)) gt else null
    }

    fun playCard(
        state: CampingUiState,
        actorIndex: Int,
        cardId: Int,
        targetGear: GearType? = null,
        random: Random = Random.Default,
    ): CampingUiState {
        val actor = state.players.getOrNull(actorIndex) ?: return state
        val card = actor.hand.firstOrNull { it.id == cardId } ?: return state
        val opponentIndex = 1 - actorIndex
        val opponent = state.players[opponentIndex]

        return when (card.kind.category) {
            CardCategory.GEAR -> {
                val gearType = card.kind.gearType ?: return state
                if (actor.hasGear(gearType)) {
                    return state.withBanner(
                        "Ya tienes ${gearType.slotLabel} en tu mesa.",
                        LogTone.NEUTRAL,
                    )
                }
                val updatedActor = actor.copy(
                    hand = actor.hand.filterNot { it.id == card.id },
                    gear = actor.gear + (gearType to card),
                )
                val updatedPlayers = state.players.toMutableList()
                updatedPlayers[actorIndex] = updatedActor
                val nextState = state.copy(
                    players = updatedPlayers,
                    selectedCardId = null,
                ).appendMotion(
                    card = card,
                    actorIndex = actorIndex,
                    kind = CardMotionKind.PLAY_TO_GEAR,
                    gearType = gearType,
                ).appendLog(
                    "${actor.name} puso ${gearType.slotLabel} en su mesa.",
                    LogTone.GEAR,
                ).withBanner(
                    "${actor.name}: +${gearType.slotLabel} (${updatedActor.healthyGearCount}/4)",
                    LogTone.GEAR,
                )

                checkVictoryOrAdvance(nextState, actorIndex, random)
            }

            CardCategory.DEFENSE -> {
                val targets = validProtectionTargets(actor, card)
                val chosenGear = when {
                    targetGear != null && targetGear in targets -> targetGear
                    targets.isNotEmpty() -> {
                        // Prioritize repairing damaged gear first, then arming protection toward immunity
                        targets.firstOrNull { actor.isDamaged(it) }
                            ?: targets.maxByOrNull { actor.protectionsFor(it).size }
                            ?: targets.first()
                    }
                    else -> null
                }
                if (chosenGear == null) {
                    val needed = card.kind.protectsGear?.slotLabel ?: "un equipo"
                    val msg = if (card.kind.protectsGear != null && actor.isImmune(card.kind.protectsGear)) {
                        "Tu $needed ya es INMUNE (2 protecciones)."
                    } else {
                        "Coloca primero $needed para usar ${card.kind.shortTitle}."
                    }
                    return state.withBanner(msg, LogTone.NEUTRAL)
                }

                val activeAttacks = actor.attacksFor(chosenGear)
                if (activeAttacks.isNotEmpty()) {
                    // Repair: cancels 1 stacked attack on this gear!
                    val removedAttack = activeAttacks.last()
                    val remainingAttacks = activeAttacks.dropLast(1)
                    val newAttacksMap = if (remainingAttacks.isEmpty()) {
                        actor.attacks - chosenGear
                    } else {
                        actor.attacks + (chosenGear to remainingAttacks)
                    }
                    val updatedActor = actor.copy(
                        hand = actor.hand.filterNot { it.id == card.id },
                        attacks = newAttacksMap,
                    )
                    val updatedPlayers = state.players.toMutableList()
                    updatedPlayers[actorIndex] = updatedActor
                    val nextState = state.copy(
                        players = updatedPlayers,
                        discardPile = state.discardPile + card + removedAttack,
                        selectedCardId = null,
                    ).appendMotion(
                        card = removedAttack,
                        actorIndex = actorIndex,
                        kind = CardMotionKind.DISCARD_FROM_GEAR,
                        gearType = chosenGear,
                    ).appendMotion(
                        card = card,
                        actorIndex = actorIndex,
                        kind = CardMotionKind.DISCARD_FROM_HAND,
                    ).appendLog(
                        "${actor.name} quitó ${removedAttack.kind.shortTitle} de ${chosenGear.slotLabel} con ${card.kind.shortTitle}.",
                        LogTone.DEFENSE,
                    ).withBanner(
                        "¡${chosenGear.slotLabel} reparada con ${card.kind.shortTitle}!",
                        LogTone.DEFENSE,
                    )
                    return checkVictoryOrAdvance(nextState, actorIndex, random)
                }

                // Stack protection card on gear (2 = INMUNE!)
                val existingStack = actor.protectionsFor(chosenGear) + card
                val updatedActor = actor.copy(
                    hand = actor.hand.filterNot { it.id == card.id },
                    protections = actor.protections + (chosenGear to existingStack),
                )
                val updatedPlayers = state.players.toMutableList()
                updatedPlayers[actorIndex] = updatedActor
                val becameImmune = existingStack.size >= CampingDeck.IMMUNE_PROTECTION_COUNT
                val logMsg = if (becameImmune) {
                    "¡${actor.name} protegió ${chosenGear.slotLabel} con ${card.kind.shortTitle}! ¡AHORA ES INMUNE!"
                } else {
                    "${actor.name} puso ${card.kind.shortTitle} sobre ${chosenGear.slotLabel} (1/2)."
                }
                val bannerMsg = if (becameImmune) {
                    "¡${chosenGear.slotLabel} ahora es INMUNE!"
                } else {
                    "${card.kind.shortTitle} sobre ${chosenGear.slotLabel} (1/2)"
                }
                val nextState = state.copy(
                    players = updatedPlayers,
                    selectedCardId = null,
                ).appendMotion(
                    card = card,
                    actorIndex = actorIndex,
                    kind = CardMotionKind.PLAY_TO_GEAR,
                    gearType = chosenGear,
                ).appendLog(logMsg, LogTone.DEFENSE)
                    .withBanner(bannerMsg, LogTone.DEFENSE)
                advanceTurn(nextState, actorIndex, random)
            }

            CardCategory.ATTACK -> {
                val neededGear = card.kind.targetsGear ?: return state
                // Attacks ONLY affect the rival! Never self, never immune gear!
                if (!opponent.hasGear(neededGear)) {
                    return state.withBanner(
                        "${opponent.name} no tiene ${neededGear.slotLabel} en su mesa.",
                        LogTone.NEUTRAL,
                    )
                }
                if (opponent.isImmune(neededGear)) {
                    return state.withBanner(
                        "¡La ${neededGear.slotLabel} de ${opponent.name} es INMUNE (2 protecciones)!",
                        LogTone.DEFENSE,
                    )
                }

                // Remove attack card from actor hand
                val updatedPlayers = state.players.toMutableList()
                updatedPlayers[actorIndex] = actor.copy(
                    hand = actor.hand.filterNot { it.id == card.id }
                )
                var nextState = state.copy(
                    players = updatedPlayers,
                    selectedCardId = null,
                )

                // 1) If rival has 1 protection on that gear -> cancels the protection (returns to 0)
                val opponentProt = opponent.protectionsFor(neededGear)
                if (opponentProt.isNotEmpty()) {
                    val brokenShield = opponentProt.last()
                    val remainingProt = opponentProt.dropLast(1)
                    val newProtMap = if (remainingProt.isEmpty()) {
                        opponent.protections - neededGear
                    } else {
                        opponent.protections + (neededGear to remainingProt)
                    }
                    val afterPlayers = nextState.players.toMutableList()
                    afterPlayers[opponentIndex] = opponent.copy(protections = newProtMap)
                    nextState = nextState.copy(
                        players = afterPlayers,
                        discardPile = nextState.discardPile + card + brokenShield,
                    ).appendMotion(
                        card = brokenShield,
                        actorIndex = opponentIndex,
                        kind = CardMotionKind.DISCARD_FROM_GEAR,
                        gearType = neededGear,
                    ).appendMotion(
                        card = card,
                        actorIndex = actorIndex,
                        kind = CardMotionKind.DISCARD_FROM_HAND,
                    ).appendLog(
                        "${actor.name} lanzó ${card.kind.shortTitle} a ${neededGear.slotLabel}: ¡se quitó ${brokenShield.kind.shortTitle}!",
                        LogTone.DEFENSE,
                    ).withBanner(
                        "¡${brokenShield.kind.shortTitle} frenó ${card.kind.shortTitle}!",
                        LogTone.DEFENSE,
                    )
                    return advanceTurn(nextState, actorIndex, random)
                }

                // 2) Traps land immediately (no instant cancellation from hand — must be cleared on a later turn).
                // Stack attack onto rival's gear (if 2 attacks -> ¡SE VA!)
                nextState = applyAttackToGear(nextState, actorIndex, opponentIndex, card, neededGear)
                advanceTurn(nextState, actorIndex, random)
            }

            CardCategory.STEAL -> {
                val targets = validStealTargets(opponent, card)
                if (targets.isEmpty()) {
                    return state.withBanner(
                        "${opponent.name} no tiene cartas en su mesa para robar.",
                        LogTone.NEUTRAL,
                    )
                }
                val chosenGear = if (targetGear != null && targetGear in targets) {
                    targetGear
                } else {
                    chooseBestStealTarget(actor, opponent) ?: targets.first()
                }
                val stolenGearCard = opponent.gear[chosenGear] ?: return state
                val stolenProt = opponent.protectionsFor(chosenGear)
                val stolenAttacks = opponent.attacksFor(chosenGear)
                val stolenWasImmune = opponent.isImmune(chosenGear)
                val actorAlreadyHas = actor.hasGear(chosenGear)
                val actorOldGear = if (actorAlreadyHas) actor.gear[chosenGear] else null
                val actorOldProt = if (actorAlreadyHas) actor.protectionsFor(chosenGear) else emptyList()
                val actorOldAttacks = if (actorAlreadyHas) actor.attacksFor(chosenGear) else emptyList()

                val updatedPlayers = state.players.toMutableList()
                updatedPlayers[opponentIndex] = opponent.copy(
                    gear = opponent.gear - chosenGear,
                    protections = opponent.protections - chosenGear,
                    attacks = opponent.attacks - chosenGear,
                )

                val handWithoutMapache = actor.hand.filterNot { it.id == card.id }
                val newDiscard = mutableListOf<CampingCard>().apply {
                    addAll(state.discardPile)
                    add(card)
                    if (actorAlreadyHas) {
                        if (actorOldGear != null) add(actorOldGear)
                        addAll(actorOldProt)
                        addAll(actorOldAttacks)
                    }
                }
                // Transfer rival's FULL stack (base gear + ALL protections/immunity + ALL attacks/traps)
                val newActorProt = if (stolenProt.isNotEmpty()) {
                    actor.protections + (chosenGear to stolenProt)
                } else {
                    actor.protections - chosenGear
                }
                val newActorAttacks = if (stolenAttacks.isNotEmpty()) {
                    actor.attacks + (chosenGear to stolenAttacks)
                } else {
                    actor.attacks - chosenGear
                }
                updatedPlayers[actorIndex] = actor.copy(
                    hand = handWithoutMapache,
                    gear = actor.gear + (chosenGear to stolenGearCard),
                    protections = newActorProt,
                    attacks = newActorAttacks,
                )

                val extraSuffix = when {
                    stolenWasImmune && stolenAttacks.isNotEmpty() -> " (con inmunidad y trampa)"
                    stolenWasImmune -> " (con toda su inmunidad)"
                    stolenProt.isNotEmpty() && stolenAttacks.isNotEmpty() -> " (con protección y trampa)"
                    stolenProt.isNotEmpty() -> " (con su protección)"
                    stolenAttacks.isNotEmpty() -> " (con todo y trampa)"
                    else -> ""
                }
                val logMsg = if (actorAlreadyHas) {
                    "¡Mapache de ${actor.name} descartó su ${chosenGear.slotLabel} y se quedó la de ${opponent.name}$extraSuffix!"
                } else {
                    "¡Mapache de ${actor.name} robó ${chosenGear.slotLabel} de ${opponent.name}$extraSuffix!"
                }
                val bannerMsg = if (actorAlreadyHas) {
                    "¡Mapache cambió tu ${chosenGear.slotLabel} por la rival!"
                } else {
                    "¡Mapache robó ${chosenGear.slotLabel}$extraSuffix!"
                }

                var nextState = state.copy(
                    players = updatedPlayers,
                    discardPile = newDiscard,
                    selectedCardId = null,
                    discardSelectionIds = emptySet(),
                ).appendMotion(
                    card = card,
                    actorIndex = actorIndex,
                    kind = CardMotionKind.DISCARD_FROM_HAND,
                )

                if (actorAlreadyHas && actorOldGear != null) {
                    nextState = nextState.appendMotion(
                        card = actorOldGear,
                        actorIndex = actorIndex,
                        kind = CardMotionKind.DISCARD_FROM_GEAR,
                        gearType = chosenGear,
                    )
                }

                nextState = nextState.appendMotion(
                    card = stolenGearCard,
                    actorIndex = opponentIndex,
                    kind = CardMotionKind.PLAY_TO_GEAR,
                    gearType = chosenGear,
                    targetIsRivalOfActor = true,
                ).appendLog(logMsg, LogTone.ATTACK)
                    .withBanner(bannerMsg, LogTone.ATTACK)

                checkVictoryOrAdvance(nextState, actorIndex, random)
            }
        }
    }

    private fun applyAttackToGear(
        state: CampingUiState,
        attackerIndex: Int,
        defenderIndex: Int,
        attackCard: CampingCard,
        targetGear: GearType,
    ): CampingUiState {
        val attacker = state.players[attackerIndex]
        val defender = state.players[defenderIndex]
        val updatedPlayers = state.players.toMutableList()

        val existingAttacks = defender.attacksFor(targetGear) + attackCard
        return if (existingAttacks.size >= CampingDeck.DESTROY_ATTACK_COUNT) {
            // 2 harmful cards = Gear is destroyed and goes to discard!
            val lostGearCard = defender.gear[targetGear]
            val lostProt = defender.protectionsFor(targetGear)
            val newDiscard = state.discardPile +
                existingAttacks +
                lostProt +
                listOfNotNull(lostGearCard)
            updatedPlayers[defenderIndex] = defender.copy(
                gear = defender.gear - targetGear,
                attacks = defender.attacks - targetGear,
                protections = defender.protections - targetGear,
            )
            val msg = if (targetGear == GearType.FOGATA) {
                "¡2 Vientos! ¡Se apagó y se fue la Fogata de ${defender.name}!"
            } else {
                "¡2 ataques! ¡Se fue la ${targetGear.slotLabel} de ${defender.name}!"
            }
            val afterDestroy = state.copy(
                players = updatedPlayers,
                discardPile = newDiscard,
            ).appendMotion(
                card = attackCard,
                actorIndex = attackerIndex,
                kind = CardMotionKind.DISCARD_FROM_HAND,
            )
            val withGearDiscard = if (lostGearCard != null) {
                afterDestroy.appendMotion(
                    card = lostGearCard,
                    actorIndex = defenderIndex,
                    kind = CardMotionKind.DISCARD_FROM_GEAR,
                    gearType = targetGear,
                )
            } else afterDestroy
            withGearDiscard.appendLog(msg, LogTone.ATTACK)
                .withBanner(msg, LogTone.ATTACK)
        } else {
            // 1st harmful card stays stacked visibly on the gear (threatened 1/2!)
            updatedPlayers[defenderIndex] = defender.copy(
                attacks = defender.attacks + (targetGear to existingAttacks)
            )
            val msg = "${attacker.name} puso ${attackCard.kind.shortTitle} sobre ${targetGear.slotLabel} de ${defender.name} (1/2)."
            state.copy(
                players = updatedPlayers,
            ).appendMotion(
                card = attackCard,
                actorIndex = attackerIndex,
                kind = CardMotionKind.PLAY_TO_GEAR,
                gearType = targetGear,
                targetIsRivalOfActor = true,
            ).appendLog(msg, LogTone.ATTACK)
                .withBanner(msg, LogTone.ATTACK)
        }
    }

    private fun checkVictoryOrAdvance(
        state: CampingUiState,
        actorIndex: Int,
        random: Random,
    ): CampingUiState {
        val actor = state.players[actorIndex]
        if (actor.hasWon) {
            return state.copy(
                phase = GamePhase.VICTORY,
                winnerIndex = actorIndex,
                scoreP1 = if (actorIndex == 0) state.scoreP1 + 1 else state.scoreP1,
                scoreP2 = if (actorIndex == 1) state.scoreP2 + 1 else state.scoreP2,
            ).appendLog(
                "¡${actor.name} completó las 4 cartas libres de trampas y ganó!",
                LogTone.VICTORY,
            ).withBanner("¡Victoria de ${actor.name}!", LogTone.VICTORY)
        }
        var updated = state
        if (actor.gearCount == 4 && actor.totalAttacks > 0) {
            val trappedNames = GearType.entries
                .filter { actor.isDamaged(it) }
                .joinToString(", ") { it.slotLabel }
            updated = updated
                .appendLog(
                    "${actor.name} tiene las 4 cartas, pero no gana aún: trampa en $trappedNames.",
                    LogTone.ATTACK,
                )
                .withBanner(
                    "¡Quita la trampa de $trappedNames para ganar!",
                    LogTone.ATTACK,
                )
        }
        return advanceTurn(updated, actorIndex, random)
    }

    fun discardCard(
        state: CampingUiState,
        actorIndex: Int,
        cardId: Int,
        random: Random = Random.Default,
    ): CampingUiState = discardCards(state, actorIndex, listOf(cardId))

    fun discardCards(
        state: CampingUiState,
        actorIndex: Int,
        cardIds: Collection<Int>,
    ): CampingUiState {
        val actor = state.players.getOrNull(actorIndex) ?: return state
        val idSet = cardIds.toSet()
        val toDiscard = actor.hand.filter { it.id in idSet }
        if (toDiscard.isEmpty()) {
            return state.copy(discardSelectionIds = emptySet())
        }
        val remainingHand = actor.hand.filterNot { it.id in idSet }
        val updatedPlayers = state.players.toMutableList()
        updatedPlayers[actorIndex] = actor.copy(hand = remainingHand)
        val newDiscardCount = state.discardedThisTurn + toDiscard.size

        val names = toDiscard.joinToString(", ") { it.kind.shortTitle }
        val bannerText = when {
            actor.isBot && toDiscard.size == 1 -> "${actor.name} descartó $names"
            actor.isBot -> "${actor.name} descartó ${toDiscard.size} cartas"
            remainingHand.isEmpty() -> "Descartaste todas tus cartas. Toca Listo para robar 4."
            toDiscard.size == 1 -> "Descartaste $names ($newDiscardCount). Mantén pulsado para descartar más o toca Listo."
            else -> "Descartaste ${toDiscard.size} cartas ($newDiscardCount). Descarta más o toca Listo."
        }
        val logText = if (toDiscard.size == 1) {
            "${actor.name} descartó $names."
        } else {
            "${actor.name} descartó ${toDiscard.size} cartas ($names)."
        }

        var nextState = state.copy(
            players = updatedPlayers,
            discardPile = state.discardPile + toDiscard,
            selectedCardId = null,
            discardSelectionIds = emptySet(),
            discardedThisTurn = newDiscardCount,
        )
        toDiscard.forEach { discarded ->
            nextState = nextState.appendMotion(
                card = discarded,
                actorIndex = actorIndex,
                kind = CardMotionKind.DISCARD_FROM_HAND,
            )
        }
        return nextState
            .appendLog(logText, LogTone.NEUTRAL)
            .withBanner(bannerText, LogTone.NEUTRAL)
    }

    fun passTurn(
        state: CampingUiState,
        actorIndex: Int,
        random: Random = Random.Default,
    ): CampingUiState {
        val actor = state.players.getOrNull(actorIndex) ?: return state
        val logText = if (state.discardedThisTurn > 0) {
            "${actor.name} terminó su descarte (${state.discardedThisTurn}) y repone cartas."
        } else {
            "${actor.name} pasó su turno."
        }
        val bannerText = if (state.discardedThisTurn > 0) {
            "${actor.name} repone su mano"
        } else {
            "${actor.name} pasó turno"
        }
        val nextState = state.copy(
            selectedCardId = null,
            discardSelectionIds = emptySet(),
        )
            .appendLog(logText, LogTone.NEUTRAL)
            .withBanner(bannerText, LogTone.NEUTRAL)
        return advanceTurn(nextState, actorIndex, random)
    }

    private fun advanceTurn(
        state: CampingUiState,
        justPlayedIndex: Int,
        random: Random,
    ): CampingUiState {
        if (state.phase == GamePhase.VICTORY) return state

        var current = state

        // Refill the player who just finished back up to MAX_HAND_SIZE (4 cards)!
        while ((current.players.getOrNull(justPlayedIndex)?.hand?.size ?: 4) < CampingDeck.MAX_HAND_SIZE) {
            val before = current.players[justPlayedIndex].hand.size
            current = drawOne(current, justPlayedIndex, random, logDraw = false)
            if (current.players[justPlayedIndex].hand.size == before) break
        }

        var nextIndex = 1 - justPlayedIndex
        var nextTurnNumber = current.turnNumber + 1

        val nextPlayer = current.players[nextIndex]
        if (nextPlayer.skipNextTurn) {
            val updatedPlayers = current.players.toMutableList()
            updatedPlayers[nextIndex] = nextPlayer.copy(skipNextTurn = false)
            current = current.copy(players = updatedPlayers)
                .appendLog("${nextPlayer.name} perdió este turno.", LogTone.ATTACK)
                .withBanner("${nextPlayer.name} pierde el turno", LogTone.ATTACK)
            nextIndex = justPlayedIndex
            nextTurnNumber += 1
        }

        // Also ensure the upcoming player starts with up to MAX_HAND_SIZE (4 cards)
        while ((current.players.getOrNull(nextIndex)?.hand?.size ?: 4) < CampingDeck.MAX_HAND_SIZE) {
            val before = current.players[nextIndex].hand.size
            current = drawOne(current, nextIndex, random, logDraw = false)
            if (current.players[nextIndex].hand.size == before) break
        }

        val upcoming = current.players[nextIndex]
        val nextPhase = when {
            upcoming.isBot -> GamePhase.BOT_THINKING
            current.mode == GameMode.PASS_AND_PLAY && nextIndex != justPlayedIndex -> GamePhase.HANDOFF_CURTAIN
            else -> GamePhase.PLAYER_TURN
        }

        return current.copy(
            activePlayerIndex = nextIndex,
            turnNumber = nextTurnNumber,
            phase = nextPhase,
            selectedCardId = null,
            discardSelectionIds = emptySet(),
            discardedThisTurn = 0,
        )
    }

    fun chooseBotMove(state: CampingUiState, botIndex: Int): BotMove {
        val bot = state.players.getOrNull(botIndex) ?: return BotMove.Pass
        val rival = state.players[1 - botIndex]
        if (bot.hand.isEmpty()) return BotMove.Pass

        // If bot already discarded this turn, discard remaining duplicate/unplayable cards then finish
        if (state.discardedThisTurn > 0) {
            val extraUnusable = bot.hand.firstOrNull { card ->
                when (card.kind.category) {
                    CardCategory.GEAR -> bot.hasGear(card.kind.gearType!!)
                    CardCategory.ATTACK -> !canAttackRival(rival, card)
                    CardCategory.DEFENSE -> validProtectionTargets(bot, card).isEmpty()
                    CardCategory.STEAL -> validStealTargets(rival, card).isEmpty()
                }
            }
            return if (extraUnusable != null) BotMove.Discard(extraUnusable.id) else BotMove.Pass
        }

        // 0) Steal a winning / immune / stronger rival gear with Mapache!
        val mapache = bot.hand.firstOrNull { it.kind.category == CardCategory.STEAL && validStealTargets(rival, it).isNotEmpty() }
        if (mapache != null) {
            val best = chooseBestStealTarget(bot, rival)
            val isUpgrade = best != null && (
                (rival.isImmune(best) && !bot.isImmune(best)) ||
                    (rival.protectionsFor(best).size > bot.protectionsFor(best).size && !rival.isDamaged(best))
                )
            if (best != null && (!bot.hasGear(best) || isUpgrade || (rival.gearCount >= 3 && !rival.isDamaged(best)))) {
                return BotMove.Play(mapache.id, best)
            }
        }

        // 1) Repair a damaged gear first (especially if holding 4/4 or 3/4!)
        val repairCard = bot.hand.firstOrNull { card ->
            validProtectionTargets(bot, card).any { bot.isDamaged(it) }
        }
        if (repairCard != null) {
            val damagedTarget = validProtectionTargets(bot, repairCard).first { bot.isDamaged(it) }
            return BotMove.Play(repairCard.id, damagedTarget)
        }

        // 2) Equip missing essential gear
        val missingGear = bot.hand.firstOrNull { card ->
            val gt = card.kind.gearType
            gt != null && !bot.hasGear(gt)
        }
        if (missingGear != null) {
            return BotMove.Play(missingGear.id)
        }

        // 3) Finish off rival's already-damaged gear with a 2nd attack!
        val finisherAttack = bot.hand.firstOrNull { card ->
            val target = card.kind.targetsGear ?: return@firstOrNull false
            canAttackRival(rival, card) && rival.isDamaged(target)
        }
        if (finisherAttack != null) {
            return BotMove.Play(finisherAttack.id)
        }

        // 4) Immunize a gear that already has 1 protection (2 = INMUNE!)
        val immunizer = bot.hand.firstOrNull { card ->
            validProtectionTargets(bot, card).any { bot.protectionsFor(it).size == 1 }
        }
        if (immunizer != null) {
            val target = validProtectionTargets(bot, immunizer).first { bot.protectionsFor(it).size == 1 }
            return BotMove.Play(immunizer.id, target)
        }

        // 5) Attack rival's non-immune gear
        val attackCard = bot.hand.firstOrNull { canAttackRival(rival, it) }
        if (attackCard != null) {
            return BotMove.Play(attackCard.id)
        }

        // 6) Place 1st protection card on own gear
        val protectCard = bot.hand.firstOrNull { validProtectionTargets(bot, it).isNotEmpty() }
        if (protectCard != null) {
            val target = validProtectionTargets(bot, protectCard).first()
            return BotMove.Play(protectCard.id, target)
        }

        // 7) Discard duplicate gear or unplayable card (can discard multiple before finishing!)
        val duplicate = bot.hand.firstOrNull { card ->
            val gt = card.kind.gearType
            gt != null && bot.hasGear(gt)
        }
        if (duplicate != null) return BotMove.Discard(duplicate.id)

        val unplayable = bot.hand.firstOrNull { card ->
            when (card.kind.category) {
                CardCategory.ATTACK -> !canAttackRival(rival, card)
                CardCategory.DEFENSE -> validProtectionTargets(bot, card).isEmpty()
                CardCategory.STEAL -> validStealTargets(rival, card).isEmpty()
                CardCategory.GEAR -> false
            }
        }
        if (unplayable != null) return BotMove.Discard(unplayable.id)

        return if (bot.hand.size >= CampingDeck.MAX_HAND_SIZE) {
            BotMove.Discard(bot.hand.first().id)
        } else {
            BotMove.Pass
        }
    }

    sealed interface BotMove {
        data class Play(val cardId: Int, val targetGear: GearType? = null) : BotMove
        data class Discard(val cardId: Int) : BotMove
        data object Pass : BotMove
    }

    private fun CampingUiState.appendMotion(
        card: CampingCard,
        actorIndex: Int,
        kind: CardMotionKind,
        gearType: GearType? = null,
        targetIsRivalOfActor: Boolean = false,
    ): CampingUiState {
        val motion = CardMotionEvent(
            id = nextMotionId,
            card = card,
            actorIndex = actorIndex,
            kind = kind,
            gearType = gearType,
            targetIsRivalOfActor = targetIsRivalOfActor,
        )
        return copy(
            recentMotions = (recentMotions + motion).takeLast(10),
            nextMotionId = nextMotionId + 1,
        )
    }

    private fun CampingUiState.appendLog(message: String, tone: LogTone): CampingUiState {
        val nextId = (log.lastOrNull()?.id ?: 0) + 1
        val entry = GameLogEntry(id = nextId, turnNumber = turnNumber, message = message, tone = tone)
        return copy(log = (log + entry).takeLast(30))
    }

    private fun CampingUiState.withBanner(text: String, tone: LogTone): CampingUiState {
        val nextId = (lastBanner?.id ?: 0) + 1
        return copy(lastBanner = FeedbackBanner(nextId, text, tone))
    }
}
