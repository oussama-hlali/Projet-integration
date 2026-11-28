package com.smartcampus.mobile.core.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

/**
 * Ouvre l'application cartes installée sur l'appareil avec une geo URI.
 * Aucune clé Google Maps ni dépendance supplémentaire n'est nécessaire.
 */
@Composable
fun MapLink(location: String, modifier: Modifier = Modifier) {
    if (location.isBlank()) return
    val context = LocalContext.current

    WebOutlinedButton(
        onClick = {
            val uri = Uri.parse("geo:0,0?q=${Uri.encode(location)}")
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        },
        modifier = modifier,
    ) {
        Text("Voir sur la carte")
    }
}
