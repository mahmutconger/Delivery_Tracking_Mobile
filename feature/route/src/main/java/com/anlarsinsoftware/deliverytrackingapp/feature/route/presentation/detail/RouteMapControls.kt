package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.PureWhite
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Slate950
import com.anlarsinsoftware.deliverytrackingapp.feature.route.R

/** Harita üzerine bindirilen kontrol yığını. Jestler çalışmasa bile zoom bu butonlarla yapılabilir. */
@Composable
internal fun MapControlStack(
    isFullscreen: Boolean,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onFitRoute: () -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.End
    ) {
        ControlGroup {
            MapControlButton(
                glyph = MapGlyph.Plus,
                contentDescription = stringResource(R.string.route_map_zoom_in),
                onClick = onZoomIn
            )
            ControlDivider()
            MapControlButton(
                glyph = MapGlyph.Minus,
                contentDescription = stringResource(R.string.route_map_zoom_out),
                onClick = onZoomOut
            )
        }
        ControlGroup {
            MapControlButton(
                glyph = MapGlyph.Fit,
                contentDescription = stringResource(R.string.route_map_fit),
                onClick = onFitRoute
            )
        }
        ControlGroup {
            MapControlButton(
                glyph = if (isFullscreen) MapGlyph.Collapse else MapGlyph.Expand,
                contentDescription = stringResource(
                    if (isFullscreen) R.string.route_map_collapse else R.string.route_map_expand
                ),
                onClick = onToggleFullscreen
            )
        }
    }
}

@Composable
private fun ControlGroup(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        shadowElevation = 4.dp
    ) {
        Column(content = content)
    }
}

/**
 * Genişlik açıkça veriliyor: [Modifier.fillMaxWidth] burada gelen maksimum kısıtı doldurur ve
 * Column'u haritanın tamamı kadar genişletir.
 */
@Composable
private fun ControlDivider() {
    Box(
        modifier = Modifier
            .width(BUTTON_SIZE)
            .height(1.dp)
            .background(Slate950.copy(alpha = 0.10f))
    )
}

@Composable
private fun MapControlButton(
    glyph: MapGlyph,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(BUTTON_SIZE)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
            }
            .padding(GLYPH_PADDING),
        contentAlignment = Alignment.Center
    ) {
        GlyphCanvas(glyph)
    }
}

/**
 * Simgeler Canvas ile çiziliyor; projede material-icons bağımlılığı yok ve tek bir
 * "+" için yeni bir kütüphane eklemek gereksiz.
 */
@Composable
private fun GlyphCanvas(glyph: MapGlyph) {
    Canvas(modifier = Modifier.size(GLYPH_SIZE)) {
        val stroke = size.minDimension * 0.11f
        val color = Slate950
        when (glyph) {
            MapGlyph.Plus -> {
                drawLine(
                    color = color,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(size.width / 2f, 0f),
                    end = Offset(size.width / 2f, size.height),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }

            MapGlyph.Minus -> drawLine(
                color = color,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )

            MapGlyph.Fit -> {
                drawCornerBrackets(color, stroke, armRatio = 0.3f, inset = 0f)
                drawCircle(color = color, radius = size.minDimension * 0.11f)
            }

            MapGlyph.Expand -> drawCornerBrackets(color, stroke, armRatio = 0.34f, inset = 0f)

            MapGlyph.Collapse -> drawCornerBrackets(
                color = color,
                stroke = stroke,
                armRatio = 0.34f,
                inset = size.minDimension * 0.2f
            )
        }
    }
}

/** Dört köşeye L şeklinde ayraç çizer; [inset] büyüdükçe simge "içeri kapanır". */
private fun DrawScope.drawCornerBrackets(
    color: Color,
    stroke: Float,
    armRatio: Float,
    inset: Float
) {
    val left = inset
    val top = inset
    val right = size.width - inset
    val bottom = size.height - inset
    val armX = (right - left) * armRatio
    val armY = (bottom - top) * armRatio

    for (isLeft in listOf(true, false)) {
        for (isTop in listOf(true, false)) {
            val x = if (isLeft) left else right
            val y = if (isTop) top else bottom
            val towardsX = if (isLeft) armX else -armX
            val towardsY = if (isTop) armY else -armY
            drawLine(
                color = color,
                start = Offset(x, y),
                end = Offset(x + towardsX, y),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(x, y),
                end = Offset(x, y + towardsY),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

private enum class MapGlyph { Plus, Minus, Fit, Expand, Collapse }

private val BUTTON_SIZE = 44.dp
private val GLYPH_PADDING = 13.dp
private val GLYPH_SIZE = 18.dp
