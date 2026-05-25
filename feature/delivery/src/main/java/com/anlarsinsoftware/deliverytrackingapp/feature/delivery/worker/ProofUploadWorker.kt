package com.anlarsinsoftware.deliverytrackingapp.feature.delivery.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery.UploadPendingProofUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ProofUploadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val uploadPendingProofUseCase: UploadPendingProofUseCase
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        val uploadId = inputData.getString(KEY_UPLOAD_ID) ?: return Result.failure()
        return runCatching {
            uploadPendingProofUseCase(uploadId)
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() }
        )
    }

    companion object {
        const val KEY_UPLOAD_ID = "upload_id"
    }
}
