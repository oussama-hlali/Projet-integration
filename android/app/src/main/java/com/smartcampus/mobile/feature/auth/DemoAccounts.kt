package com.smartcampus.mobile.feature.auth

/** Comptes autorisés à réinitialiser leur inscription TOTP pour la démo. */
object DemoAccounts {

    const val STUDENT_EMAIL = "ahmed.wardi@campus.tn"
    const val ADMIN_EMAIL = "sami.benali@campus.tn"

    fun isDemo(email: String): Boolean {
        return email.equals(STUDENT_EMAIL, ignoreCase = true) ||
            email.equals(ADMIN_EMAIL, ignoreCase = true)
    }
}
