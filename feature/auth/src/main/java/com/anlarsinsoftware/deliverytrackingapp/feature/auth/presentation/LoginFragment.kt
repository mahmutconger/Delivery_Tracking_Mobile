package com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.anlarsinsoftware.deliverytrackingapp.feature.auth.R
import com.anlarsinsoftware.deliverytrackingapp.feature.auth.databinding.FragmentLoginBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupInputListeners()
        setupClickListeners()
        observeState()
    }

    private fun setupInputListeners() {
        binding.etEmail.doAfterTextChanged { text ->
            viewModel.onEvent(AuthUiEvent.EmailChanged(text?.toString() ?: ""))
        }
        binding.etPassword.doAfterTextChanged { text ->
            viewModel.onEvent(AuthUiEvent.PasswordChanged(text?.toString() ?: ""))
        }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                viewModel.onEvent(AuthUiEvent.Submit)
                true
            } else false
        }
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            viewModel.onEvent(AuthUiEvent.Submit)
        }
        binding.btnGoRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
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

    private fun renderState(state: AuthUiState) {
        binding.progressBar.isVisible = state.isLoading
        binding.btnLogin.isEnabled = !state.isLoading
        binding.btnGoRegister.isEnabled = !state.isLoading

        binding.tilEmail.error = state.emailError
        binding.tilPassword.error = state.passwordError

        if (state.errorMessage != null) {
            binding.tvError.isVisible = true
            binding.tvError.text = state.errorMessage
        } else {
            binding.tvError.isVisible = false
        }
    }

    private fun handleEffect(effect: AuthUiEffect) {
        when (effect) {
            AuthUiEffect.NavigateToHome -> {
                findNavController().navigate(R.id.action_login_to_route_list)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
