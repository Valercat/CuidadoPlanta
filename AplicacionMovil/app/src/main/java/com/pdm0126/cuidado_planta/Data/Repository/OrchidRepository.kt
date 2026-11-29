package com.pdm0126.cuidado_planta.Data.Repository

import com.pdm0126.cuidado_planta.Data.Model.Orchid
import com.pdm0126.cuidado_planta.Data.Model.OrchidRequirement
import com.pdm0126.cuidado_planta.Data.Model.SensorType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Catálogo con datos dummy. Se puede cambiar por Room o una API sin tocar los ViewModels. */
object OrchidRepository {

    private fun reqs(
        uv: ClosedFloatingPointRange<Float>,
        light: ClosedFloatingPointRange<Float>,
        temp: ClosedFloatingPointRange<Float>,
        soil: ClosedFloatingPointRange<Float>,
        air: ClosedFloatingPointRange<Float>
    ): Map<SensorType, OrchidRequirement> = mapOf(
        SensorType.Uv to SensorType.Uv.requirement(uv.start, uv.endInclusive),
        SensorType.Light to SensorType.Light.requirement(light.start, light.endInclusive),
        SensorType.Temperature to SensorType.Temperature.requirement(temp.start, temp.endInclusive),
        SensorType.SoilHumidity to SensorType.SoilHumidity.requirement(soil.start, soil.endInclusive),
        SensorType.AirHumidity to SensorType.AirHumidity.requirement(air.start, air.endInclusive)
    )

    // "light" es el % que mide el LDR del ESP32 (rangos de ejemplo, calíbralos con tu sensor)
    private val catalog = listOf(
        Orchid(
            id = "phalaenopsis",
            name = "Orquídea mariposa",
            scientificName = "Phalaenopsis amabilis",
            description = "La más popular para interior. Prefiere luz filtrada, riego moderado y ambiente húmedo.",
            accentColor = 0xFFE58FB4,
            requirements = reqs(uv = 0.5f..2.0f, light = 20f..50f, temp = 20f..27f, soil = 35f..75f, air = 55f..75f)
        ),
        Orchid(
            id = "cattleya",
            name = "Orquídea de corsage",
            scientificName = "Cattleya labiata",
            description = "Flores grandes y perfumadas. Necesita buena luz y dejar secar un poco el sustrato entre riegos.",
            accentColor = 0xFFB48CF2,
            requirements = reqs(uv = 1.5f..3.0f, light = 50f..80f, temp = 18f..29f, soil = 30f..60f, air = 50f..70f)
        ),
        Orchid(
            id = "dendrobium",
            name = "Orquídea de caña",
            scientificName = "Dendrobium nobile",
            description = "Crece en cañas y tolera bien el calor. Agradece luz abundante y riegos espaciados en reposo.",
            accentColor = 0xFFF2C46F,
            requirements = reqs(uv = 1.5f..3.0f, light = 50f..80f, temp = 18f..30f, soil = 25f..55f, air = 50f..70f)
        ),
        Orchid(
            id = "oncidium",
            name = "Lluvia de oro",
            scientificName = "Oncidium sphacelatum",
            description = "Produce ramilletes de flores pequeñas. Le gusta la luz brillante sin sol directo fuerte.",
            accentColor = 0xFFF2D95C,
            requirements = reqs(uv = 1.0f..2.5f, light = 40f..70f, temp = 16f..28f, soil = 35f..65f, air = 50f..70f)
        ),
        Orchid(
            id = "cymbidium",
            name = "Orquídea de clima fresco",
            scientificName = "Cymbidium lowianum",
            description = "Resiste temperaturas bajas y florece con noches frescas. Necesita buena humedad en el sustrato.",
            accentColor = 0xFF7BD4B0,
            requirements = reqs(uv = 1.5f..3.0f, light = 50f..80f, temp = 10f..24f, soil = 40f..70f, air = 50f..70f)
        ),
        Orchid(
            id = "vanda",
            name = "Vanda azul",
            scientificName = "Vanda coerulea",
            description = "Exigente: mucha luz, calor y humedad ambiental alta. Sus raíces aéreas se riegan con frecuencia.",
            accentColor = 0xFF6FB7F2,
            requirements = reqs(uv = 2.5f..3.5f, light = 70f..95f, temp = 20f..32f, soil = 20f..50f, air = 60f..85f)
        ),
        Orchid(
            id = "paphiopedilum",
            name = "Zapatilla de Venus",
            scientificName = "Paphiopedilum insigne",
            description = "Prefiere sombra y ambiente fresco y húmedo. No tolera que el sustrato se seque del todo.",
            accentColor = 0xFFE08A6A,
            requirements = reqs(uv = 0.3f..1.5f, light = 15f..40f, temp = 16f..26f, soil = 40f..70f, air = 55f..75f)
        )
    )

    fun observeCatalog(): Flow<List<Orchid>> = flow {
        delay(500) // simula carga
        emit(catalog)
    }

    fun getById(id: String): Orchid? = catalog.find { it.id == id }
}
