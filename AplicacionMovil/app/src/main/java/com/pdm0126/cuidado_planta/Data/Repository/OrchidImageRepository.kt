package com.pdm0126.cuidado_planta.Data.Repository

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

@Serializable
private data class WikiImage(val source: String)

@Serializable
private data class WikiSummary(val thumbnail: WikiImage? = null)

/** Busca la foto de referencia de las especies en Wikipedia*/
object OrchidImageRepository {

    private const val USER_AGENT = "CuidadoPlanta/1.0 (proyecto academico)"

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(UserAgent) { agent = USER_AGENT }
    }

    private val cache = ConcurrentHashMap<String, String>()

    suspend fun imageUrlFor(scientificName: String): String? {
        cache[scientificName]?.let { return it }
        return try {
            val title = scientificName.trim().replace(" ", "_")
            val response = client.get("https://en.wikipedia.org/api/rest_v1/page/summary/$title")
            if (!response.status.isSuccess()) return null

            val source = response.body<WikiSummary>().thumbnail?.source ?: return null
            // La miniatura viene en 320px; pedimos 960px para que se vea nítida
            val url = source.replace(Regex("/\\d+px-"), "/960px-")
            cache[scientificName] = url
            url
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }
}
