package com.pdm0126.cuidado_planta.Components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.pdm0126.cuidado_planta.Data.Model.AlarmLevel
import com.pdm0126.cuidado_planta.Data.Model.SensorData
import com.pdm0126.cuidado_planta.ui.theme.BadBg
import com.pdm0126.cuidado_planta.ui.theme.BarBad
import com.pdm0126.cuidado_planta.ui.theme.BarOk
import com.pdm0126.cuidado_planta.ui.theme.BarWarn
import com.pdm0126.cuidado_planta.ui.theme.OkBg
import com.pdm0126.cuidado_planta.ui.theme.WarnBg

/** Muestra la alarma en pantalla cuando la lectura sale del rango ideal. */
@Composable
fun AlarmBanner(
    orchidName: String,
    level: AlarmLevel,
    alarms: List<SensorData>,
    modifier: Modifier = Modifier
) {
    val background = when (level) {
        AlarmLevel.None -> OkBg
        AlarmLevel.Warning -> WarnBg
        AlarmLevel.Critical -> BadBg
    }
    val accent = when (level) {
        AlarmLevel.None -> BarOk
        AlarmLevel.Warning -> BarWarn
        AlarmLevel.Critical -> BarBad
    }
    val title = when (level) {
        AlarmLevel.None -> "$orchidName está en equilibrio"
        AlarmLevel.Warning -> "$orchidName necesita un poco de atención"
        AlarmLevel.Critical -> "¡Alarma! $orchidName necesita atención"
    }

    /** parpadeo del icono solo cuando la alarma es crítica. */
    val transition = rememberInfiniteTransition(label = "alarmPulse")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulse"
    )
    val iconAlpha = if (level == AlarmLevel.Critical) pulse else 1f

    /** Componente de alarma.*/
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = background),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (level == AlarmLevel.None) Icons.Filled.Check else Icons.Filled.Warning,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.alpha(iconAlpha)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (level == AlarmLevel.None) {
                    Text(
                        "Todas las lecturas están dentro del rango ideal.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    alarms.forEach { sensor ->
                        Text(
                            "• ${sensor.label}: ${sensor.message}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
