package com.anlarsinsoftware.deliverytrackingapp.domain.model

data class DailyRoute(
    val routeId: String,
    val driverId: String?,
    val routeDate: String,
    val status: RouteStatus,
    val routeName: String,
    val geometry: RouteGeometry,
    val stopCount: Int,
    val stops: List<DeliveryStop> = emptyList()
)
