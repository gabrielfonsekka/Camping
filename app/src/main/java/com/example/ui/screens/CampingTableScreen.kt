package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HolidayVillage
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.game.CampingCard
import com.example.game.CampingDeck
import com.example.game.CampingGameEngine
import com.example.game.CampingUiState
import com.example.game.CardCategory
import com.example.game.CardMotionEvent
import com.example.game.CardMotionKind
import com.example.game.GameMode
import com.example.game.GamePhase
import com.example.game.GearType
import com.example.game.LogTone
import com.example.game.PlayerBoard
import com.example.ui.components.CampingCardBack
import com.example.ui.components.CampingCardView
import com.example.ui.components.CampingPawFlameLogo
import com.example.ui.components.borderColor
import com.example.ui.theme.AmberEmber
import com.example.ui.theme.AttackBorder
import com.example.ui.theme.BoxSkyBlue
import com.example.ui.theme.CreamCard
import com.example.ui.theme.DefenseBorder
import com.example.ui.theme.GearBocadillosBorder
import com.example.ui.theme.GearCarpaBorder
import com.example.ui.theme.GearFogataBorder
import com.example.ui.theme.GearMochilaBorder
import com.example.ui.theme.GoldBadge
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.WoodInkSoft
import com.example.ui.theme.WoodTrayBg
import com.example.ui.theme.WoodTrayBorder
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class ActiveDragState(
    val card: CampingCard,
    val startRootCenter: Offset,
    val currentDelta: Offset,
) {
    val pointerRoot: Offset get() = startRootCenter + currentDelta
}

private data class FlyingCardAnim(
    val id: Int,
    val event: CardMotionEvent,
    val start: Offset,
    val end: Offset,
    val arcLiftPx: Float,
    val startRotation: Float,
    val endRotation: Float,
    val startScale: Float,
    val endScale: Float,
    val faceDown: Boolean,
    val progress: Animatable<Float, *> = Animatable(0f),
)

