package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CardKind
import com.example.game.GameMode
import com.example.ui.components.CampingCardView
import com.example.ui.components.CampingPawFlameLogo
import com.example.ui.theme.AmberEmber
import com.example.ui.theme.BoxSkyBlue
import com.example.ui.theme.CreamCard
import com.example.ui.theme.GearFogataBorder
import com.example.ui.theme.GoldBadge
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.WoodGrain
import com.example.ui.theme.WoodInkSoft
import com.example.ui.theme.WoodLight
import com.example.ui.theme.WoodMid
import com.example.ui.theme.WoodSeam
import com.example.ui.theme.WoodTrayBg
import com.example.ui.theme.WoodTrayBorder
import com.example.ui.theme.WoodWarm

/**
 * Sunlit light-wood garden picnic table backdrop with horizontal cedar planks,
 * bevel grooves, organic wood grain lines, and soft afternoon sunlight.
 */
@Composable
fun CampingBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WoodMid)
            .drawBehind {
                val w = size.width
                val h = size.height
                val plankCount = 7
                val plankH = h / plankCount
                val plankColors = listOf(
                    WoodLight,
                    WoodMid,
                    Color(0xFFE7D0A7),
                    WoodWarm,
                    Color(0xFFE5CCA0),
                    WoodMid,
                    WoodLight,
                )

                for (i in 0 until plankCount) {
                    val topY = i * plankH
                    val baseColor = plankColors[i % plankColors.size]
                    drawRect(
                        color = baseColor,
                        topLeft = Offset(0f, topY),
                        size = Size(w, plankH + 1f),
                    )
                    // Subtle vertical plank light falloff
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent,
                                Color(0xFF8C6239).copy(alpha = 0.10f),
                            ),
                            startY = topY,
                            endY = topY + plankH,
                        ),
                        topLeft = Offset(0f, topY),
                        size = Size(w, plankH),
                    )

                    // Gentle wavy wood grain lines
                    val grainCount = 4
                    for (g in 1..grainCount) {
                        val gy = topY + (plankH * g / (grainCount + 1f))
                        val wave = if ((i + g) % 2 == 0) 9f else -8f
                        val path = Path().apply {
                            moveTo(0f, gy)
                            cubicTo(
                                w * 0.28f, gy + wave,
                                w * 0.65f, gy - wave * 0.8f,
                                w, gy + wave * 0.3f,
                            )
                        }
                        drawPath(
                            path = path,
                            color = WoodGrain.copy(alpha = 0.18f),
                            style = Stroke(width = 1.6f),
                        )
                    }

                    // Occasional subtle knot for authentic picnic table feel
                    if (i == 1 || i == 4) {
                        val kx = if (i == 1) w * 0.22f else w * 0.78f
                        val ky = topY + plankH * 0.52f
                        drawOval(
                            color = WoodSeam.copy(alpha = 0.18f),
                            topLeft = Offset(kx - 20f, ky - 8f),
                            size = Size(40f, 16f),
                        )
                        drawOval(
                            color = WoodSeam.copy(alpha = 0.22f),
                            topLeft = Offset(kx - 9f, ky - 3.5f),
                            size = Size(18f, 7f),
                        )
                    }

                    // Recessed plank bevel groove seam
                    if (i > 0) {
                        drawLine(
                            color = WoodSeam.copy(alpha = 0.55f),
                            start = Offset(0f, topY),
                            end = Offset(w, topY),
                            strokeWidth = 3f,
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.35f),
                            start = Offset(0f, topY + 2.5f),
                            end = Offset(w, topY + 2.5f),
                            strokeWidth = 1.5f,
                        )
                    }
                }

                // Soft dappled sunlight from upper-left garden sky
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFF8E1).copy(alpha = 0.32f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.25f, h * 0.16f),
                        radius = size.maxDimension * 0.75f,
                    )
                )
            },
    ) {
        content()
    }
}

