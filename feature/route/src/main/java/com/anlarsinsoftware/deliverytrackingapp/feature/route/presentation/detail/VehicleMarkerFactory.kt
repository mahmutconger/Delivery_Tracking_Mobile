package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/**
 * Sürücünün konumunu gösteren, kuşbakışı teslimat aracı simgesi.
 *
 * Simge kuzeye (yukarı) bakacak şekilde çizilir; Mapbox konum bileşeni onu aracın gidiş yönüne
 * göre döndürür. Beyaz kontur, koyu harita zeminlerinde de okunur kalması için.
 */
internal object VehicleMarkerFactory {

    fun create(density: Float): Bitmap {
        val sizePx = (MARKER_SIZE_DP * density).toInt()
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val size = sizePx.toFloat()
        val bodyWidth = size * 0.44f
        val bodyHeight = size * 0.82f
        val body = RectF(
            (size - bodyWidth) / 2f,
            (size - bodyHeight) / 2f,
            (size + bodyWidth) / 2f,
            (size + bodyHeight) / 2f
        )
        // Küçük yarıçap: daha büyük değerlerde gövde araçtan çok hap gibi okunuyor.
        val corner = size * 0.085f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x40000000
            maskFilter = BlurMaskFilter(density * 3f, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawRoundRect(
            RectF(body).apply { offset(0f, density * 1.5f) },
            corner,
            corner,
            shadowPaint
        )

        // Aynalar gövdenin altında kalsın diye önce çizilir.
        val mirrorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = VEHICLE_COLOR }
        val mirrorWidth = size * 0.10f
        val mirrorHeight = size * 0.055f
        val mirrorTop = body.top + bodyHeight * 0.20f
        listOf(body.left - mirrorWidth * 0.75f, body.right - mirrorWidth * 0.25f).forEach { left ->
            canvas.drawRoundRect(
                RectF(left, mirrorTop, left + mirrorWidth, mirrorTop + mirrorHeight),
                mirrorHeight / 2f,
                mirrorHeight / 2f,
                mirrorPaint
            )
        }

        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            style = Paint.Style.STROKE
            strokeWidth = density * 2f
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = VEHICLE_COLOR }
        canvas.drawRoundRect(body, corner, corner, bodyPaint)
        canvas.drawRoundRect(body, corner, corner, outlinePaint)

        // Ön cam: aracın burnunu belli eder, yön okunabilir olur.
        val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE8EAF6.toInt() }
        val glassInset = bodyWidth * 0.13f
        val windshield = RectF(
            body.left + glassInset,
            body.top + bodyHeight * 0.09f,
            body.right - glassInset,
            body.top + bodyHeight * 0.25f
        )
        canvas.drawRoundRect(windshield, corner * 0.5f, corner * 0.5f, glassPaint)

        // Arka cam, ön camdan belirgin şekilde daha soluk: yön tek bakışta anlaşılsın.
        val rearGlassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x59FFFFFF }
        val rearWindow = RectF(
            body.left + glassInset,
            body.bottom - bodyHeight * 0.20f,
            body.right - glassInset,
            body.bottom - bodyHeight * 0.09f
        )
        canvas.drawRoundRect(rearWindow, corner * 0.5f, corner * 0.5f, rearGlassPaint)

        return bitmap
    }

    private const val MARKER_SIZE_DP = 40
    private const val VEHICLE_COLOR = 0xFF7C3AED.toInt()
}
