package com.anlarsinsoftware.deliverytrackingapp.data.repository

import android.net.Uri
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.media.MediaLocalDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.pending.PendingUploadLocalDataSource
import com.anlarsinsoftware.deliverytrackingapp.domain.model.PendingMediaUpload
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.MediaRepository
import com.google.firebase.storage.FirebaseStorage
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class MediaRepositoryImpl @Inject constructor(
    private val mediaLocalDataSource: MediaLocalDataSource,
    private val pendingUploadLocalDataSource: PendingUploadLocalDataSource,
    private val firebaseStorage: FirebaseStorage
) : MediaRepository {

    override suspend fun createCompressedProof(
        sourceUri: String,
        routeId: String,
        stopId: String
    ): AppResult<PendingMediaUpload> {
        return try {
            AppResult.Success(
                mediaLocalDataSource.createCompressedProof(
                    sourceUri = sourceUri,
                    routeId = routeId,
                    stopId = stopId
                )
            )
        } catch (throwable: Throwable) {
            AppResult.Error(
                message = "Görsel sıkıştırılırken hata oluştu.",
                throwable = throwable
            )
        }
    }

    override suspend fun getPendingUpload(uploadId: String): AppResult<PendingMediaUpload?> {
        return AppResult.Success(pendingUploadLocalDataSource.getById(uploadId))
    }

    override suspend fun getPendingUploads(): AppResult<List<PendingMediaUpload>> {
        return AppResult.Success(pendingUploadLocalDataSource.getAll())
    }

    override suspend fun enqueuePendingUpload(upload: PendingMediaUpload): AppResult<Unit> {
        return try {
            pendingUploadLocalDataSource.add(upload)
            AppResult.Success(Unit)
        } catch (throwable: Throwable) {
            AppResult.Error(
                message = "Yükleme kuyruğu güncellenemedi.",
                throwable = throwable
            )
        }
    }

    override suspend fun markUploadCompleted(uploadId: String): AppResult<Unit> {
        return try {
            val upload = pendingUploadLocalDataSource.getById(uploadId)
            pendingUploadLocalDataSource.remove(uploadId)
            upload?.let { mediaLocalDataSource.deleteLocalFile(it.localFilePath) }
            AppResult.Success(Unit)
        } catch (throwable: Throwable) {
            AppResult.Error(
                message = "Tamamlanan yükleme temizlenemedi.",
                throwable = throwable
            )
        }
    }

    override suspend fun uploadProof(upload: PendingMediaUpload): AppResult<String> {
        return try {
            val reference = firebaseStorage.reference.child(upload.storagePath)
            reference.putFile(Uri.fromFile(File(upload.localFilePath))).await()
            AppResult.Success(reference.path)
        } catch (throwable: Throwable) {
            AppResult.Error(
                message = "Kanıt görseli Firebase Storage üzerine yüklenemedi.",
                throwable = throwable
            )
        }
    }
}
