package com.anlarsinsoftware.deliverytrackingapp.domain.model

data class RouteGeometry(
    val encodedPolyline: String?,
    val bounds: MapBounds?,
    val zoomHint: Double = 13.0
)
