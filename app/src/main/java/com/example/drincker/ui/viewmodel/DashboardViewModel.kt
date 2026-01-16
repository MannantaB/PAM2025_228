package com.example.drincker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drincker.data.model.DashboardData
import com.example.drincker.data.repository.DrinksRepository
import com.example.drincker.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardState(
    val isLoading: Boolean = false,
    val dashboardData: DashboardData? = null,
    val error: String? = null
)

data class QuickAddState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val drinksRepository: DrinksRepository
) : ViewModel() {

    private val _dashboardState = MutableStateFlow(DashboardState())
    val dashboardState: StateFlow<DashboardState> = _dashboardState.asStateFlow()

    private val _quickAddState = MutableStateFlow(QuickAddState())
    val quickAddState: StateFlow<QuickAddState> = _quickAddState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            drinksRepository.getDashboard().collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _dashboardState.value = DashboardState(isLoading = true)
                    }
                    is Resource.Success -> {
                        android.util.Log.d("Dashboard", "Data: ${result.data}")
                        _dashboardState.value = DashboardState(dashboardData = result.data)
                    }
                    is Resource.Error -> {
                        android.util.Log.e("Dashboard", "Error: ${result.message}")
                        _dashboardState.value = DashboardState(error = result.message)
                    }
                }
            }
        }
    }


    fun quickAddDrink(drinkMl: Int) {
        viewModelScope.launch {
            drinksRepository.addDrink(drinkMl).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _quickAddState.value = QuickAddState(isLoading = true)
                    }
                    is Resource.Success -> {
                        _quickAddState.value = QuickAddState(isSuccess = true)
                        loadDashboard() // <-- UNCOMMENT INI
                    }
                    is Resource.Error -> {
                        _quickAddState.value = QuickAddState(error = result.message)
                    }
                }
            }
        }
    }


    fun resetQuickAddState() {
        _quickAddState.value = QuickAddState()
    }
}