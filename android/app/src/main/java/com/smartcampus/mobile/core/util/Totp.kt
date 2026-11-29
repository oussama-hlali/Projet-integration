package com.smartcampus.mobile.core.util

import java.nio.ByteBuffer
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Helper TOTP minimal, identique à l'algorithme du backend `Totp.java`.
 *
 * Il sert uniquement au mode démo : le secret affiché par `/auth/mfa/setup`
 * permet de calculer le même code que l'application d'authentification, sans
 * scanner le QR code et sans dépendance supplémentaire. Le secret n'est jamais
 * stocké ici.
 */
object Totp {

    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
    private const val PERIOD_SECONDS = 30L
    private const val DIGITS = 6
    private const val MODULUS = 1_000_000

    /** Code valable pour la fenêtre de 30 secondes courante. */
    fun currentCode(secret: String): String {
        if (secret.isBlank()) return ""
        val timeStep = System.currentTimeMillis() / 1000 / PERIOD_SECONDS
        return code(secret, timeStep)
    }

    /**
     * RFC 6238 : HMAC-SHA1(key, 8 octets du pas de temps), dynamic truncation,
     * puis 6 chiffres. [timeStep] est `unixSeconds / 30`.
     */
    fun code(secret: String, timeStep: Long): String {
        val key = base32Decode(secret)
        require(key.isNotEmpty()) { "Secret TOTP invalide" }

        val message = ByteBuffer.allocate(8).putLong(timeStep).array()
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(key, "HmacSHA1"))
        val hash = mac.doFinal(message)

        val offset = hash[hash.size - 1].toInt() and 0x0F
        val binary = ((hash[offset].toInt() and 0x7F) shl 24) or
            ((hash[offset + 1].toInt() and 0xFF) shl 16) or
            ((hash[offset + 2].toInt() and 0xFF) shl 8) or
            (hash[offset + 3].toInt() and 0xFF)

        return (binary % MODULUS).toString().padStart(DIGITS, '0')
    }

    /** Base32 classique A-Z2-7, avec ou sans '=', en minuscules ou majuscules. */
    private fun base32Decode(input: String): ByteArray {
        val clean = input.uppercase().filter { it in ALPHABET }
        var buffer = 0
        var bitsLeft = 0
        val output = ByteArray(clean.length * 5 / 8)
        var index = 0

        for (char in clean) {
            val value = ALPHABET.indexOf(char)
            if (value < 0) continue

            buffer = (buffer shl 5) or value
            bitsLeft += 5
            if (bitsLeft >= 8) {
                output[index++] = ((buffer shr (bitsLeft - 8)) and 0xFF).toByte()
                bitsLeft -= 8
            }
        }
        return output.copyOf(index)
    }
}
