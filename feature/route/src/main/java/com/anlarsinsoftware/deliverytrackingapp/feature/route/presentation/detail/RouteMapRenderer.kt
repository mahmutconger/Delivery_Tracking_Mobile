package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.MotionEvent
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.anlarsinsoftware.deliverytrackingapp.domain.model.OptimizedRoutePlan
import com.mapbox.geojson.LineString
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraBoundsOptions
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.ClickInteraction
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.ImageHolder
import com.mapbox.maps.MapView
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.LocationPuck2D
import com.mapbox.maps.plugin.PuckBearing
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.animation.easeTo
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.createPolylineAnnotationManager
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.scalebar.scalebar
import com.mapbox.maps.util.isEmpty

/**
 * Tek bir [MapView] örneğinin çizim durumu.
 *
 * Kamera yalnızca ilk yüklemede ve kullanıcı "rotaya sığdır" dediğinde değişir. Eskiden her
 * recomposition'da [MapView.renderRoute] kamerayı sıfırladığı için kullanıcının yakınlaştırması
 * anında geri alınıyordu.
 */
internal class RouteMapState {
    /** Kontrol düğmelerinin kamerayı sürebilmesi için tutulan canlı view referansı. */
    var mapView: MapView? = null
    var isStyleRequested: Boolean = false
    var isStyleReady: Boolean = false
    var cameraAppliedForRouteId: String? = null
    var renderedSignature: String? = null
    var latestRoute: DailyRoute? = null
    var latestPlan: OptimizedRoutePlan? = null

    /** Bir durak işaretçisine tıklandığında durak kimliği, boşluğa tıklandığında null. */
    var onStopSelected: ((String?) -> Unit)? = null

    /** Tıklanan işaretçiden durağa dönmek için; çizim her yenilendiğinde tazelenir. */
    val stopIdByAnnotationId: MutableMap<String, String> = mutableMapOf()
}

/**
 * Emülatörde kullanılabilir bir harita için gereken jest ve kamera ayarları.
 *
 * Döndürme ve eğme kapalı: fare ile yanlışlıkla tetikleniyor ve rotayı okunamaz hale getiriyor.
 * [quickZoomEnabled] açık, çünkü çift tıkla-sürükle emülatörde tek parmakla (fare ile) zoom
 * yapmanın en güvenilir yolu.
 */
@OptIn(MapboxExperimental::class)
@SuppressLint("ClickableViewAccessibility")
internal fun MapView.prepareForDriverUse(state: RouteMapState) {
    // Harita yüzeyi tıklaması her zaman en son tetiklenir; bir işaretçiye basıldığında
    // annotation katmanı olayı tüketiyor, buraya yalnızca boşluğa yapılan dokunuşlar geliyor.
    mapboxMap.addInteraction(
        ClickInteraction {
            state.onStopSelected?.invoke(null)
            true
        }
    )

    gestures.updateSettings {
        scrollEnabled = true
        pinchToZoomEnabled = true
        pinchScrollEnabled = true
        doubleTapToZoomInEnabled = true
        doubleTouchToZoomOutEnabled = true
        quickZoomEnabled = true
        scrollDecelerationEnabled = true
        rotateEnabled = false
        pitchEnabled = false
    }
    scalebar.enabled = false
    showDriverVehicle()

    mapboxMap.setBounds(
        CameraBoundsOptions.Builder()
            .minZoom(MIN_ZOOM)
            .maxZoom(MAX_ZOOM)
            .build()
    )

    // Harita kaydırılabilir bir listenin içinde. Dokunma başlar başlamaz listeye "bu hareketi
    // sen alma" demezsek dikey sürükleme haritaya hiç ulaşmıyor, liste kaydırılıyor.
    setOnTouchListener { view, event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN,
            MotionEvent.ACTION_MOVE -> view.parent?.requestDisallowInterceptTouchEvent(true)

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> view.parent?.requestDisallowInterceptTouchEvent(false)
        }
        false
    }
}

/**
 * Sürücünün konumunu araç simgesiyle gösterir.
 *
 * Mapbox konum bileşeni kullanılıyor: konumu kendi sağlayıcısıyla canlı takip eder, biz ayrıca
 * bir annotation güncellemek zorunda kalmayız. Konum izni yoksa bileşen sessizce hiçbir şey
 * çizmez, uygulama etkilenmez.
 */
private fun MapView.showDriverVehicle() {
    val density = context.resources.displayMetrics.density
    location.updateSettings {
        enabled = true
        locationPuck = LocationPuck2D(
            bearingImage = ImageHolder.from(VehicleMarkerFactory.create(density))
        )
        puckBearingEnabled = true
        // Pusula yerine gidiş yönü: emülatörde pusula sensörü anlamlı veri üretmiyor.
        puckBearing = PuckBearing.COURSE
        // Emülatörde konum doğruluğu çok geniş olabiliyor, halka haritayı kaplıyor.
        showAccuracyRing = false
        pulsingEnabled = false
    }
}

