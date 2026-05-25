package com.anlarsinsoftware.deliverytrackingapp.domain.model

enum class RouteStatus(val firestoreValue: String, val displayName: String) {
    DRAFT("draft", "Taslak"),
    ASSIGNED("assigned", "Atandı"),
    IN_PROGRESS("in_progress", "Devam Ediyor"),
    COMPLETED("completed", "Tamamlandı"),
    CANCELLED("cancelled", "İptal Edildi");

    companion object {
        fun fromFirestore(value: String): RouteStatus =
            entries.firstOrNull { it.firestoreValue == value } ?: DRAFT
    }
}
