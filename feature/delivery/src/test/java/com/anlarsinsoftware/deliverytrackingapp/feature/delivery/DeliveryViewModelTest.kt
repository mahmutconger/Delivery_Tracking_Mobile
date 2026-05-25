package com.anlarsinsoftware.deliverytrackingapp.feature.delivery

import androidx.lifecycle.SavedStateHandle
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.PendingMediaUpload
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.DeliveryRepository
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.MediaRepository
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery.CompleteDeliveryUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery.CreateCompressedProofUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.delivery.EnqueuePendingUploadUseCase
import com.anlarsinsoftware.deliverytrackingapp.feature.delivery.presentation.DeliveryUiEvent
import com.anlarsinsoftware.deliverytrackingapp.feature.delivery.presentation.DeliveryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class DeliveryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `fotografsiz teslimat tamamlanabilir`() = runTest {
        val viewModel = DeliveryViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf(
                    "routeId" to "rota-1",
                    "stopId" to "durak-1"
                )
            ),
            createCompressedProofUseCase = CreateCompressedProofUseCase(FakeMediaRepository()),
            enqueuePendingUploadUseCase = EnqueuePendingUploadUseCase(FakeMediaRepository()),
            completeDeliveryUseCase = CompleteDeliveryUseCase(FakeDeliveryRepository())
        )

        viewModel.onEvent(DeliveryUiEvent.Submit)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSubmitting)
    }

    private class FakeDeliveryRepository : DeliveryRepository {
        override suspend fun completeDelivery(
            routeId: String,
            stopId: String,
            completedAtMillis: Long,
            proof: com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryProof?
        ) = AppResult.Success(Unit)

        override suspend fun updateProofUploadState(
            routeId: String,
            stopId: String,
            remoteStoragePath: String,
            uploadState: com.anlarsinsoftware.deliverytrackingapp.domain.model.ProofUploadState
        ) = AppResult.Success(Unit)
    }

    private class FakeMediaRepository : MediaRepository {
        override suspend fun createCompressedProof(
            sourceUri: String,
            routeId: String,
            stopId: String
        ) = AppResult.Success(
            PendingMediaUpload(
                uploadId = "1",
                routeId = routeId,
                stopId = stopId,
                localFilePath = "/tmp/a.jpg",
                storagePath = "path",
                createdAtMillis = 1L
            )
        )

        override suspend fun getPendingUpload(uploadId: String) = AppResult.Success(null)
        override suspend fun getPendingUploads() = AppResult.Success(emptyList<PendingMediaUpload>())
        override suspend fun enqueuePendingUpload(upload: PendingMediaUpload) = AppResult.Success(Unit)
        override suspend fun markUploadCompleted(uploadId: String) = AppResult.Success(Unit)
        override suspend fun uploadProof(upload: PendingMediaUpload) = AppResult.Success(upload.storagePath)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    private val dispatcher = StandardTestDispatcher()

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