/**
 * Fare tekerleği için anlık zoom. Tekerlek hızlı hızlı tetiklendiği için animasyon yok:
 * [stepZoom] kullanılsaydı üst üste binen easeTo animasyonları takılmaya yol açardı.
 */
internal fun MapView.nudgeZoom(delta: Double) {
    if (!mapboxMap.isValid()) return
    val target = (mapboxMap.cameraState.zoom + delta).coerceIn(MIN_ZOOM, MAX_ZOOM)
    mapboxMap.setCamera(CameraOptions.Builder().zoom(target).build())
}

/** Zoom butonlarının çağırdığı adım. Sınırlara dayandığında sessizce durur. */
internal fun MapView.stepZoom(delta: Double) {
    if (!mapboxMap.isValid()) return
    val current = mapboxMap.cameraState.zoom
    val target = (current + delta).coerceIn(MIN_ZOOM, MAX_ZOOM)
    if (target == current) return
    mapboxMap.easeTo(
        CameraOptions.Builder().zoom(target).build(),
        MapAnimationOptions.mapAnimationOptions { duration(ZOOM_ANIMATION_MILLIS) }
    )
}

/**
 * Kamerayı rotanın tamamı görünecek şekilde ayarlar.
 *
 * Asenkron [com.mapbox.maps.plugin.delegates.MapCameraManagerDelegate.cameraForCoordinates]
 * kullanılıyor: senkron sürüm harita henüz ölçülmediyse boş sonuç döndürüyor ve ilk açılışta
 * kamera hiç kurulmuyordu.
 */
internal fun MapView.fitToRoute(
    route: DailyRoute,
    plan: OptimizedRoutePlan?,
    animate: Boolean
) {
    if (!mapboxMap.isValid()) return
    val points = route.focusPoints(plan)
    if (points.isEmpty()) return

    if (points.size == 1) {
        val single = CameraOptions.Builder()
            .center(points.first())
            .zoom(SINGLE_POINT_ZOOM)
            .build()
        if (animate) {
            mapboxMap.easeTo(
                single,
                MapAnimationOptions.mapAnimationOptions { duration(FIT_ANIMATION_MILLIS) }
            )
        } else {
            mapboxMap.setCamera(single)
        }
        return
    }

    mapboxMap.cameraForCoordinates(
        coordinates = points,
        camera = CameraOptions.Builder().build(),
        coordinatesPadding = EdgeInsets(FIT_PADDING, FIT_PADDING, FIT_PADDING, FIT_PADDING),
        maxZoom = MAX_FIT_ZOOM,
        offset = null
    ) { camera ->
        if (camera.isEmpty || !mapboxMap.isValid()) return@cameraForCoordinates
        if (animate) {
            mapboxMap.easeTo(
                camera,
                MapAnimationOptions.mapAnimationOptions { duration(FIT_ANIMATION_MILLIS) }
            )
        } else {
            mapboxMap.setCamera(camera)
        }
    }
}

/**
 * Stili bir kez yükler, çizimleri yalnızca veri gerçekten değiştiğinde yeniler ve kamerayı
 * yalnızca rota ilk kez gösterildiğinde konumlandırır.
 */
internal fun MapView.renderRoute(
    route: DailyRoute,
    plan: OptimizedRoutePlan?,
    state: RouteMapState,
    context: Context
) {
    if (!mapboxMap.isValid()) return
    state.latestRoute = route
    state.latestPlan = plan

    if (!state.isStyleRequested) {
        state.isStyleRequested = true
        mapboxMap.loadStyle(Style.STANDARD) {
            state.isStyleReady = true
            drawLatest(state, context)
        }
        return
    }
    // Stil hâlâ yükleniyorsa çizim yapamayız; yükleme bitince en güncel veri çizilir.
    if (!state.isStyleReady) return
    drawLatest(state, context)
}

private fun MapView.drawLatest(state: RouteMapState, context: Context) {
    if (!mapboxMap.isValid()) return
    val route = state.latestRoute ?: return
    val plan = state.latestPlan

    val signature = route.renderSignature(plan)
    if (state.renderedSignature == signature) return
    state.renderedSignature = signature

    drawRoute(route, plan, state, context)

    if (state.cameraAppliedForRouteId != route.routeId) {
        state.cameraAppliedForRouteId = route.routeId
        focusInitialCamera(route, plan)
    }
}

/** İlk kadraj: yolda olan bir durak varsa ona odaklan, yoksa rotanın tamamını göster. */
private fun MapView.focusInitialCamera(route: DailyRoute, plan: OptimizedRoutePlan?) {
    val activeStop = route.stops.firstOrNull { it.status == DeliveryStatus.IN_PROGRESS }
    if (activeStop != null) {
        mapboxMap.setCamera(
            CameraOptions.Builder()
                .center(Point.fromLngLat(activeStop.longitude, activeStop.latitude))
                .zoom(ACTIVE_STOP_ZOOM)
                .build()
        )
        return
    }
    fitToRoute(route, plan, animate = false)
}

