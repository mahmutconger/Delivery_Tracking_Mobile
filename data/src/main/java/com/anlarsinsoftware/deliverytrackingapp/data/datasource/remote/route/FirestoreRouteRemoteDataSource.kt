package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.route

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStop
import com.anlarsinsoftware.deliverytrackingapp.domain.model.MapBounds
import com.anlarsinsoftware.deliverytrackingapp.domain.model.ProofUploadState
import com.anlarsinsoftware.deliverytrackingapp.domain.model.RouteGeometry
import com.anlarsinsoftware.deliverytrackingapp.domain.model.RouteStatus
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreRouteRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) : RouteRemoteDataSource {

    override fun observeDailyRoutes(
        driverId: String,
        routeDate: String
    ): Flow<AppResult<List<DailyRoute>>> = callbackFlow {
        trySend(AppResult.Loading)
        val registration = firestore.collection(DAILY_ROUTES_COLLECTION)
            .whereEqualTo("driverId", driverId)
            .whereEqualTo("routeDate", routeDate)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(
                        AppResult.Error(
                            message = "Rotalar yüklenirken hata oluştu.",
                            throwable = error
                        )
                    )
                    return@addSnapshotListener
                }

                val routes = snapshot?.documents.orEmpty().mapNotNull { document ->
                    document.toDailyRoute()
                }
                trySend(
                    AppResult.Success(
                        data = routes,
                        fromCache = snapshot?.metadata?.isFromCache == true
                    )
                )
            }
        awaitClose {
            registration.remove()
        }
    }

    override fun observeRoute(routeId: String): Flow<AppResult<DailyRoute>> = callbackFlow {
        trySend(AppResult.Loading)
        val routeReference = firestore.collection(DAILY_ROUTES_COLLECTION).document(routeId)
        var stopRegistration: ListenerRegistration? = null
        var currentRoute: DailyRoute? = null

        val routeRegistration = routeReference.addSnapshotListener { routeSnapshot, routeError ->
            if (routeError != null) {
                trySend(
                    AppResult.Error(
                        message = "Rota detayı yüklenirken hata oluştu.",
                        throwable = routeError
                    )
                )
                return@addSnapshotListener
            }

            val route = routeSnapshot?.toDailyRoute() ?: return@addSnapshotListener
            currentRoute = route
            stopRegistration?.remove()
            stopRegistration = routeReference.collection(STOPS_COLLECTION)
                .orderBy("sequence")
                .addSnapshotListener { stopSnapshot, stopError ->
                    if (stopError != null) {
                        trySend(
                            AppResult.Error(
                                message = "Teslimat durakları yüklenirken hata oluştu.",
                                throwable = stopError
                            )
                        )
                        return@addSnapshotListener
                    }

                    val updatedRoute = route.copy(
                        stops = stopSnapshot?.documents.orEmpty().mapNotNull { it.toDeliveryStop() }
                    )
                    val fromCache = (routeSnapshot?.metadata?.isFromCache == true) ||
                        (stopSnapshot?.metadata?.isFromCache == true)
                    trySend(
                        AppResult.Success(
                            data = updatedRoute,
                            fromCache = fromCache
                        )
                    )
                }
        }

        awaitClose {
            routeRegistration.remove()
            stopRegistration?.remove()
            currentRoute = null
        }
    }

    private fun DocumentSnapshot.toDailyRoute(): DailyRoute? {
        val boundsMap = get("bounds") as? Map<*, *>
        val bounds = boundsMap?.let {
            MapBounds(
                north = (it["north"] as? Number)?.toDouble() ?: 0.0,
                south = (it["south"] as? Number)?.toDouble() ?: 0.0,
                east = (it["east"] as? Number)?.toDouble() ?: 0.0,
                west = (it["west"] as? Number)?.toDouble() ?: 0.0
            )
        }
        return DailyRoute(
            routeId = id,
            driverId = getString("driverId"),
            routeDate = getString("routeDate").orEmpty(),
            status = RouteStatus.fromFirestore(getString("status").orEmpty()),
            routeName = getString("routeName").orEmpty(),
            geometry = RouteGeometry(
                encodedPolyline = getString("encodedPolyline"),
                bounds = bounds
            ),
            stopCount = getLong("stopCount")?.toInt() ?: 0
        )
    }

    private fun DocumentSnapshot.toDeliveryStop(): DeliveryStop? {
        return DeliveryStop(
            stopId = id,
            sequence = getLong("sequence")?.toInt() ?: return null,
            customerName = getString("customerName").orEmpty(),
            address = getString("address").orEmpty(),
            latitude = getDouble("latitude") ?: 0.0,
            longitude = getDouble("longitude") ?: 0.0,
            status = DeliveryStatus.fromFirestore(getString("status").orEmpty()),
            deliveredAtMillis = when (val raw = get("deliveredAt")) {
                is String -> runCatching {
                    OffsetDateTime.parse(raw, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toInstant().toEpochMilli()
                }.getOrNull()
                is com.google.firebase.Timestamp -> raw.toDate().time
                is Number -> raw.toLong()
                else -> null
            },
            proofImagePath = getString("proofImagePath"),
            proofUploadState = ProofUploadState.fromFirestore(getString("proofUploadState").orEmpty())
        )
    }

    private companion object {
        const val DAILY_ROUTES_COLLECTION = "daily_routes"
        const val STOPS_COLLECTION = "stops"
    }
}
