package com.anlarsinsoftware.deliverytrackingapp.domain.model

data class DriverSession(
    val userId: String,
    val displayName: String?,
    val email: String?,
    val phoneNumber: String? = null
)
