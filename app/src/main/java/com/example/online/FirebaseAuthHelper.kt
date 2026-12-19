package com.example.online

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult
    data object Cancelled : AuthResult
    data class Error(val message: String) : AuthResult
}

object FirebaseAuthHelper {
    private const val TAG = "Auth"

    tailrec fun Context?.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    suspend fun signInWithGoogle(context: Context): AuthResult {
        val activity = context.findActivity()
            ?: return AuthResult.Error("Konteks tampilan tidak tersedia untuk login Google.")

        if (FirebaseSafe.authOrNull(activity) == null) {
            return AuthResult.Error("${FirebaseSafe.MISSING_CONFIG_MESSAGE}\n\n${FirebaseSafe.buildDiagnostics(activity)}")
        }

        val webClientResId = activity.resources.getIdentifier(
            "default_web_client_id",
            "string",
            activity.packageName
        )
        if (webClientResId == 0) {
            Log.e(TAG, "default_web_client_id resource not found for package=${activity.packageName}")
            return AuthResult.Error("${FirebaseSafe.MISSING_CONFIG_MESSAGE}\n\n${FirebaseSafe.buildDiagnostics(activity)}")
        }
        val webClientId = activity.getString(webClientResId).trim()
        if (webClientId.isEmpty()) {
            Log.e(TAG, "default_web_client_id resource is empty")
            return AuthResult.Error(
                "Web Client ID Google belum tersedia di konfigurasi Firebase.\n\n${FirebaseSafe.buildDiagnostics(activity)}"
            )
        }
        val credentialManager = CredentialManager.create(activity)

        // Primary explicit Sign-In with Google flow (one option per GetCredentialRequest)
        val explicitOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val explicitResult = tryCredentialOption(activity, credentialManager, explicitOption)
        if (explicitResult !is InternalCredResult.RetryWithFallback) {
            return mapToAuthResult(activity, explicitResult)
        }

        // Fallback Google ID option allowing all saved Google accounts
        val fallbackOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .build()
        val fallbackResult = tryCredentialOption(activity, credentialManager, fallbackOption)
        val finalResult = if (fallbackResult is InternalCredResult.RetryWithFallback) {
            fallbackResult.lastFailure ?: InternalCredResult.NoCred
        } else {
            fallbackResult
        }
        return mapToAuthResult(activity, finalResult)
    }

    private sealed interface InternalCredResult {
        data class Token(val idToken: String) : InternalCredResult
        data object Cancelled : InternalCredResult
        data object NoCred : InternalCredResult
        data class RetryWithFallback(val lastFailure: InternalCredResult? = null) : InternalCredResult
        data class Failed(val message: String) : InternalCredResult
    }

