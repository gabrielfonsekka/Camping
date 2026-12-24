package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CardKind
import com.example.game.GearType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import com.example.ui.theme.AttackBorder
import com.example.ui.theme.BoxSkyBlue
import com.example.ui.theme.CreamCard
import com.example.ui.theme.GearBocadillosBorder
import com.example.ui.theme.GearCarpaBorder
import com.example.ui.theme.GearFogataBorder
import com.example.ui.theme.GearMochilaBorder
import com.example.ui.theme.GoldBadge
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.OswaldFontFamily

fun GearType.signatureColor(): Color = when (this) {
    GearType.CARPA -> GearCarpaBorder
    GearType.FOGATA -> GearFogataBorder
    GearType.MOCHILA -> GearMochilaBorder
    GearType.BOCADILLOS -> GearBocadillosBorder
}

fun CardKind.borderColor(): Color = when (this) {
    CardKind.FOGATA -> Color(0xFFA62922)
    CardKind.MOCHILA -> Color(0xFF1D6282)
    CardKind.BOCADILLOS -> Color(0xFFD9B10A)
    CardKind.CARPA -> Color(0xFF2E7A3E)
    CardKind.LLUVIA -> Color(0xFF6B241A)
    CardKind.VIENTO -> Color(0xFF8C2D1B)
    CardKind.ROTURA -> Color(0xFF7B241C)
    CardKind.ANIMAL_SALVAJE -> Color(0xFF7A2A1A)
    CardKind.LONA,
    CardKind.COSTURA,
    CardKind.MAS_MADERA,
    CardKind.SELLADO -> Color(0xFF1B5A78)
    CardKind.REPELER -> Color(0xFF0F766E)
    CardKind.MAPACHE -> Color(0xFF4B3F72)
}

/**
 * Full-bleed background gradient representing each card's category and matching gear color,
 * styled directly after the user's color-coded Camping card poster.
 */
fun CardKind.stageBrush(): Brush = when (this) {
    // Trap / Attack cards — moody atmospheric backdrops matching each obstacle
    CardKind.LLUVIA -> Brush.verticalGradient(listOf(Color(0xFF293B52), Color(0xFF536F8C)))
    CardKind.VIENTO -> Brush.verticalGradient(listOf(Color(0xFFD5EBF3), Color(0xFFF5EFE0)))
    CardKind.ROTURA -> Brush.verticalGradient(listOf(Color(0xFFEBDFC7), Color(0xFFF8F1E3)))
    CardKind.ANIMAL_SALVAJE -> Brush.verticalGradient(listOf(Color(0xFFEED3A0), Color(0xFFFAF0DA)))

    // Protection cards — crisp tinted sky/cream stages hinting at the gear they shield
    CardKind.LONA -> Brush.verticalGradient(listOf(Color(0xFFD7EFE5), Color(0xFFE8F4FA)))
    CardKind.MAS_MADERA -> Brush.verticalGradient(listOf(Color(0xFFFBE5CD), Color(0xFFFDF3E6)))
    CardKind.COSTURA -> Brush.verticalGradient(listOf(Color(0xFFD6E9F2), Color(0xFFEEF6FA)))
    CardKind.SELLADO -> Brush.verticalGradient(listOf(Color(0xFFF6EFCC), Color(0xFFE6F4EE)))
    CardKind.REPELER -> Brush.verticalGradient(listOf(Color(0xFFD2F0EA), Color(0xFFFAF2D9)))
    CardKind.MAPACHE -> Brush.verticalGradient(listOf(Color(0xFFDFD8F2), Color(0xFFF7F0DC)))

    // Essential Gear cards (rendered with user photo assets)
    CardKind.CARPA -> Brush.verticalGradient(listOf(Color(0xFF2E7A3E), Color(0xFF499C54)))
    CardKind.FOGATA -> Brush.verticalGradient(listOf(Color(0xFF8C1D1E), Color(0xFFC23B2B)))
    CardKind.MOCHILA -> Brush.verticalGradient(listOf(Color(0xFF1C5B7A), Color(0xFF2F85A8)))
    CardKind.BOCADILLOS -> Brush.verticalGradient(listOf(Color(0xFFC99A08), Color(0xFFF2C91E)))
}

@DrawableRes
fun CardKind.photoDrawableRes(): Int? = when (this) {
    CardKind.CARPA -> R.drawable.card_carpa
    CardKind.FOGATA -> R.drawable.card_fogata
    CardKind.MOCHILA -> R.drawable.card_mochila
    CardKind.BOCADILLOS -> R.drawable.card_bocadillos
    else -> null
}

