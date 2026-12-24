package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.anlarsinsoftware.deliverytrackingapp.feature.route.R
import com.anlarsinsoftware.deliverytrackingapp.feature.route.databinding.FragmentRouteListBinding
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.service.DriverLocationForegroundService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RouteListFragment : Fragment() {

    private var _binding: FragmentRouteListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RouteListViewModel by viewModels()

    private val adapter = RouteAdapter { route ->
        val bundle = android.os.Bundle().apply { putString("routeId", route.routeId) }
        findNavController().navigate(R.id.action_route_list_to_route_detail, bundle)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRouteListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeState()
        DriverLocationForegroundService.start(requireContext())
    }

    private fun setupRecyclerView() {
        binding.rvRoutes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRoutes.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnTracking.setOnClickListener {
            findNavController().navigate(R.id.action_route_list_to_tracking)
        }
        binding.btnSignOut.setOnClickListener {
            viewModel.onEvent(RouteListUiEvent.SignOut)
        }
        binding.btnRefresh.setOnClickListener {
            viewModel.onEvent(RouteListUiEvent.Refresh)
        }
        binding.cardSummary.setOnClickListener {
            findNavController().navigate(R.id.action_route_list_to_profile)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        renderState(state)
                    }
                }
                launch {
                    viewModel.uiEffect.collect { effect ->
                        handleEffect(effect)
                    }
                }
            }
        }
    }

    private fun renderState(state: RouteListUiState) {
        binding.progressBar.isVisible = state.isLoading
        binding.tvDriverName.text = state.driverName.ifBlank {
            getString(R.string.route_driver_fallback)
        }
        binding.tvTotalRoutes.text = state.routes.size.toString()
        val activeCount = state.routes.count { route ->
            route.status.name != "COMPLETED"
        }
        binding.tvActiveRoutes.text = activeCount.toString()
        val deliveredCount = state.routes.sumOf { route ->
            route.stops.count { stop ->
                stop.status.name == "DELIVERED"
            }
        }
        binding.tvDeliveredCount.text = deliveredCount.toString()
        binding.tvEmpty.isVisible = !state.isLoading && state.routes.isEmpty()
        binding.rvRoutes.isVisible = !state.isLoading && state.routes.isNotEmpty()
        adapter.submitList(state.routes)
        binding.btnSignOut.isEnabled = !state.isSigningOut
        binding.btnRefresh.isEnabled = !state.isRefreshing
        binding.btnRefresh.text = getString(
            if (state.isRefreshing) R.string.route_refreshing_button else R.string.route_refresh_button
        )
    }

    private fun handleEffect(effect: RouteListUiEffect) {
        when (effect) {
            RouteListUiEffect.NavigateToLogin -> {
                findNavController().navigate(R.id.action_route_list_to_login)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
