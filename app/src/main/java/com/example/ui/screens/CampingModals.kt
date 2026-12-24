package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.CampingUiState
import com.example.game.GameLogEntry
import com.example.game.GearType
import com.example.game.LogTone
import com.example.game.PlayerBoard
import com.example.ui.components.CampingCardView
import com.example.ui.components.CampingPawFlameLogo
import com.example.ui.theme.AmberEmber
import com.example.ui.theme.AttackBorder
import com.example.ui.theme.BoxSkyBlue
import com.example.ui.theme.CreamCard
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DefenseBorder
import com.example.ui.theme.GearCarpaBorder
import com.example.ui.theme.GoldBadge
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.PineHighlight
import com.example.ui.theme.WoodInkSoft
import com.example.ui.theme.WoodTrayBg
import com.example.ui.theme.WoodTrayBorder
import com.example.ui.theme.WoodWarm

@Composable
fun HandoffCurtainOverlay(
    nextPlayerName: String,
    onReady: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WoodWarm.copy(alpha = 0.97f))
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(3.dp, BoxSkyBlue),
            shadowElevation = 10.dp,
            modifier = Modifier.widthIn(max = 380.dp),
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(BoxSkyBlue.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.VisibilityOff,
                        contentDescription = null,
                        tint = BoxSkyBlue,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Text(
                    text = "PASA EL DISPOSITIVO",
                    style = MaterialTheme.typography.labelMedium,
                    color = AttackBorder,
                )
                Text(
                    text = "Turno de $nextPlayerName",
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = InkCharcoal,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Las cartas del rival están ocultas.\nPulsa cuando estés listo para ver tu mano.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = WoodInkSoft,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onReady,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberEmber,
                        contentColor = InkCharcoal,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("handoff_ready_button"),
                ) {
                    Text(
                        text = "¡Estoy listo!",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun VictoryModal(
    winner: PlayerBoard,
    state: CampingUiState,
    onNewMatch: () -> Unit,
    onReturnMenu: () -> Unit,
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = CreamCard,
            border = BorderStroke(3.dp, GoldBadge),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CampingPawFlameLogo(modifier = Modifier.size(44.dp))
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(GoldBadge, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Trofeo de victoria",
                            tint = InkCharcoal,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                Text(
                    text = "¡CAMPAMENTO COMPLETO!",
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = InkCharcoal,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Gana ${winner.name} en ${state.turnNumber} turnos",
                    style = MaterialTheme.typography.titleMedium,
                    color = GearCarpaBorder,
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                ) {
                    GearType.entries.forEach { gearType ->
                        val card = winner.gear[gearType]
                        if (card != null) {
                            CampingCardView(
                                kind = card.kind,
                                compact = true,
                                modifier = Modifier.weight(1f),
                                testTag = "victory_gear_${gearType.name.lowercase()}",
                            )
                        }
                    }
                }

                Surface(
                    color = WoodTrayBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WoodTrayBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        Text(
                            text = "${state.players.getOrNull(0)?.name ?: "P1"}: ${state.scoreP1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkCharcoal,
                        )
                        Text(text = "|", color = WoodTrayBorder)
                        Text(
                            text = "${state.players.getOrNull(1)?.name ?: "P2"}: ${state.scoreP2}",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkCharcoal,
                        )
                    }
                }

                Button(
                    onClick = onNewMatch,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberEmber,
                        contentColor = InkCharcoal,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("victory_new_match_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Nueva partida",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                }

                TextButton(
                    onClick = onReturnMenu,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("victory_menu_button"),
                ) {
                    Text(
                        text = "Cambiar modo / Menú",
                        style = MaterialTheme.typography.labelLarge,
                        color = WoodInkSoft,
                    )
                }
            }
        }
    }
}

@Composable
fun PlayLogDialog(
    log: List<GameLogEntry>,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CreamCard,
            border = BorderStroke(2.dp, WoodTrayBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "REGISTRO DE JUGADAS",
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = InkCharcoal,
                )
                HorizontalDivider(color = WoodTrayBorder.copy(alpha = 0.5f))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(log.asReversed(), key = { it.id }) { entry ->
                        val dotColor = toneColor(entry.tone)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(8.dp)
                                    .background(dotColor, CircleShape),
                            )
                            Text(
                                text = "T${entry.turnNumber} · ${entry.message}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkCharcoal,
                            )
                        }
                    }
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BoxSkyBlue,
                        contentColor = CreamCard,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text("Cerrar", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CreamCard,
            border = BorderStroke(2.dp, BoxSkyBlue),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CampingPawFlameLogo(modifier = Modifier.size(30.dp))
                    Text(
                        text = "REGLAS DE CAMPING",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = InkCharcoal,
                    )
                }
                HorizontalDivider(color = WoodTrayBorder.copy(alpha = 0.5f))
                RuleItem(
                    icon = Icons.Filled.LocalFireDepartment,
                    color = GearCarpaBorder,
                    title = "4 cartas y descarte múltiple",
                    desc = "Recibes 4 cartas (máx. 4). Mantén pulsada una carta para marcar varias, toca «Descartar» y luego «Listo · Robar» para reponer hasta 4. Ganas con las 4 cartas sin trampas.",
                )
                RuleItem(
                    icon = Icons.Filled.Security,
                    color = DefenseBorder,
                    title = "2 protecciones = ¡INMUNE!",
                    desc = "Lona → Carpa · Costura → Mochila · Más madera → Fogata · Sellado → Snacks · Repeler → comodín. Con 2 cartas encima, resiste trampas.",
                )
                RuleItem(
                    icon = Icons.Filled.Block,
                    color = AttackBorder,
                    title = "Trampas y Mapache (ladrón)",
                    desc = "Lluvia → Carpa · Rotura → Mochila · Oso → Snacks · Viento → Fogata. Mapache roba una carta rival CON TODO (inmunidad, protección o trampa); si ya la tienes, descartas la tuya.",
                )
                RuleItem(
                    icon = Icons.Filled.TouchApp,
                    color = AmberEmber,
                    title = "Arrastra o usa Toque rápido",
                    desc = "Arrastra cartas (ataques y Mapache solo al rival) o activa ⚡ para jugar al tocar. Disponible Vs Bot, Mismo móvil y Zona local (Wi-Fi).",
                )
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberEmber,
                        contentColor = InkCharcoal,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("close_rules_button"),
                ) {
                    Text(
                        text = "¡Entendido!",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    desc: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(color, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CreamCard,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = InkCharcoal)
            Text(text = desc, style = MaterialTheme.typography.bodyMedium, color = WoodInkSoft)
        }
    }
}

@Composable
fun RestartConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamCard,
        title = {
            Text(
                text = "¿Reiniciar partida?",
                fontFamily = OswaldFontFamily,
                fontWeight = FontWeight.Bold,
                color = InkCharcoal,
            )
        },
        text = {
            Text(
                text = "Se repartirán nuevas cartas desde el mazo barajado.",
                style = MaterialTheme.typography.bodyLarge,
                color = WoodInkSoft,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerRed,
                    contentColor = CreamCard,
                ),
                modifier = Modifier.testTag("confirm_restart_button"),
            ) {
                Text("Reiniciar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = WoodInkSoft)
            }
        },
    )
}

fun toneColor(tone: LogTone): Color = when (tone) {
    LogTone.GEAR -> PineHighlight
    LogTone.ATTACK -> AttackBorder
    LogTone.DEFENSE -> DefenseBorder
    LogTone.VICTORY -> AmberEmber
    LogTone.SYSTEM -> BoxSkyBlue
    LogTone.NEUTRAL -> WoodInkSoft
}
