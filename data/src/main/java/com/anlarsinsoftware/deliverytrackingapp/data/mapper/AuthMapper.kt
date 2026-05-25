package com.anlarsinsoftware.deliverytrackingapp.data.mapper

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession
import com.google.firebase.auth.FirebaseUser

fun FirebaseUser.toDomainModel(phoneNumber: String? = null): DriverSession {
    return DriverSession(
        userId = uid,
        displayName = displayName,
        email = email,
        phoneNumber = phoneNumber
    )
}
