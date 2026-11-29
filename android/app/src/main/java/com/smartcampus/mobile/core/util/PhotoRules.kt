package com.smartcampus.mobile.core.util

import androidx.annotation.StringRes
import com.smartcampus.mobile.R

/** Limites partagées avec le backend engagement (voir MAX_PHOTO_CHARS côté Java). */
const val MAX_PHOTO_CHARS = 2_000_000
const val MAX_PHOTO_SIDE = 1024

/** Pure : facteur pour réduire le plus grand côté à MAX_PHOTO_SIDE. */
fun scaleFactor(width: Int, height: Int, maxSide: Int = MAX_PHOTO_SIDE): Double {
    val longest = maxOf(width, height)
    return if (longest <= 0 || longest <= maxSide) 1.0 else maxSide.toDouble() / longest
}

/**
 * Pure : identifiant du message d'erreur d'une photo encodée en base64.
 * On renvoie une ressource (et non une String) pour rester testable en JVM
 * tout en gardant tous les textes dans res/values/strings.xml.
 */
@StringRes
fun photoError(base64: String?, maxChars: Int = MAX_PHOTO_CHARS): Int? = when {
    base64.isNullOrEmpty() -> R.string.error_photo_missing
    base64.length > maxChars -> R.string.error_photo_too_large
    else -> null
}