@Composable
fun CampingTableScreen(
    state: CampingUiState,
    onCardClick: (Int) -> Unit,
    onCardLongClick: (Int) -> Unit,
    onConfirmMultiDiscard: () -> Unit,
    onClearMultiDiscard: () -> Unit,
    onClearSelection: () -> Unit,
    onPlaySelected: (GearType?) -> Unit,
    onPlayCardDirectly: (Int, GearType?) -> Unit,
    onDiscardCardDirectly: (Int) -> Unit,
    onDiscardSelected: () -> Unit,
    onDrawClick: () -> Unit,
    onPassTurn: () -> Unit,
    onToggleQuickTap: (Boolean) -> Unit,
    onHandoffReady: () -> Unit,
    onOpenRules: () -> Unit,
    onCloseRules: () -> Unit,
    onOpenLog: () -> Unit,
    onCloseLog: () -> Unit,
    onRequestRestart: () -> Unit,
    onConfirmRestart: () -> Unit,
    onDismissRestart: () -> Unit,
    onReturnMenu: () -> Unit,
) {
    BackHandler {
        when {
            state.showRulesSheet -> onCloseRules()
            state.showLogSheet -> onCloseLog()
            state.showRestartConfirm -> onDismissRestart()
            state.discardSelectionIds.isNotEmpty() -> onClearMultiDiscard()
            state.selectedCardId != null -> onClearSelection()
            else -> onReturnMenu()
        }
    }

    val topPlayer = state.topPlayer ?: return
    val bottomPlayer = state.bottomPlayer ?: return
    val isMyTurn = state.phase == GamePhase.PLAYER_TURN && state.activePlayerIndex == state.bottomPlayerIndex
    val selectedCard = state.selectedCard
    val isMultiDiscardMode = isMyTurn && state.discardSelectionIds.isNotEmpty()
    val haptic = LocalHapticFeedback.current

    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var activeDrag by remember { mutableStateOf<ActiveDragState?>(null) }
    val ownSlotBounds = remember { mutableStateMapOf<GearType, Rect>() }
    val rivalSlotBounds = remember { mutableStateMapOf<GearType, Rect>() }
    var rivalZoneBounds by remember { mutableStateOf<Rect?>(null) }
    var discardBounds by remember { mutableStateOf<Rect?>(null) }
    var deckBounds by remember { mutableStateOf<Rect?>(null) }
    var ownZoneBounds by remember { mutableStateOf<Rect?>(null) }
    var ownHandBounds by remember { mutableStateOf<Rect?>(null) }

    val flyingCards = remember { mutableStateListOf<FlyingCardAnim>() }
    val seenMotionIds = remember { mutableSetOf<Int>() }
    val discardPop = remember { Animatable(1f) }
    val animScope = rememberCoroutineScope()

    LaunchedEffect(state.recentMotions) {
        if (state.recentMotions.isEmpty()) {
            seenMotionIds.clear()
            return@LaunchedEffect
        }
        val newMotions = state.recentMotions.filter { seenMotionIds.add(it.id) }
        val batchDiscards = newMotions.filter { it.kind == CardMotionKind.DISCARD_FROM_HAND }
        for (motion in newMotions) {
            val actorIsBottom = motion.actorIndex == state.bottomPlayerIndex
            val handStart = if (actorIsBottom) {
                ownHandBounds?.center ?: Offset(540f, 1950f)
            } else {
                rivalZoneBounds?.topCenter ?: Offset(540f, 240f)
            }
            val discardIndex = batchDiscards.indexOfFirst { it.id == motion.id }
            val discardFanOffsetX = if (discardIndex >= 0 && batchDiscards.size > 1) {
                (discardIndex - (batchDiscards.size - 1) / 2f) * 90f
            } else 0f
            val discardTarget = discardBounds?.center ?: Offset(860f, 820f)
            val deckStart = deckBounds?.center ?: Offset(200f, 820f)
            val isMapacheStealFlight =
                motion.kind == CardMotionKind.PLAY_TO_GEAR &&
                    motion.card.kind.category == CardCategory.GEAR &&
                    motion.targetIsRivalOfActor
            val sourceSlotCenter = motion.gearType?.let { gt ->
                if (actorIsBottom) ownSlotBounds[gt]?.center else rivalSlotBounds[gt]?.center
            }
            val gearSlotCenter = motion.gearType?.let { gt ->
                val targetOnRival = if (motion.kind == CardMotionKind.PLAY_TO_GEAR) {
                    if (motion.targetIsRivalOfActor) actorIsBottom else !actorIsBottom
                } else {
                    !actorIsBottom
                }
                if (targetOnRival) rivalSlotBounds[gt]?.center else ownSlotBounds[gt]?.center
            }

            val spec = when (motion.kind) {
                CardMotionKind.DISCARD_FROM_HAND -> FlyingCardAnim(
                    id = motion.id,
                    event = motion,
                    start = handStart + Offset(discardFanOffsetX, 0f),
                    end = discardTarget,
                    arcLiftPx = if (actorIsBottom) 150f + (discardIndex.coerceAtLeast(0) * 18f) else 90f,
                    startRotation = if (actorIsBottom) -8f + discardIndex * 4f else 8f,
                    endRotation = 18f,
                    startScale = 1.0f,
                    endScale = 0.72f,
                    faceDown = false,
                )
                CardMotionKind.DISCARD_FROM_GEAR -> FlyingCardAnim(
                    id = motion.id,
                    event = motion,
                    start = gearSlotCenter ?: handStart,
                    end = discardTarget,
                    arcLiftPx = 120f,
                    startRotation = 4f,
                    endRotation = -22f,
                    startScale = 0.9f,
                    endScale = 0.7f,
                    faceDown = false,
                )
                CardMotionKind.PLAY_TO_GEAR -> FlyingCardAnim(
                    id = motion.id,
                    event = motion,
                    start = if (isMapacheStealFlight) (sourceSlotCenter ?: handStart) else handStart,
                    end = gearSlotCenter ?: handStart,
                    arcLiftPx = if (isMapacheStealFlight) 125f else 85f,
                    startRotation = if (actorIsBottom) -6f else 6f,
                    endRotation = 0f,
                    startScale = if (isMapacheStealFlight) 0.92f else 0.95f,
                    endScale = 0.85f,
                    faceDown = false,
                )
                CardMotionKind.DRAW_FROM_DECK -> FlyingCardAnim(
                    id = motion.id,
                    event = motion,
                    start = deckStart,
                    end = handStart,
                    arcLiftPx = 65f,
                    startRotation = -6f,
                    endRotation = 0f,
                    startScale = 0.72f,
                    endScale = 0.92f,
                    faceDown = true,
                )
            }
            flyingCards.add(spec)
            animScope.launch {
                val duration = when (motion.kind) {
                    CardMotionKind.DISCARD_FROM_HAND,
                    CardMotionKind.DISCARD_FROM_GEAR -> 520 + (discardIndex.coerceAtLeast(0) * 60)
                    CardMotionKind.PLAY_TO_GEAR -> if (isMapacheStealFlight) 490 else 380
                    CardMotionKind.DRAW_FROM_DECK -> 360
                }
                spec.progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing),
                )
                if (motion.kind == CardMotionKind.DISCARD_FROM_HAND || motion.kind == CardMotionKind.DISCARD_FROM_GEAR) {
                    animScope.launch {
                        discardPop.snapTo(1.20f)
                        discardPop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 420f))
                    }
                }
                flyingCards.removeAll { it.id == spec.id }
            }
        }
    }

    val activeIntentCard = activeDrag?.card ?: selectedCard

    // Own camp highlights ONLY for gear/protection cards (NEVER attacks or Mapache!)
    val validOwnSlotHighlights: Set<GearType> = remember(activeIntentCard, bottomPlayer, isMyTurn) {
        if (!isMyTurn || activeIntentCard == null) emptySet()
        else when (activeIntentCard.kind.category) {
            CardCategory.GEAR -> {
                val gt = activeIntentCard.kind.gearType
                if (gt != null && !bottomPlayer.hasGear(gt)) setOf(gt) else emptySet()
            }
            CardCategory.DEFENSE -> CampingGameEngine.validProtectionTargets(bottomPlayer, activeIntentCard).toSet()
            CardCategory.ATTACK,
            CardCategory.STEAL -> emptySet()
        }
    }

    // Rival camp highlights for attack cards (matching non-immune gear) OR Mapache (ANY rival gear!)
    val validRivalTargets: Set<GearType> = remember(activeIntentCard, topPlayer, isMyTurn) {
        if (!isMyTurn || activeIntentCard == null) emptySet()
        else when (activeIntentCard.kind.category) {
            CardCategory.ATTACK -> {
                if (CampingGameEngine.canAttackRival(topPlayer, activeIntentCard)) {
                    setOfNotNull(activeIntentCard.kind.targetsGear)
                } else emptySet()
            }
            CardCategory.STEAL -> CampingGameEngine.validStealTargets(topPlayer, activeIntentCard).toSet()
            else -> emptySet()
        }
    }
    val rivalTargetIsImmune = remember(activeIntentCard, topPlayer, isMyTurn) {
        val gt = activeIntentCard?.kind?.targetsGear
        isMyTurn && activeIntentCard?.kind?.category == CardCategory.ATTACK && gt != null && topPlayer.isImmune(gt)
    }

    // Strict rule: harmful cards & Mapache can ONLY be dragged to the rival player!
    val isDraggingAttack = activeDrag?.card?.kind?.category == CardCategory.ATTACK ||
        activeDrag?.card?.kind?.category == CardCategory.STEAL
    val highlightDiscard = isMyTurn && activeDrag != null && !isDraggingAttack

    val density = LocalDensity.current

    fun handleDrop(drag: ActiveDragState) {
        if (!isMyTurn) return
        val dropPoint = drag.pointerRoot
        val card = drag.card

        when (card.kind.category) {
            CardCategory.ATTACK -> {
                // STRICT: harmful cards ONLY affect the other player!
                val gt = card.kind.targetsGear ?: return
                val rivalSlotRect = rivalSlotBounds[gt]
                val droppedOnRivalSlot = rivalSlotRect?.inflate(34f)?.contains(dropPoint) == true
                val droppedOnRivalZone = rivalZoneBounds?.inflate(26f)?.contains(dropPoint) == true
                if (droppedOnRivalSlot || droppedOnRivalZone) {
                    onPlayCardDirectly(card.id, gt)
                }
            }

            CardCategory.STEAL -> {
                // Mapache steals ANY complete rival card (even IMMUNE, protected, or trapped!)
                val targets = CampingGameEngine.validStealTargets(topPlayer, card)
                val hitSlot = targets.firstOrNull { gt ->
                    rivalSlotBounds[gt]?.inflate(34f)?.contains(dropPoint) == true
                }
                if (hitSlot != null) {
                    onPlayCardDirectly(card.id, hitSlot)
                } else if (targets.isNotEmpty() && rivalZoneBounds?.inflate(26f)?.contains(dropPoint) == true) {
                    onPlayCardDirectly(card.id, CampingGameEngine.chooseBestStealTarget(bottomPlayer, topPlayer))
                }
            }

            CardCategory.GEAR -> {
                if (discardBounds?.inflate(24f)?.contains(dropPoint) == true) {
                    onDiscardCardDirectly(card.id)
                    return
                }
                val gt = card.kind.gearType ?: return
                val slotRect = ownSlotBounds[gt]
                val droppedOnSlot = slotRect?.inflate(24f)?.contains(dropPoint) == true
                val droppedOnOwnZone = ownZoneBounds?.inflate(20f)?.contains(dropPoint) == true
                if ((droppedOnSlot || droppedOnOwnZone) && !bottomPlayer.hasGear(gt)) {
                    onPlayCardDirectly(card.id, gt)
                }
            }

            CardCategory.DEFENSE -> {
                if (discardBounds?.inflate(24f)?.contains(dropPoint) == true) {
                    onDiscardCardDirectly(card.id)
                    return
                }
                val targets = CampingGameEngine.validProtectionTargets(bottomPlayer, card)
                val hitSlot = targets.firstOrNull { gt ->
                    ownSlotBounds[gt]?.inflate(30f)?.contains(dropPoint) == true
                }
                if (hitSlot != null) {
                    onPlayCardDirectly(card.id, hitSlot)
                } else if (targets.size == 1 && ownZoneBounds?.inflate(20f)?.contains(dropPoint) == true) {
                    onPlayCardDirectly(card.id, targets.first())
                }
            }
        }
    }

    CampingBackdrop(
        modifier = Modifier.onGloballyPositioned {
            rootOrigin = it.boundsInRoot().topLeft
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 1. Compact Top Bar with Camping Paw-Flame Logo + Quick-Tap Toggle
            TableTopBar(
                turnNumber = state.turnNumber,
                scoreP1 = state.scoreP1,
                scoreP2 = state.scoreP2,
                logCount = state.log.size,
                quickTapPlay = state.quickTapPlay,
                isLan = state.mode == GameMode.LOCAL_LAN,
                onToggleQuickTap = { onToggleQuickTap(!state.quickTapPlay) },
                onBack = onReturnMenu,
                onRules = onOpenRules,
                onLog = onOpenLog,
                onRestart = onRequestRestart,
            )

            // 2. Rival Camp Zone (ONLY drop target for Attack & Mapache cards!)
            val hoveredRivalSlot = if (validRivalTargets.isNotEmpty() && activeDrag != null) {
                validRivalTargets.firstOrNull { gt ->
                    rivalSlotBounds[gt]?.inflate(34f)?.contains(activeDrag!!.pointerRoot) == true
                } ?: if (validRivalTargets.size == 1 && rivalZoneBounds?.inflate(26f)?.contains(activeDrag!!.pointerRoot) == true) {
                    validRivalTargets.first()
                } else null
            } else null

            val isStealIntent = activeIntentCard?.kind?.category == CardCategory.STEAL
            val rivalBadgeText = when {
                validRivalTargets.isEmpty() -> null
                isStealIntent -> {
                    val sampleTarget = hoveredRivalSlot ?: validRivalTargets.first()
                    if (!bottomPlayer.hasGear(sampleTarget)) "¡ROBAR TODO!" else "¡CAMBIAR!"
                }
                topPlayer.isDamaged(validRivalTargets.first()) -> "¡ELIMINAR!"
                else -> "¡ATACAR!"
            }

            CampZonePanel(
                player = topPlayer,
                isActive = state.activePlayerIndex == state.topPlayerIndex,
                isRival = true,
                highlightedGearTypes = validRivalTargets,
                highlightAsAttackTarget = validRivalTargets.isNotEmpty(),
                isDropHovered = hoveredRivalSlot != null,
                hoveredSlot = hoveredRivalSlot,
                actionBadgeText = rivalBadgeText,
                rivalImmuneWarning = rivalTargetIsImmune,
                onSlotBounds = { gt, rect -> rivalSlotBounds[gt] = rect },
                onZoneBounds = { rivalZoneBounds = it },
                onSlotTap = { gearType ->
                    val cat = selectedCard?.kind?.category
                    if (isMyTurn && (cat == CardCategory.ATTACK || cat == CardCategory.STEAL) && gearType in validRivalTargets) {
                        onPlaySelected(gearType)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // 3. Center Garden Table Strip (Deck, Status Banner, Discard Pile)
            val hoveredDiscard = highlightDiscard && activeDrag?.let {
                discardBounds?.inflate(24f)?.contains(it.pointerRoot) == true
            } == true
            CenterTableStrip(
                state = state,
                isMyTurn = isMyTurn,
                canDraw = isMyTurn && bottomPlayer.hand.size < CampingDeck.MAX_HAND_SIZE,
                highlightDiscard = highlightDiscard,
                discardHovered = hoveredDiscard,
                discardPopScale = discardPop.value,
                onDeckBounds = { deckBounds = it },
                onDiscardBounds = { discardBounds = it },
                onDrawClick = onDrawClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
            )

            // 4. Player Camp Zone (4 visible Gear Slots + Staggered Protection / Damage stacks!)
            val hoveredOwnSlot = activeDrag?.let { drag ->
                validOwnSlotHighlights.firstOrNull { gt ->
                    ownSlotBounds[gt]?.inflate(30f)?.contains(drag.pointerRoot) == true
                }
            }
            val ownBadge = when (activeIntentCard?.kind?.category) {
                CardCategory.DEFENSE -> {
                    val repairMode = validOwnSlotHighlights.any { bottomPlayer.isDamaged(it) }
                    val immunizeMode = validOwnSlotHighlights.any { bottomPlayer.protectionsFor(it).size == 1 }
                    when {
                        repairMode -> "¡REPARAR!"
                        immunizeMode -> "¡INMUNE!"
                        else -> "¡PROTEGER!"
                    }
                }
                else -> "¡PONER!"
            }

            CampZonePanel(
                player = bottomPlayer,
                isActive = state.activePlayerIndex == state.bottomPlayerIndex,
                isRival = false,
                highlightedGearTypes = validOwnSlotHighlights,
                highlightAsAttackTarget = false,
                isDropHovered = false,
                hoveredSlot = hoveredOwnSlot,
                actionBadgeText = ownBadge,
                rivalImmuneWarning = false,
                onSlotBounds = { gt, rect -> ownSlotBounds[gt] = rect },
                onZoneBounds = { ownZoneBounds = it },
                onSlotTap = { gearType ->
                    if (isMyTurn && selectedCard != null && gearType in validOwnSlotHighlights) {
                        onPlaySelected(gearType)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // 5. Contextual Multi-Discard Bar, Single Card Action Bar OR Drag Hint Strip
            AnimatedVisibility(
                visible = isMultiDiscardMode && activeDrag == null,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
            ) {
                MultiDiscardActionBar(
                    selectedCount = state.discardSelectionIds.size,
                    onConfirm = onConfirmMultiDiscard,
                    onCancel = onClearMultiDiscard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                )
            }

            AnimatedVisibility(
                visible = selectedCard != null && isMyTurn && !isMultiDiscardMode && activeDrag == null,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
            ) {
                selectedCard?.let { card ->
                    SelectedCardActionBar(
                        card = card,
                        player = bottomPlayer,
                        rival = topPlayer,
                        onPlay = { onPlaySelected(null) },
                        onDiscard = onDiscardSelected,
                        onClose = onClearSelection,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                    )
                }
            }

            if ((selectedCard == null && !isMultiDiscardMode) || activeDrag != null) {
                MiniPromptStrip(
                    isMyTurn = isMyTurn,
                    isBotThinking = state.phase == GamePhase.BOT_THINKING,
                    isDragging = activeDrag != null,
                    isDraggingAttack = isDraggingAttack,
                    quickTapPlay = state.quickTapPlay,
                    discardedCount = state.discardedThisTurn,
                    handFull = bottomPlayer.hand.size >= CampingDeck.MAX_HAND_SIZE,
                    onPassTurn = onPassTurn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 1.dp),
                )
            }

            // 6. Spacious Draggable & Multi-Discard-Selectable Bottom Hand Row
            PlayerHandRow(
                hand = bottomPlayer.hand,
                player = bottomPlayer,
                selectedCardId = state.selectedCardId,
                discardSelectionIds = state.discardSelectionIds,
                draggingCardId = activeDrag?.card?.id,
                interactive = isMyTurn,
                dragEnabled = isMyTurn && !isMultiDiscardMode,
                onCardClick = onCardClick,
                onCardLongClick = { cardId ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCardLongClick(cardId)
                },
                onDragStart = { card, centerInRoot ->
                    activeDrag = ActiveDragState(card, centerInRoot, Offset.Zero)
                },
                onDragDelta = { delta ->
                    activeDrag = activeDrag?.copy(currentDelta = activeDrag!!.currentDelta + delta)
                },
                onDragEnd = {
                    val finished = activeDrag
                    activeDrag = null
                    if (finished != null) handleDrop(finished)
                },
                onDragCancel = { activeDrag = null },
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { ownHandBounds = it.boundsInRoot() }
                    .padding(top = 12.dp, bottom = 6.dp),
            )
        }

        // Flying card animations (discards, repairs, plays, and draws!)
        flyingCards.forEach { anim ->
            val t = anim.progress.value
            val cardWidth = 78.dp
            val cardHeight = cardWidth / 0.68f
            val cardWidthPx = with(density) { cardWidth.toPx() }
            val cardHeightPx = with(density) { cardHeight.toPx() }
            val x = anim.start.x + (anim.end.x - anim.start.x) * t
            val arc = kotlin.math.sin(t * kotlin.math.PI.toFloat()) * anim.arcLiftPx
            val y = anim.start.y + (anim.end.y - anim.start.y) * t - arc
            val localPos = Offset(x, y) - rootOrigin
            val rot = anim.startRotation + (anim.endRotation - anim.startRotation) * t
            val sc = anim.startScale + (anim.endScale - anim.startScale) * t
            val alphaVal = if (t > 0.85f) ((1f - t) / 0.15f).coerceIn(0f, 1f) else 1f

            val animModifier = Modifier
                .zIndex(60f)
                .offset {
                    IntOffset(
                        (localPos.x - cardWidthPx / 2f).roundToInt(),
                        (localPos.y - cardHeightPx / 2f).roundToInt(),
                    )
                }
                .width(cardWidth)
                .graphicsLayer {
                    rotationZ = rot
                    scaleX = sc
                    scaleY = sc
                    alpha = alphaVal
                }

            if (anim.faceDown) {
                CampingCardBack(modifier = animModifier)
            } else {
                CampingCardView(
                    kind = anim.event.card.kind,
                    compact = true,
                    selected = anim.event.kind == CardMotionKind.DISCARD_FROM_HAND || anim.event.kind == CardMotionKind.DISCARD_FROM_GEAR,
                    modifier = animModifier,
                    testTag = "flying_card_${anim.id}",
                )
            }
        }

        // Floating dragged card rendered above the whole garden table!
        activeDrag?.let { drag ->
            val cardWidth = 92.dp
            val cardHeight = cardWidth / 0.68f
            val cardWidthPx = with(density) { cardWidth.toPx() }
            val cardHeightPx = with(density) { cardHeight.toPx() }
            val localPos = drag.pointerRoot - rootOrigin
            val tilt = (drag.currentDelta.x / 40f).coerceIn(-14f, 14f)

            CampingCardView(
                kind = drag.card.kind,
                selected = true,
                modifier = Modifier
                    .zIndex(50f)
                    .offset {
                        IntOffset(
                            (localPos.x - cardWidthPx / 2f).roundToInt(),
                            (localPos.y - cardHeightPx * 0.62f).roundToInt(),
                        )
                    }
                    .width(cardWidth)
                    .graphicsLayer {
                        rotationZ = tilt
                        scaleX = 1.1f
                        scaleY = 1.1f
                    },
                testTag = "dragging_card_overlay",
            )
        }

        // Modals & Overlays
        if (state.phase == GamePhase.HANDOFF_CURTAIN) {
            HandoffCurtainOverlay(
                nextPlayerName = state.activePlayer?.name ?: "Campista",
                onReady = onHandoffReady,
            )
        }

        val winner = state.winner
        if (state.phase == GamePhase.VICTORY && winner != null) {
            VictoryModal(
                winner = winner,
                state = state,
                onNewMatch = onConfirmRestart,
                onReturnMenu = onReturnMenu,
            )
        }

        if (state.showLogSheet) {
            PlayLogDialog(log = state.log, onDismiss = onCloseLog)
        }

        if (state.showRulesSheet) {
            RulesDialog(onDismiss = onCloseRules)
        }

        if (state.showRestartConfirm) {
            RestartConfirmDialog(
                onConfirm = onConfirmRestart,
                onDismiss = onDismissRestart,
            )
        }
    }
}

@Composable
private fun TableTopBar(
    turnNumber: Int,
    scoreP1: Int,
    scoreP2: Int,
    logCount: Int,
    quickTapPlay: Boolean,
    isLan: Boolean,
    onToggleQuickTap: () -> Unit,
    onBack: () -> Unit,
    onRules: () -> Unit,
    onLog: () -> Unit,
    onRestart: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("table_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver al menú",
                    tint = InkCharcoal,
                )
            }
            Surface(
                color = CreamCard.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, BoxSkyBlue),
                shadowElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    CampingPawFlameLogo(modifier = Modifier.size(18.dp))
                    if (isLan) {
                        Icon(
                            imageVector = Icons.Filled.Wifi,
                            contentDescription = "Conectado en zona local",
                            tint = GearCarpaBorder,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = "T$turnNumber",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = InkCharcoal,
                    )
                    Text(
                        text = "$scoreP1-$scoreP2",
                        style = MaterialTheme.typography.labelMedium,
                        color = WoodInkSoft,
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleQuickTap,
                modifier = Modifier.testTag("table_quick_tap_button"),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(
                            color = if (quickTapPlay) AmberEmber else Color.Transparent,
                            shape = CircleShape,
                        )
                        .border(
                            width = if (quickTapPlay) 1.4.dp else 0.dp,
                            color = if (quickTapPlay) InkCharcoal else Color.Transparent,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = if (quickTapPlay) "Toque rápido activado" else "Activar toque rápido",
                        tint = InkCharcoal,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            IconButton(
                onClick = onRules,
                modifier = Modifier.testTag("table_rules_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Reglas del juego",
                    tint = InkCharcoal,
                )
            }
            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onLog,
                    modifier = Modifier.testTag("table_log_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = "Registro de jugadas",
                        tint = InkCharcoal,
                    )
                }
                if (logCount > 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 6.dp)
                            .size(16.dp)
                            .background(AmberEmber, CircleShape)
                            .border(1.dp, InkCharcoal, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = logCount.coerceAtMost(99).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                color = InkCharcoal,
                            ),
                        )
                    }
                }
            }
            IconButton(
                onClick = onRestart,
                modifier = Modifier.testTag("table_restart_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Reiniciar partida",
                    tint = InkCharcoal,
                )
            }
        }
    }
}

