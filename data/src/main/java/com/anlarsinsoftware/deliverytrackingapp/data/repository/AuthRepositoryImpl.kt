package com.anlarsinsoftware.deliverytrackingapp.data.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.coroutine.DispatcherProvider
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.AuthLocalDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.AuthRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.mapper.toDomainModel
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val localDataSource: AuthLocalDataSource,
    private val dispatcherProvider: DispatcherProvider
) : AuthRepository {

    override suspend fun signUp(
        email: String,
        password: String,
        displayName: String
    ): AppResult<DriverSession> {
        return withContext(dispatcherProvider.io) {
            try {
                val user = remoteDataSource.signUp(
                    email = email,
                    password = password,
                    displayName = displayName
                )
                val phoneNumber = remoteDataSource.fetchDriverPhoneNumber(user.uid)
                val session = user.toDomainModel(phoneNumber = phoneNumber)
                localDataSource.saveUserSession(session)
                AppResult.Success(session)
            } catch (throwable: Throwable) {
                AppResult.Error(
                    message = "Kayıt oluşturulurken bir hata oluştu.",
                    throwable = throwable
                )
            }
        }
    }

    override suspend fun signIn(email: String, password: String): AppResult<DriverSession> {
        return withContext(dispatcherProvider.io) {
            try {
                val user = remoteDataSource.signIn(email = email, password = password)
                val phoneNumber = remoteDataSource.fetchDriverPhoneNumber(user.uid)
                val session = user.toDomainModel(phoneNumber = phoneNumber)
                localDataSource.saveUserSession(session)
                AppResult.Success(session)
            } catch (throwable: Throwable) {
                AppResult.Error(
                    message = "Giriş yapılırken bir hata oluştu.",
                    throwable = throwable
                )
            }
        }
    }

    override suspend fun signOut(): AppResult<Unit> {
        return withContext(dispatcherProvider.io) {
            try {
                remoteDataSource.signOut()
                localDataSource.saveUserSession(null)
                AppResult.Success(Unit)
            } catch (throwable: Throwable) {
                AppResult.Error(
                    message = "Çıkış yapılırken bir hata oluştu.",
                    throwable = throwable
                )
            }
        }
    }

    override fun observeAuthState(): Flow<DriverSession?> {
        return remoteDataSource.observeAuthState().map { firebaseUser ->
            firebaseUser?.toDomainModel()
        }
    }

    override suspend fun updateDisplayName(displayName: String): AppResult<Unit> {
        return withContext(dispatcherProvider.io) {
            try {
                val uid = remoteDataSource.getCurrentUser()?.uid
                    ?: return@withContext AppResult.Error("Oturum bulunamadı.", null)
                remoteDataSource.updateDisplayName(uid, displayName)
                val cached = localDataSource.getCachedUserSession()
                if (cached != null) {
                    localDataSource.saveUserSession(cached.copy(displayName = displayName))
                }
                AppResult.Success(Unit)
            } catch (throwable: Throwable) {
                AppResult.Error("Profil güncellenirken bir hata oluştu.", throwable)
            }
        }
    }

    override suspend fun getCurrentUserSession(): AppResult<DriverSession?> {
        return withContext(dispatcherProvider.io) {
            try {
                val remoteSession = remoteDataSource.getCurrentUser()?.toDomainModel()
                localDataSource.saveUserSession(remoteSession)
                AppResult.Success(remoteSession)
            } catch (throwable: Throwable) {
                val cachedSession = localDataSource.getCachedUserSession()
                if (cachedSession != null) {
                    AppResult.Success(cachedSession)
                } else {
                    AppResult.Error(
                        message = "Kullanıcı oturumu alınırken beklenmeyen bir hata oluştu.",
                        throwable = throwable
                    )
                }
            }
        }
    }
}
