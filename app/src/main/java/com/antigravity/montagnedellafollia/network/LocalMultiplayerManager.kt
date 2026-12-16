package com.antigravity.montagnedellafollia.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList

data class DiscoveredRoom(
    val name: String,
    val host: String,
    val port: Int
)

class LocalMultiplayerManager(private val context: Context) {

    companion object {
        const val SERVICE_TYPE = "_montagnefollia._tcp."
        const val DEFAULT_PORT = 7777
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val nsdManager: NsdManager? = context.getSystemService(Context.NSD_SERVICE) as? NsdManager

    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var clientWriter: PrintWriter? = null
    private val connectedClients = CopyOnWriteArrayList<ClientHandler>()

    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null

    private val _discoveredRooms = MutableStateFlow<List<DiscoveredRoom>>(emptyList())
    val discoveredRooms: StateFlow<List<DiscoveredRoom>> = _discoveredRooms

    private val _lobbyPlayers = MutableStateFlow<List<String>>(emptyList())
    val lobbyPlayers: StateFlow<List<String>> = _lobbyPlayers

    private val _hostAddressText = MutableStateFlow<String?>(null)
    val hostAddressText: StateFlow<String?> = _hostAddressText

    private val _webUrlText = MutableStateFlow<String?>(null)
    val webUrlText: StateFlow<String?> = _webUrlText

    private val _connectionStatus = MutableStateFlow<String>("Disconnesso")
    val connectionStatus: StateFlow<String> = _connectionStatus

    var onActionReceivedFromClient: ((JSONObject) -> Unit)? = null
    var onStateReceivedFromHost: ((String) -> Unit)? = null
    var onAssignedPlayerName: ((String) -> Unit)? = null
    var currentGameStateProvider: (() -> com.antigravity.montagnedellafollia.model.GameState?)? = null
    var currentGameStateJsonProvider: (() -> String?)? = null

    private var webServer: WebTableServer? = null

    fun addLobbyPlayer(requestedName: String): String {
        val current = _lobbyPlayers.value
        if (current.size >= 5) return requestedName
        var uniqueName = requestedName
        var suffix = 2
        while (current.contains(uniqueName)) {
            uniqueName = "$requestedName $suffix"
            suffix++
        }
        _lobbyPlayers.value = current + uniqueName
        broadcastLobby()
        return uniqueName
    }

    fun startHost(hostPlayerName: String) {
        stopAll()
        _lobbyPlayers.value = listOf(hostPlayerName)
        scope.launch {
            try {
                val server = ServerSocket(DEFAULT_PORT)
                serverSocket = server
                val ip = getLocalIpAddress() ?: "127.0.0.1"
                _hostAddressText.value = "$ip:${server.localPort}"
                _connectionStatus.value = "Host attivo su $ip:${server.localPort}"
                registerNsdService("Montagne-${hostPlayerName.take(8)}", server.localPort)

                val web = WebTableServer(
                    context = context,
                    getLobbyPlayers = { _lobbyPlayers.value },
                    onJoinPlayer = { name -> addLobbyPlayer(name) },
                    getCurrentState = { currentGameStateProvider?.invoke() },
                    getCurrentStateJson = { currentGameStateJsonProvider?.invoke() },
                    onAction = { obj -> onActionReceivedFromClient?.invoke(obj) }
                )
                val webPort = web.start()
                webServer = web
                _webUrlText.value = "http://$ip:$webPort"

                while (!server.isClosed) {
                    val socket = server.accept()
                    val handler = ClientHandler(socket)
                    connectedClients.add(handler)
                    handler.start()
                }
            } catch (e: Exception) {
                if (serverSocket != null) {
                    _connectionStatus.value = "Errore Host: ${e.message}"
                }
            }
        }
    }

    fun broadcastState(stateJson: String) {
        val msg = JSONObject().apply {
            put("type", "STATE")
            put("payload", stateJson)
        }.toString()
        scope.launch {
            connectedClients.forEach { it.send(msg) }
        }
    }

    fun broadcastLobby() {
        val msg = JSONObject().apply {
            put("type", "LOBBY")
            put("players", _lobbyPlayers.value.joinToString("||"))
        }.toString()
        scope.launch {
            connectedClients.forEach { it.send(msg) }
        }
    }

    fun startDiscovery() {
        stopDiscovery()
        _discoveredRooms.value = emptyList()
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {}
            override fun onServiceFound(service: NsdServiceInfo) {
                if (service.serviceType.contains("montagnefollia")) {
                    @Suppress("DEPRECATION")
                    nsdManager?.resolveService(service, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                        override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                            val host = serviceInfo.host?.hostAddress ?: return
                            val room = DiscoveredRoom(serviceInfo.serviceName, host, serviceInfo.port)
                            if (_discoveredRooms.value.none { it.host == room.host && it.port == room.port }) {
                                _discoveredRooms.value = _discoveredRooms.value + room
                            }
                        }
                    })
                }
            }
            override fun onServiceLost(service: NsdServiceInfo) {
                _discoveredRooms.value = _discoveredRooms.value.filterNot { it.name == service.serviceName }
            }
            override fun onDiscoveryStopped(serviceType: String) {}
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {}
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
        }
        discoveryListener = listener
        try {
            nsdManager?.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (_: Exception) {}
    }

    fun stopDiscovery() {
        discoveryListener?.let {
            try { nsdManager?.stopServiceDiscovery(it) } catch (_: Exception) {}
        }
        discoveryListener = null
    }

    fun connectToHost(host: String, port: Int, playerName: String, asCentralTable: Boolean = false) {
        stopAll()
        scope.launch {
            try {
                _connectionStatus.value = "Connessione a $host:$port..."
                val socket = Socket(host, port)
                clientSocket = socket
                val writer = PrintWriter(socket.getOutputStream(), true)
                clientWriter = writer
                _connectionStatus.value = if (asCentralTable) "Tavolo Centrale connesso a $host:$port" else "Connesso a $host:$port"

                // Send JOIN or JOIN_BOARD
                sendActionToHost(JSONObject().apply {
                    put("action", if (asCentralTable) "JOIN_BOARD" else "JOIN")
                    put("playerName", playerName)
                })
                if (!asCentralTable) {
                    onAssignedPlayerName?.invoke(playerName)
                }

                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                while (!socket.isClosed) {
                    val line = reader.readLine() ?: break
                    val obj = JSONObject(line)
                    when (obj.optString("type")) {
                        "LOBBY" -> {
                            val names = obj.optString("players", "").split("||").filter { it.isNotBlank() }
                            _lobbyPlayers.value = names
                        }
                        "STATE" -> {
                            onStateReceivedFromHost?.invoke(obj.getString("payload"))
                        }
                    }
                }
            } catch (e: Exception) {
                _connectionStatus.value = "Disconnesso: ${e.message}"
            }
        }
    }

    fun sendActionToHost(actionJson: JSONObject) {
        scope.launch {
            try {
                clientWriter?.println(actionJson.toString())
            } catch (_: Exception) {}
        }
    }

    fun stopAll() {
        stopDiscovery()
        registrationListener?.let {
            try { nsdManager?.unregisterService(it) } catch (_: Exception) {}
        }
        registrationListener = null
        connectedClients.forEach { it.close() }
        connectedClients.clear()
        try { serverSocket?.close() } catch (_: Exception) {}
        serverSocket = null
        try { clientSocket?.close() } catch (_: Exception) {}
        clientSocket = null
        clientWriter = null
        webServer?.stop()
        webServer = null
        _webUrlText.value = null
        _hostAddressText.value = null
        _connectionStatus.value = "Disconnesso"
    }

    private fun registerNsdService(serviceName: String, port: Int) {
        val serviceInfo = NsdServiceInfo().apply {
            this.serviceName = serviceName
            this.serviceType = SERVICE_TYPE
            this.port = port
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) {}
            override fun onRegistrationFailed(info: NsdServiceInfo, errorCode: Int) {}
            override fun onServiceUnregistered(info: NsdServiceInfo) {}
            override fun onUnregistrationFailed(info: NsdServiceInfo, errorCode: Int) {}
        }
        registrationListener = listener
        try {
            nsdManager?.registerService(serviceInfo, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (_: Exception) {}
    }

    private fun getLocalIpAddress(): String? {
        return try {
            NetworkInterface.getNetworkInterfaces().toList().flatMap { it.inetAddresses.toList() }
                .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }?.hostAddress
        } catch (_: Exception) {
            null
        }
    }

    private inner class ClientHandler(private val socket: Socket) {
        private val writer = PrintWriter(socket.getOutputStream(), true)

        fun start() {
            scope.launch {
                try {
                    val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                    while (!socket.isClosed) {
                        val line = reader.readLine() ?: break
                        val obj = JSONObject(line)
                        if (obj.optString("action") == "JOIN") {
                            val name = obj.optString("playerName", "Esploratore")
                            if (_lobbyPlayers.value.size < 5 && name !in _lobbyPlayers.value) {
                                _lobbyPlayers.value = _lobbyPlayers.value + name
                            }
                            broadcastLobby()
                        } else if (obj.optString("action") == "JOIN_BOARD") {
                            broadcastLobby()
                        } else {
                            onActionReceivedFromClient?.invoke(obj)
                        }
                    }
                } catch (_: Exception) {
                } finally {
                    connectedClients.remove(this@ClientHandler)
                    close()
                }
            }
        }

        fun send(msg: String) {
            try { writer.println(msg) } catch (_: Exception) {}
        }

        fun close() {
            try { socket.close() } catch (_: Exception) {}
        }
    }
}
