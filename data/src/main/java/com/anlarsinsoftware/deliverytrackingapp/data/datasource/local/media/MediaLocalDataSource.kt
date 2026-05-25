package com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.media

import com.anlarsinsoftware.deliverytrackingapp.domain.model.PendingMediaUpload

interface MediaLocalDataSource {
    suspend fun createCompressedProof(
        sourceUri: String,
        routeId: String,
        stopId: String
    ): PendingMediaUpload

    suspend fun deleteLocalFile(filePath: String)
}