@Composable
fun StartMenuScreen(
    selectedMode: GameMode,
    quickTapPlay: Boolean,
    scoreP1: Int,
    scoreP2: Int,
    onSelectMode: (GameMode) -> Unit,
    onToggleQuickTap: (Boolean) -> Unit,
    onStartGame: () -> Unit,
    onOpenRules: () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "cardFloat")
    val gentleFloat by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatY",
    )

    CampingBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top sky-blue pill with signature paw-flame logo
            Surface(
                color = CreamCard,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.8.dp, BoxSkyBlue),
                shadowElevation = 3.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    CampingPawFlameLogo(modifier = Modifier.size(20.dp))
                    Text(
                        text = "EL JUEGO DE CARTAS · 2 JUGADORES",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkCharcoal,
                    )
                }
            }

            // Center hero: User's real Camping Card Box framed with fanned Carpa & Fogata cards
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(265.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    // Left fanned card: CARPA (user photo)
                    CampingCardView(
                        kind = CardKind.CARPA,
                        compact = true,
                        modifier = Modifier
                            .width(96.dp)
                            .offset(x = (-100).dp, y = (16 + gentleFloat * 0.6f).dp)
                            .graphicsLayer { rotationZ = -13f },
                        testTag = "menu_card_carpa",
                    )
                    // Right fanned card: FOGATA (user photo)
                    CampingCardView(
                        kind = CardKind.FOGATA,
                        compact = true,
                        modifier = Modifier
                            .width(96.dp)
                            .offset(x = 100.dp, y = (16 - gentleFloat * 0.6f).dp)
                            .graphicsLayer { rotationZ = 13f },
                        testTag = "menu_card_fogata",
                    )
                    // Center Hero: Official Camping game cover (portada)
                    Box(
                        modifier = Modifier
                            .width(164.dp)
                            .height(248.dp)
                            .offset(y = (-gentleFloat * 0.5f).dp)
                            .shadow(14.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .border(3.dp, BoxSkyBlue, RoundedCornerShape(18.dp)),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.card_back_camping),
                            contentDescription = "Portada oficial de Camping el juego de cartas",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "CAMPING",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        letterSpacing = 3.5.sp,
                        color = InkCharcoal,
                    )
                    Text(
                        text = "Equipa Carpa, Mochila, Snacks y Fogata\ny protégelas con cartas escalonadas.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WoodInkSoft,
                        textAlign = TextAlign.Center,
                    )
                }

                if (scoreP1 > 0 || scoreP2 > 0) {
                    Surface(
                        color = CreamCard.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, WoodTrayBorder),
                    ) {
                        Text(
                            text = "Victorias  ·  Campista 1: $scoreP1   |   Rival: $scoreP2",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkCharcoal,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Bottom controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ModeCardButton(
                        title = "Vs Bot",
                        subtitle = "Oso IA",
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.SmartToy,
                                contentDescription = null,
                                tint = if (selectedMode == GameMode.VS_BOT) CreamCard else InkCharcoal,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        selected = selectedMode == GameMode.VS_BOT,
                        onClick = { onSelectMode(GameMode.VS_BOT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_vs_bot_button"),
                    )
                    ModeCardButton(
                        title = "2 Jug.",
                        subtitle = "Mismo móvil",
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Group,
                                contentDescription = null,
                                tint = if (selectedMode == GameMode.PASS_AND_PLAY) CreamCard else InkCharcoal,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        selected = selectedMode == GameMode.PASS_AND_PLAY,
                        onClick = { onSelectMode(GameMode.PASS_AND_PLAY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_pass_play_button"),
                    )
                    ModeCardButton(
                        title = "Local",
                        subtitle = "Wi-Fi",
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Wifi,
                                contentDescription = null,
                                tint = if (selectedMode == GameMode.LOCAL_LAN) CreamCard else InkCharcoal,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        selected = selectedMode == GameMode.LOCAL_LAN,
                        onClick = { onSelectMode(GameMode.LOCAL_LAN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_local_lan_button"),
                    )
                }

                // Optional quick-tap auto-play toggle
                Surface(
                    onClick = { onToggleQuickTap(!quickTapPlay) },
                    color = CreamCard.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (quickTapPlay) 1.8.dp else 1.2.dp,
                        color = if (quickTapPlay) AmberEmber else WoodTrayBorder,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_quick_tap_toggle"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(
                                        color = if (quickTapPlay) AmberEmber else GoldBadge.copy(alpha = 0.3f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = InkCharcoal,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "Toque rápido (opcional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkCharcoal,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "Presiona una carta para jugarla al instante",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WoodInkSoft,
                                    maxLines = 1,
                                )
                            }
                        }
                        Switch(
                            checked = quickTapPlay,
                            onCheckedChange = onToggleQuickTap,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = InkCharcoal,
                                checkedTrackColor = AmberEmber,
                                uncheckedThumbColor = WoodInkSoft,
                                uncheckedTrackColor = WoodTrayBg,
                            ),
                        )
                    }
                }

                Button(
                    onClick = onStartGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_game_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberEmber,
                        contentColor = InkCharcoal,
                    ),
                    border = BorderStroke(1.5.dp, InkCharcoal.copy(alpha = 0.25f)),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "¡A ACAMPAR!",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = 1.4.sp,
                    )
                }

                OutlinedButton(
                    onClick = onOpenRules,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("menu_rules_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.4.dp, InkCharcoal.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CreamCard.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = InkCharcoal,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ver reglas rápidas",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkCharcoal,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeCardButton(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(62.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) CreamCard else WoodTrayBg.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.2.dp,
            color = if (selected) BoxSkyBlue else WoodTrayBorder,
        ),
        shadowElevation = if (selected) 4.dp else 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(
                        color = if (selected) BoxSkyBlue else GoldBadge.copy(alpha = 0.35f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = InkCharcoal,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = if (selected) GearFogataBorder else WoodInkSoft,
                maxLines = 1,
            )
        }
    }
}
