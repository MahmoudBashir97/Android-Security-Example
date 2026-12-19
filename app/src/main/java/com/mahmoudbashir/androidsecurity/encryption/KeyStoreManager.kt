package com.mahmoudbashir.androidsecurity.encryption

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

class KeyStoreManager {
    companion object {
        private const val DATA_KEY_ALIAS = "app_data_key"
    }

    fun getOrCreateDataKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getEntry(DATA_KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)
            ?.let { return it.secretKey }
        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
        )
        val spec = KeyGenParameterSpec.Builder(
            DATA_KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    inner class Test {
        inner class SecureTokenStore(
            private val dataStore: DataStore<Preferences>
        ) {
            private val refreshTokenKey = stringPreferencesKey("refresh_token")

            suspend fun saveRefreshToken(token: String) {
                val encrypted = CryptoBox.encrypt(getOrCreateDataKey(), token.encodeToByteArray())
                dataStore.edit { prefs ->
                    prefs[refreshTokenKey] = Base64.encodeToString(encrypted, Base64.NO_WRAP)
                }
            }

            suspend fun readRefreshToken(): String? {
                val stored = dataStore.data.first()[refreshTokenKey] ?: return null
                return try {
                    CryptoBox.decrypt(getOrCreateDataKey(), Base64.decode(stored, Base64.NO_WRAP))
                        .decodeToString()
                } catch (e: GeneralSecurityException) {
                    clear() // key invalidated or data tampered: force a fresh login
                    null
                }
            }

            suspend fun clear() {
                dataStore.edit { it.remove(refreshTokenKey) }
            }
        }
    }
}

class Example {
    val manager = KeyStoreManager();

    fun test(context: Context, lifecycleOwner: LifecycleOwner) {
        val tokenStore  = manager.Test().SecureTokenStore(context.tokenDataStore)
        lifecycleOwner.lifecycleScope.launch {
            tokenStore .saveRefreshToken("FakeToken")
            val token = tokenStore .readRefreshToken()
           // tokenStore.clear()
        }
    }
}

val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(name = "secure_tokens")