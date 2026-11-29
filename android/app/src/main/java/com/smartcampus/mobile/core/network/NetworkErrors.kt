package com.smartcampus.mobile.core.network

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
        "Service indisponible (serveur trop lent à répondre, réessayez)"
    e is ConnectException ->
        "Service indisponible (connexion impossible)"
    e is EOFException ->
        "Service indisponible (connexion interrompue)"
    e.message?.contains("reset", ignoreCase = true) == true ->
        "Service indisponible (connexion interrompue)"
    else -> "Service indisponible"
}
