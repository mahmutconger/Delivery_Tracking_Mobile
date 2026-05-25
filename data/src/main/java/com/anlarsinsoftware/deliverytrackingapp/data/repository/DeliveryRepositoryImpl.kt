package com.anlarsinsoftware.deliverytrackingapp.data.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.delivery.DeliveryRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryProof
import com.anlarsinsoftware.deliverytrackingapp.domain.model.ProofUploadState
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.DeliveryRepository
import javax.inject.Inject

class DeliveryRepositoryImpl @Inject constructor(
    private val deliveryRemoteDataSource: DeliveryRemoteDataSource
) : DeliveryRepository {

    override suspend fun markStopInProgress(routeId: String, stopId: String): AppResult<Unit> {
        return try {
            deliveryRemoteDataSource.markStopInProgress(routeId = routeId, stopId = stopId)
            AppResult.Success(Unit)
        } catch (throwable: Throwable) {
            AppResult.Error(
                message = "Durak durumu güncellenemedi.",
                throwable = throwable
            )
        }
    }

    override suspend fun completeDelivery(
        routeId: String,
        stopId: String,
        completedAtMillis: Long,
        proof: DeliveryProof?
    ): AppResult<Unit> {
        return try {
            deliveryRemoteDataSource.completeDelivery(
                routeId = routeId,
                stopId = stopId,
                completedAtMillis = completedAtMillis,
                proof = proof
            )
            AppResult.Success(Unit)
        } catch (throwable: Throwable) {
            AppResult.Error(
                message = "Teslimat durumu güncellenemedi.",
                throwable = throwable
            )
        }
    }

    override suspend fun updateProofUploadState(
        routeId: String,
        stopId: String,
        remoteStoragePath: String,
        uploadState: ProofUploadState
    ): AppResult<Unit> {
        return try {
            deliveryRemoteDataSource.updateProofUploadState(
                routeId = routeId,
                stopId = stopId,
                remoteStoragePath = remoteStoragePath,
                uploadState = uploadState
            )
            AppResult.Success(Unit)
        } catch (throwable: Throwable) {
            AppResult.Error(
                message = "Kanıt görseli durumu güncellenemedi.",
                throwable = throwable
            )
        }
    }
}
