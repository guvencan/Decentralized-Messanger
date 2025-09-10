package com.karpat.decentralizedchat.crypto

import kotlinx.coroutines.sync.Mutex
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import java.security.KeyFactory
import java.security.spec.X509EncodedKeySpec
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import kotlin.random.Random



class CryptoManagerImpl: CryptoManager {

    private val secureRandom = SecureRandom()
    override val lock: Mutex = Mutex()

    override suspend fun generateKeyPair(): KeyPair {
        val kpg = KeyPairGenerator.getInstance("X25519")
        kpg.initialize(255, secureRandom)
        val kp = kpg.generateKeyPair()
        return KeyPair(kp.public.encoded, kp.private.encoded)
    }

    override suspend fun computeSharedSecret(privateKeyBytes: ByteArray, peerPublicKeyBytes: ByteArray): ByteArray {
        val kf = KeyFactory.getInstance("X25519")
        val pubSpec = X509EncodedKeySpec(peerPublicKeyBytes)
        val pub = kf.generatePublic(pubSpec)
        // Private key reconstruction is platform dependent; use KeyAgreement with encoded form
        val ka = KeyAgreement.getInstance("X25519")
        // For private key, we must use KeyFactory to generate PrivateKey; however encoded format for private may be PKCS8
        // Here we attempt to generate with KeyFactory - in production handle key formats carefully
        val priv = java.security.KeyFactory.getInstance("X25519").generatePrivate(java.security.spec.PKCS8EncodedKeySpec(privateKeyBytes))
        ka.init(priv)
        ka.doPhase(pub, true)
        return ka.generateSecret()
    }

    override suspend fun deriveSymmetricKey(sharedSecret: ByteArray, salt: ByteArray?): ByteArray {
        // HKDF-SHA256
        val saltVal = salt ?: ByteArray(32) { 0.toByte() }
        val prk = hkdfExtract(saltVal, sharedSecret)
        return hkdfExpand(prk, "dec-wifi-chat".toByteArray(), 32)
    }

    private fun hkdfExtract(salt: ByteArray, ikm: ByteArray): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        val key = SecretKeySpec(salt, "HmacSHA256")
        mac.init(key)
        return mac.doFinal(ikm)
    }

    private fun hkdfExpand(prk: ByteArray, info: ByteArray, len: Int): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        val key = SecretKeySpec(prk, "HmacSHA256")
        mac.init(key)
        var t = ByteArray(0)
        var okm = ByteArray(0)
        var i = 1
        while (okm.size < len) {
            mac.update(t)
            mac.update(info)
            mac.update(i.toByte())
            t = mac.doFinal()
            okm += t
            i++
        }
        return okm.copyOf(len)
    }

    override suspend fun encrypt(plain: ByteArray, key: ByteArray, associatedData: ByteArray?): EncryptedMessage {
        val iv = ByteArray(12)
        secureRandom.nextBytes(iv)
        val secretKey = SecretKeySpec(key, "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec)
        if (associatedData != null) cipher.updateAAD(associatedData)
        val cipherText = cipher.doFinal(plain)
        return EncryptedMessage(iv, cipherText)
    }

    override suspend fun decrypt(encrypted: EncryptedMessage, key: ByteArray, associatedData: ByteArray?): ByteArray {
        val secretKey = SecretKeySpec(key, "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(128, encrypted.iv)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
        if (associatedData != null) cipher.updateAAD(associatedData)
        return cipher.doFinal(encrypted.cipherText)
    }
}
