package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface AuthRemoteDataSource {
    suspend fun signUp(email: String, password: String, displayName: String): FirebaseUser
    suspend fun signIn(email: String, password: String): FirebaseUser
    suspend fun signOut()
    fun observeAuthState(): Flow<FirebaseUser?>
    suspend fun getCurrentUser(): FirebaseUser?
    suspend fun fetchDriverPhoneNumber(uid: String): String?
    suspend fun updateDisplayName(uid: String, displayName: String)
}
