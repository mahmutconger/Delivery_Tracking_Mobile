package com.anlarsinsoftware.deliverytrackingapp.feature.delivery.presentation

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.AnimatedReveal
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumHeroCard
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumInfoCard
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumPrimaryButton
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumScreenBackground
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumSecondaryButton
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumSectionHeader
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumTone
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.PureWhite
import com.anlarsinsoftware.deliverytrackingapp.feature.delivery.R
import com.anlarsinsoftware.deliverytrackingapp.feature.delivery.worker.ProofUploadScheduler
import java.io.File
import android.graphics.BitmapFactory

@Composable
fun DeliveryRoute(
    onNavigateBack: () -> Unit,
    viewModel: DeliveryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.onEvent(DeliveryUiEvent.ProofSelected(it.toString())) }
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onEvent(DeliveryUiEvent.ToggleCamera)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is DeliveryUiEffect.ScheduleUpload -> {
                    ProofUploadScheduler.enqueue(context, effect.uploadId)
                }

                DeliveryUiEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    DeliveryScreen(
        uiState = uiState,
        onPickGallery = {
            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onToggleCamera = {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        },
        onCameraCaptured = { uri ->
            viewModel.onEvent(DeliveryUiEvent.ProofSelected(uri.toString()))
        },
        onRemoveProof = {
            viewModel.onEvent(DeliveryUiEvent.RemoveProof)
        },
        onSubmit = {
            viewModel.onEvent(DeliveryUiEvent.Submit)
        }
    )
}

@Composable
private fun DeliveryScreen(
    uiState: DeliveryUiState,
    onPickGallery: () -> Unit,
    onToggleCamera: () -> Unit,
    onCameraCaptured: (Uri) -> Unit,
    onRemoveProof: () -> Unit,
    onSubmit: () -> Unit
) {
    PremiumScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedReveal {
                PremiumHeroCard(
                    title = stringResource(R.string.delivery_title),
                    subtitle = stringResource(R.string.delivery_subtitle),
                    badgeText = if (uiState.selectedProofUri == null) {
                        stringResource(R.string.delivery_badge_optional)
                    } else {
                        stringResource(R.string.delivery_badge_ready)
                    }
                )
            }

            uiState.selectedProofUri?.let { uri ->
                AnimatedReveal(index = 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PremiumSectionHeader(
                            title = stringResource(R.string.delivery_preview_title),
                            subtitle = stringResource(R.string.delivery_preview_subtitle)
                        )
                        ProofPreview(uriString = uri)
                        PremiumSecondaryButton(
                            text = stringResource(R.string.delivery_remove_proof),
                            onClick = onRemoveProof
                        )
                    }
                }
            }

            if (uiState.showCamera) {
                AnimatedReveal(index = 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        PremiumSectionHeader(
                            title = stringResource(R.string.delivery_camera_title),
                            subtitle = stringResource(R.string.delivery_camera_subtitle)
                        )
                        CameraCaptureCard(onCaptured = onCameraCaptured)
                    }
                }
            }

            uiState.errorMessage?.let { message ->
                AnimatedReveal(index = 3) {
                    PremiumInfoCard(
                        title = stringResource(R.string.delivery_error_title),
                        description = message,
                        tone = PremiumTone.Hata
                    )
                }
            }

            uiState.successMessage?.let { message ->
                AnimatedReveal(index = 4) {
                    PremiumInfoCard(
                        title = stringResource(R.string.delivery_success_title),
                        description = message,
                        tone = PremiumTone.Basarili
                    )
                }
            }

            AnimatedReveal(index = 5) {
                PremiumSectionHeader(
                    title = stringResource(R.string.delivery_actions_title),
                    subtitle = stringResource(R.string.delivery_actions_subtitle)
                )
            }

            AnimatedReveal(index = 6) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PremiumPrimaryButton(
                        text = stringResource(R.string.delivery_camera_button),
                        onClick = onToggleCamera,
                        modifier = Modifier.weight(1f)
                    )
                    PremiumSecondaryButton(
                        text = stringResource(R.string.delivery_gallery_button),
                        onClick = onPickGallery,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AnimatedReveal(index = 7) {
                if (uiState.isSubmitting) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(36.dp))
                    }
                } else {
                    PremiumPrimaryButton(
                        text = stringResource(R.string.delivery_submit_button),
                        onClick = onSubmit
                    )
                }
            }
        }
    }
}

@Composable
private fun ProofPreview(uriString: String) {
    val context = LocalContext.current
    val previewBitmap = remember(uriString) {
        val uri = Uri.parse(uriString)
        runCatching {
            BitmapFactory.decodeStream(
                context.contentResolver.openInputStream(uri)
            )
        }.getOrNull()
    }
    previewBitmap?.let { bitmap ->
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(28.dp))
            )
        }
    }
}

@Composable
private fun CameraCaptureCard(
    onCaptured: (Uri) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var previewView: PreviewView? by remember { mutableStateOf(null) }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AndroidView(
                    factory = { viewContext ->
                        PreviewView(viewContext).also { preview ->
                            previewView = preview
                            val providerFuture = ProcessCameraProvider.getInstance(viewContext)
                            providerFuture.addListener({
                                val cameraProvider = providerFuture.get()
                                val previewUseCase = Preview.Builder().build().also {
                                    it.surfaceProvider = preview.surfaceProvider
                                }
                                imageCapture = ImageCapture.Builder().build()
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    previewUseCase,
                                    imageCapture
                                )
                            }, ContextCompat.getMainExecutor(viewContext))
                        }
                    },
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .border(
                            width = 2.dp,
                            color = Color.White.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(22.dp)
                        )
                )
            }

            PremiumPrimaryButton(
                text = stringResource(R.string.delivery_capture_button),
                onClick = {
                    capturePhoto(
                        context = context,
                        imageCapture = imageCapture,
                        onCaptured = onCaptured
                    )
                }
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener({
                providerFuture.get().unbindAll()
            }, ContextCompat.getMainExecutor(context))
            previewView = null
        }
    }
}

private fun capturePhoto(
    context: Context,
    imageCapture: ImageCapture?,
    onCaptured: (Uri) -> Unit
) {
    val capture = imageCapture ?: return
    val outputFile = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()
    capture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onError(exception: ImageCaptureException) = Unit

            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onCaptured(Uri.fromFile(outputFile))
            }
        }
    )
}
