package com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.pending

import com.anlarsinsoftware.deliverytrackingapp.domain.model.PendingMediaUpload

interface PendingUploadLocalDataSource {
    suspend fun getAll(): List<PendingMediaUpload>
    suspend fun getById(uploadId: String): PendingMediaUpload?
    suspend fun add(upload: PendingMediaUpload)
    suspend fun remove(uploadId: String)
}
