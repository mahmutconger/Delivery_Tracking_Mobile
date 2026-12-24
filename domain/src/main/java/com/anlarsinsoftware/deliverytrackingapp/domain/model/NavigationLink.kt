package com.anlarsinsoftware.deliverytrackingapp.domain.model

/**
 * Google Maps tek bağlantıda sınırlı sayıda ara durak kabul ettiği için
 * uzun rotalar parçalara bölünür.
 */
data class NavigationLink(
    val url: String,
    val partIndex: Int,
    val partCount: Int,
    val stopLabels: List<String>
)
