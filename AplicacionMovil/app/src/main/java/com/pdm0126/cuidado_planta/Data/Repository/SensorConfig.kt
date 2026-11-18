package com.pdm0126.cuidado_planta.Data.Repository

/** Configuración de los sensores. */
object SensorConfig {

    /** Para activar datos de prueba. */
    const val USE_SIMULATION = false

    /** IP de la computadora donde corre Mosquitto. Recordar cambiarla */
    const val BROKER_URI = "tcp://192.168.1.10:1883"

    // Topics que publica el ESP32 para visualizar en la app
    const val TOPIC_TEMPERATURA = "planta/esp32/temperatura"
    const val TOPIC_HUMEDAD_AMBIENTE = "planta/esp32/humedadAmbiente"
    const val TOPIC_HUMEDAD_SUELO = "planta/esp32/humedadSuelo"
    const val TOPIC_LUZ = "planta/esp32/luz"
    const val TOPIC_LUZ_UV = "planta/esp32/luzUV"

    // Topics que publica la app para visualizar en la esp32
    const val TOPIC_ALARMA_ATENCION = "planta/alarma/atencion"
    const val TOPIC_ALARMA_CRITICA = "planta/alarma/critica"

    // Conversion de porcentaje a valor normal, si no, cambiarlo despues
    const val UV_PERCENT_TO_UVI = 0.33f
}