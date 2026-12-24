package com.example.game

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket

private const val SERVICE_TYPE = "_camping._tcp."
private const val SERVICE_NAME_PREFIX = "Camping-"
private const val DEFAULT_PORT = 47821
private const val MAX_JSON_LINE_LENGTH = 65_536

enum class LanRole {
    NONE,
    HOST,
    GUEST,
}

enum class LanStatus {
    IDLE,
    HOSTING,
    DISCOVERING,
    CONNECTING,
    CONNECTED,
    ERROR,
}

data class DiscoveredRoom(
    val serviceName: String,
    val displayName: String,
    val hostAddress: String,
    val port: Int,
)

data class LanConnectionState(
    val role: LanRole = LanRole.NONE,
    val status: LanStatus = LanStatus.IDLE,
    val localIp: String = "",
    val port: Int = DEFAULT_PORT,
    val roomName: String = "",
    val discoveredRooms: List<DiscoveredRoom> = emptyList(),
    val peerName: String? = null,
    val errorMessage: String? = null,
)

sealed interface LanIncomingEvent {
    data class PeerJoined(val peerName: String) : LanIncomingEvent
    data class StateReceived(val state: CampingUiState) : LanIncomingEvent
    data class GuestAction(
        val action: String,
        val cardId: Int? = null,
        val targetGear: GearType? = null,
        val cardIds: List<Int> = emptyList(),
    ) : LanIncomingEvent
    data class Disconnected(val reason: String) : LanIncomingEvent
}

/**
 * Local Wi-Fi / LAN multiplayer transport using Android NsdManager (mDNS) discovery
 * and newline-delimited JSON messages over a TCP socket.
 */