/**
 * Full vertical Camping card component. All 4 essential gear cards render the user's
 * exact JPG artworks with matching color-coded outer glow, while Trap/Attack and
 * Protection cards use the full-bleed colored header/footer banner style.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CampingCardView(
    kind: CardKind,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    selectedForDiscard: Boolean = false,
    isDuplicate: Boolean = false,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    testTag: String = "card_${kind.name.lowercase()}",
) {
    val lift by animateDpAsState(
        targetValue = when {
            selected -> (-12).dp
            selectedForDiscard -> (-8).dp
            else -> 0.dp
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "cardLift",
    )
    val scale by animateFloatAsState(
        targetValue = when {
            selected -> 1.07f
            selectedForDiscard -> 1.03f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "cardScale",
    )
    val tilt by animateFloatAsState(
        targetValue = if (selectedForDiscard) -2.2f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "cardDiscardTilt",
    )
    val shape = RoundedCornerShape(if (compact) 10.dp else 13.dp)
    val photoRes = kind.photoDrawableRes()
    val borderAccent = when {
        selectedForDiscard -> AttackBorder
        selected -> GoldBadge
        photoRes != null -> kind.borderColor().copy(alpha = 0.90f)
        else -> InkCharcoal.copy(alpha = 0.55f)
    }
    val borderWidth: Dp = when {
        selectedForDiscard || selected -> 3.dp
        photoRes != null -> 2.dp
        else -> 1.2.dp
    }

    val cardModifier = modifier
        .offset(y = lift)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationZ = tilt
        }
        .aspectRatio(0.68f)
        .shadow(
            elevation = if (selected || selectedForDiscard) 14.dp else if (compact) 4.dp else 7.dp,
            shape = shape,
            clip = false,
        )
        .clip(shape)
        .border(borderWidth, borderAccent, shape)
        .alpha(if (isDuplicate && !selected && !selectedForDiscard) 0.72f else 1f)
        .then(
            if (onClick != null || onLongClick != null) {
                Modifier.combinedClickable(
                    onClick = { onClick?.invoke() },
                    onLongClick = onLongClick,
                )
            } else Modifier
        )
        .testTag(testTag)

    Box(modifier = cardModifier) {
        if (photoRes != null) {
            Image(
                painter = painterResource(photoRes),
                contentDescription = "${kind.title} - ${kind.effect}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .background(kind.stageBrush()),
            )
        } else {
            ColorBandedCardFace(kind = kind, compact = compact)
        }

        if (selectedForDiscard) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AttackBorder.copy(alpha = 0.20f)),
            )
            DiscardSelectedBadge(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp),
            )
        } else if (!compact && isDuplicate) {
            DuplicateBadge(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun DiscardSelectedBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = AttackBorder,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, CreamCard),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = null,
                tint = CreamCard,
                modifier = Modifier.size(9.dp),
            )
            Text(
                text = "DESCARTAR",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 7.5.sp,
                    color = CreamCard,
                    letterSpacing = 0.4.sp,
                ),
            )
        }
    }
}

@Composable
private fun DuplicateBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = InkCharcoal.copy(alpha = 0.92f),
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = "YA TIENES",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.sp,
                color = GoldBadge,
                letterSpacing = 0.6.sp,
            ),
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
    }
}

/**
 * Full-bleed color-coded card face matching the user's reference poster:
 * bold dark-colored header band, atmospheric tinted illustration stage, and
 * matching footer band with concise effect + CAMPING emblem.
 */
@Composable
private fun ColorBandedCardFace(
    kind: CardKind,
    compact: Boolean,
) {
    val bandColor = kind.borderColor()
    val outerBorderPad = if (compact) 2.5.dp else 3.5.dp
    val innerCorner = RoundedCornerShape(if (compact) 7.dp else 9.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamCard)
            .padding(outerBorderPad),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerCorner)
                .border(0.8.dp, InkCharcoal.copy(alpha = 0.3f), innerCorner),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Bold colored header band
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bandColor)
                    .padding(horizontal = 3.dp, vertical = if (compact) 2.5.dp else 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = kind.title,
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 8.5.sp else 12.5.sp,
                    lineHeight = if (compact) 9.5.sp else 13.5.sp,
                    letterSpacing = 0.4.sp,
                    color = CreamCard,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }

            // Atmospheric tinted illustration stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(kind.stageBrush())
                    .padding(if (compact) 3.dp else 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                CardVectorIllustration(
                    kind = kind,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Bold colored footer band
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bandColor)
                    .padding(horizontal = 3.dp, vertical = if (compact) 2.dp else 3.5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 0.5.dp else 1.5.dp),
            ) {
                Text(
                    text = kind.shortEffect.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (compact) 5.5.sp else 6.8.sp,
                        lineHeight = if (compact) 6.5.sp else 8.sp,
                        color = CreamCard,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.2.sp,
                    ),
                    maxLines = if (compact) 1 else 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                if (!compact) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        CampingPawFlameLogo(modifier = Modifier.size(9.dp))
                        Text(
                            text = "CAMPING",
                            fontFamily = OswaldFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.5.sp,
                            letterSpacing = 0.7.sp,
                            color = GoldBadge,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Vintage sky-blue CAMPING deck card back with cream framed emblem
 * (kept distinct from the game cover image shown on the start menu).
 */
@Composable
fun CampingCardBack(
    modifier: Modifier = Modifier,
    label: String? = null,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(11.dp)
    val innerShape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .aspectRatio(0.68f)
            .shadow(elevation = if (highlighted) 10.dp else 5.dp, shape = shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF4296B5), BoxSkyBlue, Color(0xFF3985A3))
                )
            )
            .border(
                BorderStroke(
                    width = if (highlighted) 2.5.dp else 1.4.dp,
                    color = if (highlighted) GoldBadge else InkCharcoal.copy(alpha = 0.6f),
                ),
                shape = shape,
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        // Framed cream deck face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .clip(innerShape)
                .background(CreamCard)
                .border(1.2.dp, BoxSkyBlue.copy(alpha = 0.8f), innerShape),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .background(BoxSkyBlue.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
                        .padding(vertical = 0.75.dp),
                )
                CampingPawFlameLogo(modifier = Modifier.size(26.dp))
                Text(
                    text = "CAMPING",
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                    color = InkCharcoal,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .background(BoxSkyBlue.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
                        .padding(vertical = 0.75.dp),
                )
            }
        }

        if (label != null) {
            Surface(
                color = InkCharcoal.copy(alpha = 0.92f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp),
            ) {
                Text(
                    text = label,
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = GoldBadge,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
        }
    }
}
