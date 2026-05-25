package com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.anlarsinsoftware.deliverytrackingapp.domain.model.PendingMediaUpload
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import javax.inject.Inject

class AndroidMediaLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) : MediaLocalDataSource {

    override suspend fun createCompressedProof(
        sourceUri: String,
        routeId: String,
        stopId: String
    ): PendingMediaUpload {
        val uri = Uri.parse(sourceUri)
        val decodedBitmap = decodeBitmap(uri)
        val rotatedBitmap = applyOrientation(decodedBitmap, uri)
        val scaledBitmap = scaleBitmap(rotatedBitmap)
        val file = writeCompressedBitmap(
            bitmap = scaledBitmap,
            routeId = routeId,
            stopId = stopId
        )

        return PendingMediaUpload(
            uploadId = UUID.randomUUID().toString(),
            routeId = routeId,
            stopId = stopId,
            localFilePath = file.absolutePath,
            storagePath = "delivery_proofs/$routeId/$stopId/${file.name}",
            createdAtMillis = System.currentTimeMillis()
        )
    }

    override suspend fun deleteLocalFile(filePath: String) {
        File(filePath).takeIf { it.exists() }?.delete()
    }

    private fun decodeBitmap(uri: Uri): Bitmap {
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BitmapFactory.decodeStream(inputStream, null, bounds)
        }

        val sampleSize = calculateSampleSize(
            width = bounds.outWidth,
            height = bounds.outHeight,
            reqWidth = 1600,
            reqHeight = 1600
        )
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
        }
        return context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BitmapFactory.decodeStream(inputStream, null, options)
        } ?: throw IllegalStateException("Görsel okunamadı.")
    }

    private fun applyOrientation(bitmap: Bitmap, uri: Uri): Bitmap {
        val orientation = context.contentResolver.openInputStream(uri)?.use { inputStream ->
            ExifInterface(inputStream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
            }
        }

        return if (matrix.isIdentity) {
            bitmap
        } else {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }
    }

    private fun scaleBitmap(bitmap: Bitmap): Bitmap {
        val longEdge = maxOf(bitmap.width, bitmap.height)
        if (longEdge <= 1600) return bitmap

        val scale = 1600f / longEdge.toFloat()
        val targetWidth = (bitmap.width * scale).toInt()
        val targetHeight = (bitmap.height * scale).toInt()
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    private fun writeCompressedBitmap(bitmap: Bitmap, routeId: String, stopId: String): File {
        val directory = File(context.filesDir, "proofs").apply {
            mkdirs()
        }
        val outputFile = File(
            directory,
            "proof_${routeId}_${stopId}_${System.currentTimeMillis()}.jpg"
        )
        val outputBytes = ByteArrayOutputStream()
        var quality = 85
        do {
            outputBytes.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputBytes)
            quality -= 5
        } while (outputBytes.size() > MAX_OUTPUT_BYTES && quality >= 60)

        outputFile.writeBytes(outputBytes.toByteArray())
        return outputFile
    }

    private fun calculateSampleSize(
        width: Int,
        height: Int,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        var sampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            var halfHeight = height / 2
            var halfWidth = width / 2
            while (halfHeight / sampleSize >= reqHeight && halfWidth / sampleSize >= reqWidth) {
                sampleSize *= 2
                halfHeight /= 2
                halfWidth /= 2
            }
        }
        return sampleSize
    }

    private companion object {
        const val MAX_OUTPUT_BYTES = 600 * 1024
    }
}
