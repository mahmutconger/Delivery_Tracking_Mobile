package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.anlarsinsoftware.deliverytrackingapp.feature.route.R
import com.anlarsinsoftware.deliverytrackingapp.feature.route.databinding.FragmentProfileBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupInputListeners()
        setupClickListeners()
        observeState()
    }

    private fun setupInputListeners() {
        binding.etDisplayName.doAfterTextChanged { text ->
            viewModel.onEvent(ProfileUiEvent.DisplayNameChanged(text?.toString() ?: ""))
        }
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            viewModel.onEvent(ProfileUiEvent.Save)
        }
        binding.btnSignOut.setOnClickListener {
            viewModel.onEvent(ProfileUiEvent.SignOut)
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

    private fun renderState(state: ProfileUiState) {
        binding.progressBar.isVisible = state.isSaving
        binding.btnSave.isEnabled = !state.isSaving
        binding.btnSave.text = if (state.isSaving) {
            getString(R.string.profile_saving_button)
        } else {
            getString(R.string.profile_save_button)
        }

        val displayName = state.displayName.ifBlank { getString(R.string.route_driver_fallback) }
        binding.tvDisplayName.text = displayName
        binding.tvAvatarInitial.text = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        binding.tvEmail.text = state.email

        if (binding.etDisplayName.text?.toString() != state.displayName) {
            binding.etDisplayName.setText(state.displayName)
            binding.etDisplayName.setSelection(state.displayName.length)
        }

        when {
            state.errorMessage != null -> {
                binding.cardMessage.isVisible = true
                binding.tvMessage.text = state.errorMessage
                binding.cardMessage.setCardBackgroundColor(
                    requireContext().getColor(com.anlarsinsoftware.deliverytrackingapp.feature.route.R.color.errorBackground)
                )
            }
            state.successMessage != null -> {
                binding.cardMessage.isVisible = true
                binding.tvMessage.text = state.successMessage
                binding.cardMessage.setCardBackgroundColor(
                    requireContext().getColor(com.anlarsinsoftware.deliverytrackingapp.feature.route.R.color.successBackground)
                )
            }
            else -> binding.cardMessage.isVisible = false
        }
    }

    private fun handleEffect(effect: ProfileUiEffect) {
        when (effect) {
            ProfileUiEffect.NavigateToLogin -> {
                findNavController().navigate(R.id.action_profile_to_login)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
