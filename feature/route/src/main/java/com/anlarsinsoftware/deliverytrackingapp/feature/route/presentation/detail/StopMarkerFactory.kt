package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus

internal object StopMarkerFactory {

    fun create(status: DeliveryStatus, sequence: Int, density: Float): Bitmap {
        val sizeDp = if (status == DeliveryStatus.IN_PROGRESS) 56 else 44
        val sizePx = (sizeDp * density).toInt()

        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (status) {
                DeliveryStatus.PENDING -> 0xFF686475.toInt()
                DeliveryStatus.IN_PROGRESS -> 0xFFFFC857.toInt()
                DeliveryStatus.DELIVERED -> 0xFF2FC59B.toInt()
            }
            style = Paint.Style.FILL
        }

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x33000000
            style = Paint.Style.FILL
            maskFilter = android.graphics.BlurMaskFilter(
                density * 4f,
                android.graphics.BlurMaskFilter.Blur.NORMAL
            )
        }

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = sizePx / 2f - density * 3f

        canvas.drawCircle(cx, cy + density * 2f, radius, shadowPaint)
        canvas.drawCircle(cx, cy, radius, circlePaint)

        val label = if (status == DeliveryStatus.DELIVERED) "✓" else sequence.toString()
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (status == DeliveryStatus.IN_PROGRESS) 0xFF1A1A2E.toInt() else 0xFFFFFFFF.toInt()
            textSize = sizePx * 0.38f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(label, cx, textY, textPaint)

        return bitmap
    }
}
