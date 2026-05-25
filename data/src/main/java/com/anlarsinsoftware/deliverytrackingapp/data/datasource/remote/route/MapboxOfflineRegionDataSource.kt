package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.route

import android.content.Context
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.mapbox.common.MapboxOptions
import com.mapbox.common.TileRegionLoadOptions
import com.mapbox.common.TileStore
import com.mapbox.geojson.Point
import com.mapbox.geojson.Polygon
import com.mapbox.maps.GlyphsRasterizationMode
import com.mapbox.maps.OfflineManager
import com.mapbox.maps.Style
import com.mapbox.maps.StylePackLoadOptions
import com.mapbox.maps.TilesetDescriptorOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class MapboxOfflineRegionDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun downloadRouteRegion(route: DailyRoute) {
        val accessTokenId = context.resources.getIdentifier(
            "mapbox_access_token",
            "string",
            context.packageName
        )
        if (accessTokenId == 0) return
        val accessToken = context.getString(accessTokenId)
        if (accessToken.isBlank()) return

        MapboxOptions.accessToken = accessToken
        val offlineManager = OfflineManager()
        val tileStore = TileStore.create()
        val tilesetDescriptor = offlineManager.createTilesetDescriptor(
            TilesetDescriptorOptions.Builder()
                .styleURI(Style.STANDARD)
                .minZoom(0.toByte())
                .maxZoom(16.toByte())
                .build()
        )

        suspendCancellableCoroutine { continuation ->
            offlineManager.loadStylePack(
                Style.STANDARD,
                StylePackLoadOptions.Builder()
                    .glyphsRasterizationMode(GlyphsRasterizationMode.IDEOGRAPHS_RASTERIZED_LOCALLY)
                    .build(),
                { },
                { expected ->
                    expected.error?.let { continuation.resumeWithException(IllegalStateException(it.message)) }
                        ?: continuation.resume(Unit)
                }
            )
        }

        val bounds = route.geometry.bounds ?: return
        val polygon = Polygon.fromLngLats(
            listOf(
                listOf(
                    Point.fromLngLat(bounds.west, bounds.south),
                    Point.fromLngLat(bounds.east, bounds.south),
                    Point.fromLngLat(bounds.east, bounds.north),
                    Point.fromLngLat(bounds.west, bounds.north),
                    Point.fromLngLat(bounds.west, bounds.south)
                )
            )
        )

        suspendCancellableCoroutine { continuation ->
            tileStore.loadTileRegion(
                route.routeId,
                TileRegionLoadOptions.Builder()
                    .geometry(polygon)
                    .descriptors(listOf(tilesetDescriptor))
                    .acceptExpired(true)
                    .build(),
                { },
                { expected ->
                    expected.error?.let { continuation.resumeWithException(IllegalStateException(it.message)) }
                        ?: continuation.resume(Unit)
                }
            )
        }
    }
}
