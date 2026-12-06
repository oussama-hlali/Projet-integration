package com.smartcampus.mobile.core.util

import android.content.res.Resources
import androidx.annotation.StringRes

/**
 * Accès aux chaînes externalisées depuis les couches non-UI (ViewModel,
 * repository, notifications). Initialisé une seule fois par [SmartCampusApp].
 */
object AppStrings {

    private lateinit var resources: Resources

    fun init(res: Resources) {
        resources = res
    }

    fun get(@StringRes id: Int, vararg args: Any): String =
        if (args.isEmpty()) {
            resources.getString(id)
        } else {
            resources.getString(id, *args)
        }
}