@Composable
private fun CampZonePanel(
    player: PlayerBoard,
    isActive: Boolean,
    isRival: Boolean,
    highlightedGearTypes: Set<GearType>,
    highlightAsAttackTarget: Boolean,
    isDropHovered: Boolean,
    hoveredSlot: GearType?,
    actionBadgeText: String?,
    rivalImmuneWarning: Boolean,
    onSlotBounds: ((GearType, Rect) -> Unit)? = null,
    onZoneBounds: ((Rect) -> Unit)? = null,
    onSlotTap: ((GearType) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        highlightAsAttackTarget && isDropHovered -> AttackBorder.copy(alpha = 0.28f)
        highlightAsAttackTarget -> AttackBorder.copy(alpha = 0.14f)
        isActive -> CreamCard.copy(alpha = 0.54f)
        else -> WoodTrayBg.copy(alpha = 0.34f)
    }
    val borderColor = when {
        highlightAsAttackTarget -> AttackBorder
        isActive -> BoxSkyBlue
        else -> WoodTrayBorder.copy(alpha = 0.72f)
    }

    Surface(
        modifier = modifier.onGloballyPositioned { coords ->
            onZoneBounds?.invoke(coords.boundsInRoot())
        },
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isActive || highlightAsAttackTarget) 2.2.dp else 1.2.dp,
            color = borderColor,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Camp header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (player.isBot) {
                        Icon(
                            imageVector = Icons.Filled.SmartToy,
                            contentDescription = null,
                            tint = BoxSkyBlue,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = player.name.uppercase(),
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.6.sp,
                        color = InkCharcoal,
                    )
                    Surface(
                        color = if (player.healthyGearCount == 4) GoldBadge else InkCharcoal,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = "${player.healthyGearCount}/4",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (player.healthyGearCount == 4) InkCharcoal else CreamCard,
                                fontSize = 9.5.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    if (player.totalAttacks > 0) {
                        Surface(
                            color = AttackBorder,
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = GoldBadge,
                                    modifier = Modifier.size(10.dp),
                                )
                                Text(
                                    text = if (player.gearCount == 4) "¡TRAMPA!" else "${player.totalAttacks} trampa",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = CreamCard,
                                        fontSize = 8.sp,
                                    ),
                                )
                            }
                        }
                    }
                }

                when {
                    rivalImmuneWarning -> {
                        Surface(
                            color = GoldBadge,
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = InkCharcoal,
                                    modifier = Modifier.size(10.dp),
                                )
                                Text(
                                    text = "INMUNE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = InkCharcoal,
                                        fontSize = 8.5.sp,
                                    ),
                                )
                            }
                        }
                    }
                    highlightAsAttackTarget -> {
                        Surface(
                            color = AttackBorder,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = if (isDropHovered) "¡SUELTA AQUÍ!" else "SOLO AL RIVAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CreamCard,
                                    fontSize = 9.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    isRival -> {
                        Surface(
                            color = CreamCard.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, WoodTrayBorder),
                        ) {
                            Text(
                                text = "${player.hand.size} cartas",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = InkCharcoal,
                                    fontSize = 9.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    player.totalProtections > 0 -> {
                        Text(
                            text = "${player.totalProtections} prot.",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = DefenseBorder,
                                fontSize = 9.sp,
                            ),
                        )
                    }
                }
            }

            // 4 Gear slots with generous top-right space for staggered protections & attacks!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, end = 8.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GearType.entries.forEach { gearType ->
                    val placedCard = player.gear[gearType]
                    val protections = player.protectionsFor(gearType)
                    val attacks = player.attacksFor(gearType)
                    val isImmune = player.isImmune(gearType)
                    val isHighlighted = gearType in highlightedGearTypes
                    val isHovered = hoveredSlot == gearType

                    GearSlotCell(
                        gearType = gearType,
                        card = placedCard,
                        protections = protections,
                        attacks = attacks,
                        isImmune = isImmune,
                        highlighted = isHighlighted,
                        hovered = isHovered,
                        highlightAsAttack = highlightAsAttackTarget && isHighlighted,
                        actionBadgeText = actionBadgeText,
                        draggableStacks = !isRival,
                        onBounds = { rect -> onSlotBounds?.invoke(gearType, rect) },
                        onClick = if (isHighlighted && onSlotTap != null) {
                            { onSlotTap(gearType) }
                        } else null,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun GearSlotCell(
    gearType: GearType,
    card: CampingCard?,
    protections: List<CampingCard>,
    attacks: List<CampingCard>,
    isImmune: Boolean,
    highlighted: Boolean,
    hovered: Boolean,
    highlightAsAttack: Boolean,
    actionBadgeText: String?,
    draggableStacks: Boolean,
    onBounds: (Rect) -> Unit,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val accentColor = when (gearType) {
        GearType.CARPA -> GearCarpaBorder
        GearType.MOCHILA -> GearMochilaBorder
        GearType.BOCADILLOS -> GearBocadillosBorder
        GearType.FOGATA -> GearFogataBorder
    }
    val slotIcon = when (gearType) {
        GearType.CARPA -> Icons.Filled.HolidayVillage
        GearType.MOCHILA -> Icons.Filled.Backpack
        GearType.BOCADILLOS -> Icons.Filled.Fastfood
        GearType.FOGATA -> Icons.Filled.LocalFireDepartment
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { onBounds(it.boundsInRoot()) }
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.BottomStart,
    ) {
        if (card != null) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                // Base Gear Card
                CampingCardView(
                    kind = card.kind,
                    compact = true,
                    selected = (highlighted && hovered) || isImmune,
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(2f),
                    testTag = "slot_filled_${gearType.name.lowercase()}",
                )

                // Stacked protection cards (up & right! 2 = INMUNE!)
                protections.forEachIndexed { idx, protCard ->
                    DraggableStaggeredOverlayCard(
                        card = protCard,
                        stackIndex = idx,
                        draggable = draggableStacks,
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .align(Alignment.TopEnd)
                            .zIndex(3f + idx * 0.5f),
                    )
                }

                // Stacked harmful/attack cards (up & right! 1 = damaged 1/2, 2 = destroyed!)
                attacks.forEachIndexed { idx, atkCard ->
                    DraggableStaggeredOverlayCard(
                        card = atkCard,
                        stackIndex = idx,
                        draggable = draggableStacks,
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .align(Alignment.TopEnd)
                            .zIndex(4f + idx * 0.5f),
                    )
                }

                // Crisp status badge at bottom center of placed gear
                if (isImmune) {
                    Surface(
                        color = GoldBadge,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.2.dp, InkCharcoal),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 3.dp)
                            .zIndex(12f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "${gearType.slotLabel} inmune",
                                tint = InkCharcoal,
                                modifier = Modifier.size(9.dp),
                            )
                            Text(
                                text = "INMUNE",
                                fontFamily = OswaldFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                                color = InkCharcoal,
                            )
                        }
                    }
                } else if (attacks.isNotEmpty()) {
                    Surface(
                        color = AttackBorder,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, CreamCard),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 3.dp)
                            .zIndex(12f),
                    ) {
                        Text(
                            text = "TRAMPA ${attacks.size}/2",
                            fontFamily = OswaldFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.5.sp,
                            color = CreamCard,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
                } else if (protections.size == 1) {
                    Surface(
                        color = DefenseBorder,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, CreamCard),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 3.dp)
                            .zIndex(12f),
                    ) {
                        Text(
                            text = "PROT. 1/2",
                            fontFamily = OswaldFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.5.sp,
                            color = CreamCard,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
                        )
                    }
                }

                // Target drop highlight overlay
                if (highlighted) {
                    val hlColor = if (highlightAsAttack) AttackBorder else DefenseBorder
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .zIndex(14f)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (hovered) 3.dp else 2.2.dp,
                                color = if (hovered) GoldBadge else hlColor,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .background(
                                if (hovered) GoldBadge.copy(alpha = 0.25f)
                                else hlColor.copy(alpha = 0.14f)
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            color = if (hovered) GoldBadge else hlColor,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = actionBadgeText ?: "¡AQUÍ!",
                                fontFamily = OswaldFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                color = if (hovered) InkCharcoal else CreamCard,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        } else {
            val shape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.68f)
                    .clip(shape)
                    .background(
                        when {
                            highlighted && hovered -> GoldBadge.copy(alpha = 0.55f)
                            highlighted -> accentColor.copy(alpha = 0.42f)
                            else -> accentColor.copy(alpha = 0.24f)
                        }
                    )
                    .testTag("slot_empty_${gearType.name.lowercase()}"),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = if (highlighted) InkCharcoal else accentColor.copy(alpha = 0.90f),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                        style = Stroke(
                            width = if (highlighted) 2.4.dp.toPx() else 1.8.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                        ),
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(3.dp),
                ) {
                    Icon(
                        imageVector = slotIcon,
                        contentDescription = "Hueco ${gearType.slotLabel}",
                        tint = if (highlighted) InkCharcoal else accentColor,
                        modifier = Modifier.size(21.dp),
                    )
                    Text(
                        text = if (highlighted) (actionBadgeText ?: "¡PONER!") else gearType.slotLabel.uppercase(),
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = InkCharcoal,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Staggered protection or attack card resting up-and-right on top of a gear card.
 * Smoothly moves with your finger to peek under it and springs back on release.
 */
@Composable
private fun DraggableStaggeredOverlayCard(
    card: CampingCard,
    stackIndex: Int,
    draggable: Boolean,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val dragOffset = remember(card.id) { Animatable(Offset.Zero, Offset.VectorConverter) }

    val baseX = (8 + stackIndex * 7).dp
    val baseY = (-12 - stackIndex * 6).dp
    val baseRot = 5f + stackIndex * 3f

    Box(
        modifier = modifier
            .offset(x = baseX, y = baseY)
            .offset {
                IntOffset(
                    dragOffset.value.x.roundToInt(),
                    dragOffset.value.y.roundToInt(),
                )
            }
            .graphicsLayer {
                rotationZ = baseRot + (dragOffset.value.x / 25f).coerceIn(-12f, 12f)
            }
            .then(
                if (draggable) {
                    Modifier.pointerInput(card.id) {
                        detectDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    dragOffset.animateTo(
                                        Offset.Zero,
                                        spring(dampingRatio = 0.62f, stiffness = 360f),
                                    )
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffset.animateTo(
                                        Offset.Zero,
                                        spring(dampingRatio = 0.62f, stiffness = 360f),
                                    )
                                }
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                scope.launch {
                                    val next = dragOffset.value + amount
                                    dragOffset.snapTo(
                                        Offset(
                                            next.x.coerceIn(-130f, 130f),
                                            next.y.coerceIn(-130f, 130f),
                                        )
                                    )
                                }
                            },
                        )
                    }
                } else Modifier
            )
            .testTag("stacked_card_${card.id}"),
    ) {
        CampingCardView(
            kind = card.kind,
            compact = true,
            modifier = Modifier.fillMaxWidth(),
            testTag = "overlay_card_${card.kind.name.lowercase()}",
        )
    }
}

