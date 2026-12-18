package com.cgso.balaycadiznoneventsscheduler.ui.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

sealed interface GoogleSignInResult {
    data class Success(val idToken: String) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data class Failure(val message: String) : GoogleSignInResult
}

object GoogleSignInHelper {
    suspend fun requestGoogleIdToken(activityContext: Context): GoogleSignInResult {
        val webClientId = resolveWebClientId(activityContext)
        if (webClientId.isBlank()) {
            return GoogleSignInResult.Failure(
                "Google Sign-In is not configured in google-services.json yet. Enable Google Sign-In in Firebase Auth, add your SHA-1, and refresh app/google-services.json."
            )
        }

        val credentialManager = CredentialManager.create(activityContext)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val response = credentialManager.getCredential(
                request = request,
                context = activityContext
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleSignInResult.Success(googleIdTokenCredential.idToken)
            } else {
                GoogleSignInResult.Failure("Unexpected credential type returned from Google Sign-In.")
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (_: NoCredentialException) {
            GoogleSignInResult.Failure("No Google account found on this device. Add a Google account or use Email & Password.")
        } catch (e: GoogleIdTokenParsingException) {
            GoogleSignInResult.Failure(e.localizedMessage ?: "Invalid Google sign-in token.")
        } catch (e: GetCredentialException) {
            GoogleSignInResult.Failure(e.localizedMessage ?: "Google Sign-In failed. Please try again.")
        } catch (e: Exception) {
            GoogleSignInResult.Failure(e.localizedMessage ?: "Unable to launch Google Sign-In.")
        }
    }

    private fun resolveWebClientId(context: Context): String {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        return if (resId != 0) context.getString(resId).trim() else ""
    }
}
