package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.delivery

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryProof
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.anlarsinsoftware.deliverytrackingapp.domain.model.ProofUploadState
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class FirestoreDeliveryRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) : DeliveryRemoteDataSource {

    override suspend fun markStopInProgress(routeId: String, stopId: String) {
        firestore.collection(DAILY_ROUTES_COLLECTION)
            .document(routeId)
            .collection(STOPS_COLLECTION)
            .document(stopId)
            .set(
                mapOf("status" to DeliveryStatus.IN_PROGRESS.firestoreValue),
                SetOptions.merge()
            )
            .await()
    }

    override suspend fun completeDelivery(
        routeId: String,
        stopId: String,
        completedAtMillis: Long,
        proof: DeliveryProof?
    ) {
        val deliveredAt = Instant.ofEpochMilli(completedAtMillis)
            .atOffset(ZoneOffset.UTC)
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val payload = mutableMapOf<String, Any?>(
            "status" to DeliveryStatus.DELIVERED.firestoreValue,
            "deliveredAt" to deliveredAt,
            "proofUploadState" to (proof?.uploadState ?: ProofUploadState.NONE).firestoreValue
        )
        proof?.remoteStoragePath?.let { path ->
            payload["proofImagePath"] = path
        }

        firestore.collection(DAILY_ROUTES_COLLECTION)
            .document(routeId)
            .collection(STOPS_COLLECTION)
            .document(stopId)
            .set(payload, SetOptions.merge())
            .await()
    }

    override suspend fun updateProofUploadState(
        routeId: String,
        stopId: String,
        remoteStoragePath: String,
        uploadState: ProofUploadState
    ) {
        firestore.collection(DAILY_ROUTES_COLLECTION)
            .document(routeId)
            .collection(STOPS_COLLECTION)
            .document(stopId)
            .set(
                mapOf(
                    "proofImagePath" to remoteStoragePath,
                    "proofUploadState" to uploadState.firestoreValue
                ),
                SetOptions.merge()
            )
            .await()
    }

    private companion object {
        const val DAILY_ROUTES_COLLECTION = "daily_routes"
        const val STOPS_COLLECTION = "stops"
    }
}