@Composable
private fun CenterTableStrip(
    state: CampingUiState,
    isMyTurn: Boolean,
    canDraw: Boolean,
    highlightDiscard: Boolean,
    discardHovered: Boolean,
    discardPopScale: Float,
    onDeckBounds: (Rect) -> Unit,
    onDiscardBounds: (Rect) -> Unit,
    onDrawClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.onGloballyPositioned { onDeckBounds(it.boundsInRoot()) },
        ) {
            CampingCardBack(
                label = "${state.deck.size}",
                highlighted = canDraw && state.players.getOrNull(state.bottomPlayerIndex)?.hand?.isEmpty() == true,
                onClick = if (canDraw) onDrawClick else null,
                modifier = Modifier
                    .width(58.dp)
                    .testTag("deck_pile"),
            )
            Text(
                text = "MAZO",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = InkCharcoal,
                    fontSize = 8.5.sp,
                ),
            )
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .height(80.dp),
            color = CreamCard.copy(alpha = 0.94f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.5.dp,
                toneColor(state.lastBanner?.tone ?: LogTone.SYSTEM).copy(alpha = 0.85f),
            ),
            shadowElevation = 3.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (state.phase == GamePhase.BOT_THINKING) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = BoxSkyBlue,
                            strokeWidth = 2.4.dp,
                        )
                        Text(
                            text = "Bot Oso pensando…",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkCharcoal,
                        )
                    }
                } else {
                    AnimatedContent(
                        targetState = state.lastBanner?.text ?: "Tu turno",
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "bannerText",
                    ) { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = InkCharcoal,
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(
                                toneColor(state.lastBanner?.tone ?: LogTone.SYSTEM),
                                CircleShape,
                            ),
                    )
                    Text(
                        text = if (isMyTurn) "Tu turno" else (state.activePlayer?.name ?: ""),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isMyTurn) GearCarpaBorder else WoodInkSoft,
                            fontSize = 9.5.sp,
                        ),
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .onGloballyPositioned { onDiscardBounds(it.boundsInRoot()) }
                .graphicsLayer {
                    scaleX = discardPopScale
                    scaleY = discardPopScale
                },
        ) {
            val topDiscard = state.topDiscard
            Box(contentAlignment = Alignment.Center) {
                if (topDiscard != null) {
                    CampingCardView(
                        kind = topDiscard.kind,
                        compact = true,
                        selected = discardHovered,
                        modifier = Modifier
                            .width(58.dp)
                            .testTag("discard_pile"),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width(58.dp)
                            .aspectRatio(0.68f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (discardHovered) AttackBorder.copy(alpha = 0.25f)
                                else CreamCard.copy(alpha = 0.45f)
                            )
                            .border(
                                width = if (highlightDiscard) 2.dp else 1.2.dp,
                                color = if (highlightDiscard) AttackBorder else WoodTrayBorder,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .testTag("discard_pile"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (highlightDiscard) "TIRAR" else "VACÍO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (highlightDiscard) AttackBorder else WoodInkSoft,
                                fontSize = 8.sp,
                            ),
                        )
                    }
                }
            }
            Text(
                text = "DESCARTE (${state.discardPile.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (discardHovered) AttackBorder else InkCharcoal,
                    fontSize = 8.sp,
                ),
            )
        }
    }
}

