package com.pdm0126.cuidado_planta.Data.Model

data class Orchid(
    val id: String,
    val name: String,
    val scientificName: String,
    val description: String,
    val accentColor: Long,
    val requirements: Map<SensorType, OrchidRequirement>,
    val imageUrl: String? = null
) {
    /** Compara una lectura de los sensores contra los valores ideales de la orquídea. */
    fun compare(reading: SensorReading): List<SensorData> =
        SensorType.entries.map { type ->
            SensorData(
                type = type,
                value = reading.valueOf(type),
                requirement = requirements.getValue(type)
            )
        }
}
