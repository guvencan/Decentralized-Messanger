package com.karpat.decentralizedchat.data

import kotlinx.coroutines.flow.Flow

class MessageRepository(private val dao: MessageDao) {
    suspend fun saveOutgoing(senderId: String, recipientId: String?, payloadBase64: String) {
        val entity = MessageEntity(senderId = senderId, recipientId = recipientId, timestamp = System.currentTimeMillis(), payloadBase64 = payloadBase64)
        dao.insert(entity)
    }

    fun observeMessages(): Flow<List<MessageEntity>> = dao.observeAll()
}
