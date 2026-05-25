package com.anlarsinsoftware.deliverytrackingapp.data.datasource.local

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryAuthLocalDataSource @Inject constructor() : AuthLocalDataSource {

    private var cachedSession: DriverSession? = null

    override suspend fun getCachedUserSession(): DriverSession? = cachedSession

    override suspend fun saveUserSession(session: DriverSession?) {
        cachedSession = session
    }
}
