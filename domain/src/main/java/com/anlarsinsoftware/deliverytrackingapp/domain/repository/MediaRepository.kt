package com.anlarsinsoftware.deliverytrackingapp.domain.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.PendingMediaUpload

interface MediaRepository {
    suspend fun createCompressedProof(
        sourceUri: String,
        routeId: String,
        stopId: String
    ): AppResult<PendingMediaUpload>

    suspend fun getPendingUpload(uploadId: String): AppResult<PendingMediaUpload?>

    suspend fun getPendingUploads(): AppResult<List<PendingMediaUpload>>

    suspend fun enqueuePendingUpload(upload: PendingMediaUpload): AppResult<Unit>

    suspend fun markUploadCompleted(uploadId: String): AppResult<Unit>

    suspend fun uploadProof(upload: PendingMediaUpload): AppResult<String>
}
