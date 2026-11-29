package com.pdm0126.cuidado_planta.Screens.Menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdm0126.cuidado_planta.Data.Model.Orchid
import com.pdm0126.cuidado_planta.Data.Repository.OrchidRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MenuUiState(
    val isLoading: Boolean = true,
    val orchids: List<Orchid> = emptyList()
)

class MenuViewModel : ViewModel() {

    val state: StateFlow<MenuUiState> = OrchidRepository
        .observeCatalog()
        .map { MenuUiState(isLoading = false, orchids = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MenuUiState()
        )
}