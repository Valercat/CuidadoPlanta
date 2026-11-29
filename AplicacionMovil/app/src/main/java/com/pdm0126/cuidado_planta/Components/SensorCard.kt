package com.pdm0126.cuidado_planta.Components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pdm0126.cuidado_planta.Data.Model.SensorData
import com.pdm0126.cuidado_planta.Data.Model.SensorStatus
import com.pdm0126.cuidado_planta.ui.theme.BarBad
import com.pdm0126.cuidado_planta.ui.theme.BarOk
import com.pdm0126.cuidado_planta.ui.theme.BarWarn

@Composable
fun SensorCard(
    sensor: SensorData,
    modifier: Modifier = Modifier
) {
    val statusColor = when {
        sensor.status == SensorStatus.InRange -> BarOk
        sensor.relativeDeviation <= 0.15f -> BarWarn
        else -> BarBad
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = sensor.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${sensor.displayValue} ${sensor.unit}",
                style = MaterialTheme.typography.headlineSmall
            )
            FillBar(sensor = sensor)
            Text(
                text = "Ideal: ${sensor.idealText}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = sensor.message,
                style = MaterialTheme.typography.labelMedium,
                color = statusColor
            )
        }
    }
}