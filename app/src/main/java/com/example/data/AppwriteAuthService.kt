package com.example.data

import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.activity.ComponentActivity
import io.appwrite.ID
import io.appwrite.enums.OAuthProvider
import io.appwrite.exceptions.AppwriteException
import io.appwrite.services.Account
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

data class AppwriteAuthUser(
    val uid: String,
    val email: String,
    val name: String,
    val provider: String,
    val emailVerified: Boolean
)

data class PendingEmailVerification(
    val userId: String,
    val tokenId: String,
    val email: String = ""
)

internal tailrec fun Context?.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}

class AppwriteAuthService(
    private val account: Account
) {
    private val _authState = MutableStateFlow<AppwriteAuthUser?>(null)
    val authState: StateFlow<AppwriteAuthUser?> = _authState.asStateFlow()

    private val _isCheckingSession = MutableStateFlow(true)
    val isCheckingSession: StateFlow<Boolean> = _isCheckingSession.asStateFlow()

    suspend fun checkCurrentSession() {
        if (!AppwriteClientProvider.isConfigured) {
            _authState.value = null
            _isCheckingSession.value = false
            return
        }
        _isCheckingSession.value = true
        try {
            val user = account.get()
            _authState.value = AppwriteAuthUser(
                uid = user.id,
                email = user.email,
                name = user.name.ifBlank { user.email.substringBefore("@").ifBlank { "Driver" } },
                provider = "Appwrite",
                emailVerified = user.emailVerification
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _authState.value = null
        } finally {
            _isCheckingSession.value = false
        }
    }

    suspend fun signInWithEmailPassword(
        email: String,
        password: String
    ): Result<AppwriteAuthUser> {
        if (!AppwriteClientProvider.isConfigured) {
            return Result.failure(IllegalStateException("Appwrite Project ID is not configured in AI Studio Secrets."))
        }
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your email and password."))
        }
        return try {
            try {
                account.deleteSession("current")
            } catch (_: Exception) {
                // No pre-existing active session
            }
            account.createEmailPasswordSession(email = cleanEmail, password = password)
            val user = account.get()
            val mapped = AppwriteAuthUser(
                uid = user.id,
                email = user.email,
                name = user.name.ifBlank { cleanEmail.substringBefore("@").ifBlank { "Driver" } },
                provider = "Email",
                emailVerified = user.emailVerification
            )
            _authState.value = mapped
            Result.success(mapped)
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppwriteException) {
            Log.e(TAG, "Email/password sign-in failed: ${e.message}", e)
            Result.failure(Exception(e.message ?: "Sign in failed."))
        } catch (e: Exception) {
            Log.e(TAG, "Email/password sign-in failed", e)
            Result.failure(e)
        }
    }

    suspend fun registerAndSendVerificationCode(
        username: String,
        email: String,
        password: String
    ): Result<PendingEmailVerification> {
        if (!AppwriteClientProvider.isConfigured) {
            return Result.failure(IllegalStateException("Appwrite Project ID is not configured in AI Studio Secrets."))
        }
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()
        if (cleanUsername.length < 2) {
            return Result.failure(IllegalArgumentException("Username must be at least 2 characters."))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 8) {
            return Result.failure(IllegalArgumentException("Password must be at least 8 characters for Appwrite."))
        }
        return try {
            val created = account.create(
                userId = ID.unique(),
                email = cleanEmail,
                password = password,
                name = cleanUsername.take(30)
            )
            val token = account.createEmailToken(
                userId = created.id,
                email = cleanEmail
            )
            Result.success(PendingEmailVerification(userId = token.userId, tokenId = token.id, email = cleanEmail))
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppwriteException) {
            Log.e(TAG, "Account creation / email code failed: ${e.message}", e)
            Result.failure(Exception(e.message ?: "Unable to create account."))
        } catch (e: Exception) {
            Log.e(TAG, "Account creation / email code failed", e)
            Result.failure(e)
        }
    }

    suspend fun sendEmailOtpCode(
        email: String,
        userId: String = ID.unique()
    ): Result<PendingEmailVerification> {
        if (!AppwriteClientProvider.isConfigured) {
            return Result.failure(IllegalStateException("Appwrite Project ID is not configured in AI Studio Secrets."))
        }
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        return try {
            val token = account.createEmailToken(
                userId = userId,
                email = cleanEmail
            )
            Result.success(PendingEmailVerification(userId = token.userId, tokenId = token.id, email = cleanEmail))
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppwriteException) {
            Log.e(TAG, "Sending email verification code failed: ${e.message}", e)
            Result.failure(Exception(e.message ?: "Unable to send verification code."))
        } catch (e: Exception) {
            Log.e(TAG, "Sending email verification code failed", e)
            Result.failure(e)
        }
    }

    suspend fun verifyEmailCodeAndSignIn(
        pending: PendingEmailVerification,
        code: String,
        providerLabel: String = "Email"
    ): Result<AppwriteAuthUser> {
        if (!AppwriteClientProvider.isConfigured) {
            return Result.failure(IllegalStateException("Appwrite Project ID is not configured in AI Studio Secrets."))
        }
        val cleanCode = code.trim()
        if (cleanCode.length < 4) {
            return Result.failure(IllegalArgumentException("Please enter the verification code sent to your email."))
        }
        return try {
            try {
                account.deleteSession("current")
            } catch (_: Exception) {
                // No pre-existing active session
            }
            account.createSession(userId = pending.userId, secret = cleanCode)
            val user = account.get()
            val mapped = AppwriteAuthUser(
                uid = user.id,
                email = user.email,
                name = user.name.ifBlank { user.email.substringBefore("@").ifBlank { "Driver" } },
                provider = providerLabel,
                emailVerified = user.emailVerification
            )
            _authState.value = mapped
            Result.success(mapped)
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppwriteException) {
            Log.e(TAG, "Email code verification failed: ${e.message}", e)
            Result.failure(Exception(e.message ?: "Invalid or expired verification code."))
        } catch (e: Exception) {
            Log.e(TAG, "Email code verification failed", e)
            Result.failure(e)
        }
    }

    suspend fun signInWithOAuth(
        activity: ComponentActivity,
        providerName: String
    ): Result<AppwriteAuthUser> {
        if (!AppwriteClientProvider.isConfigured) {
            return Result.failure(IllegalStateException("Appwrite Project ID is not configured in AI Studio Secrets."))
        }
        val oauthProvider = when (providerName.lowercase()) {
            "google" -> OAuthProvider.GOOGLE
            "apple" -> OAuthProvider.APPLE
            "microsoft" -> OAuthProvider.MICROSOFT
            "discord" -> OAuthProvider.DISCORD
            else -> OAuthProvider.GOOGLE
        }
        return try {
            account.createOAuth2Session(
                activity = activity,
                provider = oauthProvider
            )
            val user = account.get()
            val mapped = AppwriteAuthUser(
                uid = user.id,
                email = user.email,
                name = user.name.ifBlank { user.email.substringBefore("@").ifBlank { "Driver" } },
                provider = providerName,
                emailVerified = user.emailVerification
            )
            _authState.value = mapped
            Result.success(mapped)
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppwriteException) {
            Log.e(TAG, "$providerName OAuth failed: ${e.message}", e)
            Result.failure(Exception(e.message ?: "$providerName sign-in failed."))
        } catch (e: Exception) {
            Log.e(TAG, "$providerName OAuth failed", e)
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogleOAuth(activity: ComponentActivity): Result<AppwriteAuthUser> =
        signInWithOAuth(activity, "Google")

    suspend fun updateDisplayName(newName: String): Result<Unit> {
        val clean = newName.trim()
        return try {
            val updated = account.updateName(name = clean)
            _authState.value = _authState.value?.copy(name = updated.name)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed updating Appwrite account name: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        withContext(NonCancellable) {
            try {
                account.deleteSession(sessionId = "current")
            } catch (e: Exception) {
                Log.w(TAG, "Appwrite signOut warning: ${e.message}")
            } finally {
                _authState.value = null
            }
        }
    }

    private companion object {
        const val TAG = "AppwriteAuth"
    }
}
