// Файл: MainViewModel.kt
package com.codeguard.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeguard.domain.GetVulnerabilitiesUseCase
import com.codeguard.data.Vulnerability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(private val useCase: GetVulnerabilitiesUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow<List<Vulnerability>>(emptyList())
    val uiState: StateFlow<List<Vulnerability>> = _uiState

    fun loadVulnerabilities() {
        viewModelScope.launch {
            _uiState.value = useCase.execute()
        }
    }
}