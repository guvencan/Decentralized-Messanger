package com.karpat.decentralizedchat.network

import com.karpat.decentralizedchat.crypto.EncryptedMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow

/**
 * ConnectionService
 * - Listens on TCP port 55555
 * - Opens outbound connections to peers
 * - Sends/receives MessageProtocol frames
 */
interface ConnectionService {
    suspend fun start(): Job?
    suspend fun stop()
    suspend fun connectTo(host: String, port: Int)
    suspend fun sendMessage(peerId: String, payload: ByteArray)
    fun incomingMessages(): Flow<IncomingMessage>
}

data class IncomingMessage(val from: String, val payload: ByteArray)
