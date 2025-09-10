package com.karpat.decentralizedchat.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderId: String,
    val recipientId: String?,
    val timestamp: Long,
    val payloadBase64: String,
    val delivered: Boolean = false
)
