package com.example.online

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

/**
 * Helper aman untuk mengakses FirebaseAuth tanpa crash `IllegalStateException`
 * ketika APK dibangun tanpa `app/google-services.json` (misalnya build CI sebelum secret disetel).
 */
object FirebaseSafe {
    const val MISSING_CONFIG_MESSAGE =
        "Konfigurasi Firebase (google-services.json) belum terpasang di build APK ini. " +
            "Tambahkan secret GOOGLE_SERVICES_JSON_BASE64 di GitHub lalu build ulang."

    fun ensureInitialized(context: Context): Boolean {
        val appContext = context.applicationContext
        return runCatching {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                true
            } else {
                FirebaseApp.initializeApp(appContext) != null
            }
        }.getOrDefault(false)
    }

    fun authOrNull(context: Context): FirebaseAuth? = runCatching {
        if (ensureInitialized(context)) FirebaseAuth.getInstance() else null
    }.getOrNull()

    fun currentUserOrNull(context: Context? = null): FirebaseUser? = runCatching {
        val auth = if (context != null) {
            authOrNull(context)
        } else {
            FirebaseAuth.getInstance()
        }
        auth?.currentUser
    }.getOrNull()
}
