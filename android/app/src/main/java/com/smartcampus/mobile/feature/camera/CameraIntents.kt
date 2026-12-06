package com.smartcampus.mobile.feature.camera

import android.content.Context
import android.content.Intent

/**
 * Deux façons d'ouvrir la caméra intégrée, sans jamais quitter l'application :
 *  - [explicit] : Intent explicite (classe cible connue) ;
 *  - [implicit] : Intent implicite avec une action custom résolue par notre
 *    propre Activity via le intent-filter du manifeste.
 *
 * Les deux transportent des paramètres (source + identifiant de requête) que
 * l'Activity destinataire relit et réutilise dans son résultat.
 */
object CameraIntents {

    fun explicit(context: Context, source: String, requestId: String = ""): Intent =
        Intent(context, CameraCaptureActivity::class.java).withParams(source, requestId)

    fun implicit(source: String, requestId: String = ""): Intent =
        Intent(CameraCaptureActivity.ACTION_CAPTURE).withParams(source, requestId)

    private fun Intent.withParams(source: String, requestId: String): Intent = apply {
        putExtra(CameraCaptureActivity.EXTRA_SOURCE, source)
        putExtra(CameraCaptureActivity.EXTRA_REQUEST_ID, requestId)
        addCategory(Intent.CATEGORY_DEFAULT)
    }
}
