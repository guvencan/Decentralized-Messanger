package com.karpat.decentralizedchat.network

import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.ReceiveChannel

/**
 * DiscoveryService
 * - UDP broadcast to port 54545
 * - Announces deviceId and tcp port
 * - Emits discovered peers as DiscoveryEvent
 */
interface DiscoveryService {
    suspend fun start(): Job
    suspend fun stop()
    fun discoveredChannel(): ReceiveChannel<DiscoveryEvent>
}

data class DiscoveryEvent(val deviceId: String, val host: String, val port: Int)
