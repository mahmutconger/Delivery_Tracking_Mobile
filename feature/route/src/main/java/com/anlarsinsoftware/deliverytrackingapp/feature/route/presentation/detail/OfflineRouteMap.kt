package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import android.content.Context
import android.graphics.Color
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.mapbox.geojson.LineString
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapInitOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.createPolylineAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions

@Composable
fun OfflineRouteMap(
    route: DailyRoute,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tokenId = context.resources.getIdentifier("mapbox_access_token", "string", context.packageName)
    if (tokenId == 0 || context.getString(tokenId).isBlank()) {
        return
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp),
        factory = { viewContext ->
            MapView(viewContext, MapInitOptions(viewContext)).apply {
                renderRoute(route, viewContext)
            }
        },
        update = { mapView ->
            mapView.renderRoute(route, context)
        }
    )
}

private fun MapView.renderRoute(route: DailyRoute, context: Context) {
    val density = context.resources.displayMetrics.density
    val activeStop = route.stops.firstOrNull { it.status == DeliveryStatus.IN_PROGRESS }
    val bounds = route.geometry.bounds

    if (activeStop != null) {
        mapboxMap.setCamera(
            CameraOptions.Builder()
                .center(Point.fromLngLat(activeStop.longitude, activeStop.latitude))
                .zoom(15.0)
                .build()
        )
    } else if (bounds != null) {
        val centerLatitude = (bounds.north + bounds.south) / 2
        val centerLongitude = (bounds.east + bounds.west) / 2
        mapboxMap.setCamera(
            CameraOptions.Builder()
                .center(Point.fromLngLat(centerLongitude, centerLatitude))
                .zoom(route.geometry.zoomHint)
                .build()
        )
    }

    mapboxMap.loadStyle(Style.STANDARD) {
        annotations.cleanup()
        val lineCoordinates = route.geometry.encodedPolyline?.let { polyline ->
            runCatching { LineString.fromPolyline(polyline, 5).coordinates() }.getOrElse { emptyList() }
        }.orEmpty()
        if (lineCoordinates.isNotEmpty()) {
            annotations.createPolylineAnnotationManager().create(
                PolylineAnnotationOptions()
                    .withPoints(lineCoordinates)
                    .withLineColor(Color.parseColor("#1D4ED8"))
                    .withLineWidth(5.0)
            )
        }
        val pointManager = annotations.createPointAnnotationManager()
        route.stops.forEach { stop ->
            val markerBitmap = StopMarkerFactory.create(stop.status, stop.sequence, density)
            pointManager.create(
                PointAnnotationOptions()
                    .withPoint(Point.fromLngLat(stop.longitude, stop.latitude))
                    .withIconImage(markerBitmap)
            )
        }
    }
}
