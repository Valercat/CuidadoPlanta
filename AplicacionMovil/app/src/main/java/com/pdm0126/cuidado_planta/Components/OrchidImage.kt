package com.pdm0126.cuidado_planta.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.pdm0126.cuidado_planta.Data.Model.Orchid
import com.pdm0126.cuidado_planta.Data.Repository.OrchidImageRepository
import com.pdm0126.cuidado_planta.ui.theme.CardDark
import com.pdm0126.cuidado_planta.ui.theme.Night

private val imageHeaders = NetworkHeaders.Builder()
    .set("User-Agent", "CuidadoPlanta/1.0 (proyecto académico)")
    .build()

@Composable
fun OrchidImage(orchid: Orchid, modifier: Modifier = Modifier) {
    val accent = Color(orchid.accentColor)

    val imageUrl by produceState<String?>(orchid.imageUrl,key1 = orchid.id) {
        if(value == null) {
            value = OrchidImageRepository.imageUrlFor(orchid.scientificName)
        }
    }
    Box(modifier = modifier.background(Brush.linearGradient(listOf(accent.copy(alpha = 0.38f), CardDark, Night)))){
        // Respaldo: inicial del nombre, se ve solo si la foto no carga
        Text(
            text = orchid.name.firstOrNull()?.uppercase() ?: "",
            style = MaterialTheme.typography.headlineLarge,
            color = accent.copy(alpha = 0.45f),
            modifier = Modifier.align(Alignment.Center)
        )

        imageUrl?.let { url ->
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(url)
                    .httpHeaders(imageHeaders)
                    .crossfade(true)
                    .build(),
                contentDescription = "${orchid.name} (${orchid.scientificName})",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}