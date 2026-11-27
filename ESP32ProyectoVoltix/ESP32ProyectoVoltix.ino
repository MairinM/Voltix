#include <WiFi.h>
#include <WebServer.h>
#include <SPI.h>
#include <MFRC522.h>

const char* ssid = "INFINITUMA0FD";
const char* password = "Jaanaima98&";

#define SS_PIN    5
#define RST_PIN   22
#define TRIG_PIN  12
#define ECHO_PIN  14
#define LED_VERDE 2
#define LED_ROJO  4

MFRC522 mfrc522(SS_PIN, RST_PIN);
WebServer server(80);

String uidAceptado  = "03 A7 85 96"; 
String uidRechazado = "C2 51 83 1D";

String estadoTerminal = "PENDIENTE"; 
bool hayPedidosSinPagar = false;
bool alarmaPuertaActiva = false;

float medirDistanciaCm() {
  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);
  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);
  digitalWrite(TRIG_PIN, LOW);
  long duracion = pulseIn(ECHO_PIN, HIGH, 25000);
  if (duracion == 0) return 999.0;
  return duracion * 0.034 / 2.0;
}

void setup() {
  Serial.begin(115200);
  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);
  pinMode(LED_VERDE, OUTPUT);
  pinMode(LED_ROJO, OUTPUT);

  SPI.begin();
  mfrc522.PCD_Init();

  WiFi.begin(ssid, password);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }

  // La App consulta estado de pago y estado del sensor de puerta
  server.on("/estado", []() {
    String json = "{\"pago\":\"" + estadoTerminal + "\",\"alarma\":" + (alarmaPuertaActiva ? "true" : "false") + "}";
    server.send(200, "application/json", json);
  });

  // La App avisa si hay pedidos sin pagar para armar el sensor de puerta
  server.on("/vigilancia", []() {
    if (server.hasArg("activo")) {
      hayPedidosSinPagar = (server.arg("activo") == "1");
      if (!hayPedidosSinPagar) alarmaPuertaActiva = false;
    }
    server.send(200, "text/plain", "OK");
  });

  server.on("/reset", []() {
    estadoTerminal = "PENDIENTE";
    alarmaPuertaActiva = false;
    digitalWrite(LED_VERDE, LOW);
    digitalWrite(LED_ROJO, LOW);
    server.send(200, "text/plain", "OK");
  });

  server.begin();
}

void loop() {
  server.handleClient();

  // Vigilancia de puerta con sensor ultrasónico si hay cuentas sin pagar
  if (hayPedidosSinPagar && !alarmaPuertaActiva) {
    float dist = medirDistanciaCm();
    if (dist > 1.0 && dist < 15.0) {
      alarmaPuertaActiva = true;
      digitalWrite(LED_ROJO, HIGH);
      Serial.println("ALERTA: Movimiento en puerta sin pagar!");
    }
  }

  // Lectura NFC para cobro en caja
  if (estadoTerminal == "PENDIENTE" && mfrc522.PICC_IsNewCardPresent() && mfrc522.PICC_ReadCardSerial()) {
    String uidLeido = "";
    for (byte i = 0; i < mfrc522.uid.size; i++) {
      if (mfrc522.uid.uidByte[i] < 0x10) uidLeido += "0";
      uidLeido += String(mfrc522.uid.uidByte[i], HEX);
      if (i < mfrc522.uid.size - 1) uidLeido += " ";
    }
    uidLeido.toUpperCase();

    if (uidLeido == uidAceptado) {
      estadoTerminal = "ACEPTADO";
      digitalWrite(LED_VERDE, HIGH);
      digitalWrite(LED_ROJO, LOW);
    } else if (uidLeido == uidRechazado) {
      estadoTerminal = "RECHAZADO";
      digitalWrite(LED_ROJO, HIGH);
    }
    mfrc522.PICC_HaltA();
    mfrc522.PCD_StopCrypto1();
  }
  delay(150);
}