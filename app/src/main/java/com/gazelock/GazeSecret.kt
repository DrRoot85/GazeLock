package com.gazelock

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Stores only a salted hash of the gaze sequence, keyed by the Android Keystore. */
class GazeSecret(context: Context) {
    private val prefs = context.getSharedPreferences("lock", Context.MODE_PRIVATE)

    val isSet get() = prefs.contains("hash")
    val waitSeconds get() =
        ((prefs.getLong("until", 0) - System.currentTimeMillis() + 999) / 1000).coerceAtLeast(0)

    fun save(moves: List<String>) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs.edit().putString("salt", encode(salt))
            .putString("hash", encode(hash(moves, salt))).apply()
        reset()
    }

    fun verify(moves: List<String>): Boolean {
        if (waitSeconds > 0) return false
        val salt = decode(prefs.getString("salt", "")!!)
        val ok = MessageDigest.isEqual(hash(moves, salt), decode(prefs.getString("hash", "")!!))
        if (ok) reset() else {
            val fails = prefs.getInt("fails", 0) + 1
            // 30 s after the 3rd miss, doubling after each further miss
            val delay = if (fails < 3) 0L else 30_000L shl (fails - 3).coerceAtMost(7)
            prefs.edit().putInt("fails", fails)
                .putLong("until", System.currentTimeMillis() + delay).apply()
        }
        return ok
    }

    fun reset() = prefs.edit().remove("fails").remove("until").apply()
    fun clear() = prefs.edit().clear().apply()

    private fun encode(b: ByteArray) = Base64.encodeToString(b, Base64.NO_WRAP)
    private fun decode(s: String) = Base64.decode(s, Base64.NO_WRAP)

    private fun hash(moves: List<String>, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(moves.joinToString(",").toCharArray(), salt, 100_000, 256)
        val slow = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return Mac.getInstance("HmacSHA256").apply { init(key()) }.doFinal(slow)
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey("gaze", null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore")
            .apply { init(KeyGenParameterSpec.Builder("gaze", KeyProperties.PURPOSE_SIGN).build()) }
            .generateKey()
    }
}
