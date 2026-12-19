package com.mahmoudbashir.androidsecurity.encryption

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.Signature
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey

class EncryptionTest() {
    private val stringKey = "MAHMOUD BASHIR 123456"
    private val plainText = "Hello Mahmoud ! this is a plain text should be encrypted ."
    private val spec = KeyGenParameterSpec.Builder(
        "app_aes_key",
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
    )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build()
    private val key = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        .apply { init(spec) }.generateKey()

    fun encrypt(): ByteArray {
        return CryptoBox.encrypt(key, plainText.toByteArray())
    }

    fun decrypt() {
        CryptoBox.decrypt(key, encrypt())
    }

    object Hashing {
        fun sha256(data: ByteArray): ByteArray =
            MessageDigest.getInstance("SHA-256").digest(data)

        fun hmacSha256(key: SecretKey, data: ByteArray): ByteArray =
            Mac.getInstance("HmacSHA256").run {
                init(key)
                doFinal(data)
            }

        fun sign(privateKey: PrivateKey, payload: ByteArray): ByteArray =
            Signature.getInstance("SHA256withECDSA").run {
                initSign(privateKey)
                update(payload)
                sign()
            }
    }



}