    private suspend fun tryCredentialOption(
        activity: Activity,
        credentialManager: CredentialManager,
        option: androidx.credentials.CredentialOption
    ): InternalCredResult {
        return try {
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                InternalCredResult.Token(googleCred.idToken)
            } else {
                InternalCredResult.Failed("Kredensial yang dipilih bukan akun Google.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            val raw = (e.errorMessage?.toString() ?: e.message.orEmpty()).trim()
            val detail = if (raw.isNotEmpty()) raw else "Dialog login dibatalkan/ditolak oleh Google Play Services."
            val shaMismatch = FirebaseSafe.getAppSha1(activity)?.let {
                !it.equals(FirebaseSafe.EXPECTED_DEBUG_SHA1, ignoreCase = true)
            } ?: false
            val prefix = if (shaMismatch) {
                "SHA-1 APK ini tidak cocok dengan Firebase sehingga login Google ditolak."
            } else {
                "Login dibatalkan/ditolak: $detail"
            }
            InternalCredResult.Failed(prefix)
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential returned: ${e.message}", e)
            InternalCredResult.RetryWithFallback(InternalCredResult.NoCred)
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.e(TAG, "Credential provider configuration error: ${e.message}", e)
            InternalCredResult.RetryWithFallback(
                InternalCredResult.Failed(formatCredentialError(e.type, e.errorMessage?.toString() ?: e.message.orEmpty()))
            )
        } catch (e: GetCredentialUnsupportedException) {
            Log.e(TAG, "Credential option unsupported: ${e.message}", e)
            InternalCredResult.RetryWithFallback(
                InternalCredResult.Failed(formatCredentialError(e.type, e.errorMessage?.toString() ?: e.message.orEmpty()))
            )
        } catch (e: GetCredentialException) {
            val raw = e.errorMessage?.toString() ?: e.localizedMessage.orEmpty()
            Log.e(TAG, "Google Sign-In failed (${e.type}): $raw", e)
            InternalCredResult.Failed(formatCredentialError(e.type, raw))
        } catch (e: Throwable) {
            Log.e(TAG, "Unexpected Google Sign-In failure", e)
            InternalCredResult.Failed(e.localizedMessage ?: "Terjadi kesalahan saat masuk.")
        }
    }

    private fun formatCredentialError(type: String, rawMessage: String): String {
        val clean = rawMessage.trim()
        return when {
            clean.contains("28444") || clean.contains("developer", ignoreCase = true) || clean.contains("[10]") ->
                "Login Google ditolak konfigurasi Firebase (kemungkinan SHA-1 APK tidak cocok dengan Firebase). Detail: $clean"
            clean.contains("16") || clean.contains("reauth", ignoreCase = true) ->
                "Google Play Services tidak bisa memverifikasi akun ($clean). Pastikan SHA-1 APK cocok & Google Play Services terbaru."
            clean.contains("network", ignoreCase = true) || clean.contains("[7]") ->
                "Koneksi internet bermasalah saat menghubungi Google. Coba lagi."
            clean.isNotEmpty() ->
                "Gagal masuk dengan Google: $clean ($type)"
            else ->
                "Gagal masuk dengan Google ($type)."
        }
    }

    private suspend fun mapToAuthResult(context: Context, res: InternalCredResult): AuthResult {
        return when (res) {
            is InternalCredResult.Token -> {
                try {
                    val auth = FirebaseSafe.authOrNull(context)
                        ?: return AuthResult.Error(FirebaseSafe.MISSING_CONFIG_MESSAGE)
                    val firebaseCred = GoogleAuthProvider.getCredential(res.idToken, null)
                    val authRes = auth.signInWithCredential(firebaseCred).await()
                    val user = authRes.user
                    if (user != null) {
                        AuthResult.Success(user)
                    } else {
                        AuthResult.Error("Gagal memuat data akun Firebase.")
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: FirebaseAuthException) {
                    Log.e(TAG, "Firebase auth failed [${e.errorCode}]: ${e.message}", e)
                    AuthResult.Error(
                        "Autentikasi Firebase gagal [${e.errorCode}]: ${e.localizedMessage ?: "cek konfigurasi Google Sign-In di Firebase."}\n\n${FirebaseSafe.buildDiagnostics(context)}"
                    )
                } catch (e: Throwable) {
                    Log.e(TAG, "Firebase auth failed", e)
                    AuthResult.Error(
                        "${e.localizedMessage ?: "Autentikasi Firebase gagal."}\n\n${FirebaseSafe.buildDiagnostics(context)}"
                    )
                }
            }
            InternalCredResult.Cancelled -> AuthResult.Cancelled
            InternalCredResult.NoCred, is InternalCredResult.RetryWithFallback -> AuthResult.Error(
                "Tidak ada akun Google yang ditemukan di perangkat. Tambahkan akun Google di Pengaturan perangkat untuk Mabar Online.\n\n${FirebaseSafe.buildDiagnostics(context)}"
            )
            is InternalCredResult.Failed -> AuthResult.Error(
                "${res.message}\n\n${FirebaseSafe.buildDiagnostics(context)}"
            )
        }
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            withContext(Dispatchers.Main) {
                try {
                    CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to clear credential state: ${e.message}")
                }
            }
            FirebaseSafe.authOrNull(context)?.signOut()
        }
    }
}
