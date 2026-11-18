package com.pdm0126.cuidado_planta.Screens.Menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdm0126.cuidado_planta.Components.Loading
import com.pdm0126.cuidado_planta.Components.OrchidSelector
import com.pdm0126.cuidado_planta.Screens.Menu.MenuViewModel

@Composable
fun MenuScreen(
    onOpenPlant: (String) -> Unit,
    viewModel: MenuViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    if (state.isLoading) {
        Loading()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "CATÁLOGO",
                style = TextStyle(
                    fontSize = 11.sp,
                    letterSpacing = 3.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(Modifier.height(6.dp))
            Text("Orquídeas", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "Elige el tipo de orquídea conectada al sensor.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(state.orchids, key = { it.id }) { orchid ->
            OrchidSelector(
                orchid = orchid,
                onClick = { onOpenPlant(orchid.id) }
            )
        }

        item {
            Text(
                "Fotos de referencia: Wikipedia / Wikimedia Commons",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}