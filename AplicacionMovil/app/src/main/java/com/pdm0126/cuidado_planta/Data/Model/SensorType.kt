package com.pdm0126.cuidado_planta.Data.Model

enum class SensorType(
    val label: String,
    val unit: String,
    val scaleMin: Float,
    val scaleMax: Float
) {
    Uv("Índice UV", "UVI", 0f, 4f),
    Light("Luz","%",0f,100f),
    Temperature("Temperatura", "°C", 5f, 40f),
    SoilHumidity("Humedad del suelo", "%", 0f, 100f),
    AirHumidity("Humedad del aire", "%", 0f, 100f);

    /** Crea un rango ideal usando la escala de este sensor. */
    fun requirement(idealMin: Float, idealMax: Float) =
        OrchidRequirement(idealMin, idealMax, scaleMin, scaleMax)
}