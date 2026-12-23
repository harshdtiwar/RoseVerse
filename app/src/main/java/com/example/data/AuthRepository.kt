package com.example.data

import android.content.Context

/**
 * Local device AuthHelper delegating strictly to LocalAccountStore (Jetpack DataStore Preferences).
 * Zero Firebase Auth, zero reCAPTCHA timeouts, instant offline-ready Student & Teacher login/signup!
 */
object AuthHelper {

    suspend fun signInWithEmail(
        context: Context,
        email: String,
        password: String,
        expectedRole: String? = null,
        teacherCode: String = ""
    ): Result<LocalAccount> =
        LocalAccountStore.getInstance(context).signIn(email, password, expectedRole, teacherCode)

    suspend fun signUpWithEmail(
        context: Context,
        fullName: String,
        email: String,
        password: String,
        role: String,
        dob: String,
        secretCode: String,
        consentAccepted: Boolean
    ): Result<LocalAccount> =
        LocalAccountStore.getInstance(context).signUp(
            fullName = fullName,
            email = email,
            password = password,
            role = role,
            dob = dob,
            secretCode = secretCode,
            consentAccepted = consentAccepted
        )

    suspend fun resetPassword(
        context: Context,
        email: String,
        verificationValue: String,
        newPassword: String
    ): Result<Unit> =
        LocalAccountStore.getInstance(context).resetPassword(email, verificationValue, newPassword)

    suspend fun signOut(context: Context, onComplete: () -> Unit = {}) {
        LocalAccountStore.getInstance(context).signOut()
        onComplete()
    }
}
