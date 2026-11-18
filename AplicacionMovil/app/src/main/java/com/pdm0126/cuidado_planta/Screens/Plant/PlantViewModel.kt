package com.pdm0126.cuidado_planta.Screens.Plant

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdm0126.cuidado_planta.Data.Model.AlarmLevel
import com.pdm0126.cuidado_planta.Data.Model.Orchid
import com.pdm0126.cuidado_planta.Data.Model.SensorData
import com.pdm0126.cuidado_planta.Data.Model.SensorReading
import com.pdm0126.cuidado_planta.Data.Model.alarmLevel
import com.pdm0126.cuidado_planta.Data.Model.alarms
import com.pdm0126.cuidado_planta.Data.Repository.OrchidRepository
import com.pdm0126.cuidado_planta.Data.Repository.SensorConnection
import com.pdm0126.cuidado_planta.Data.Repository.SensorRepository
import com.pdm0126.cuidado_planta.Navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PlantUiState {
    data object NotFound : PlantUiState

    /** Aún no llegan lecturas de todos los sensores. */
    data class Waiting(
        val orchid: Orchid,
        val connection: SensorConnection
    ) : PlantUiState

    data class Success(
        val orchid: Orchid,
        val sensors: List<SensorData>,
        val alarms: List<SensorData>,
        val alarmLevel: AlarmLevel,
        val connection: SensorConnection
    ) : PlantUiState
}

class PlantViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    // Orquídea seleccionada en el catálogo (llega como argumento de la ruta)
    private val orchid: Orchid? = OrchidRepository.getById(
        checkNotNull(savedStateHandle.get<String>(Routes.ARG_ORCHID_ID))
    )

    /** Cada lectura nueva de los sensores se compara con los valores ideales de la orquídea. */
    val state: StateFlow<PlantUiState> = combine(
        SensorRepository.reading,
        SensorRepository.connection
    ) { reading, connection -> build(reading, connection) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = build(SensorRepository.reading.value, SensorRepository.connection.value)
        )

    init {
        // Cada vez que cambia el nivel de alarma, se avisa al ESP32 por MQTT
        viewModelScope.launch {
            state.collect { s ->
                if (s is PlantUiState.Success) {
                    SensorRepository.publishAlarm(s.alarmLevel)
                }
            }
        }
    }

    override fun onCleared() {
        // Al salir de la pantalla se apagan las alarmas en el ESP32
        SensorRepository.publishAlarm(AlarmLevel.None)
        super.onCleared()
    }

    private fun build(reading: SensorReading?, connection: SensorConnection): PlantUiState {
        val selected = orchid ?: return PlantUiState.NotFound
        if (reading == null) return PlantUiState.Waiting(selected, connection)

        val sensors = selected.compare(reading)
        return PlantUiState.Success(
            orchid = selected,
            sensors = sensors,
            alarms = sensors.alarms(),
            alarmLevel = sensors.alarmLevel(),
            connection = connection
        )
    }

    fun simulateAlarm() = SensorRepository.simulateAlarm()

    fun resetReadings() = SensorRepository.reset()
}
