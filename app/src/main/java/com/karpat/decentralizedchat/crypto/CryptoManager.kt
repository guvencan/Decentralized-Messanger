package com.karpat.decentralizedchat.crypto

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * CryptoManager
 * - ECDH (Curve25519) key exchange
 * - HKDF(SHA-256) key derivation
 * - AES-GCM encrypt/decrypt
 */
interface CryptoManager {

    val lock: Mutex

    suspend fun generateKeyPair(): KeyPair {
        // TODO: implement Curve25519 keypair generation
        return KeyPair(ByteArray(0), ByteArray(0))
    }

    suspend fun computeSharedSecret(privateKey: ByteArray, peerPublicKey: ByteArray): ByteArray {
        // TODO: implement ECDH shared secret
        return ByteArray(0)
    }

    suspend fun deriveSymmetricKey(sharedSecret: ByteArray, salt: ByteArray? = null): ByteArray {
        // TODO: HKDF
        return ByteArray(32)
    }

    suspend fun encrypt(plain: ByteArray, key: ByteArray, associatedData: ByteArray? = null): EncryptedMessage {
        // TODO: AES-GCM encryption with 12-byte IV
        return EncryptedMessage(ByteArray(0), ByteArray(0))
    }

    suspend fun decrypt(encrypted: EncryptedMessage, key: ByteArray, associatedData: ByteArray? = null): ByteArray {
        // TODO: AES-GCM decryption
        return ByteArray(0)
    }
}


