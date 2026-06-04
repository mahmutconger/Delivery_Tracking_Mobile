package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.DeliveryTrackingAppTheme
import com.anlarsinsoftware.deliverytrackingapp.feature.route.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RouteDetailFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            DeliveryTrackingAppTheme {
                RouteDetailRoute(
                    onOpenDelivery = { routeId, stopId ->
                        val bundle = android.os.Bundle().apply {
                            putString("routeId", routeId)
                            putString("stopId", stopId)
                        }
                        findNavController().navigate(R.id.action_route_detail_to_delivery, bundle)
                    }
                )
            }
        }
    }
}
