package com.anlarsinsoftware.deliverytrackingapp.data.datasource.local

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession

interface AuthLocalDataSource {
    suspend fun getCachedUserSession(): DriverSession?
    suspend fun saveUserSession(session: DriverSession?)
}
