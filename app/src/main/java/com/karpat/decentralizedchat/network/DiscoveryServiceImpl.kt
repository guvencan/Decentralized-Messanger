package com.karpat.decentralizedchat.network

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.charset.StandardCharsets

class DiscoveryServiceImpl(
    private val deviceId: String,
    private val announcePort: Int = 54545,
    private val tcpPort: Int = 55555
): DiscoveryService {

    private val chan = Channel<DiscoveryEvent>(capacity = 50)
    private var job: Job? = null
    private var socket: DatagramSocket? = null

    override suspend fun start() = withContext(Dispatchers.IO) {
        socket = DatagramSocket().apply { broadcast = true }
        val scope = CoroutineScope(Dispatchers.IO)
        job = scope.launch {
            while (isActive) {
                try {
                    val msg = Json.encodeToString(mapOf("deviceId" to deviceId, "port" to tcpPort))
                    val data = msg.toByteArray(StandardCharsets.UTF_8)
                    val packet = DatagramPacket(data, data.size, InetAddress.getByName("255.255.255.255"), announcePort)
                    socket?.send(packet)
                } catch (_: Exception) { }
                delay(1500)
            }
        }
        // start listening
        scope.launch {
            val buf = ByteArray(1024)
            val listenSocket = DatagramSocket(announcePort)
            while (isActive) {
                val packet = DatagramPacket(buf, buf.size)
                listenSocket.receive(packet)
                val s = String(packet.data, 0, packet.length, StandardCharsets.UTF_8)
                try {
                    val map = Json.parseToJsonElement(s).jsonObject
                    val did = map["deviceId"]?.jsonPrimitive?.content ?: continue
                    val port = map["port"]?.jsonPrimitive?.int ?: continue
                    val host = packet.address.hostAddress
                    if (did != deviceId) {
                        chan.trySend(DiscoveryEvent(did, host, port))
                    }
                } catch (_: Exception) { }
            }
        }
    }

    override suspend fun stop() {
        job?.cancel()
        socket?.close()
        chan.close()
    }

    override fun discoveredChannel(): ReceiveChannel<DiscoveryEvent> = chan
}