@Composable
private fun SelectedCardActionBar(
    card: CampingCard,
    player: PlayerBoard,
    rival: PlayerBoard,
    onPlay: () -> Unit,
    onDiscard: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDuplicateGear = card.kind.category == CardCategory.GEAR &&
        !CampingGameEngine.canPlayGearOnSelf(player, card)
    val protTargets = CampingGameEngine.validProtectionTargets(player, card)
    val cantProtectYet = card.kind.category == CardCategory.DEFENSE && protTargets.isEmpty()
    val targetGear = card.kind.targetsGear
    val cantAttackRival = card.kind.category == CardCategory.ATTACK &&
        !CampingGameEngine.canAttackRival(rival, card)
    val stealTargets = CampingGameEngine.validStealTargets(rival, card)
    val cantSteal = card.kind.category == CardCategory.STEAL && stealTargets.isEmpty()

    val canPlay = !isDuplicateGear && !cantProtectYet && !cantAttackRival && !cantSteal

    val primaryLabel = when (card.kind.category) {
        CardCategory.GEAR -> if (isDuplicateGear) "Ya en tu mesa" else "Poner en mesa"
        CardCategory.ATTACK -> {
            val name = targetGear?.slotLabel ?: "equipo"
            when {
                targetGear != null && rival.isImmune(targetGear) -> "$name es INMUNE"
                cantAttackRival -> "Rival sin $name"
                targetGear != null && rival.isDamaged(targetGear) -> "Eliminar $name rival"
                else -> "Atacar $name rival"
            }
        }
        CardCategory.STEAL -> when {
            cantSteal -> "Rival sin cartas"
            else -> {
                val best = CampingGameEngine.chooseBestStealTarget(player, rival) ?: stealTargets.first()
                if (!player.hasGear(best)) "Robar ${best.slotLabel} (con todo)" else "Cambiar por ${best.slotLabel}"
            }
        }
        CardCategory.DEFENSE -> {
            val needed = card.kind.protectsGear?.slotLabel ?: "equipo"
            when {
                card.kind.protectsGear != null && player.isImmune(card.kind.protectsGear) -> "$needed es INMUNE"
                cantProtectYet -> "Pon $needed antes"
                else -> {
                    val chosen = protTargets.firstOrNull { player.isDamaged(it) }
                        ?: protTargets.maxByOrNull { player.protectionsFor(it).size }
                        ?: protTargets.first()
                    when {
                        player.isDamaged(chosen) -> "Reparar ${chosen.slotLabel}"
                        player.protectionsFor(chosen).size == 1 -> "Hacer inmune"
                        else -> "Proteger ${chosen.slotLabel}"
                    }
                }
            }
        }
    }
    val primaryIcon = when (card.kind.category) {
        CardCategory.GEAR -> Icons.Filled.LocalFireDepartment
        CardCategory.ATTACK -> Icons.Filled.Whatshot
        CardCategory.DEFENSE -> Icons.Filled.VerifiedUser
        CardCategory.STEAL -> Icons.Filled.Pets
    }

    Surface(
        modifier = modifier,
        color = CreamCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, card.kind.borderColor()),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = card.kind.title,
                            fontFamily = OswaldFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = InkCharcoal,
                        )
                        Surface(
                            color = card.kind.borderColor(),
                            shape = RoundedCornerShape(5.dp),
                        ) {
                            Text(
                                text = card.kind.category.displayName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CreamCard,
                                    fontSize = 8.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = card.kind.effect,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = InkCharcoal.copy(alpha = 0.85f),
                        ),
                        maxLines = 2,
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_selection_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cerrar selección",
                        tint = InkCharcoal,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onPlay,
                    enabled = canPlay,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = card.kind.borderColor(),
                        contentColor = CreamCard,
                        disabledContainerColor = InkCharcoal.copy(alpha = 0.14f),
                        disabledContentColor = InkCharcoal.copy(alpha = 0.55f),
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("play_selected_card_button"),
                ) {
                    Icon(
                        imageVector = primaryIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }

                OutlinedButton(
                    onClick = onDiscard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.4.dp,
                        if (canPlay) InkCharcoal.copy(alpha = 0.35f) else AttackBorder,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("discard_selected_card_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Descartar carta",
                        tint = if (canPlay) InkCharcoal else AttackBorder,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Descartar",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (canPlay) InkCharcoal else AttackBorder,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniPromptStrip(
    isMyTurn: Boolean,
    isBotThinking: Boolean,
    isDragging: Boolean,
    isDraggingAttack: Boolean,
    quickTapPlay: Boolean,
    discardedCount: Int,
    handFull: Boolean,
    onPassTurn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = when {
                isDragging && isDraggingAttack -> "Suelta sobre una carta del rival"
                isDragging -> "Suelta sobre tu equipo o en el descarte"
                isBotThinking -> "Espera la jugada de Bot Oso…"
                isMyTurn && discardedCount > 0 -> "Descartaste $discardedCount · Descarta más o toca Listo"
                isMyTurn && quickTapPlay -> "Toque rápido ⚡ · Mantén pulsado para descartar varias"
                isMyTurn && handFull -> "Mantén pulsado para elegir varias y descartar"
                isMyTurn -> "Arrastra, toca o mantén pulsado para descartar"
                else -> "Espera el turno de tu rival"
            },
            style = MaterialTheme.typography.labelMedium,
            color = when {
                isDragging && isDraggingAttack -> AttackBorder
                isMyTurn && discardedCount > 0 -> InkCharcoal
                else -> WoodInkSoft
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (isMyTurn && !isDragging) {
            Surface(
                onClick = onPassTurn,
                shape = RoundedCornerShape(10.dp),
                color = if (discardedCount > 0) AmberEmber else CreamCard.copy(alpha = 0.85f),
                border = BorderStroke(
                    width = if (discardedCount > 0) 1.6.dp else 1.dp,
                    color = if (discardedCount > 0) InkCharcoal else WoodTrayBorder,
                ),
                modifier = Modifier.testTag("pass_turn_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = null,
                        tint = InkCharcoal,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (discardedCount > 0) "Listo · Robar" else "Pasar",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = InkCharcoal,
                            fontSize = 11.sp,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun MultiDiscardActionBar(
    selectedCount: Int,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countLabel = if (selectedCount == 1) "1 carta marcada" else "$selectedCount cartas marcadas"
    Surface(
        modifier = modifier,
        color = CreamCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, AttackBorder),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MODO DESCARTE · $countLabel",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = AttackBorder,
                    )
                    Text(
                        text = "Toca otras cartas de tu mano para añadir o quitar",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 12.sp,
                            color = InkCharcoal.copy(alpha = 0.82f),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("cancel_multi_discard_icon"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cancelar descarte",
                        tint = InkCharcoal,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AttackBorder,
                        contentColor = CreamCard,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("confirm_multi_discard_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Descartar ($selectedCount)",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }

                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.4.dp, InkCharcoal.copy(alpha = 0.35f)),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cancel_multi_discard_button"),
                ) {
                    Text(
                        text = "Cancelar",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkCharcoal,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerHandRow(
    hand: List<CampingCard>,
    player: PlayerBoard,
    selectedCardId: Int?,
    discardSelectionIds: Set<Int>,
    draggingCardId: Int?,
    interactive: Boolean,
    dragEnabled: Boolean,
    onCardClick: (Int) -> Unit,
    onCardLongClick: (Int) -> Unit,
    onDragStart: (CampingCard, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        if (hand.isEmpty()) {
            Surface(
                color = CreamCard.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, WoodTrayBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Sin cartas en mano · Toca «Listo · Robar» para sacar 4",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WoodInkSoft,
                    )
                }
            }
        } else {
            val count = hand.size
            val gap = 8.dp
            val totalGap = gap * (count - 1)
            val availablePerCard = (maxWidth - totalGap) / count
            val cardWidth = min(availablePerCard, 94.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Bottom,
            ) {
                hand.forEach { card ->
                    val isSelected = card.id == selectedCardId
                    val isSelectedForDiscard = card.id in discardSelectionIds
                    val isBeingDragged = card.id == draggingCardId
                    val isDuplicate = card.kind.category == CardCategory.GEAR &&
                        !CampingGameEngine.canPlayGearOnSelf(player, card)
                    var cardCenterInRoot by remember(card.id) { mutableStateOf(Offset.Zero) }

                    Box(
                        modifier = Modifier
                            .width(cardWidth)
                            .onGloballyPositioned { coords ->
                                cardCenterInRoot = coords.boundsInRoot().center
                            }
                            .then(
                                if (dragEnabled) {
                                    Modifier.pointerInput(card.id, isSelected, dragEnabled) {
                                        detectDragGestures(
                                            onDragStart = { startOffset ->
                                                onDragStart(card, cardCenterInRoot + Offset(0f, startOffset.y * 0.1f))
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                onDragDelta(dragAmount)
                                            },
                                            onDragEnd = { onDragEnd() },
                                            onDragCancel = { onDragCancel() },
                                        )
                                    }
                                } else Modifier
                            ),
                    ) {
                        CampingCardView(
                            kind = card.kind,
                            selected = isSelected && !isBeingDragged && !isSelectedForDiscard,
                            selectedForDiscard = isSelectedForDiscard,
                            isDuplicate = isDuplicate,
                            compact = false,
                            onClick = if (interactive) {
                                { onCardClick(card.id) }
                            } else null,
                            onLongClick = if (interactive) {
                                { onCardLongClick(card.id) }
                            } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = if (isBeingDragged) 0.25f else 1f },
                            testTag = "hand_card_${card.id}",
                        )
                    }
                }
            }
        }
    }
}
