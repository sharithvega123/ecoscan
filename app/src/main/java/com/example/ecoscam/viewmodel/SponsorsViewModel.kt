package com.example.ecoscam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecoscam.data.Patrocinador
import com.example.ecoscam.data.SponsorsState
import com.example.ecoscam.repository.SponsorsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SponsorsViewModel @Inject constructor(
    private val sponsorsRepository: SponsorsRepository
) : ViewModel() {
    
    private val _sponsorsState = MutableStateFlow<SponsorsState>(SponsorsState.Loading)
    val sponsorsState: StateFlow<SponsorsState> = _sponsorsState.asStateFlow()
    
    init {
        loadSponsors()
    }
    
    fun loadSponsors() {
        viewModelScope.launch {
            _sponsorsState.value = SponsorsState.Loading
            sponsorsRepository.getSponsors()
                .onSuccess { sponsors ->
                    _sponsorsState.value = SponsorsState.Success(sponsors)
                }
                .onFailure { exception ->
                    _sponsorsState.value = SponsorsState.Error(exception.message ?: "Error desconocido")
                }
        }
    }
    
    fun refreshSponsors() {
        loadSponsors()
    }
}
