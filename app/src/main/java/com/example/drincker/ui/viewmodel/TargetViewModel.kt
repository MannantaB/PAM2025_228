package com.example.drincker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drincker.data.model.Target
import com.example.drincker.data.repository.TargetRepository
import com.example.drincker.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TargetState(
    val isLoading: Boolean = false,
    val target: Target? = null,
    val hasTarget: Boolean = false,
    val error: String? = null
)

data class SetTargetState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TargetViewModel @Inject constructor(
    private val targetRepository: TargetRepository
) : ViewModel() {

    private val _targetState = MutableStateFlow(TargetState())
    val targetState: StateFlow<TargetState> = _targetState.asStateFlow()

    private val _setTargetState = MutableStateFlow(SetTargetState())
    val setTargetState: StateFlow<SetTargetState> = _setTargetState.asStateFlow()

    init {
        loadTarget()
    }

    fun loadTarget() {
        viewModelScope.launch {
            targetRepository.getTarget().collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _targetState.value = TargetState(isLoading = true)
                    }
                    is Resource.Success -> {
                        _targetState.value = TargetState(
                            target = result.data,
                            hasTarget = result.data != null
                        )
                    }
                    is Resource.Error -> {
                        _targetState.value = TargetState(error = result.message)
                    }
                }
            }
        }
    }

    fun setTarget(targetMl: Int) {
        viewModelScope.launch {
            targetRepository.setTarget(targetMl).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _setTargetState.value = SetTargetState(isLoading = true)
                    }
                    is Resource.Success -> {
                        _setTargetState.value = SetTargetState(isSuccess = true)
                        loadTarget() // Refresh target after setting
                    }
                    is Resource.Error -> {
                        _setTargetState.value = SetTargetState(error = result.message)
                    }
                }
            }
        }
    }

    fun resetSetTargetState() {
        _setTargetState.value = SetTargetState()
    }
}