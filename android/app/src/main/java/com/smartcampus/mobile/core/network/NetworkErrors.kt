package com.smartcampus.mobile.core.network

import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.util.AppStrings
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException

/**
 * Transforme une erreur réseau en message compréhensible.
 * Le texte garde le préfixe "Service indisponible" mais précise la cause
 * quand elle est connue (serveur lent, connexion coupée, ...).
 */
fun serviceUnavailableMessage(e: IOException): String = when {
    e is SocketTimeoutException ->
        AppStrings.get(R.string.error_service_slow)
    e is ConnectException ->
        AppStrings.get(R.string.error_service_connect)
    e is EOFException ->
        AppStrings.get(R.string.error_service_interrupted)
    e.message?.contains("reset", ignoreCase = true) == true ->
        AppStrings.get(R.string.error_service_interrupted)
    else -> AppStrings.get(R.string.error_service_unavailable)
}
