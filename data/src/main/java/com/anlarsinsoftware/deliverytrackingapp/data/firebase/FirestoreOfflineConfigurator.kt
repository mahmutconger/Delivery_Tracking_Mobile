package com.anlarsinsoftware.deliverytrackingapp.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import javax.inject.Inject

class FirestoreOfflineConfigurator @Inject constructor() {

    fun configure(firestore: FirebaseFirestore): FirebaseFirestore {
        val persistentCacheSettings = PersistentCacheSettings.newBuilder()
            .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
            .build()

        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(persistentCacheSettings)
            .build()

        firestore.firestoreSettings = settings
        return firestore
    }
}
