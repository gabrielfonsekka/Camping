package com.example.game

import androidx.compose.runtime.Immutable

enum class CardCategory(val displayName: String) {
    GEAR("EQUIPO"),
    ATTACK("ATAQUE"),
    DEFENSE("PROTECCIÓN"),
    STEAL("LADRÓN"),
}

enum class GearType(val title: String, val slotLabel: String) {
    CARPA("CARPA", "Carpa"),
    MOCHILA("MOCHILA", "Mochila"),
    BOCADILLOS("BOCADILLOS", "Snacks"),
    FOGATA("FOGATA", "Fogata"),
}

enum class CardKind(
    val title: String,
    val shortTitle: String,
    val category: CardCategory,
    val effect: String,
    val shortEffect: String,
    val gearType: GearType? = null,
    val targetsGear: GearType? = null,
    val protectsGear: GearType? = null,
    val counters: Set<CardKind> = emptySet(),
) {
    // 4 Essential Gear cards (all use user-supplied artwork!)
    CARPA(
        title = "CARPA",
        shortTitle = "Carpa",
        category = CardCategory.GEAR,
        effect = "Equipo esencial. Con 2 Lonas es INMUNE.",
        shortEffect = "Equipo esencial",
        gearType = GearType.CARPA,
    ),
    MOCHILA(
        title = "MOCHILA",
        shortTitle = "Mochila",
        category = CardCategory.GEAR,
        effect = "Equipo esencial. Con 2 Costuras es INMUNE.",
        shortEffect = "Equipo esencial",
        gearType = GearType.MOCHILA,
    ),
    BOCADILLOS(
        title = "BOCADILLOS",
        shortTitle = "Snacks",
        category = CardCategory.GEAR,
        effect = "Equipo esencial. Con 2 Sellados es INMUNE.",
        shortEffect = "Equipo esencial",
        gearType = GearType.BOCADILLOS,
    ),
    FOGATA(
        title = "FOGATA",
        shortTitle = "Fogata",
        category = CardCategory.GEAR,
        effect = "Equipo esencial. Con 2 Más madera es INMUNE.",
        shortEffect = "Equipo esencial",
        gearType = GearType.FOGATA,
    ),

    // 4 Harmful / Attack cards (ONLY usable on the rival! 2 attacks destroy the gear!)
    LLUVIA(
        title = "LLUVIA",
        shortTitle = "Lluvia",
        category = CardCategory.ATTACK,
        effect = "Solo al rival: daña su Carpa. Con 2 Lluvias, ¡se va!",
        shortEffect = "Carpa (2 = se va)",
        targetsGear = GearType.CARPA,
    ),
    ROTURA(
        title = "ROTURA",
        shortTitle = "Rotura",
        category = CardCategory.ATTACK,
        effect = "Solo al rival: daña su Mochila. Con 2 Roturas, ¡se va!",
        shortEffect = "Mochila (2 = se va)",
        targetsGear = GearType.MOCHILA,
    ),
    ANIMAL_SALVAJE(
        title = "OSO HAMBRIENTO",
        shortTitle = "Oso",
        category = CardCategory.ATTACK,
        effect = "Solo al rival: el oso se come sus Snacks. Con 2, ¡se van!",
        shortEffect = "Snacks (2 = se van)",
        targetsGear = GearType.BOCADILLOS,
    ),
    VIENTO(
        title = "VIENTO",
        shortTitle = "Viento",
        category = CardCategory.ATTACK,
        effect = "Solo al rival: apaga su Fogata. Con 2 Vientos, ¡se va!",
        shortEffect = "Fogata (2 = se va)",
        targetsGear = GearType.FOGATA,
    ),

    // 5 Protection cards (2 stacked on a gear = INMUNE! Also repair 1 attack!)
    LONA(
        title = "LONA",
        shortTitle = "Lona",
        category = CardCategory.DEFENSE,
        effect = "Sobre Carpa: repara Lluvia. Con 2 Lonas = ¡INMUNE!",
        shortEffect = "Carpa (2 = inmune)",
        protectsGear = GearType.CARPA,
        counters = setOf(LLUVIA),
    ),
    COSTURA(
        title = "COSTURA",
        shortTitle = "Costura",
        category = CardCategory.DEFENSE,
        effect = "Sobre Mochila: repara Rotura. Con 2 Costuras = ¡INMUNE!",
        shortEffect = "Mochila (2 = inmune)",
        protectsGear = GearType.MOCHILA,
        counters = setOf(ROTURA),
    ),
    MAS_MADERA(
        title = "MÁS MADERA",
        shortTitle = "Más madera",
        category = CardCategory.DEFENSE,
        effect = "Sobre Fogata: frena Viento. Con 2 = ¡INMUNE!",
        shortEffect = "Fogata (2 = inmune)",
        protectsGear = GearType.FOGATA,
        counters = setOf(VIENTO),
    ),
    SELLADO(
        title = "SELLADO",
        shortTitle = "Sellado",
        category = CardCategory.DEFENSE,
        effect = "Sobre Snacks: frena Animal. Con 2 Sellados = ¡INMUNE!",
        shortEffect = "Snacks (2 = inmune)",
        protectsGear = GearType.BOCADILLOS,
        counters = setOf(ANIMAL_SALVAJE),
    ),
    REPELER(
        title = "REPELER",
        shortTitle = "Repeler",
        category = CardCategory.DEFENSE,
        effect = "Comodín: protege o repara cualquier equipo.",
        shortEffect = "Cualquier equipo",
        protectsGear = null,
        counters = setOf(LLUVIA, ROTURA, ANIMAL_SALVAJE, VIENTO),
    ),

    // Special thief card: steals ANY rival gear WITH its full stack (immunity, protections, or traps!)
    MAPACHE(
        title = "MAPACHE",
        shortTitle = "Mapache",
        category = CardCategory.STEAL,
        effect = "Pequeño ladrón: roba una carta rival con TODO (inmunidad, protección o trampa). Si ya la tienes, descartas la tuya.",
        shortEffect = "Roba con todo",
    );

    fun canProtect(targetGear: GearType): Boolean =
        category == CardCategory.DEFENSE && (protectsGear == null || protectsGear == targetGear)
}

