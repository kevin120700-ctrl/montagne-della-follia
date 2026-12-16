package com.antigravity.montagnedellafollia.network

import android.content.Context
import com.antigravity.montagnedellafollia.R
import com.antigravity.montagnedellafollia.engine.GameEngine
import com.antigravity.montagnedellafollia.model.GameState
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder

class WebTableServer(
    private val context: Context,
    private val getLobbyPlayers: () -> List<String>,
    private val onJoinPlayer: (String) -> String,
    private val getCurrentState: () -> GameState?,
    private val getCurrentStateJson: () -> String?,
    private val onAction: (JSONObject) -> Unit
) {
    companion object {
        const val WEB_PORT = 8080
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var serverSocket: ServerSocket? = null
    private var boardBytesCache: ByteArray? = null
    private var htmlBytesCache: ByteArray? = null

    fun start(): Int {
        stop()
        val server = ServerSocket(WEB_PORT)
        serverSocket = server
        scope.launch {
            while (!server.isClosed) {
                try {
                    val client = server.accept()
                    launch { handleClient(client) }
                } catch (_: Exception) {
                    break
                }
            }
        }
        return server.localPort
    }

    fun stop() {
        try { serverSocket?.close() } catch (_: Exception) {}
        serverSocket = null
    }

    private fun getBoardBytes(): ByteArray {
        boardBytesCache?.let { return it }
        val bytes = context.resources.openRawResource(R.drawable.board_mountain).use { it.readBytes() }
        boardBytesCache = bytes
        return bytes
    }

    private fun getHtmlBytes(): ByteArray {
        htmlBytesCache?.let { return it }
        val bytes = context.assets.open("web_table.html").use { it.readBytes() }
        htmlBytesCache = bytes
        return bytes
    }

    private fun handleClient(socket: Socket) {
        socket.use { s ->
            s.soTimeout = 10000
            val input = BufferedInputStream(s.getInputStream())
            val out = s.getOutputStream()
            val headerLines = mutableListOf<String>()
            val lineBuf = ByteArrayOutputStream()
            while (true) {
                val b = input.read()
                if (b == -1) break
                if (b == '\n'.code) {
                    val line = lineBuf.toString("UTF-8").trimEnd('\r')
                    lineBuf.reset()
                    if (line.isEmpty()) break
                    headerLines.add(line)
                } else {
                    lineBuf.write(b)
                }
            }
            if (headerLines.isEmpty()) return
            val parts = headerLines.first().split(" ")
            if (parts.size < 2) return
            val method = parts[0]
            val fullPath = parts[1]
            val path = fullPath.substringBefore("?")
            val contentLength = headerLines.firstOrNull {
                it.startsWith("Content-Length:", ignoreCase = true)
            }?.substringAfter(":")?.trim()?.toIntOrNull() ?: 0

            val body = if (contentLength > 0) {
                val buf = ByteArray(contentLength)
                var read = 0
                while (read < contentLength) {
                    val n = input.read(buf, read, contentLength - read)
                    if (n <= 0) break
                    read += n
                }
                String(buf, 0, read, Charsets.UTF_8)
            } else ""

            when {
                method == "GET" && path == "/" -> sendResponse(out, "200 OK", "text/html; charset=utf-8", getHtmlBytes())
                method == "GET" && path == "/api/board.jpg" -> sendResponse(out, "200 OK", "image/jpeg", getBoardBytes())
                method == "GET" && path == "/api/state" -> {
                    val state = getCurrentState()
                    val stateJson = getCurrentStateJson()
                    val resp = JSONObject().apply {
                        put("lobbyPlayers", JSONArray(getLobbyPlayers()))
                        put("started", state != null)
                        if (state != null && stateJson != null) {
                            put("state", JSONObject(stateJson))
                            put("availableMoves", JSONArray(GameEngine.getAvailableMoves(state).map { it.id }))
                        }
                    }.toString()
                    sendResponse(out, "200 OK", "application/json; charset=utf-8", resp.toByteArray(Charsets.UTF_8))
                }
                method == "POST" && path == "/api/join" -> {
                    val obj = JSONObject(body)
                    val requestedName = URLDecoder.decode(obj.optString("name", "Esploratore"), "UTF-8").trim().ifBlank { "Esploratore" }
                    val assigned = onJoinPlayer(requestedName)
                    val resp = JSONObject().apply { put("assignedName", assigned) }.toString()
                    sendResponse(out, "200 OK", "application/json; charset=utf-8", resp.toByteArray(Charsets.UTF_8))
                }
                method == "POST" && path == "/api/action" -> {
                    val obj = JSONObject(body)
                    onAction(obj)
                    sendResponse(out, "200 OK", "application/json; charset=utf-8", """{"ok":true}""".toByteArray(Charsets.UTF_8))
                }
                else -> sendResponse(out, "404 Not Found", "text/plain", "Not Found".toByteArray())
            }
        }
    }

    private fun sendResponse(out: OutputStream, status: String, contentType: String, body: ByteArray) {
        val headers = "HTTP/1.1 $status\r\n" +
            "Content-Type: $contentType\r\n" +
            "Content-Length: ${body.size}\r\n" +
            "Cache-Control: no-store\r\n" +
            "Connection: close\r\n\r\n"
        out.write(headers.toByteArray(Charsets.US_ASCII))
        out.write(body)
        out.flush()
    }
}
