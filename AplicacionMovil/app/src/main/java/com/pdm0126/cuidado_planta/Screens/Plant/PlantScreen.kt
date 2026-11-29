package com.pdm0126.cuidado_planta.Screens.Plant

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdm0126.cuidado_planta.Components.AlarmBanner
import com.pdm0126.cuidado_planta.Components.OrchidImage
import com.pdm0126.cuidado_planta.Components.SensorCard
import com.pdm0126.cuidado_planta.Data.Model.Orchid
import com.pdm0126.cuidado_planta.Data.Repository.SensorConfig
import com.pdm0126.cuidado_planta.Data.Repository.SensorConnection
import com.pdm0126.cuidado_planta.ui.theme.BarBad
import com.pdm0126.cuidado_planta.ui.theme.BarOk
import com.pdm0126.cuidado_planta.ui.theme.BarWarn
import com.pdm0126.cuidado_planta.ui.theme.Ink

/** Pantalla 2: información de la orquídea seleccionada, lecturas comparadas y alarma. */
@Composable
fun PlantScreen(viewModel: PlantViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val s = state) {
        PlantUiState.NotFound -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No encontramos esta orquídea")
        }
        is PlantUiState.Waiting -> WaitingContent(s)
        is PlantUiState.Success -> PlantContent(
            state = s,
            onSimulateAlarm = viewModel::simulateAlarm,
            onReset = viewModel::resetReadings
        )
    }
}

@Composable
private fun WaitingContent(state: PlantUiState.Waiting) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeroHeader(state.orchid)
        ConnectionStatus(state.connection)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            Text(
                "Esperando lecturas de los sensores…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PlantContent(
    state: PlantUiState.Success,
    onSimulateAlarm: () -> Unit,
    onReset: () -> Unit
) {
    val orchid = state.orchid

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Foto de referencia con el nombre encima
        item(span = { GridItemSpan(maxLineSpan) }) {
            HeroHeader(orchid)
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            ConnectionStatus(state.connection)
        }

        // La alarma
        item(span = { GridItemSpan(maxLineSpan) }) {
            AlarmBanner(
                orchidName = orchid.name,
                level = state.alarmLevel,
                alarms = state.alarms
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            InfoCard(orchid)
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text("Lecturas actuales", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Comparadas con los valores ideales de ${orchid.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(
            items = state.sensors,
            key = { it.type.name },
            span = { sensor ->
                // Con 5 sensores, la última tarjeta ocupa todo el ancho
                val isLastOdd = state.sensors.size % 2 == 1 && sensor == state.sensors.last()
                if (isLastOdd) GridItemSpan(maxLineSpan) else GridItemSpan(1)
            }
        ) { sensor ->
            SensorCard(sensor)
        }

        // Los botones de prueba solo existen en modo simulación
        if (SensorConfig.USE_SIMULATION) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onSimulateAlarm, modifier = Modifier.weight(1f)) {
                        Text("Probar alarma")
                    }
                    OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) {
                        Text("Restablecer")
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionStatus(connection: SensorConnection) {
    val (color, text) = when (connection) {
        SensorConnection.Connected -> BarOk to "Sensores conectados · en vivo"
        SensorConnection.Connecting -> BarWarn to "Conectando con el broker…"
        SensorConnection.Disconnected -> BarBad to
                "Sin conexión con el broker. Revisa que el teléfono y el ESP32 estén en la misma red."
        SensorConnection.Simulated -> BarWarn to "Datos simulados · sin sensor real"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HeroHeader(orchid: Orchid) {
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(shape)
    ) {
        OrchidImage(orchid = orchid, modifier = Modifier.fillMaxSize())

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.3f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.88f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Text(
                text = orchid.name,
                style = MaterialTheme.typography.headlineLarge,
                color = Ink
            )
            Text(
                text = orchid.scientificName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.6.sp
                ),
                color = Ink.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun InfoCard(orchid: Orchid) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Información", style = MaterialTheme.typography.titleMedium)
            Text(orchid.description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
