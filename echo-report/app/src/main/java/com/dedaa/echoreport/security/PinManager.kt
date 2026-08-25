package com.dedaa.echoreport.security

import android.content.Context
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Guards the patient archive. The PIN itself is never stored: only a salted
 * PBKDF2 hash of it, in the app's private preferences.
 */
class PinManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("echo_lock", Context.MODE_PRIVATE)

    fun isPinSet(): Boolean = !prefs.getString(KEY_HASH, null).isNullOrEmpty()

    fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs.edit()
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hash(pin, salt), Base64.NO_WRAP))
            .apply()
    }

    fun verify(pin: String): Boolean {
        val saltEncoded = prefs.getString(KEY_SALT, null) ?: return false
        val expected = prefs.getString(KEY_HASH, null) ?: return false
        val salt = Base64.decode(saltEncoded, Base64.NO_WRAP)
        val actual = Base64.encodeToString(hash(pin, salt), Base64.NO_WRAP)
        return constantTimeEquals(expected, actual)
    }

    fun biometricEnabled(): Boolean = prefs.getBoolean(KEY_BIOMETRIC, true)

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC, enabled).apply()
    }

    private fun hash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].code xor b[i].code)
        return diff == 0
    }

    private companion object {
        const val KEY_HASH = "pin_hash"
        const val KEY_SALT = "pin_salt"
        const val KEY_BIOMETRIC = "biometric_enabled"
        const val ITERATIONS = 120_000
        const val KEY_LENGTH = 256
    }
}
