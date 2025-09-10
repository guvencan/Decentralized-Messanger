package com.karpat.decentralizedchat.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WireMessage(
    val type: String,
    val senderId: String,
    val timestamp: Long,
    val payload: String // Base64
)
