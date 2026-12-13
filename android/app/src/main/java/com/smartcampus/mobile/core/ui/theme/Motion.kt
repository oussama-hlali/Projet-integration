package com.smartcampus.mobile.core.ui.theme

import androidx.compose.animation.core.CubicBezierEasing

/**
 * Échelle de mouvement partagée avec le web
 * (angular-front/src/styles/_tokens.scss, bloc `--motion-*`).
 *
 * Les durées sont en millisecondes. Utiliser les primitives ci-dessous pour
 * toute nouvelle animation ; les valeurs codées en dur dans les écrans plus
 * anciens restent en place jusqu'à leur prochaine retouche.
 *
 * Le réglage système « Supprimer les animations » est respecté
 * automatiquement : Compose met les `tween` à zéro quand l'échelle
 * d'animation du système vaut 0.
 */
object Motion {

    /* Durées */
    const val Instant = 90
    const val Fast = 140
    const val Base = 220
    const val Slow = 360

    /* Courbes */
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Emphasized = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val Exit = CubicBezierEasing(0.4f, 0f, 1f, 1f)
    val Spring = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
}
