package com.pdm0126.cuidado_planta.Data.Model

import java.util.Locale
import kotlin.math.roundToInt

enum class SensorStatus { InRange, Low, High }

enum class AlarmLevel { None, Warning, Critical }

/** Una lectura ya comparada contra el rango ideal de la orquídea seleccionada. */
data class SensorData(
    val type: SensorType,
    val value: Float,
    val requirement: OrchidRequirement
) {
    val label: String get() = type.label
    val unit: String get() = type.unit

    /** Qué tan llena está la barra (0..1). */
    val fraction: Float
        get() = ((value - requirement.scaleMin) /
                (requirement.scaleMax - requirement.scaleMin)).coerceIn(0f, 1f)

    val status: SensorStatus
        get() = when {
            value < requirement.idealMin -> SensorStatus.Low
            value > requirement.idealMax -> SensorStatus.High
            else -> SensorStatus.InRange
        }

    /** Distancia al rango ideal (0 si está en rango). */
    val deviation: Float
        get() = when (status) {
            SensorStatus.Low -> requirement.idealMin - value
            SensorStatus.High -> value - requirement.idealMax
            SensorStatus.InRange -> 0f
        }

    /** Desviación respecto al tamaño de la escala (0..1). */
    val relativeDeviation: Float
        get() = deviation / (requirement.scaleMax - requirement.scaleMin)

    val displayValue: String get() = value.pretty()

    val idealText: String
        get() = "${requirement.idealMin.pretty()}–${requirement.idealMax.pretty()} $unit"

    val message: String
        get() {
            if (status == SensorStatus.InRange) return "En rango"
            val amount = deviation.prettyDeviation()
            val noun = if (amount == "1") "punto" else "puntos"
            val direction = if (status == SensorStatus.Low) "bajo" else "sobre"
            return "$amount $noun $direction el ideal"
        }
}

/** Lecturas fuera de rango, de la más grave a la menos grave. */
fun List<SensorData>.alarms(): List<SensorData> =
    filter { it.status != SensorStatus.InRange }.sortedByDescending { it.relativeDeviation }

/** Nivel de alarma según la peor desviación. */
fun List<SensorData>.alarmLevel(): AlarmLevel {
    val worst = fold(0f) { acc, sensor -> maxOf(acc, sensor.relativeDeviation) }
    return when {
        worst <= 0f -> AlarmLevel.None
        worst <= 0.15f -> AlarmLevel.Warning
        else -> AlarmLevel.Critical
    }
}

/** Redondeos a 1 decimal". */
fun Float.pretty(): String {
    val rounded = (this * 10f).roundToInt() / 10f
    return if (rounded % 1f == 0f) rounded.toInt().toString()
    else String.format(Locale.getDefault(), "%.1f", rounded)
}

/** Para desviaciones  muy pequeñas */
fun Float.prettyDeviation(): String =
    if (this > 0f && (this * 10f).roundToInt() == 0) String.format(Locale.getDefault(), "%.2f", this)
    else pretty()
