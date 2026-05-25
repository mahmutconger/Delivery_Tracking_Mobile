package com.anlarsinsoftware.deliverytrackingapp.domain.model

data class PendingMediaUpload(
    val uploadId: String,
    val routeId: String,
    val stopId: String,
    val localFilePath: String,
    val storagePath: String,
    val createdAtMillis: Long
)
