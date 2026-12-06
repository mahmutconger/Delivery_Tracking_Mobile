package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.notification

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverNotification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreNotificationRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) : NotificationRemoteDataSource {

    override fun observeNotificationsForRoute(
        routeId: String
    ): Flow<AppResult<List<DriverNotification>>> = callbackFlow {
        trySend(AppResult.Loading)
        val driverId = firebaseAuth.currentUser?.uid
        if (driverId == null) {
            trySend(AppResult.Error(message = "Bildirimler için oturum bulunamadı."))
            awaitClose { }
            return@callbackFlow
        }
        // driverId filtresi güvenlik kuralının liste sorgusunu kabul etmesi için zorunlu.
        val registration = firestore.collection(NOTIFICATIONS_COLLECTION)
            .whereEqualTo("driverId", driverId)
            .whereEqualTo("routeId", routeId)
            .orderBy("createdAt")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(
                        AppResult.Error(
                            message = "Bildirimler yüklenirken hata oluştu.",
                            throwable = error
                        )
                    )
                    return@addSnapshotListener
                }
                val notifications = snapshot?.documents.orEmpty().mapNotNull { it.toDriverNotification() }
                trySend(AppResult.Success(data = notifications, fromCache = snapshot?.metadata?.isFromCache == true))
            }
        awaitClose { registration.remove() }
    }

    private fun DocumentSnapshot.toDriverNotification(): DriverNotification? {
        return DriverNotification(
            id = id,
            routeId = getString("routeId") ?: return null,
            stopId = getString("stopId"),
            driverId = getString("driverId") ?: return null,
            channel = getString("channel").orEmpty(),
            recipient = getString("recipient").orEmpty(),
            templateKey = getString("templateKey").orEmpty(),
            status = getString("status").orEmpty(),
            sentAt = timestampToMillis("sentAt"),
            deliveredAt = timestampToMillis("deliveredAt"),
            errorMessage = getString("errorMessage"),
            createdAt = timestampToMillis("createdAt")
        )
    }

    private fun DocumentSnapshot.timestampToMillis(field: String): Long? =
        when (val raw = get(field)) {
            is com.google.firebase.Timestamp -> raw.toDate().time
            is Number -> raw.toLong()
            else -> null
        }

    private companion object {
        const val NOTIFICATIONS_COLLECTION = "notifications"
    }
}