class LocalLanSession(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onEvent: (LanIncomingEvent) -> Unit,
) {
    private val _state = MutableStateFlow(LanConnectionState(localIp = findLocalIpv4()))
    val state: StateFlow<LanConnectionState> = _state.asStateFlow()

    private val nsdManager: NsdManager? =
        context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private val wifiManager: WifiManager? =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var writer: BufferedWriter? = null
    private var readerJob: Job? = null
    private var acceptJob: Job? = null
    private var multicastLock: WifiManager.MulticastLock? = null
    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null

    fun refreshLocalIp() {
        _state.update { it.copy(localIp = findLocalIpv4()) }
    }

    fun startHosting(hostDisplayName: String) {
        stopAll()
        val ip = findLocalIpv4()
        val safeName = hostDisplayName.trim().ifEmpty { "Campista 1" }.take(20)
        _state.update {
            LanConnectionState(
                role = LanRole.HOST,
                status = LanStatus.HOSTING,
                localIp = ip,
                port = DEFAULT_PORT,
                roomName = safeName,
            )
        }

        acceptJob = scope.launch(Dispatchers.IO) {
            try {
                val server = try {
                    ServerSocket(DEFAULT_PORT)
                } catch (_: Exception) {
                    ServerSocket(0)
                }
                serverSocket = server
                val boundPort = server.localPort
                _state.update { it.copy(port = boundPort, status = LanStatus.HOSTING, errorMessage = null) }
                registerNsdService(safeName, boundPort)

                val accepted = server.accept()
                clientSocket = accepted
                unregisterNsdService()
                attachSocket(accepted, isHost = true, localName = safeName)
            } catch (e: Exception) {
                if (_state.value.status != LanStatus.IDLE && _state.value.status != LanStatus.CONNECTED) {
                    _state.update {
                        it.copy(
                            status = LanStatus.ERROR,
                            errorMessage = "No se pudo crear la sala local (${e.message ?: "error de red"}).",
                        )
                    }
                }
            }
        }
    }

    fun startDiscovery() {
        if (_state.value.role == LanRole.HOST && _state.value.status == LanStatus.HOSTING) return
        stopDiscoveryOnly()
        val ip = findLocalIpv4()
        _state.update {
            it.copy(
                role = LanRole.GUEST,
                status = LanStatus.DISCOVERING,
                localIp = ip,
                discoveredRooms = emptyList(),
                errorMessage = null,
            )
        }

        try {
            multicastLock = wifiManager?.createMulticastLock("camping_lan_discovery")?.apply {
                setReferenceCounted(false)
                acquire()
            }
            val listener = object : NsdManager.DiscoveryListener {
                override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) {
                    _state.update {
                        it.copy(
                            status = LanStatus.ERROR,
                            errorMessage = "Búsqueda local no disponible. Puedes ingresar la IP manualmente.",
                        )
                    }
                }

                override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) = Unit
                override fun onDiscoveryStarted(serviceType: String?) = Unit
                override fun onDiscoveryStopped(serviceType: String?) = Unit

                override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                    if (!serviceInfo.serviceType.contains("_camping._tcp")) return
                    if (!serviceInfo.serviceName.startsWith(SERVICE_NAME_PREFIX)) return
                    @Suppress("DEPRECATION")
                    nsdManager?.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(info: NsdServiceInfo?, errorCode: Int) = Unit

                        override fun onServiceResolved(resolved: NsdServiceInfo) {
                            @Suppress("DEPRECATION")
                            val hostIp = resolved.host?.hostAddress ?: return
                            val display = resolved.serviceName.removePrefix(SERVICE_NAME_PREFIX)
                                .ifBlank { "Sala Camping" }
                            val room = DiscoveredRoom(
                                serviceName = resolved.serviceName,
                                displayName = display,
                                hostAddress = hostIp,
                                port = resolved.port,
                            )
                            _state.update { cur ->
                                val filtered = cur.discoveredRooms.filterNot {
                                    it.hostAddress == room.hostAddress && it.port == room.port
                                }
                                cur.copy(discoveredRooms = filtered + room)
                            }
                        }
                    })
                }

                override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                    _state.update { cur ->
                        cur.copy(
                            discoveredRooms = cur.discoveredRooms.filterNot {
                                it.serviceName == serviceInfo.serviceName
                            }
                        )
                    }
                }
            }
            discoveryListener = listener
            nsdManager?.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    status = LanStatus.ERROR,
                    errorMessage = "No se pudo iniciar la búsqueda. Usa la conexión por IP.",
                )
            }
        }
    }

    fun connectToHost(hostIp: String, port: Int = DEFAULT_PORT, guestDisplayName: String) {
        val cleanedHost = hostIp.trim()
        if (cleanedHost.isEmpty()) {
            _state.update { it.copy(status = LanStatus.ERROR, errorMessage = "Escribe la IP del anfitrión.") }
            return
        }
        val safePort = if (port in 1024..65535) port else DEFAULT_PORT
        val safeName = guestDisplayName.trim().ifEmpty { "Campista 2" }.take(20)
        stopDiscoveryOnly()
        closeSocketsOnly()
        _state.update {
            it.copy(
                role = LanRole.GUEST,
                status = LanStatus.CONNECTING,
                errorMessage = null,
            )
        }

        acceptJob = scope.launch(Dispatchers.IO) {
            try {
                val socket = Socket()
                socket.connect(InetSocketAddress(cleanedHost, safePort), 5000)
                clientSocket = socket
                attachSocket(socket, isHost = false, localName = safeName)
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        status = LanStatus.ERROR,
                        errorMessage = "No se pudo conectar a $cleanedHost:$safePort. Revisa que ambos estén en el mismo Wi-Fi.",
                    )
                }
            }
        }
    }

    private fun attachSocket(socket: Socket, isHost: Boolean, localName: String) {
        socket.tcpNoDelay = true
        writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))
        sendRawJson(JSONObject().apply {
            put("type", "HELLO")
            put("name", localName)
        })
        _state.update { it.copy(status = LanStatus.CONNECTED, errorMessage = null) }

        readerJob = scope.launch(Dispatchers.IO) {
            try {
                val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
                while (true) {
                    val line = reader.readLine() ?: break
                    if (line.length > MAX_JSON_LINE_LENGTH) continue
                    val json = runCatching { JSONObject(line) }.getOrNull() ?: continue
                    when (json.optString("type")) {
                        "HELLO" -> {
                            val peer = json.optString("name").trim().ifEmpty {
                                if (isHost) "Campista 2" else "Campista 1"
                            }.take(20)
                            _state.update { it.copy(peerName = peer) }
                            onEvent(LanIncomingEvent.PeerJoined(peer))
                        }
                        "STATE" -> {
                            if (!isHost) {
                                val payload = json.optJSONObject("state") ?: continue
                                CampingStateCodec.fromJson(payload)?.let { decoded ->
                                    onEvent(LanIncomingEvent.StateReceived(decoded))
                                }
                            }
                        }
                        "ACTION" -> {
                            if (isHost) {
                                val action = json.optString("action")
                                val cardId = if (json.has("cardId") && !json.isNull("cardId")) json.optInt("cardId") else null
                                val targetGear = json.optString("targetGear").takeIf { it.isNotBlank() }?.let { gtName ->
                                    runCatching { GearType.valueOf(gtName) }.getOrNull()
                                }
                                val cardIdsArr = json.optJSONArray("cardIds")
                                val cardIds = if (cardIdsArr != null) {
                                    (0 until cardIdsArr.length()).map { cardIdsArr.optInt(it) }
                                } else emptyList()
                                onEvent(LanIncomingEvent.GuestAction(action, cardId, targetGear, cardIds))
                            }
                        }
                        "LEAVE" -> break
                    }
                }
            } catch (_: Exception) {
                // Socket closed or interrupted
            } finally {
                val wasConnected = _state.value.status == LanStatus.CONNECTED
                closeSocketsOnly()
                if (wasConnected) {
                    _state.update { it.copy(status = LanStatus.IDLE, peerName = null) }
                    onEvent(LanIncomingEvent.Disconnected("El otro campista se desconectó."))
                }
            }
        }
    }

    fun sendGameState(state: CampingUiState) {
        if (_state.value.role != LanRole.HOST || _state.value.status != LanStatus.CONNECTED) return
        scope.launch(Dispatchers.IO) {
            val packet = JSONObject().apply {
                put("type", "STATE")
                put("state", CampingStateCodec.toJson(state))
            }
            sendRawJson(packet)
        }
    }

    fun sendGuestAction(
        action: String,
        cardId: Int? = null,
        targetGear: GearType? = null,
        cardIds: List<Int> = emptyList(),
    ) {
        if (_state.value.role != LanRole.GUEST || _state.value.status != LanStatus.CONNECTED) return
        scope.launch(Dispatchers.IO) {
            val packet = JSONObject().apply {
                put("type", "ACTION")
                put("action", action)
                if (cardId != null) put("cardId", cardId)
                if (targetGear != null) put("targetGear", targetGear.name)
                if (cardIds.isNotEmpty()) put("cardIds", JSONArray(cardIds))
            }
            sendRawJson(packet)
        }
    }

    private fun sendRawJson(json: JSONObject) {
        try {
            val w = writer ?: return
            synchronized(this) {
                w.write(json.toString())
                w.newLine()
                w.flush()
            }
        } catch (_: Exception) {
            // Reader coroutine handles disconnect cleanup
        }
    }

    private fun registerNsdService(hostName: String, port: Int) {
        val safeService = hostName.replace(Regex("[^A-Za-z0-9 _-]"), "").trim().ifEmpty { "Campista" }
        val info = NsdServiceInfo().apply {
            serviceName = "$SERVICE_NAME_PREFIX$safeService"
            serviceType = SERVICE_TYPE
            setPort(port)
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(serviceInfo: NsdServiceInfo?) = Unit
            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) = Unit
            override fun onServiceUnregistered(serviceInfo: NsdServiceInfo?) = Unit
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) = Unit
        }
        registrationListener = listener
        runCatching { nsdManager?.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener) }
    }

    private fun unregisterNsdService() {
        registrationListener?.let { runCatching { nsdManager?.unregisterService(it) } }
        registrationListener = null
    }

    private fun stopDiscoveryOnly() {
        discoveryListener?.let { runCatching { nsdManager?.stopServiceDiscovery(it) } }
        discoveryListener = null
        runCatching { multicastLock?.release() }
        multicastLock = null
    }

    private fun closeSocketsOnly() {
        readerJob?.cancel()
        readerJob = null
        acceptJob?.cancel()
        acceptJob = null
        synchronized(this) {
            runCatching { writer?.close() }
            writer = null
        }
        runCatching { clientSocket?.close() }
        clientSocket = null
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    fun sendLeaveAndStop() {
        val wasConnected = _state.value.status == LanStatus.CONNECTED
        if (wasConnected) {
            runCatching { sendRawJson(JSONObject().put("type", "LEAVE")) }
        }
        stopAll()
    }

    fun stopAll() {
        unregisterNsdService()
        stopDiscoveryOnly()
        closeSocketsOnly()
        _state.update { LanConnectionState(localIp = findLocalIpv4()) }
    }

    private fun findLocalIpv4(): String {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return ""
            for (ni in interfaces) {
                if (!ni.isUp || ni.isLoopback) continue
                for (addr in ni.inetAddresses) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val host = addr.hostAddress ?: continue
                        if (host.startsWith("192.168.") || host.startsWith("10.") || host.startsWith("172.")) {
                            return host
                        }
                    }
                }
            }
            ""
        } catch (_: Exception) {
            ""
        }
    }
}