@Immutable
data class CampingCard(
    val id: Int,
    val kind: CardKind,
)

@Immutable
data class PlayerBoard(
    val id: Int,
    val name: String,
    val isBot: Boolean,
    val gear: Map<GearType, CampingCard> = emptyMap(),
    val protections: Map<GearType, List<CampingCard>> = emptyMap(),
    val attacks: Map<GearType, List<CampingCard>> = emptyMap(),
    val hand: List<CampingCard> = emptyList(),
    val skipNextTurn: Boolean = false,
) {
    val gearCount: Int get() = gear.size
    val healthyGearCount: Int get() = GearType.entries.count { it in gear && attacksFor(it).isEmpty() }
    val hasWon: Boolean get() = GearType.entries.all { it in gear && attacksFor(it).isEmpty() }

    fun hasGear(type: GearType): Boolean = type in gear
    fun protectionsFor(type: GearType): List<CampingCard> = protections[type].orEmpty()
    fun attacksFor(type: GearType): List<CampingCard> = attacks[type].orEmpty()
    fun isImmune(type: GearType): Boolean =
        hasGear(type) && protectionsFor(type).size >= CampingDeck.IMMUNE_PROTECTION_COUNT
    fun isDamaged(type: GearType): Boolean =
        hasGear(type) && attacksFor(type).isNotEmpty()

    val totalProtections: Int get() = protections.values.sumOf { it.size }
    val totalAttacks: Int get() = attacks.values.sumOf { it.size }
}

enum class GameMode(val label: String) {
    VS_BOT("Vs Bot Oso"),
    PASS_AND_PLAY("2 Jugadores"),
    LOCAL_LAN("Zona local"),
}

enum class GamePhase {
    START_MENU,
    LAN_LOBBY,
    PLAYER_TURN,
    BOT_THINKING,
    HANDOFF_CURTAIN,
    VICTORY,
}

enum class LogTone {
    NEUTRAL,
    GEAR,
    ATTACK,
    DEFENSE,
    SYSTEM,
    VICTORY,
}

@Immutable
data class GameLogEntry(
    val id: Int,
    val turnNumber: Int,
    val message: String,
    val tone: LogTone,
)

@Immutable
data class FeedbackBanner(
    val id: Int,
    val text: String,
    val tone: LogTone,
)

enum class CardMotionKind {
    DISCARD_FROM_HAND,
    DISCARD_FROM_GEAR,
    PLAY_TO_GEAR,
    DRAW_FROM_DECK,
}

@Immutable
data class CardMotionEvent(
    val id: Int,
    val card: CampingCard,
    val actorIndex: Int,
    val kind: CardMotionKind,
    val gearType: GearType? = null,
    val targetIsRivalOfActor: Boolean = false,
)

@Immutable
data class CampingUiState(
    val mode: GameMode = GameMode.VS_BOT,
    val phase: GamePhase = GamePhase.START_MENU,
    val players: List<PlayerBoard> = emptyList(),
    val activePlayerIndex: Int = 0,
    val localPlayerIndex: Int = 0,
    val deck: List<CampingCard> = emptyList(),
    val discardPile: List<CampingCard> = emptyList(),
    val selectedCardId: Int? = null,
    val discardSelectionIds: Set<Int> = emptySet(),
    val turnNumber: Int = 1,
    val log: List<GameLogEntry> = emptyList(),
    val winnerIndex: Int? = null,
    val lastBanner: FeedbackBanner? = null,
    val showRulesSheet: Boolean = false,
    val showLogSheet: Boolean = false,
    val showRestartConfirm: Boolean = false,
    val scoreP1: Int = 0,
    val scoreP2: Int = 0,
    val deckReshuffledTick: Int = 0,
    val quickTapPlay: Boolean = false,
    val discardedThisTurn: Int = 0,
    val recentMotions: List<CardMotionEvent> = emptyList(),
    val nextMotionId: Int = 1,
) {
    val topPlayerIndex: Int
        get() = when (mode) {
            GameMode.PASS_AND_PLAY -> 1 - activePlayerIndex
            GameMode.LOCAL_LAN -> 1 - localPlayerIndex
            GameMode.VS_BOT -> 1
        }

    val bottomPlayerIndex: Int
        get() = when (mode) {
            GameMode.PASS_AND_PLAY -> activePlayerIndex
            GameMode.LOCAL_LAN -> localPlayerIndex
            GameMode.VS_BOT -> 0
        }

    val topPlayer: PlayerBoard? get() = players.getOrNull(topPlayerIndex)
    val bottomPlayer: PlayerBoard? get() = players.getOrNull(bottomPlayerIndex)
    val activePlayer: PlayerBoard? get() = players.getOrNull(activePlayerIndex)
    val selectedCard: CampingCard?
        get() = bottomPlayer?.hand?.firstOrNull { it.id == selectedCardId }
    val topDiscard: CampingCard? get() = discardPile.lastOrNull()
    val winner: PlayerBoard? get() = winnerIndex?.let { players.getOrNull(it) }
}
