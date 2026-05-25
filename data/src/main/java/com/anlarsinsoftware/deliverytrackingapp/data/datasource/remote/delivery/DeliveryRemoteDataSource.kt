package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.delivery

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryProof
import com.anlarsinsoftware.deliverytrackingapp.domain.model.ProofUploadState

interface DeliveryRemoteDataSource {
    suspend fun markStopInProgress(routeId: String, stopId: String)

    suspend fun completeDelivery(
        routeId: String,
        stopId: String,
        completedAtMillis: Long,
        proof: DeliveryProof?
    )

    suspend fun updateProofUploadState(
        routeId: String,
        stopId: String,
        remoteStoragePath: String,
        uploadState: ProofUploadState
    )
}
