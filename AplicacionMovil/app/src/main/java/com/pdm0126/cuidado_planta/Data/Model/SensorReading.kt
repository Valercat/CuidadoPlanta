package com.pdm0126.cuidado_planta.Data.Model

data class SensorReading(
    val uv: Float,
    val light: Float,
    val temperature: Float,
    val soilHumidity: Float,
    val airHumidity: Float
) {
    fun valueOf(type: SensorType): Float = when (type) {
        SensorType.Uv -> uv
        SensorType.Light -> light
        SensorType.Temperature -> temperature
        SensorType.SoilHumidity -> soilHumidity
        SensorType.AirHumidity -> airHumidity
    }
}