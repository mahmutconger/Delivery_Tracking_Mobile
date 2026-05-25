package com.anlarsinsoftware.deliverytrackingapp.domain.model

data class DeliveryProof(
    val localFilePath: String? = null,
    val remoteStoragePath: String? = null,
    val uploadState: ProofUploadState = ProofUploadState.NONE
)
