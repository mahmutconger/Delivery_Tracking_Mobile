package com.anlarsinsoftware.deliverytrackingapp.domain.model

enum class ProofUploadState(val firestoreValue: String) {
    NONE("none"),
    PENDING("pending"),
    UPLOADING("uploading"),
    UPLOADED("uploaded"),
    FAILED("failed");

    companion object {
        fun fromFirestore(value: String): ProofUploadState =
            entries.firstOrNull { it.firestoreValue == value } ?: NONE
    }
}
