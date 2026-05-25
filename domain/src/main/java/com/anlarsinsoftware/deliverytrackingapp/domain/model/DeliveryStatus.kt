package com.anlarsinsoftware.deliverytrackingapp.domain.model

enum class DeliveryStatus(val firestoreValue: String) {
    PENDING("pending"),
    IN_PROGRESS("in_progress"),
    DELIVERED("delivered");

    companion object {
        fun fromFirestore(value: String): DeliveryStatus =
            entries.firstOrNull { it.firestoreValue == value } ?: PENDING
    }
}
