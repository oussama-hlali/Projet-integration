package com.smartcampus.mobile.core.network

import com.google.gson.annotations.SerializedName
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.util.AppStrings

/**
 * Format d’erreur renvoyé par le gateway Spring Boot et services backend.
 */
data class ProblemDetails(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val message: String? = null,
    val error: String? = null,
    @SerializedName("code")
    val code: String? = null
) {

    fun readable(): String {
        return detail?.takeIf { it.isNotBlank() }
            ?: message?.takeIf { it.isNotBlank() }
            ?: title?.takeIf { it.isNotBlank() }
            ?: error?.takeIf { it.isNotBlank() }
            ?: AppStrings.get(R.string.error_server)
    }
}
