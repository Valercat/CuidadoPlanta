package com.pdm0126.cuidado_planta.Data.Repository

import com.pdm0126.cuidado_planta.Data.Model.AlarmLevel
import com.pdm0126.cuidado_planta.Data.Model.SensorReading
import com.pdm0126.cuidado_planta.Data.Model.SensorType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttAsyncClient
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

enum class SensorConnection { Connecting, Connected, Disconnected, Simulated }

/** Lo que se ha recibido hasta ahora. Cada topic llega por separado. */
private data class PartialReading(
    val uv: Float? = null,
    val light: Float? = null,
    val temperature: Float? = null,
    val soilHumidity: Float? = null,
    val airHumidity: Float? = null
) {
    fun toReadingOrNull(): SensorReading? {
        val u = uv
        val l = light
        val t = temperature
        val s = soilHumidity
        val a = airHumidity
        return if (u != null && l != null && t != null && s != null && a != null) {
            SensorReading(uv = u, light = l, temperature = t, soilHumidity = s, airHumidity = a)
        } else null
    }
}

/**
 * Lecturas de los sensores y envío de alarmas.
 * - USE_SIMULATION = false: se suscribe a Mosquitto, recibe los datos del ESP32 y le publica las alarmas.
 * - USE_SIMULATION = true : datos inventados que varían cada 3 s (no publica nada).
 *
 * `reading` es null hasta que llegaron los 5 sensores al menos una vez.
 */
object SensorRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val partial = MutableStateFlow(PartialReading())

    val reading: StateFlow<SensorReading?> = partial
        .map { it.toReadingOrNull() }
        .stateIn(scope, SharingStarted.Eagerly, null)

    private val _connection = MutableStateFlow(SensorConnection.Connecting)
    val connection: StateFlow<SensorConnection> = _connection.asStateFlow()

    @Volatile
    private var mqttClient: MqttAsyncClient? = null

    // ---------------- MQTT: recibir sensores ----------------

    private val topics = arrayOf(
        SensorConfig.TOPIC_TEMPERATURA,
        SensorConfig.TOPIC_HUMEDAD_AMBIENTE,
        SensorConfig.TOPIC_HUMEDAD_SUELO,
        SensorConfig.TOPIC_LUZ,
        SensorConfig.TOPIC_LUZ_UV
    )

    private fun startMqtt() {
        scope.launch {
            _connection.value = SensorConnection.Connecting

            val client = try {
                MqttAsyncClient(
                    SensorConfig.BROKER_URI,
                    "cuidado-planta-" + UUID.randomUUID().toString().take(8),
                    MemoryPersistence()
                )
            } catch (e: Exception) {
                _connection.value = SensorConnection.Disconnected
                return@launch
            }
            mqttClient = client

            client.setCallback(object : MqttCallbackExtended {
                override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                    _connection.value = SensorConnection.Connected
                    try {
                        client.subscribe(topics, IntArray(topics.size)) // QoS 0
                    } catch (e: Exception) {
                        _connection.value = SensorConnection.Disconnected
                    }
                }

                override fun connectionLost(cause: Throwable?) {
                    _connection.value = SensorConnection.Disconnected
                }

                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    if (topic != null && message != null) {
                        handleMessage(topic, message.toString())
                    }
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) = Unit
            })

            val options = MqttConnectOptions().apply {
                isCleanSession = true
                isAutomaticReconnect = true   // reconecta solo si se cae después de conectar
                connectionTimeout = 10
                keepAliveInterval = 30
            }
            connect(client, options)
        }
    }

    /** Intenta conectar; si falla (broker apagado, otra red...), reintenta cada 5 s. */
    private fun connect(client: MqttAsyncClient, options: MqttConnectOptions) {
        try {
            client.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) = Unit // lo maneja connectComplete

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    retryLater(client, options)
                }
            })
        } catch (e: Exception) {
            retryLater(client, options)
        }
    }

    private fun retryLater(client: MqttAsyncClient, options: MqttConnectOptions) {
        _connection.value = SensorConnection.Disconnected
        scope.launch {
            delay(5_000)
            _connection.value = SensorConnection.Connecting
            connect(client, options)
        }
    }

    private fun handleMessage(topic: String, payload: String) {
        // El ESP32 manda "  23.40" (con espacios). Se ignora cualquier valor inválido (nan, vacío).
        val value = payload.trim().replace(",", ".").toFloatOrNull()
            ?.takeIf { !it.isNaN() }
            ?: return

        when (topic) {
            SensorConfig.TOPIC_TEMPERATURA -> partial.update { it.copy(temperature = value) }
            SensorConfig.TOPIC_HUMEDAD_AMBIENTE -> partial.update { it.copy(airHumidity = value) }
            SensorConfig.TOPIC_HUMEDAD_SUELO -> partial.update { it.copy(soilHumidity = value) }
            SensorConfig.TOPIC_LUZ -> partial.update { it.copy(light = value) }
            SensorConfig.TOPIC_LUZ_UV -> partial.update {
                it.copy(uv = value * SensorConfig.UV_PERCENT_TO_UVI)
            }
        }
    }

    // ---------------- MQTT: enviar alarmas al ESP32 ----------------

    private var lastAlarmLevel: AlarmLevel? = null
    private var lastAlarmSentAt = 0L

    /**
     * Publica las 2 alarmas ("1" activa / "0" apagada):
     *  - atención: nivel Warning
     *  - crítica : nivel Critical
     * Se envía apenas cambia el nivel y se repite cada 3 s como "latido":
     * si el ESP32 deja de recibirlo, apaga la alarma solo.
     */
    fun publishAlarm(level: AlarmLevel) {
        if (SensorConfig.USE_SIMULATION) return

        val now = System.currentTimeMillis()
        if (level == lastAlarmLevel && now - lastAlarmSentAt < 3_000) return

        val client = mqttClient ?: return
        if (!client.isConnected) return

        lastAlarmLevel = level
        lastAlarmSentAt = now

        scope.launch {
            try {
                client.publish(
                    SensorConfig.TOPIC_ALARMA_ATENCION,
                    flag(level == AlarmLevel.Warning)
                )
                client.publish(
                    SensorConfig.TOPIC_ALARMA_CRITICA,
                    flag(level == AlarmLevel.Critical)
                )
            } catch (e: Exception) {
                // Si falla, se reintenta en el siguiente latido
                lastAlarmLevel = null
            }
        }
    }

    private fun flag(active: Boolean): MqttMessage =
        MqttMessage((if (active) "1" else "0").toByteArray()).apply { qos = 0 }

    // ---------------- Simulación (solo si USE_SIMULATION = true) ----------------

    private val simInitial = SensorReading(
        uv = 1.2f,
        light = 55f,
        temperature = 23.4f,
        soilHumidity = 28f,
        airHumidity = 64f
    )

    private fun setReading(r: SensorReading) {
        partial.value = PartialReading(r.uv, r.light, r.temperature, r.soilHumidity, r.airHumidity)
    }

    private fun startSimulation() {
        _connection.value = SensorConnection.Simulated
        setReading(simInitial)
        scope.launch {
            while (isActive) {
                delay(3_000)
                val current = partial.value.toReadingOrNull() ?: continue
                setReading(current.drift())
            }
        }
    }

    /** Lecturas extremas para probar la alarma (solo en simulación). */
    fun simulateAlarm() {
        if (!SensorConfig.USE_SIMULATION) return
        setReading(
            SensorReading(uv = 3.8f, light = 98f, temperature = 33f, soilHumidity = 12f, airHumidity = 30f)
        )
    }

    fun reset() {
        if (!SensorConfig.USE_SIMULATION) return
        setReading(simInitial)
    }

    private fun nudge(value: Float, step: Float, type: SensorType): Float {
        val next = value + (Random.nextFloat() * 2f - 1f) * step
        val rounded = (next * 10f).roundToInt() / 10f
        return rounded.coerceIn(type.scaleMin, type.scaleMax)
    }

    private fun SensorReading.drift() = SensorReading(
        uv = nudge(uv, 0.1f, SensorType.Uv),
        light = nudge(light, 2f, SensorType.Light),
        temperature = nudge(temperature, 0.4f, SensorType.Temperature),
        soilHumidity = nudge(soilHumidity, 1.5f, SensorType.SoilHumidity),
        airHumidity = nudge(airHumidity, 1.5f, SensorType.AirHumidity)
    )

    init {
        if (SensorConfig.USE_SIMULATION) startSimulation() else startMqtt()
    }
}
