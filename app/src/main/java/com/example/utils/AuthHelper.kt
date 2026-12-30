package com.example.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "Auth"
const val SUPER_ADMIN_EMAIL = "hmjewelbd@gmail.com"

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun resolveUserEmail(user: FirebaseUser?): String {
    if (user == null) return ""
    return user.email?.takeIf { it.isNotBlank() }
        ?: user.providerData.firstNotNullOfOrNull { info -> info.email?.takeIf { it.isNotBlank() } }
        ?: ""
}

fun isSuperAdminUser(user: FirebaseUser?): Boolean {
    if (user == null) return false
    val email = resolveUserEmail(user)
    val isGoogleVerified = user.isEmailVerified ||
        user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
    return email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true) && isGoogleVerified
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    if (clientId.isBlank() || clientId.startsWith("000000000000-")) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (signInWithGoogleCredential(cred)) {
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    if (clientId.isBlank() || clientId.startsWith("000000000000-")) {
        onAuthError("Firebase Google Services config missing (add GOOGLE_SERVICES_JSON secret for CI APK builds)")
        return
    }

    // One option per GetCredentialRequest so the bottom sheet stays responsive on API 36+
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = try {
                credentialManager.getCredential(activity, primaryRequest).credential
            } catch (primaryError: GetCredentialException) {
                if (primaryError is NoCredentialException ||
                    primaryError is GetCredentialUnsupportedException ||
                    primaryError is GetCredentialProviderConfigurationException
                ) {
                    Log.w(
                        AUTH_TAG,
                        "Primary SignInWithGoogle flow returned ${primaryError.javaClass.simpleName}; trying GetGoogleIdOption fallback",
                        primaryError
                    )
                    val fallbackOption = GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(clientId)
                        .setAutoSelectEnabled(false)
                        .build()
                    val fallbackRequest = GetCredentialRequest.Builder()
                        .addCredentialOption(fallbackOption)
                        .build()
                    credentialManager.getCredential(activity, fallbackRequest).credential
                } else {
                    throw primaryError
                }
            }

            if (signInWithGoogleCredential(cred)) {
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned by Google.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            // Rethrow coroutine cancellation so Compose unmount never logs as failure
            throw e
        } catch (e: NoCredentialException) {
            Log.w(AUTH_TAG, "No Google credentials found on device: ${e.message}", e)
            onAuthError(
                "ডিভাইসে কোনো Google অ্যাকাউন্ট পাওয়া যায়নি। ফোনের Settings > Google থেকে অ্যাকাউন্ট যোগ করে আবার চেষ্টা করুন।"
            )
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.e(AUTH_TAG, "Credential provider missing or outdated", e)
            onAuthError(
                "Google Play Services আপডেট বা সক্রিয় নেই। Play Store থেকে Google Play Services আপডেট করে পুনরায় চেষ্টা করুন।"
            )
        } catch (e: GetCredentialUnsupportedException) {
            Log.e(AUTH_TAG, "Credential Manager unsupported on this device", e)
            onAuthError(
                "এই ডিভাইসে Google Credential Manager সাপোর্ট বা Google Play Services সক্রিয় নেই।"
            )
        } catch (e: GetCredentialInterruptedException) {
            Log.w(AUTH_TAG, "Google Sign-In interrupted: ${e.message}", e)
            onAuthError("সাইন-ইন মাঝপথে বিঘ্নিত হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।")
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(AUTH_TAG, "Failed to parse Google ID token", e)
            onAuthError("Google ID টোকেন যাচাই করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।")
        } catch (e: FirebaseNetworkException) {
            Log.w(AUTH_TAG, "Network error during Firebase Google auth", e)
            onAuthError("ইন্টারনেট সংযোগ নেই বা ধীরগতির। নেটওয়ার্ক চেক করে আবার চেষ্টা করুন।")
        } catch (e: FirebaseAuthException) {
            Log.e(AUTH_TAG, "Firebase Auth error (${e.errorCode}): ${e.message}", e)
            onAuthError("Firebase লগইন ব্যর্থ (${e.errorCode}): ${e.localizedMessage ?: "পুনরায় চেষ্টা করুন"}")
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In ব্যর্থ হয়েছে। আবার চেষ্টা করুন।")
        }
    }
}

private suspend fun signInWithGoogleCredential(cred: Credential): Boolean {
    if (cred !is CustomCredential || cred.type != TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        return false
    }
    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
    val result = Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
    val user = result.user ?: Firebase.auth.currentUser
    if (user != null) {
        if (user.email.isNullOrBlank()) {
            runCatching { user.reload().await() }
        }
        runCatching { user.getIdToken(false).await() }
    }
    return true
}

fun signOutGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

fun switchGoogleAccount(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state before switch: ${e.message}")
            } finally {
                Firebase.auth.signOut()
            }
        }
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onAuthError = onAuthError,
            scope = scope,
            onAuthCancelled = onAuthCancelled
        )
    }
}
