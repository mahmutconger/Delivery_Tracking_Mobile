package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Slate950
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.OptimizedRoutePlan
import com.mapbox.maps.MapInitOptions
import com.mapbox.maps.MapView

/**
 * Rota haritası.
 *
 * Küçük hâli bir liste öğesi olarak gösterilir; tam ekran düğmesi haritayı bir [Dialog] içinde
 * açar. Emülatörde asıl rahat kullanım tam ekran modunda: orada liste ile jest çakışması hiç yok.
 */
@Composable
fun OfflineRouteMap(
    route: DailyRoute,
    plan: OptimizedRoutePlan?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasAccessToken = remember(context) {
        val tokenId = context.resources.getIdentifier(
            "mapbox_access_token",
            "string",
            context.packageName
        )
        tokenId != 0 && context.getString(tokenId).isNotBlank()
    }
    if (!hasAccessToken) return

    var isFullscreen by rememberSaveable(route.routeId) { mutableStateOf(false) }

    val compactModifier = modifier
        .fillMaxWidth()
        .height(COMPACT_MAP_HEIGHT)
        .clip(RoundedCornerShape(20.dp))

    if (isFullscreen) {
        // Tam ekranda ikinci bir GL yüzeyi açık tutmuyoruz; emülatörde iki Mapbox bağlamı
        // aynı anda çizim yapınca kare hızı gözle görülür düşüyor.
        Box(modifier = compactModifier.background(MapPlaceholderColor))
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            RouteMapSurface(
                route = route,
                plan = plan,
                isFullscreen = true,
                onToggleFullscreen = { isFullscreen = false },
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        RouteMapSurface(
            route = route,
            plan = plan,
            isFullscreen = false,
            onToggleFullscreen = { isFullscreen = true },
            modifier = compactModifier
        )
    }
}

@Composable
private fun RouteMapSurface(
    route: DailyRoute,
    plan: OptimizedRoutePlan?,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mapState = remember { RouteMapState() }
    var selectedStopId by rememberSaveable(route.routeId) { mutableStateOf<String?>(null) }
    mapState.onStopSelected = { stopId -> selectedStopId = stopId }

    // Durak silinmiş ya da rota değişmişse açık kalan kartı düşür.
    val selectedStop = selectedStopId?.let { id -> route.stops.firstOrNull { it.stopId == id } }

    Box(modifier = modifier.mapWheelZoom { delta -> mapState.mapView?.nudgeZoom(delta) }) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                MapView(viewContext, MapInitOptions(viewContext)).apply {
                    prepareForDriverUse(mapState)
                    mapState.mapView = this
                }
            },
            update = { mapView ->
                mapState.mapView = mapView
                mapView.renderRoute(route, plan, mapState, context)
            },
            onRelease = { mapView ->
                // LazyColumn öğeyi geri dönüştürdüğünde MapView'i kendimiz yok etmezsek
                // GL bağlamı ekran kapanana kadar ayakta kalıyor: Mapbox'ın otomatik yaşam
                // döngüsü yalnızca host lifecycle yok olunca DESTROYED durumuna geçiyor.
                mapState.mapView = null
                mapState.onStopSelected = null
                if (mapView.mapboxMap.isValid()) {
                    mapView.onDestroy()
                }
            }
        )

        MapControlStack(
            isFullscreen = isFullscreen,
            onZoomIn = { mapState.mapView?.stepZoom(ZOOM_STEP) },
            onZoomOut = { mapState.mapView?.stepZoom(-ZOOM_STEP) },
            onFitRoute = { mapState.mapView?.fitToRoute(route, plan, animate = true) },
            onToggleFullscreen = onToggleFullscreen,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = MAPBOX_ATTRIBUTION_CLEARANCE)
        )

        if (selectedStop != null) {
            // Kart kontrollerin soluna yerleşiyor. Ortak bir sütuna koyulduğunda 340dp'lik
            // küçük haritada ikisi dikey alan için yarışıp kartın alt satırı kırpılıyordu.
            StopDetailCallout(
                stop = selectedStop,
                optimizedPosition = plan?.orderedStops
                    ?.indexOfFirst { it.stopId == selectedStop.stopId }
                    ?.takeIf { it >= 0 }
                    ?.plus(1),
                leg = plan?.legs?.firstOrNull { it.toStopId == selectedStop.stopId },
                onDismiss = { selectedStopId = null },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(
                        start = 10.dp,
                        end = CONTROL_STACK_CLEARANCE,
                        bottom = MAPBOX_ATTRIBUTION_CLEARANCE
                    )
            )
        }
    }
}

/**
 * Fare tekerleğini haritanın zoom'una bağlar.
 *
 * MapView'in kendi tekerlek desteği burada işe yaramıyor: tekerlek olayları
 * `dispatchGenericMotionEvent` üzerinden akıyor ve MapView'in dokunma sırasında çağırdığı
 * `requestDisallowInterceptTouchEvent` bu yolu kapsamıyor; olay LazyColumn'a gidip listeyi
 * kaydırıyordu. [PointerEventPass.Initial] ile listeden önce yakalayıp tüketiyoruz.
 */
private fun Modifier.mapWheelZoom(onZoom: (Double) -> Unit): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.type != PointerEventType.Scroll) continue
            val scrolled = event.changes.sumOf { it.scrollDelta.y.toDouble() }
            if (scrolled == 0.0) continue
            // Tekerleği yukarı itmek negatif geliyor; yakınlaştırma bekleniyor.
            onZoom(-scrolled * WHEEL_ZOOM_PER_NOTCH)
            event.changes.forEach { it.consume() }
        }
    }
}

private const val WHEEL_ZOOM_PER_NOTCH = 0.5
/** Mapbox logosu ve atıf simgesi kaplanmasın diye alt boşluk. */
private val MAPBOX_ATTRIBUTION_CLEARANCE = 28.dp
/** Kontrol yığını genişliği (44) + kenar boşluğu (12) + araya boşluk (12). */
private val CONTROL_STACK_CLEARANCE = 68.dp
private val COMPACT_MAP_HEIGHT = 340.dp
private val MapPlaceholderColor = Slate950.copy(alpha = 0.06f)