private fun MapView.drawRoute(
    route: DailyRoute,
    plan: OptimizedRoutePlan?,
    state: RouteMapState,
    context: Context
) {
    val density = context.resources.displayMetrics.density
    annotations.cleanup()
    val polylineManager = annotations.createPolylineAnnotationManager()

    // Sunucudan gelen ham güzergah arka planda soluk kalır.
    val cachedCoordinates = route.geometry.encodedPolyline?.let { polyline ->
        runCatching { LineString.fromPolyline(polyline, POLYLINE_PRECISION).coordinates() }
            .getOrElse { emptyList() }
    }.orEmpty()
    if (cachedCoordinates.isNotEmpty()) {
        polylineManager.create(
            PolylineAnnotationOptions()
                .withPoints(cachedCoordinates)
                .withLineColor(Color.parseColor(CACHED_LINE_COLOR))
                .withLineWidth(if (plan == null) 5.0 else 3.0)
        )
    }

    // Dijkstra ile hesaplanan sıra öne çıkarılır.
    val optimizedCoordinates = plan?.routePoints
        ?.map { Point.fromLngLat(it.longitude, it.latitude) }
        .orEmpty()
    if (optimizedCoordinates.size > 1) {
        polylineManager.create(
            PolylineAnnotationOptions()
                .withPoints(optimizedCoordinates)
                .withLineColor(Color.parseColor(OPTIMIZED_LINE_COLOR))
                .withLineWidth(6.0)
        )
    }

    val optimizedPositions = plan?.orderedStops
        ?.mapIndexed { index, stop -> stop.stopId to index + 1 }
        ?.toMap()
        .orEmpty()

    val pointManager = annotations.createPointAnnotationManager()
    state.stopIdByAnnotationId.clear()
    route.stops.forEach { stop ->
        val markerBitmap = StopMarkerFactory.create(
            status = stop.status,
            sequence = optimizedPositions[stop.stopId] ?: stop.sequence,
            density = density
        )
        val annotation = pointManager.create(
            PointAnnotationOptions()
                .withPoint(Point.fromLngLat(stop.longitude, stop.latitude))
                .withIconImage(markerBitmap)
        )
        state.stopIdByAnnotationId[annotation.id] = stop.stopId
    }

    // true döndürmek olayı tüketir; harita yüzeyi tıklaması tetiklenmez, kart açık kalır.
    pointManager.addClickListener { annotation ->
        state.stopIdByAnnotationId[annotation.id]?.let { stopId ->
            state.onStopSelected?.invoke(stopId)
        }
        true
    }
}

/** Kadraja girmesi gereken tüm noktalar: duraklar, optimize güzergah ve önbellekteki çizgi. */
private fun DailyRoute.focusPoints(plan: OptimizedRoutePlan?): List<Point> = buildList {
    stops.forEach { add(Point.fromLngLat(it.longitude, it.latitude)) }
    plan?.routePoints?.forEach { add(Point.fromLngLat(it.longitude, it.latitude)) }
    if (isEmpty()) {
        geometry.encodedPolyline?.let { polyline ->
            runCatching { LineString.fromPolyline(polyline, POLYLINE_PRECISION).coordinates() }
                .getOrNull()
                ?.let(::addAll)
        }
    }
}

/** Çizimin yenilenmesi gerekip gerekmediğini belirleyen ucuz imza. */
private fun DailyRoute.renderSignature(plan: OptimizedRoutePlan?): String = buildString {
    append(routeId)
    append('|')
    append(geometry.encodedPolyline?.hashCode() ?: 0)
    stops.forEach { stop ->
        append('|')
        append(stop.stopId)
        append(':')
        append(stop.status.name)
        append(':')
        append(stop.latitude)
        append(':')
        append(stop.longitude)
    }
    append("|plan:")
    append(plan?.orderedStops?.joinToString(",") { it.stopId } ?: "-")
    append(':')
    append(plan?.routePoints?.size ?: 0)
}

internal const val ZOOM_STEP = 1.0
private const val MIN_ZOOM = 3.0
private const val MAX_ZOOM = 19.0
private const val MAX_FIT_ZOOM = 16.5
private const val ACTIVE_STOP_ZOOM = 15.0
private const val SINGLE_POINT_ZOOM = 14.0
private const val FIT_PADDING = 64.0
private const val ZOOM_ANIMATION_MILLIS = 260L
private const val FIT_ANIMATION_MILLIS = 600L
private const val POLYLINE_PRECISION = 5
private const val CACHED_LINE_COLOR = "#94A3B8"
private const val OPTIMIZED_LINE_COLOR = "#1D4ED8"
