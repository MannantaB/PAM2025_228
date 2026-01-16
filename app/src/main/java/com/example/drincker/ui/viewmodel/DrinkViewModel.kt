package com.example.drincker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drincker.data.model.Drink
import com.example.drincker.data.repository.DrinksRepository
import com.example.drincker.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddDrinkState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

data class HistoryState(
    val isLoading: Boolean = false,
    val drinks: List<Drink> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class DrinkViewModel @Inject constructor(
    private val drinksRepository: DrinksRepository
) : ViewModel() {

    private val _addDrinkState = MutableStateFlow(AddDrinkState())
    val addDrinkState: StateFlow<AddDrinkState> = _addDrinkState.asStateFlow()

    private val _historyState = MutableStateFlow(HistoryState())
    val historyState: StateFlow<HistoryState> = _historyState.asStateFlow()

    fun addDrink(drinkMl: Int) {
        viewModelScope.launch {
            drinksRepository.addDrink(drinkMl).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _addDrinkState.value = AddDrinkState(isLoading = true)
                    }
                    is Resource.Success -> {
                        _addDrinkState.value = AddDrinkState(isSuccess = true)
                    }
                    is Resource.Error -> {
                        _addDrinkState.value = AddDrinkState(error = result.message)
                    }
                }
            }
        }
    }

    fun loadHistory() {
        viewModelScope.launch {
            drinksRepository.getDrinkHistory().collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _historyState.value = HistoryState(isLoading = true)
                    }
                    is Resource.Success -> {
                        _historyState.value = HistoryState(drinks = result.data ?: emptyList())
                    }
                    is Resource.Error -> {
                        _historyState.value = HistoryState(error = result.message)
                    }
                }
            }
        }
    }

    fun resetAddDrinkState() {
        _addDrinkState.value = AddDrinkState()
    }
}