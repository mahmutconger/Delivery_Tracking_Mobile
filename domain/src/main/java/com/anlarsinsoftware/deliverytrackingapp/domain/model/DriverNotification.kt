package com.anlarsinsoftware.deliverytrackingapp.domain.model

data class DriverNotification(
    val id: String,
    val routeId: String,
    val stopId: String?,
    val driverId: String,
    val channel: String,
    val recipient: String,
    val templateKey: String,
    val status: String,
    val sentAt: Long?,
    val deliveredAt: Long?,
    val errorMessage: String?,
    val createdAt: Long?
)
