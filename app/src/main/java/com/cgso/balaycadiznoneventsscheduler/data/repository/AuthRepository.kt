package com.cgso.balaycadiznoneventsscheduler.data.repository

import com.cgso.balaycadiznoneventsscheduler.data.model.OfficeMember
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

sealed interface AuthSessionState {
    data object FirebaseNotConfigured : AuthSessionState
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class UnauthorizedMember(val email: String) : AuthSessionState
    data class Authenticated(val member: OfficeMember) : AuthSessionState
}

class AuthRepository(
    private val isFirebaseAvailable: Boolean
) {
    private val auth: FirebaseAuth?
        get() = if (isFirebaseAvailable) FirebaseAuth.getInstance() else null

    private val firestore: FirebaseFirestore?
        get() = if (isFirebaseAvailable) Firebase.firestore else null

    fun observeSession(): Flow<AuthSessionState> {
        val firebaseAuth = auth ?: return flowOf(AuthSessionState.FirebaseNotConfigured)
        val db = firestore ?: return flowOf(AuthSessionState.FirebaseNotConfigured)

        return callbackFlow {
            trySend(AuthSessionState.Loading)

            var memberListener: com.google.firebase.firestore.ListenerRegistration? = null

            val authListener = FirebaseAuth.AuthStateListener { currentAuth ->
                memberListener?.remove()
                memberListener = null

                val user = currentAuth.currentUser
                if (user == null) {
                    trySend(AuthSessionState.Unauthenticated)
                } else {
                    trySend(AuthSessionState.Loading)
                    memberListener = db.collection(COLLECTION_OFFICE_MEMBERS)
                        .document(user.uid)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null || snapshot == null || !snapshot.exists()) {
                                trySend(
                                    AuthSessionState.UnauthorizedMember(
                                        email = user.email.orEmpty()
                                    )
                                )
                                return@addSnapshotListener
                            }
                            val member = OfficeMember.fromDocument(snapshot)
                            if (member != null && member.isActive) {
                                trySend(AuthSessionState.Authenticated(member))
                            } else {
                                trySend(
                                    AuthSessionState.UnauthorizedMember(
                                        email = user.email.orEmpty()
                                    )
                                )
                            }
                        }
                }
            }

            firebaseAuth.addAuthStateListener(authListener)

            awaitClose {
                memberListener?.remove()
                firebaseAuth.removeAuthStateListener(authListener)
            }
        }
    }

    fun observeOfficeMembers(): Flow<List<OfficeMember>> {
        val db = firestore ?: return flowOf(emptyList())
        return callbackFlow {
            val registration = db.collection(COLLECTION_OFFICE_MEMBERS)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) {
                        return@addSnapshotListener
                    }
                    val members = snapshot.documents
                        .mapNotNull { OfficeMember.fromDocument(it) }
                        .sortedWith(
                            compareByDescending<OfficeMember> { it.isActive }
                                .thenBy { it.role.ordinal }
                                .thenBy { it.fullName.lowercase() }
                        )
                    trySend(members)
                }
            awaitClose { registration.remove() }
        }
    }

    suspend fun signIn(email: String, password: String): Result<Unit> {
        val firebaseAuth = auth
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet. Add google-services.json first."))

        return try {
            firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthException) {
            val message = when (e.errorCode) {
                "ERROR_INVALID_EMAIL" -> "Please enter a valid CGSO email address."
                "ERROR_WRONG_PASSWORD",
                "ERROR_INVALID_CREDENTIAL",
                "ERROR_USER_NOT_FOUND" -> "Invalid email or password. Please check your credentials."
                "ERROR_USER_DISABLED" -> "This account has been disabled. Contact the CGSO administrator."
                "ERROR_TOO_MANY_REQUESTS" -> "Too many failed attempts. Please try again in a few minutes."
                else -> e.localizedMessage ?: "Sign-in failed. Please try again."
            }
            Result.failure(IllegalArgumentException(message))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unable to connect. Check your internet connection."))
        }
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> {
        val firebaseAuth = auth
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet. Add google-services.json first."))

        return try {
            val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
            firebaseAuth.signInWithCredential(credential).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthException) {
            val message = when (e.errorCode) {
                "ERROR_USER_DISABLED" -> "This account has been disabled. Contact the CGSO administrator."
                "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
                    "An account already exists with this email using Email & Password."
                else -> e.localizedMessage ?: "Google Sign-In failed. Please try again."
            }
            Result.failure(IllegalArgumentException(message))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unable to complete Google Sign-In."))
        }
    }

    fun signOut() {
        auth?.signOut()
    }

    companion object {
        const val COLLECTION_OFFICE_MEMBERS = "office_members"
    }
}
