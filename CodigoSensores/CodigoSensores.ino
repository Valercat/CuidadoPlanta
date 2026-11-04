#include <WiFi.h>
#include <PubSubClient.h>
#include <DHT.h>

// ======================================================
// CONFIGURACIÓN WIFI
// ======================================================

const char* WIFI_SSID = "Valeria";
const char* WIFI_PASSWORD = "yxu4nwpm8jmttnp";


// ======================================================
// CONFIGURACIÓN MQTT
// ======================================================


const char* MQTT_SERVER = "172.17.26.27";
const int MQTT_PORT = 1883;

// Topics utilizados por el dashboard React.
const char* TOPIC_TEMPERATURA = "planta/esp32/temperatura";
const char* TOPIC_HUMEDAD = "planta/esp32/humedadAmbiente";
const char* TOPIC_HUMEDAD_SUELO = "planta/esp32/humedadSuelo";
const char* TOPIC_LUZ = "planta/esp32/luz";
const char* TOPIC_LUZ_UV = "planta/esp32/luzUV";


// ======================================================
// CONFIGURACIÓN DE SENSORES
// ======================================================

//led
#define LEDPIN 33
//humedad suelo(pin analogico)
#define YL69_PIN 34
//uv
#define LUZUV 35
//luz
#define LDR_PIN 32
//dht11
#define DHTPIN 4
#define DHTTYPE DHT11

DHT dht11(DHTPIN, DHTTYPE);

WiFiClient wifiClient;
PubSubClient mqttClient(wifiClient);

// Enviar una lectura cada 2 segundos.
const unsigned long INTERVALO_ENVIO = 2000;

unsigned long ultimoEnvio = 0;

//variables
float temperatura = 0;
float humedadAmb = 0;
float luz = 0;
float luzUV = 0;
float humedadSuelo = 0;
float lectura = 0;
//milis
//millis()-tiempo >= duración deseada
unsigned long t; 

// ========== UMBRALES Y CONFIGURACIÓN ==========
const int SOIL_DRY_THRESHOLD = 40;      // Porcentaje: por debajo de esto está seco
const int SOIL_WET_THRESHOLD = 70;      // Porcentaje: por encima de esto está húmedo
const float TEMP_MIN = 15.0;            // Temperatura mínima ideal (°C)
const float TEMP_MAX = 30.0;            // Temperatura máxima ideal (°C)
const float HUMIDITY_MIN = 40.0;        // Humedad ambiente mínima ideal (%)
const float HUMIDITY_MAX = 80.0;        // Humedad ambiente máxima ideal (%)
const unsigned long PUMP_TIME = 5000;   // Tiempo de riego (5 segundos)
const unsigned long READ_INTERVAL = 2000; // Intervalo de lectura de sensores (2 segundos)

void conectarWiFi() {

  Serial.print("Conectando a WiFi");

  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

  while (WiFi.status() != WL_CONNECTED) {
    
    if(millis()-t >= 500){
    Serial.print(".");
    }
  }

  Serial.println();
  Serial.println("WiFi conectado");

  Serial.print("IP del ESP32: ");
  Serial.println(WiFi.localIP());
}

void conectarMQTT() {

  while (!mqttClient.connected()) {
    if(millis()-t>=2000){
    Serial.print("Conectando a Mosquitto...");

    // Crear un Client ID diferente para este ESP32.
    String clientId = "ESP32-";
    clientId += String(
      (uint32_t)(ESP.getEfuseMac() & 0xFFFFFFFF),
      HEX
    );

    if (mqttClient.connect(clientId.c_str())) {

      Serial.println(" conectado");

    } else {

      Serial.print(" error, rc=");
      Serial.print(mqttClient.state());
      Serial.println(". Reintentando en 2 segundos...");

    }
    }
  }
}


// ======================================================
// LEER Y PUBLICAR SENSORES
// ======================================================

void publicarSensores() {

  float temperatura = dht11.readTemperature();
  float humedad = dht11.readHumidity();
  float lectura = analogRead(LDR_PIN);
  luz = (lectura/4095)*100; 

  if (isnan(temperatura) || isnan(humedad)) {
    Serial.println("Error en los datos del sensor DHT11");
    return;
  }
  char temp[10];
  char hum[10];
  char l[10];

  dtostrf(temperatura, 6, 2, temp);
  dtostrf(humedad, 6, 2, hum);
  dtostrf(luz, 6, 2, l);
    
  mqttClient.publish("planta/esp32/temperatura", temp);
  mqttClient.publish("planta/esp32/humedadAmb", hum);
  mqttClient.publish("plata/esp32/luz", l);
  
  Serial.print("Temperatura: ");
  Serial.println(temperatura);
  Serial.print("Humedad: ");
  Serial.print(humedad);
  Serial.println("%");
  Serial.print("luz: ");
  Serial.print(luz);
  Serial.println("%");

}

void setup() {

  Serial.begin(9600);
  t=millis();

  pinMode(32,OUTPUT);
  dht11.begin();

  conectarWiFi();

  mqttClient.setServer(
    MQTT_SERVER,
    MQTT_PORT
  );
}

void loop() {
  t=millis();

  // Si se pierde WiFi, volver a conectarse.
  if (WiFi.status() != WL_CONNECTED) {
    conectarWiFi();
  }

  // Si se pierde MQTT, volver a conectarse.
  if (!mqttClient.connected()) {
    conectarMQTT();
  }

  mqttClient.loop();


  // Publicar sensores cada 2 segundos.
  if (millis() - ultimoEnvio >= INTERVALO_ENVIO) {

    ultimoEnvio = millis();

    publicarSensores();
  }
}

float SensorUv(){
  int sensor_value = analogRead(luzUV);
  float porcentaje_humedad = sensor_value * 100.0 / 4095.0;
  Serial.print ("Porcentaje de humedad: ");
  Serial.println (porcentaje_humedad);
  return porcentaje_humedad;
}

float SensorHumedadAmbiente (){
  float humedadAmb = dht11.readHumidity();
  Serial.print("Nivel de humedad en ambiente: ");
  Serial.println(humedadAmb);
  return humedadAmb;
}

float SensorTempAmbiente(){
  float temperatura = dht11.readTemperature();
  Serial.print("Nivel de temperatura en ambiente: ");
  Serial.println(temperatura);
  return temperatura;
}

float SensorLDR(){
  int lectura_pin = analogRead(LDR_PIN);
  luz = (lectura/4095)*100; 
  Serial.print("Nivel de luz: ");
  Serial.println(luz);
}

float SensorHumedadSuelo(){
  int lectura = analogRead(YL69_PIN);
  int valorSeco = 3500;
  int valorHumedo = 1200;
  int porcentaje = map(
    lectura,
    valorSeco,
    valorHumedo,
    0,
    100
  );

  porcentaje = constrain(porcentaje, 0, 100);

  Serial.print("Humedad del suelo: ");
  Serial.print(porcentaje);
  Serial.println("%");

  return porcentaje;
}