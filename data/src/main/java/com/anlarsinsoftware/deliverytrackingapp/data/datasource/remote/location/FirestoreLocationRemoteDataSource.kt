package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.location

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverLocationSample
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class FirestoreLocationRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) : LocationRemoteDataSource {

    override suspend fun updateDriverLocation(driverId: String, sample: DriverLocationSample) {
        firestore.collection(DRIVER_LOCATION_COLLECTION)
            .document(driverId)
            .set(
                mapOf(
                    "driverId" to driverId,
                    "latitude" to sample.latitude,
                    "longitude" to sample.longitude,
                    "accuracyMeters" to sample.accuracyMeters?.toDouble(),
                    "speedMetersPerSecond" to sample.speedMetersPerSecond?.toDouble(),
                    "recordedAtMillis" to sample.recordedAtMillis,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            .await()
    }

    private companion object {
        const val DRIVER_LOCATION_COLLECTION = "drivers_location"
    }
}
