package com.anlarsinsoftware.deliverytrackingapp.feature.tracking.presentation

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.R
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.databinding.FragmentTrackingPermissionBinding
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.service.DriverLocationForegroundService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TrackingPermissionFragment : Fragment() {

    private var _binding: FragmentTrackingPermissionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TrackingPermissionViewModel by viewModels()

    private val foregroundLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.onEvent(TrackingPermissionUiEvent.Refresh)
    }

    private val backgroundLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.onEvent(TrackingPermissionUiEvent.Refresh)
    }

    private val notificationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.onEvent(TrackingPermissionUiEvent.Refresh)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrackingPermissionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeState()
    }

    // Sistem ayarlarından geri dönünce (arka plan izni için) durumu yenile
    override fun onResume() {
        super.onResume()
        viewModel.onEvent(TrackingPermissionUiEvent.Refresh)
    }

    private fun setupClickListeners() {
        binding.btnRequestPermissions.setOnClickListener {
            val state = viewModel.uiState.value
            when {
                !state.hasForegroundLocation -> {
                    foregroundLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    )
                }
                !state.hasBackgroundLocation && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                    backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                }
                !state.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    private fun renderState(state: TrackingPermissionUiState) {
        updatePermissionChip(binding.chipForeground, state.hasForegroundLocation, binding.tvForegroundStatus)
        updatePermissionChip(binding.chipBackground, state.hasBackgroundLocation, binding.tvBackgroundStatus)
        updatePermissionChip(binding.chipNotification, state.hasNotificationPermission, binding.tvNotificationStatus)

        val allGranted = state.hasForegroundLocation &&
            state.hasBackgroundLocation &&
            state.hasNotificationPermission

        when {
            allGranted -> {
                binding.btnRequestPermissions.text = getString(R.string.tracking_ready_title)
                binding.btnRequestPermissions.isEnabled = false
                DriverLocationForegroundService.start(requireContext())
            }
            !state.hasForegroundLocation -> {
                binding.btnRequestPermissions.text = getString(R.string.tracking_request_foreground)
                binding.btnRequestPermissions.isEnabled = true
            }
            !state.hasBackgroundLocation -> {
                binding.btnRequestPermissions.text = getString(R.string.tracking_request_background)
                binding.btnRequestPermissions.isEnabled = true
            }
            !state.hasNotificationPermission -> {
                binding.btnRequestPermissions.text = getString(R.string.tracking_request_notification)
                binding.btnRequestPermissions.isEnabled = true
            }
        }
    }

    private fun updatePermissionChip(
        chip: com.google.android.material.chip.Chip,
        granted: Boolean,
        statusTextView: android.widget.TextView
    ) {
        if (granted) {
            chip.text = getString(R.string.tracking_permission_granted)
            chip.chipBackgroundColor = android.content.res.ColorStateList.valueOf(0xFF2FC59B.toInt())
            chip.setTextColor(0xFFFFFFFF.toInt())
            statusTextView.text = getString(R.string.tracking_permission_granted)
            statusTextView.setTextColor(0xFF2FC59B.toInt())
        } else {
            chip.text = "Bekliyor"
            chip.chipBackgroundColor = android.content.res.ColorStateList.valueOf(0xFFEDE9FE.toInt())
            chip.setTextColor(0xFF6E46C5.toInt())
            statusTextView.text = getString(R.string.tracking_permission_missing)
            statusTextView.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
