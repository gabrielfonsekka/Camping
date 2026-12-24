package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiFind
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.LanConnectionState
import com.example.game.LanRole
import com.example.game.LanStatus
import com.example.ui.components.CampingPawFlameLogo
import com.example.ui.theme.AmberEmber
import com.example.ui.theme.AttackBorder
import com.example.ui.theme.BoxSkyBlue
import com.example.ui.theme.CreamCard
import com.example.ui.theme.DefenseBorder
import com.example.ui.theme.GearCarpaBorder
import com.example.ui.theme.GoldBadge
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.WoodInkSoft
import com.example.ui.theme.WoodTrayBg
import com.example.ui.theme.WoodTrayBorder

@Composable
fun LocalLanLobbyScreen(
    lanState: LanConnectionState,
    disconnectNotice: String?,
    onBack: () -> Unit,
    onHostRoom: (String) -> Unit,
    onDiscoverRooms: () -> Unit,
    onJoinRoom: (String, Int, String) -> Unit,
) {
    BackHandler { onBack() }

    var playerName by remember { mutableStateOf("Campista") }
    var manualIp by remember { mutableStateOf("") }
    var manualPort by remember { mutableStateOf(lanState.port.toString()) }

    CampingBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("lan_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver al menú",
                        tint = InkCharcoal,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CampingPawFlameLogo(modifier = Modifier.size(26.dp))
                    Text(
                        text = "ZONA LOCAL (WI-FI)",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        letterSpacing = 1.sp,
                        color = InkCharcoal,
                    )
                }
                Spacer(modifier = Modifier.size(48.dp))
            }

            // Intro card
            Surface(
                color = CreamCard.copy(alpha = 0.94f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.8.dp, BoxSkyBlue),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(BoxSkyBlue.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Wifi,
                                contentDescription = null,
                                tint = BoxSkyBlue,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "2 teléfonos en el mismo Wi-Fi",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkCharcoal,
                            )
                            Text(
                                text = if (lanState.localIp.isNotEmpty()) {
                                    "Tu IP local: ${lanState.localIp}:${lanState.port}"
                                } else {
                                    "Conéctate a una red Wi-Fi local o zona portátil"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = WoodInkSoft,
                            )
                        }
                    }

                    OutlinedTextField(
                        value = playerName,
                        onValueChange = { if (it.length <= 20) playerName = it },
                        label = { Text("Tu nombre de campista") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BoxSkyBlue,
                            unfocusedBorderColor = WoodTrayBorder,
                            focusedTextColor = InkCharcoal,
                            unfocusedTextColor = InkCharcoal,
                            focusedContainerColor = CreamCard,
                            unfocusedContainerColor = CreamCard,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lan_name_input"),
                    )
                }
            }

            if (!disconnectNotice.isNullOrBlank()) {
                Surface(
                    color = AttackBorder.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, AttackBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = disconnectNotice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AttackBorder,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            if (!lanState.errorMessage.isNullOrBlank()) {
                Surface(
                    color = AttackBorder.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, AttackBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = lanState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AttackBorder,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Host card
            Surface(
                color = CreamCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    width = if (lanState.role == LanRole.HOST && lanState.status == LanStatus.HOSTING) 2.4.dp else 1.4.dp,
                    color = if (lanState.role == LanRole.HOST && lanState.status == LanStatus.HOSTING) GearCarpaBorder else WoodTrayBorder,
                ),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "CREAR SALA LOCAL",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = InkCharcoal,
                    )
                    if (lanState.role == LanRole.HOST && lanState.status == LanStatus.HOSTING) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = GearCarpaBorder,
                                strokeWidth = 2.6.dp,
                            )
                            Text(
                                text = "Esperando rival en el mismo Wi-Fi…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GearCarpaBorder,
                            )
                        }
                        if (lanState.localIp.isNotEmpty()) {
                            Surface(
                                color = GoldBadge.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, InkCharcoal.copy(alpha = 0.25f)),
                            ) {
                                Text(
                                    text = "IP: ${lanState.localIp}  ·  Puerto: ${lanState.port}",
                                    fontFamily = OswaldFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = InkCharcoal,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Crea la partida en tu móvil para que el otro jugador se conecte.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WoodInkSoft,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Button(
                        onClick = { onHostRoom(playerName.ifBlank { "Campista 1" }) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberEmber,
                            contentColor = InkCharcoal,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("lan_host_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Devices,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lanState.role == LanRole.HOST && lanState.status == LanStatus.HOSTING) {
                                "Reiniciar sala"
                            } else {
                                "Crear sala"
                            },
                            fontFamily = OswaldFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        )
                    }
                }
            }

            // Join / Discover card
            Surface(
                color = CreamCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.4.dp, WoodTrayBorder),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "UNIRSE A UNA SALA",
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = InkCharcoal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = onDiscoverRooms,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.4.dp, BoxSkyBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lan_discover_button"),
                    ) {
                        if (lanState.status == LanStatus.DISCOVERING) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = BoxSkyBlue,
                                strokeWidth = 2.2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.WifiFind,
                                contentDescription = null,
                                tint = BoxSkyBlue,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lanState.status == LanStatus.DISCOVERING) {
                                "Buscando salas cercanas…"
                            } else {
                                "Buscar salas en Wi-Fi"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = InkCharcoal,
                        )
                    }

                    if (lanState.discoveredRooms.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            lanState.discoveredRooms.forEach { room ->
                                Surface(
                                    onClick = {
                                        onJoinRoom(room.hostAddress, room.port, playerName.ifBlank { "Campista 2" })
                                    },
                                    color = WoodTrayBg,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.2.dp, DefenseBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("lan_room_${room.port}"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Radar,
                                                contentDescription = null,
                                                tint = DefenseBorder,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Column {
                                                Text(
                                                    text = room.displayName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = InkCharcoal,
                                                )
                                                Text(
                                                    text = "${room.hostAddress}:${room.port}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = WoodInkSoft,
                                                )
                                            }
                                        }
                                        Text(
                                            text = "ENTRAR",
                                            fontFamily = OswaldFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = DefenseBorder,
                                        )
                                    }
                                }
                            }
                        }
                    } else if (lanState.status == LanStatus.DISCOVERING) {
                        Text(
                            text = "Aún no aparecen salas. Asegúrate de que el anfitrión haya pulsado «Crear sala».",
                            style = MaterialTheme.typography.bodySmall,
                            color = WoodInkSoft,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    HorizontalDivider(color = WoodTrayBorder.copy(alpha = 0.5f))

                    Text(
                        text = "O conéctate escribiendo la IP del anfitrión:",
                        style = MaterialTheme.typography.labelMedium,
                        color = WoodInkSoft,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = manualIp,
                            onValueChange = { manualIp = it },
                            label = { Text("IP (ej. 192.168.1.24)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BoxSkyBlue,
                                unfocusedBorderColor = WoodTrayBorder,
                                focusedTextColor = InkCharcoal,
                                unfocusedTextColor = InkCharcoal,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lan_ip_input"),
                        )
                        OutlinedTextField(
                            value = manualPort,
                            onValueChange = { if (it.length <= 5) manualPort = it.filter(Char::isDigit) },
                            label = { Text("Puerto") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BoxSkyBlue,
                                unfocusedBorderColor = WoodTrayBorder,
                                focusedTextColor = InkCharcoal,
                                unfocusedTextColor = InkCharcoal,
                            ),
                            modifier = Modifier
                                .width(92.dp)
                                .testTag("lan_port_input"),
                        )
                    }
                    Button(
                        onClick = {
                            val p = manualPort.toIntOrNull() ?: lanState.port
                            onJoinRoom(manualIp, p, playerName.ifBlank { "Campista 2" })
                        },
                        enabled = lanState.status != LanStatus.CONNECTING,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BoxSkyBlue,
                            contentColor = CreamCard,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lan_connect_ip_button"),
                    ) {
                        if (lanState.status == LanStatus.CONNECTING) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = CreamCard,
                                strokeWidth = 2.4.dp,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Conectando…", style = MaterialTheme.typography.labelLarge)
                        } else {
                            Text(
                                text = "Conectar por IP",
                                fontFamily = OswaldFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}
