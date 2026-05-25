package com.anlarsinsoftware.deliverytrackingapp.domain.model

data class DeliveryStop(
    val stopId: String,
    val sequence: Int,
    val customerName: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val status: DeliveryStatus,
    val deliveredAtMillis: Long?,
    val proofImagePath: String?,
    val proofUploadState: ProofUploadState
)
