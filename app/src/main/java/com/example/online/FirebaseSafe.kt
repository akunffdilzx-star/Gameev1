package com.example.online

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import java.security.MessageDigest

/**
 * Helper aman untuk mengakses FirebaseAuth tanpa crash `IllegalStateException`
 * ketika APK dibangun tanpa `app/google-services.json` (misalnya build CI sebelum secret disetel).
 */
object FirebaseSafe {
    const val EXPECTED_DEBUG_SHA1 =
        "34:3D:53:F8:8C:29:45:CF:65:A3:48:84:75:2C:8E:40:66:ED:CB:AB"

    const val MISSING_CONFIG_MESSAGE =
        "Konfigurasi Firebase (google-services.json) belum terpasang di build APK ini. " +
            "Pastikan secret GOOGLE_SERVICES_JSON_BASE64 di GitHub sudah benar lalu build ulang."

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

    @Suppress("DEPRECATION")
    fun getAppSha1(context: Context): String? = runCatching {
        val pm = context.packageManager
        val pkg = context.packageName
        val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
            val signingInfo = info.signingInfo
            val sigs = if (signingInfo?.hasMultipleSigners() == true) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo?.signingCertificateHistory
            }
            sigs?.firstOrNull()?.toByteArray()
        } else {
            val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES)
            info.signatures?.firstOrNull()?.toByteArray()
        } ?: return@runCatching null

        val md = MessageDigest.getInstance("SHA-1")
        md.digest(certBytes).joinToString(":") { "%02X".format(it) }
    }.getOrNull()

    fun buildDiagnostics(context: Context): String {
        val appContext = context.applicationContext
        val firebaseInit = ensureInitialized(appContext)
        val projectId = runCatching {
            if (firebaseInit) FirebaseApp.getInstance().options.projectId else null
        }.getOrNull() ?: "-"
        val webClientResId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName
        )
        val hasWebClient = webClientResId != 0 &&
            runCatching { appContext.getString(webClientResId).isNotBlank() }.getOrDefault(false)
        val sha1 = getAppSha1(appContext) ?: "tidak terbaca"
        val shaStatus = when {
            sha1.equals(EXPECTED_DEBUG_SHA1, ignoreCase = true) -> "COCOK"
            sha1 == "tidak terbaca" -> "TIDAK TERBACA"
            else -> "TIDAK COCOK"
        }
        return buildString {
            append("Info Teknis:\n")
            append("• Package: ${appContext.packageName}\n")
            append("• Firebase: ${if (firebaseInit) "OK ($projectId)" else "BELUM TERPASANG"}\n")
            append("• Web Client ID: ${if (hasWebClient) "OK" else "TIDAK ADA"}\n")
            append("• SHA-1 APK: $sha1 ($shaStatus)")
            if (shaStatus == "TIDAK COCOK") {
                append("\n• SHA-1 seharusnya: $EXPECTED_DEBUG_SHA1")
            }
        }
    }
}
