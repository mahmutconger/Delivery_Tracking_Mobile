package com.anlarsinsoftware.deliverytrackingapp.domain.optimizer

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStop
import com.anlarsinsoftware.deliverytrackingapp.domain.model.GeoPoint
import com.anlarsinsoftware.deliverytrackingapp.domain.model.MapBounds
import com.anlarsinsoftware.deliverytrackingapp.domain.model.ProofUploadState
import com.anlarsinsoftware.deliverytrackingapp.domain.model.RouteGeometry
import com.anlarsinsoftware.deliverytrackingapp.domain.model.RouteStatus
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route.BuildNavigationLinksUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteOptimizerTest {

    private val optimizer = RouteOptimizer()

    @Test
    fun `karisik sirali duraklar cografi olarak anlamli siraya dizilir`() {
        // Duraklar batıdan doğuya dizili ama sequence alanı karışık.
        val route = routeOf(
            stopAt(sequence = 1, longitude = 29.04, id = "d"),
            stopAt(sequence = 2, longitude = 29.01, id = "a"),
            stopAt(sequence = 3, longitude = 29.03, id = "c"),
            stopAt(sequence = 4, longitude = 29.02, id = "b")
        )
        val start = GeoPoint(41.0, 29.0)

        val plan = requireNotNull(optimizer.optimize(route, start))

        assertEquals(listOf("a", "b", "c", "d"), plan.orderedStops.map { it.stopId })
        assertTrue(plan.isExactSolution)
        assertTrue(plan.travelDurationSeconds < plan.baselineDurationSeconds)
        assertTrue(plan.savedDurationSeconds > 0.0)
    }

    @Test
    fun `teslim edilen duraklar plana alinmaz`() {
        val route = routeOf(
            stopAt(sequence = 1, longitude = 29.01, id = "a", status = DeliveryStatus.DELIVERED),
            stopAt(sequence = 2, longitude = 29.02, id = "b"),
            stopAt(sequence = 3, longitude = 29.03, id = "c")
        )

        val plan = requireNotNull(optimizer.optimize(route, GeoPoint(41.0, 29.0)))

        assertEquals(listOf("b", "c"), plan.orderedStops.map { it.stopId })
        assertEquals(2 * TravelCostModel.DEFAULT_SERVICE_SECONDS, plan.serviceDurationSeconds, 0.001)
    }

    @Test
    fun `tum duraklar teslim edildiginde plan uretilmez`() {
        val route = routeOf(
            stopAt(sequence = 1, longitude = 29.01, id = "a", status = DeliveryStatus.DELIVERED),
            stopAt(sequence = 2, longitude = 29.02, id = "b", status = DeliveryStatus.DELIVERED)
        )

        assertNull(optimizer.optimize(route, GeoPoint(41.0, 29.0)))
    }

    @Test
    fun `surucu konumu yoksa ilk duraktan baslar`() {
        val route = routeOf(
            stopAt(sequence = 1, longitude = 29.01, id = "a"),
            stopAt(sequence = 2, longitude = 29.02, id = "b")
        )

        val plan = requireNotNull(optimizer.optimize(route, startPoint = null))

        assertFalse(plan.startsFromDriverLocation)
        assertEquals(29.01, plan.startPoint.longitude, 0.0001)
    }

    @Test
    fun `bacaklar baslangictan son duraga kadar kesintisiz zincir olusturur`() {
        val route = routeOf(
            stopAt(sequence = 1, longitude = 29.03, id = "c"),
            stopAt(sequence = 2, longitude = 29.01, id = "a"),
            stopAt(sequence = 3, longitude = 29.02, id = "b")
        )

        val plan = requireNotNull(optimizer.optimize(route, GeoPoint(41.0, 29.0)))

        assertEquals(RouteOptimizer.START_NODE_ID, plan.legs.first().fromNodeId)
        plan.legs.zipWithNext().forEach { (current, next) ->
            assertEquals(current.toStopId, next.fromNodeId)
        }
        assertEquals(plan.orderedStops.map { it.stopId }, plan.legs.map { it.toStopId })
        assertTrue(plan.routePoints.size >= plan.orderedStops.size + 1)
    }

    @Test
    fun `dokuzdan fazla durak icin navigasyon baglantisi parcalanir`() {
        val stops = (1..14).map { index ->
            stopAt(sequence = index, longitude = 29.0 + index * 0.01, id = "stop-$index")
        }
        val plan = requireNotNull(optimizer.optimize(routeOf(*stops.toTypedArray()), GeoPoint(41.0, 29.0)))

        val links = BuildNavigationLinksUseCase().invoke(plan)

        assertTrue("Parça sayısı 1'den fazla olmalı", links.size > 1)
        links.forEach { link ->
            val waypointCount = link.url
                .substringAfter("&waypoints=", "")
                .takeIf { it.isNotEmpty() }
                ?.split("%7C")
                ?.size
                ?: 0
            assertTrue(
                "Bağlantı başına ara durak sınırı aşıldı: $waypointCount",
                waypointCount <= BuildNavigationLinksUseCase.MAX_WAYPOINTS_PER_LINK
            )
            assertTrue(link.url.startsWith("https://www.google.com/maps/dir/?api=1"))
            assertTrue(link.url.contains("travelmode=driving"))
        }
        // Parçalar uç noktayı paylaşarak tüm durakları kapsamalı.
        assertEquals(plan.orderedStops.size, links.sumOf { it.stopLabels.size })
    }
}

private fun routeOf(vararg stops: DeliveryStop) = DailyRoute(
    routeId = "route-1",
    driverId = "driver-1",
    routeDate = "2026-07-26",
    status = RouteStatus.IN_PROGRESS,
    routeName = "Test rotası",
    geometry = RouteGeometry(
        encodedPolyline = null,
        bounds = MapBounds(north = 41.1, south = 40.9, east = 29.2, west = 28.8)
    ),
    stopCount = stops.size,
    stops = stops.toList()
)

private fun stopAt(
    sequence: Int,
    longitude: Double,
    id: String,
    latitude: Double = 41.0,
    status: DeliveryStatus = DeliveryStatus.PENDING
) = DeliveryStop(
    stopId = id,
    sequence = sequence,
    customerName = "Müşteri $id",
    address = "Adres $id",
    latitude = latitude,
    longitude = longitude,
    status = status,
    deliveredAtMillis = null,
    proofImagePath = null,
    proofUploadState = ProofUploadState.NONE
)
