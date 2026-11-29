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

// Topics utilizados para alarmas
const char* TOPIC_ALARMA_ATENCION = "planta/alarma/atencion";
const char* TOPIC_ALARMA_CRITICA = "planta/alarma/critica";

// ======================================================
// CONFIGURACIÓN DE SENSORES
// ======================================================

//LED RGB
#define LEDPIN_R 33
#define LEDPIN_G 25
#define LEDPIN_B 26
//humedad suelo(pin analogico)
#define YL69_PIN 32
//uv
#define LUZUV 34
//luz
#define LDR_PIN 35
//dht11
#define DHTPIN 4
#define DHTTYPE DHT11

DHT dht11(DHTPIN, DHTTYPE);

WiFiClient wifiClient;
PubSubClient mqttClient(wifiClient);

// Enviar una lectura cada 2 segundos.
const unsigned long INTERVALO_ENVIO = 2000;

unsigned long ultimoEnvio = 0;

//milis
//millis()-tiempo >= duración deseada
unsigned long t = 0;

//variables
float temperatura = 0;
float humedadAmb = 0;
float luz = 0;
float luzUV = 0;
float humedadSuelo = 0;
float lectura = 0;

bool alarmaAtencion = false;
bool alarmaCritica = false;
unsigned long ultimaAlarma = 0;

// ========== UMBRALES Y CONFIGURACIÓN ==========
const int valorSeco = 3350;
const int valorHumedo = 1590;

float SensorTempAmbiente();
float SensorHumedadAmbiente();
float SensorLDR();
float SensorHumedadSuelo();
float SensorUv();

void actualizarColor();
void colorAlarma(int r, int g, int b);

void conectarWiFi() {

  Serial.print("Conectando a WiFi");

  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

  while (WiFi.status() != WL_CONNECTED) {

    if (millis() - t >= 500) {
      t=millis();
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
    if (millis() - t >= 2000) {
      t = millis();
      Serial.print("Conectando a Mosquitto...");

      // Crear un Client ID diferente para este ESP32.
      String clientId = "ESP32-";
      clientId += String(
        (uint32_t)(ESP.getEfuseMac() & 0xFFFFFFFF),
        HEX);

      if (mqttClient.connect(clientId.c_str())) {

        Serial.println(" conectado");

        //Suscribir alarmas
        mqttClient.subscribe(TOPIC_ALARMA_ATENCION);
        mqttClient.subscribe(TOPIC_ALARMA_CRITICA);

        Serial.println("Suscrito a las alarmas MQTT");

      } else {

        Serial.print(" error, rc=");
        Serial.print(mqttClient.state());
        Serial.println(". Reintentando en 2 segundos...");
      }
    }
  }
}

void recibirMensaje(char* topic, byte* payload, unsigned int length) {
  bool activa = (length > 0 && payload[0] == '1');

  if (strcmp(topic, TOPIC_ALARMA_ATENCION) == 0){
    alarmaAtencion = activa;
  } 
  else if (strcmp(topic, TOPIC_ALARMA_CRITICA) == 0){
    alarmaCritica = activa;
  } 

  ultimaAlarma = millis();
  actualizarColor();
}

// ======================================================
// LEER Y PUBLICAR SENSORES
// ======================================================

void publicarSensores() {

  //Asignacion de datos de sensores a variables
  float temperaturaAmb = SensorTempAmbiente();
  float humedadAmb = SensorHumedadAmbiente();
  float luz = SensorLDR();
  float humedadSuelo = SensorHumedadSuelo();
  float luzUv = SensorUv();

  Serial.println(temperaturaAmb);
  Serial.println(humedadAmb);
  Serial.println(luz);
  Serial.println(humedadSuelo);
  Serial.println(luzUv);
  Serial.println(analogRead(LUZUV));

  //Variables a las que se les asignara el dato de cada sensor
  char temp[10];
  char hum[10];
  char l[10];
  char humSuelo[10];
  char uv[10];

  //Funciones para transformar los datos de float a string
  dtostrf(temperaturaAmb, 6, 2, temp);
  dtostrf(humedadAmb, 6, 2, hum);
  dtostrf(luz, 6, 2, l);
  dtostrf(humedadSuelo, 6, 2, humSuelo);
  dtostrf(luzUv, 6, 2, uv);

  mqttClient.publish("planta/esp32/temperatura", temp);
  mqttClient.publish("planta/esp32/humedadAmbiente", hum);
  mqttClient.publish("planta/esp32/luz", l);
  mqttClient.publish("planta/esp32/humedadSuelo", humSuelo);
  mqttClient.publish("planta/esp32/luzUV", uv);

}

void setup() {

  Serial.begin(9600);

  pinMode(LEDPIN_R, OUTPUT);
  pinMode(LEDPIN_G, OUTPUT);
  pinMode(LEDPIN_B, OUTPUT);
  dht11.begin();

  conectarWiFi();

  mqttClient.setServer(
    MQTT_SERVER,
    MQTT_PORT
  );

  mqttClient.setCallback(recibirMensaje);
}

void loop() {

  // Si se pierde WiFi, volver a conectarse.
  if (WiFi.status() != WL_CONNECTED) {
    conectarWiFi();
  }

  // Si se pierde MQTT, volver a conectarse.
  if (!mqttClient.connected()) {
    conectarMQTT();
  }

  mqttClient.loop();

  if ((alarmaAtencion || alarmaCritica) && millis() - ultimaAlarma > 10000) {
    alarmaAtencion = false;
    alarmaCritica = false;
    actualizarColor();
  }

   //Publicar sensores cada 2 segundos.
  if (millis() - ultimoEnvio >= INTERVALO_ENVIO) {

    ultimoEnvio = millis();

    publicarSensores();
  }
}

float SensorUv() {
  int mV = analogReadMilliVolts(LUZUV);
  float indiceUV = mV / 100.0;
  if (indiceUV < 0) indiceUV = 0;

  Serial.print("mV: ");
  Serial.print(mV);
  Serial.print(" | Indice UV: ");
  Serial.println(indiceUV, 1);
  return indiceUV;
}

float SensorHumedadAmbiente() {
  float humedadAmb = dht11.readHumidity();
  Serial.print("Nivel de humedad en ambiente: ");
  Serial.println(humedadAmb);
  return humedadAmb;
}

float SensorTempAmbiente() {
  float temperatura = dht11.readTemperature();
  Serial.print("Nivel de temperatura en ambiente: ");
  Serial.println(temperatura);
  return temperatura;
}

float SensorLDR() {
  int lectura_pin = analogRead(LDR_PIN);
  luz = (lectura_pin / 4095.0) * 100;   
  Serial.print("Nivel de luz: ");
  Serial.println(luz);
  return luz;
}

float SensorHumedadSuelo() {
  int lectura = analogRead(YL69_PIN);

  int porcentaje = map(
    lectura,
    valorSeco,
    valorHumedo,
    0,
    100);

  porcentaje = constrain(porcentaje, 0, 100);

  Serial.print("Humedad del suelo: ");
  Serial.print(porcentaje);
  Serial.println("%");

  return porcentaje;
}

void actualizarColor() {
  if (alarmaCritica) colorAlarma(HIGH, LOW, LOW);          // rojo
  else if (alarmaAtencion) colorAlarma(HIGH, HIGH, LOW);   // amarillo
  else colorAlarma(LOW, LOW, LOW);                         // apagado
}

void colorAlarma(int r, int g, int b) {
  digitalWrite(LEDPIN_R, r);
  digitalWrite(LEDPIN_G, g);
  digitalWrite(LEDPIN_B, b);
}