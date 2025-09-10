package com.karpat.decentralizedchat.network

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import java.net.ServerSocket
import java.net.Socket
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter

class ConnectionServiceImpl(
    private val listenPort: Int = 55555
): ConnectionService {

    private val incoming = MutableSharedFlow<IncomingMessage>(replay = 50)
    private var serverScope: CoroutineScope? = null
    private var serverSocket: ServerSocket? = null

    override suspend fun start() = withContext(Dispatchers.IO) {
        serverScope = CoroutineScope(Dispatchers.IO)
        serverSocket = ServerSocket(listenPort)
        serverScope?.launch {
            while (!serverSocket!!.isClosed) {
                val client = serverSocket!!.accept()
                handleClient(client)
            }
        }
    }

    private fun handleClient(socket: Socket) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val data = line ?: continue
                    // For simplicity payload is raw base64/plain JSON -> deliver as bytes
                    incoming.emit(IncomingMessage(socket.inetAddress.hostAddress, data.toByteArray()))
                }
            } catch (_: Exception) { } finally {
                try { socket.close() } catch (_: Exception) { }
            }
        }
    }

    override suspend fun stop() {
        serverSocket?.close()
    }

    override suspend fun connectTo(host: String, port: Int) = withContext(Dispatchers.IO) {
        // no-op: connect on demand in sendMessage
    }

    override suspend fun sendMessage(peerId: String, payload: ByteArray) = withContext(Dispatchers.IO) {
        // payload is expected to be newline-delimited JSON
        val parts = String(payload).split("|", limit=2)
        val host = parts.getOrNull(0) ?: return@withContext
        val body = parts.getOrNull(1) ?: return@withContext
        var socket: Socket? = null
        try {
            socket = Socket(host, listenPort)
            val out = PrintWriter(socket.getOutputStream(), true)
            out.println(body)
            out.flush()
        } catch (_: Exception) {
        } finally {
            try { socket?.close() } catch (_: Exception) {}
        }
    }

    override fun incomingMessages() = incoming.asSharedFlow()
}
