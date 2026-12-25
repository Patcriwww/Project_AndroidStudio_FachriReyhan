package com.example.a0112523013_fachrireyhan_p1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0112523013_fachrireyhan_p1.data.location.LocationRepository
import com.example.a0112523013_fachrireyhan_p1.data.location.LocationRepository.LocationData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LocationViewModel(
    private val repository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LocationUiState>(LocationUiState.Idle)
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    fun requestLocation() {
        if (_uiState.value is LocationUiState.Loading) return

        viewModelScope.launch {
            _uiState.value = LocationUiState.Loading

            val result = repository.getCurrentLocation()

            _uiState.value = when {
                result.isSuccess -> {
                    val data = result.getOrNull()
                    if (data != null) LocationUiState.Success(data)
                    else LocationUiState.Error("Lokasi tidak tersedia")
                }
                result.exceptionOrNull() is SecurityException -> LocationUiState.Denied
                else -> LocationUiState.Error(result.exceptionOrNull()?.message ?: "Error tidak diketahui")
            }
        }
    }

    fun reset() { _uiState.value = LocationUiState.Idle }
}

sealed interface LocationUiState {
    data object Idle : LocationUiState
    data object Loading : LocationUiState
    data class Success(val data: LocationData) : LocationUiState
    data object Denied : LocationUiState
    data class Error(val message: String) : LocationUiState
}

class LocationViewModelFactory(
    private val repository: LocationRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LocationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LocationViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}