package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.FieldValue
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRemoteDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRemoteDataSource {

    override suspend fun signUp(
        email: String,
        password: String,
        displayName: String
    ): FirebaseUser {
        val user = firebaseAuth.createUserWithEmailAndPassword(email, password).await().user
            ?: throw IllegalStateException("Kullanıcı hesabı oluşturulamadı.")
        val requestedName = displayName.trim().ifBlank { null }
        if (requestedName != null) {
            user.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(requestedName).build()
            ).await()
        }
        syncDriverProfile(user, isNewAccount = true, preferredDisplayName = requestedName)
        return user
    }

    override suspend fun signIn(email: String, password: String): FirebaseUser {
        val user = firebaseAuth.signInWithEmailAndPassword(email, password).await().user
            ?: throw IllegalStateException("Kullanıcı oturumu oluşturulamadı.")
        syncDriverProfile(user, isNewAccount = false)
        return user
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    override fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    override suspend fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser

    override suspend fun fetchDriverPhoneNumber(uid: String): String? =
        firestore.collection(DRIVERS_COLLECTION)
            .document(uid)
            .get()
            .await()
            .getString("phoneNumber")

    override suspend fun updateDisplayName(uid: String, displayName: String) {
        firebaseAuth.currentUser
            ?.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(displayName).build()
            )
            ?.await()
        firestore.collection(DRIVERS_COLLECTION)
            .document(uid)
            .update("displayName", displayName)
            .await()
    }

    private suspend fun syncDriverProfile(
        user: FirebaseUser,
        isNewAccount: Boolean,
        preferredDisplayName: String? = null
    ) {
        val displayName = preferredDisplayName
            ?: user.displayName?.ifBlank { null }
            ?: user.email?.substringBefore("@")
            ?: user.uid

        val fields = mutableMapOf<String, Any>(
            "email" to (user.email ?: ""),
            "displayName" to displayName,
            "lastSessionAt" to FieldValue.serverTimestamp()
        )

        if (isNewAccount) {
            fields["active"] = true
        }

        firestore.collection(DRIVERS_COLLECTION)
            .document(user.uid)
            .set(fields, SetOptions.merge())
            .await()
    }

    private companion object {
        const val DRIVERS_COLLECTION = "drivers"
    }
}
