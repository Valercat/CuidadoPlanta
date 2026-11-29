package com.pdm0126.cuidado_planta.Components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pdm0126.cuidado_planta.Data.Model.SensorData
import com.pdm0126.cuidado_planta.Data.Model.SensorStatus
import com.pdm0126.cuidado_planta.ui.theme.BarBad
import com.pdm0126.cuidado_planta.ui.theme.BarOk
import com.pdm0126.cuidado_planta.ui.theme.BarWarn

/** Barra que se llena según el valor de la lectura, el color cambia según qué tan lejos esté del rango ideal, La franja tenue detrás marca la zona ideal.*/
@Composable
fun FillBar(
    sensor: SensorData,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    val req = sensor.requirement
    val span = req.scaleMax - req.scaleMin
    val idealStart = (req.idealMin - req.scaleMin) / span
    val idealEnd = (req.idealMax - req.scaleMin) / span

    val fill by animateFloatAsState(
        targetValue = sensor.fraction,
        animationSpec = tween(durationMillis = 800),
        label = "fill"
    )

    val barColor by animateColorAsState(
        targetValue = when {
            sensor.status == SensorStatus.InRange -> BarOk
            sensor.relativeDeviation <= 0.15f -> BarWarn
            else -> BarBad
        },
        label = "barColor"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .drawBehind {
                drawRect(
                    color = BarOk.copy(alpha = 0.22f),
                    topLeft = Offset(size.width * idealStart, 0f),
                    size = Size(size.width * (idealEnd - idealStart), size.height)
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fill)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(barColor)
        )
    }
}