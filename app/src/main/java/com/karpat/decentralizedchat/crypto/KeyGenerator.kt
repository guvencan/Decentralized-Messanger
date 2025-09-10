package com.karpat.decentralizedchat.crypto

object KeyGenerator {
    fun randomBytes(len: Int): ByteArray = kotlin.random.Random.Default.nextBytes(len)
}


data class KeyPairBytes(val publicKey: ByteArray, val privateKey: ByteArray)

data class KeyPair(val publicKey: ByteArray, val privateKey: ByteArray)

data class EncryptedMessage(val iv: ByteArray, val cipherText: ByteArray)