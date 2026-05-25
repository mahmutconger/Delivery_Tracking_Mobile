package com.anlarsinsoftware.deliverytrackingapp.domain.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryProof
import com.anlarsinsoftware.deliverytrackingapp.domain.model.ProofUploadState

interface DeliveryRepository {
    suspend fun markStopInProgress(routeId: String, stopId: String): AppResult<Unit>

    suspend fun completeDelivery(
        routeId: String,
        stopId: String,
        completedAtMillis: Long,
        proof: DeliveryProof?
    ): AppResult<Unit>

    suspend fun updateProofUploadState(
        routeId: String,
        stopId: String,
        remoteStoragePath: String,
        uploadState: ProofUploadState
    ): AppResult<Unit>
}