private object CampingStateCodec {
    fun toJson(state: CampingUiState): JSONObject = JSONObject().apply {
        put("phase", state.phase.name)
        put("activePlayerIndex", state.activePlayerIndex)
        put("turnNumber", state.turnNumber)
        put("winnerIndex", state.winnerIndex ?: JSONObject.NULL)
        put("scoreP1", state.scoreP1)
        put("scoreP2", state.scoreP2)
        put("deckReshuffledTick", state.deckReshuffledTick)
        put("discardedThisTurn", state.discardedThisTurn)
        put("nextMotionId", state.nextMotionId)
        put("players", JSONArray().apply {
            state.players.forEach { put(playerToJson(it)) }
        })
        put("deck", cardsToJson(state.deck))
        put("discardPile", cardsToJson(state.discardPile))
        put("log", JSONArray().apply {
            state.log.takeLast(30).forEach { entry ->
                put(JSONObject().apply {
                    put("id", entry.id)
                    put("turnNumber", entry.turnNumber)
                    put("message", entry.message)
                    put("tone", entry.tone.name)
                })
            }
        })
        state.lastBanner?.let { banner ->
            put("lastBanner", JSONObject().apply {
                put("id", banner.id)
                put("text", banner.text)
                put("tone", banner.tone.name)
            })
        }
        put("recentMotions", JSONArray().apply {
            state.recentMotions.takeLast(10).forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("cardId", m.card.id)
                    put("cardKind", m.card.kind.name)
                    put("actorIndex", m.actorIndex)
                    put("kind", m.kind.name)
                    if (m.gearType != null) put("gearType", m.gearType.name)
                    put("targetIsRivalOfActor", m.targetIsRivalOfActor)
                })
            }
        })
    }

    fun fromJson(json: JSONObject): CampingUiState? = runCatching {
        val playersJson = json.getJSONArray("players")
        val players = (0 until playersJson.length()).map { playerFromJson(playersJson.getJSONObject(it)) }
        val logJson = json.optJSONArray("log") ?: JSONArray()
        val log = (0 until logJson.length()).map {
            val o = logJson.getJSONObject(it)
            GameLogEntry(
                id = o.getInt("id"),
                turnNumber = o.getInt("turnNumber"),
                message = o.getString("message"),
                tone = runCatching { LogTone.valueOf(o.getString("tone")) }.getOrDefault(LogTone.NEUTRAL),
            )
        }
        val banner = json.optJSONObject("lastBanner")?.let { b ->
            FeedbackBanner(
                id = b.getInt("id"),
                text = b.getString("text"),
                tone = runCatching { LogTone.valueOf(b.getString("tone")) }.getOrDefault(LogTone.SYSTEM),
            )
        }
        val motionsJson = json.optJSONArray("recentMotions") ?: JSONArray()
        val motions = (0 until motionsJson.length()).mapNotNull { i ->
            val o = motionsJson.getJSONObject(i)
            val kind = runCatching { CardKind.valueOf(o.getString("cardKind")) }.getOrNull() ?: return@mapNotNull null
            val motionKind = runCatching { CardMotionKind.valueOf(o.getString("kind")) }.getOrNull() ?: return@mapNotNull null
            val gt = o.optString("gearType").takeIf { it.isNotBlank() }?.let {
                runCatching { GearType.valueOf(it) }.getOrNull()
            }
            CardMotionEvent(
                id = o.getInt("id"),
                card = CampingCard(id = o.getInt("cardId"), kind = kind),
                actorIndex = o.getInt("actorIndex"),
                kind = motionKind,
                gearType = gt,
                targetIsRivalOfActor = o.optBoolean("targetIsRivalOfActor", false),
            )
        }
        val rawPhase = runCatching { GamePhase.valueOf(json.getString("phase")) }.getOrDefault(GamePhase.PLAYER_TURN)
        val winnerIdx = if (json.isNull("winnerIndex")) null else json.optInt("winnerIndex")

        CampingUiState(
            mode = GameMode.LOCAL_LAN,
            phase = if (rawPhase == GamePhase.VICTORY) GamePhase.VICTORY else GamePhase.PLAYER_TURN,
            players = players,
            activePlayerIndex = json.getInt("activePlayerIndex").coerceIn(0, 1),
            localPlayerIndex = 1,
            deck = cardsFromJson(json.optJSONArray("deck")),
            discardPile = cardsFromJson(json.optJSONArray("discardPile")),
            turnNumber = json.getInt("turnNumber"),
            log = log,
            winnerIndex = winnerIdx,
            lastBanner = banner,
            scoreP1 = json.optInt("scoreP1", 0),
            scoreP2 = json.optInt("scoreP2", 0),
            deckReshuffledTick = json.optInt("deckReshuffledTick", 0),
            discardedThisTurn = json.optInt("discardedThisTurn", 0),
            recentMotions = motions,
            nextMotionId = json.optInt("nextMotionId", 1),
        )
    }.getOrNull()

    private fun playerToJson(p: PlayerBoard): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("name", p.name)
        put("isBot", p.isBot)
        put("hand", cardsToJson(p.hand))
        put("gear", JSONObject().apply {
            p.gear.forEach { (gt, card) ->
                put(gt.name, JSONObject().put("id", card.id).put("kind", card.kind.name))
            }
        })
        put("protections", JSONObject().apply {
            p.protections.forEach { (gt, cards) -> put(gt.name, cardsToJson(cards)) }
        })
        put("attacks", JSONObject().apply {
            p.attacks.forEach { (gt, cards) -> put(gt.name, cardsToJson(cards)) }
        })
    }

    private fun playerFromJson(json: JSONObject): PlayerBoard {
        val gearMap = mutableMapOf<GearType, CampingCard>()
        json.optJSONObject("gear")?.let { gObj ->
            GearType.entries.forEach { gt ->
                gObj.optJSONObject(gt.name)?.let { cObj ->
                    val kind = runCatching { CardKind.valueOf(cObj.getString("kind")) }.getOrNull()
                    if (kind != null) gearMap[gt] = CampingCard(cObj.getInt("id"), kind)
                }
            }
        }
        val protMap = mutableMapOf<GearType, List<CampingCard>>()
        json.optJSONObject("protections")?.let { pObj ->
            GearType.entries.forEach { gt ->
                val list = cardsFromJson(pObj.optJSONArray(gt.name))
                if (list.isNotEmpty()) protMap[gt] = list
            }
        }
        val atkMap = mutableMapOf<GearType, List<CampingCard>>()
        json.optJSONObject("attacks")?.let { aObj ->
            GearType.entries.forEach { gt ->
                val list = cardsFromJson(aObj.optJSONArray(gt.name))
                if (list.isNotEmpty()) atkMap[gt] = list
            }
        }
        return PlayerBoard(
            id = json.getInt("id"),
            name = json.getString("name"),
            isBot = json.optBoolean("isBot", false),
            gear = gearMap,
            protections = protMap,
            attacks = atkMap,
            hand = cardsFromJson(json.optJSONArray("hand")),
        )
    }

    private fun cardsToJson(cards: List<CampingCard>): JSONArray = JSONArray().apply {
        cards.forEach { put(JSONObject().put("id", it.id).put("kind", it.kind.name)) }
    }

    private fun cardsFromJson(arr: JSONArray?): List<CampingCard> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val kind = runCatching { CardKind.valueOf(o.getString("kind")) }.getOrNull() ?: return@mapNotNull null
            CampingCard(id = o.getInt("id"), kind = kind)
        }
    }
}
