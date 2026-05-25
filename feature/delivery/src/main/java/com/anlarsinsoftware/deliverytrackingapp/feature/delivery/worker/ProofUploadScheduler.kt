package com.anlarsinsoftware.deliverytrackingapp.feature.delivery.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

object ProofUploadScheduler {

    fun enqueue(context: Context, uploadId: String) {
        val request = OneTimeWorkRequestBuilder<ProofUploadWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setInputData(
                Data.Builder()
                    .putString(ProofUploadWorker.KEY_UPLOAD_ID, uploadId)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }
}
