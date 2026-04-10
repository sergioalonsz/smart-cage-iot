/**
 * @file SmartCage.ino
 * @brief Smart Cage IoT System for ESP32.
 * @details Reads sensor data (water level, pressure, ultrasonic range, IR presence) 
 *          and publishes updates to an MQTT broker. Subscribes to commands for 
 *          remote motor (feeder) and light control.
 */

#include <WiFi.h>
#include <PubSubClient.h>

// ==========================================
// CONFIGURATION
// ==========================================
const char* const WIFI_SSID     = "YOUR_WIFI_SSID";         // Replace with your Network SSID
const char* const WIFI_PASSWORD = "YOUR_WIFI_PASSWORD";     // Replace with your Network Password

const char* const MQTT_SERVER   = "YOUR_MQTT_BROKER_IP";    // Replace with your MQTT Broker IP
const int   MQTT_PORT           = 1883;                     // MQTT Broker Port
const char* const MQTT_USER     = "YOUR_MQTT_USER";         // MQTT Auth User (optional)
const char* const MQTT_PASSWORD = "YOUR_MQTT_PASSWORD";     // MQTT Auth Password (optional)
const char* const CAGE_ID       = "cage1";                  // Unique identifier for this cage

// ==========================================
// PIN DEFINITIONS
// ==========================================
const int PIN_WATER_LEVEL       = 34;
const int PIN_PRESSURE_1        = 32; // Used for "drinking" detection
const int PIN_PRESSURE_2        = 33; // Used for "eating" detection
const int PIN_TRIGGER_1         = 5;  // Ultrasonic sensor 1 (distance 1)
const int PIN_ECHO_1            = 18;
const int PIN_TRIGGER_2         = 19; // Ultrasonic sensor 2 (distance 2 / food level)
const int PIN_ECHO_2            = 4;
const int PIN_IR_SENSOR         = 15;
const int PIN_LED               = 2;
const int PIN_MOTOR_IN1         = 23;
const int PIN_MOTOR_IN2         = 22;
const int PIN_MOTOR_ENABLE      = 21;

// ==========================================
// GLOBAL STATE & TIMERS
// ==========================================
WiFiClient espClient;
PubSubClient mqttClient(espClient);

unsigned int irPresenceCounter  = 0;
bool lastIrState                = false;

long lastDistance1              = 0;
int currentDistance1            = 0;
int currentDistance2            = 0;

// Timeout Constants (in milliseconds)
const unsigned long MOVEMENT_TIMEOUT  = 20000; 
const unsigned long WATER_CHECK_INTERVAL = 3000;
const unsigned long PRESSURE_TIMEOUT  = 20000;
const unsigned long INACTIVITY_LIMIT  = 20000;

unsigned long lastMovementTime  = 0;
unsigned long lastWaterCheckTime= 0;
unsigned long lastPressTime1    = 0;
unsigned long lastPressTime2    = 0;
unsigned long lastDrinkTime     = 0;
unsigned long lastEatTime       = 0;

// Sensor Values Storage
int pressureValue1              = 0;
int pressureValue2              = 0;
int waterLevelValue             = 0;

// ==========================================
// FUNCTION PROTOTYPES
// ==========================================
void setupWiFi();
void reconnectMqtt();
void mqttCallback(char* topic, byte* payload, unsigned int length);
void readSensors();
void publishSensorData();
void checkPressureSensors();
void publishIrSensorData();
void publishMovementData();
void publishUltrasonicDistance();
void checkWaterLevel();
String classifyAnalogLevel(int value);
long readUltrasonicDistance(int triggerPin, int echoPin);

// ==========================================
// SETUP & LOOP
// ==========================================

void setup() {
  Serial.begin(115200);

  // Initialize Pins
  pinMode(PIN_TRIGGER_1, OUTPUT);
  pinMode(PIN_ECHO_1, INPUT);
  pinMode(PIN_TRIGGER_2, OUTPUT);
  pinMode(PIN_ECHO_2, INPUT);
  
  pinMode(PIN_PRESSURE_1, INPUT);
  pinMode(PIN_PRESSURE_2, INPUT);
  pinMode(PIN_WATER_LEVEL, INPUT);
  pinMode(PIN_IR_SENSOR, INPUT);
  
  pinMode(PIN_LED, OUTPUT);
  pinMode(PIN_MOTOR_IN1, OUTPUT);
  pinMode(PIN_MOTOR_IN2, OUTPUT);
  pinMode(PIN_MOTOR_ENABLE, OUTPUT);

  // Ensure actuators are turned off initially
  digitalWrite(PIN_MOTOR_ENABLE, LOW);
  digitalWrite(PIN_LED, LOW);

  // Connect to Network & MQTT
  setupWiFi();
  mqttClient.setServer(MQTT_SERVER, MQTT_PORT);
  mqttClient.setCallback(mqttCallback);
}

void loop() {
  if (!mqttClient.connected()) {
    reconnectMqtt();
  }
  mqttClient.loop();

  // Read raw values
  readSensors();

  // Process activities
  checkPressureSensors();
  publishIrSensorData();
  publishMovementData();
  publishUltrasonicDistance();
  
  // Publish general sensory state
  publishSensorData();

  // Check water level periodically (every 3 seconds)
  if (millis() - lastWaterCheckTime >= WATER_CHECK_INTERVAL) {
    checkWaterLevel();
    lastWaterCheckTime = millis();
  }
}

// ==========================================
// CORE FUNCTIONS
// ==========================================

/**
 * @brief Initialize WiFi connection.
 */
void setupWiFi() {
  delay(10);
  Serial.print("Connecting to WiFi: ");
  Serial.println(WIFI_SSID);
  
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  while (WiFi.status() != WL_CONNECTED) {
    delay(1000);
    Serial.print(".");
  }
  Serial.println("\nWiFi connected successfully.");
}

/**
 * @brief Maintain MQTT Broker connection and resubscribe.
 */
void reconnectMqtt() {
  while (!mqttClient.connected()) {
    Serial.print("Attempting MQTT connection...");
    
    // Connect using an arbitrary Client ID
    if (mqttClient.connect("SmartCageESP32", MQTT_USER, MQTT_PASSWORD)) {
      Serial.println(" Connected to MQTT Broker.");

      // Subscribe to operational topics
      String lightTopic = String(CAGE_ID) + "/luz";
      String motorTopic = String(CAGE_ID) + "/motor";
      
      mqttClient.subscribe(lightTopic.c_str());
      mqttClient.subscribe(motorTopic.c_str());
      
      Serial.println("Subscribed to: " + lightTopic);
      Serial.println("Subscribed to: " + motorTopic);
    } else {
      Serial.print(" Failed, rc=");
      Serial.print(mqttClient.state());
      Serial.println(" Trying again in 5 seconds...");
      delay(5000);
    }
  }
}

/**
 * @brief Callback triggered when an MQTT message arrives.
 */
void mqttCallback(char* topic, byte* payload, unsigned int length) {
  String message = "";
  for (int i = 0; i < length; i++) {
    message += (char)payload[i];
  }

  Serial.print("Message arrived on topic [");
  Serial.print(topic);
  Serial.print("]: ");
  Serial.println(message);

  String lightTopic = String(CAGE_ID) + "/luz";
  String motorTopic = String(CAGE_ID) + "/motor";

  if (String(topic) == lightTopic) {
    if (message == "1") {
      digitalWrite(PIN_LED, HIGH);
      Serial.println("Action: LED ON");
    } else if (message == "0") {
      digitalWrite(PIN_LED, LOW);
      Serial.println("Action: LED OFF");
    }
  } 
  else if (String(topic) == motorTopic) {
    if (message == "1") {
      Serial.println("Action: Motor activated (Feeding cycle started).");
      digitalWrite(PIN_MOTOR_ENABLE, HIGH);
      digitalWrite(PIN_MOTOR_IN1, LOW);
      digitalWrite(PIN_MOTOR_IN2, HIGH);
      
      delay(3000); // Dispense food for 3 seconds
      
      digitalWrite(PIN_MOTOR_ENABLE, LOW);
      Serial.println("Action: Motor deactivated.");
    }
  }
}

// ==========================================
// SENSOR PROCESSING FUNCTIONS
// ==========================================

/**
 * @brief Categorize analog sensor reads into logical bands.
 */
String classifyAnalogLevel(int value) {
  if (value > 3072) return "High";
  if (value > 2048) return "Medium";
  if (value > 1024) return "Low";
  return "Empty";
}

/**
 * @brief Helper for querying ultrasonic distance sensors.
 */
long readUltrasonicDistance(int triggerPin, int echoPin) {
  digitalWrite(triggerPin, LOW);
  delayMicroseconds(2);
  digitalWrite(triggerPin, HIGH);
  delayMicroseconds(10);
  digitalWrite(triggerPin, LOW);
  
  long duration = pulseIn(echoPin, HIGH);
  return duration * 0.034 / 2; // Distance in cm
}

/**
 * @brief Refresh global state with latest analog/digital values.
 */
void readSensors() {
  pressureValue1   = analogRead(PIN_PRESSURE_1);
  pressureValue2   = analogRead(PIN_PRESSURE_2);
  waterLevelValue  = analogRead(PIN_WATER_LEVEL);
  currentDistance1 = readUltrasonicDistance(PIN_TRIGGER_1, PIN_ECHO_1);
  currentDistance2 = readUltrasonicDistance(PIN_TRIGGER_2, PIN_ECHO_2);
}

/**
 * @brief Publish general state vectors to MQTT.
 */
void publishSensorData() {
  String waterTopic     = String(CAGE_ID) + "/sensor/nivelAgua";
  String press1Topic    = String(CAGE_ID) + "/sensor/presion1";
  String press2Topic    = String(CAGE_ID) + "/sensor/presion2";
  String dist1Topic     = String(CAGE_ID) + "/sensor/distancia1";
  String dist2Topic     = String(CAGE_ID) + "/sensor/distancia2";
  String irTopic        = String(CAGE_ID) + "/sensor/ir";

  mqttClient.publish(waterTopic.c_str(), classifyAnalogLevel(waterLevelValue).c_str());
  mqttClient.publish(press1Topic.c_str(), classifyAnalogLevel(pressureValue1).c_str());
  mqttClient.publish(press2Topic.c_str(), classifyAnalogLevel(pressureValue2).c_str());
  mqttClient.publish(dist1Topic.c_str(), String(currentDistance1).c_str());
  mqttClient.publish(dist2Topic.c_str(), String(currentDistance2).c_str());
  
  // IR is active LOW
  String irStateStr = (digitalRead(PIN_IR_SENSOR) == LOW) ? "Detected" : "Not detected";
  mqttClient.publish(irTopic.c_str(), irStateStr.c_str());
}

/**
 * @brief Process logic for feeding / drinking sensors.
 */
void checkPressureSensors() {
  unsigned long currentMillis = millis();
  String drinkTopic = String(CAGE_ID) + "/Agua/Bebe";
  String eatTopic   = String(CAGE_ID) + "/Alimentacion/Come";

  // Check Drinking
  if (pressureValue1 > 3072) {
    if (currentMillis - lastPressTime1 > PRESSURE_TIMEOUT) {
      mqttClient.publish(drinkTopic.c_str(), "Pet is drinking.");
      Serial.println("Status: Pet is drinking.");
      lastPressTime1 = currentMillis;
      lastDrinkTime  = currentMillis;
    }
  } else {
    // If no drinking for threshold limits
    if ((currentMillis - lastPressTime1 > PRESSURE_TIMEOUT) && 
        (currentMillis - lastDrinkTime >= INACTIVITY_LIMIT)) {
      mqttClient.publish(drinkTopic.c_str(), "No drinking activity.");
      lastDrinkTime = currentMillis;
    }
  }

  // Check Eating
  if (pressureValue2 > 3072) {
    if (currentMillis - lastPressTime2 > PRESSURE_TIMEOUT) {
      mqttClient.publish(eatTopic.c_str(), "Pet is eating.");
      Serial.println("Status: Pet is eating.");
      lastPressTime2 = currentMillis;
      lastEatTime    = currentMillis;
    }
  } else {
    if ((currentMillis - lastPressTime2 > PRESSURE_TIMEOUT) && 
        (currentMillis - lastEatTime >= INACTIVITY_LIMIT)) {
      mqttClient.publish(eatTopic.c_str(), "No eating activity.");
      lastEatTime = currentMillis;
    }
  }
}

/**
 * @brief Evaluates infrared beam interruptions indicating exercising (e.g. running wheel).
 */
void publishIrSensorData() {
  bool isExercising = (digitalRead(PIN_IR_SENSOR) == LOW); // LOW means path blocked (presence)
  String exerciseTopic = String(CAGE_ID) + "/Ejercicio";
  String counterTopic  = String(CAGE_ID) + "/Ejercicio/Contador";

  if (isExercising) {
    irPresenceCounter++;
    mqttClient.publish(exerciseTopic.c_str(), "Pet is exercising.");
    mqttClient.publish(counterTopic.c_str(), String(irPresenceCounter).c_str());
    Serial.print("Status: Pet is exercising. Spin Count: ");
    Serial.println(irPresenceCounter);
  } 
  else if (!isExercising && lastIrState) {
    // Triggered upon exact stop
    mqttClient.publish(exerciseTopic.c_str(), "Pet stopped exercising.");
    Serial.println("Status: Pet stopped exercising.");
  }

  lastIrState = isExercising;
}

/**
 * @brief Checks if cage object (hamster) shifted position significantly.
 */
void publishMovementData() {
  String movementTopic = String(CAGE_ID) + "/Movimiento";
  unsigned long currentMillis = millis();
  
  if (abs(currentDistance1 - lastDistance1) > 3) {
    mqttClient.publish(movementTopic.c_str(), "Movement detected.");
    Serial.println("Status: General movement detected.");
    lastMovementTime = currentMillis;
  }

  if (currentMillis - lastMovementTime >= MOVEMENT_TIMEOUT) {
    mqttClient.publish(movementTopic.c_str(), "No movement detected.");
    lastMovementTime = currentMillis;
  }

  lastDistance1 = currentDistance1;
}

/**
 * @brief Specific publisher for ultrasonic food level checking.
 */
void publishUltrasonicDistance() {
  String ultrasonicTopic = String(CAGE_ID) + "/Alimentacion/Nivel";
  mqttClient.publish(ultrasonicTopic.c_str(), String(currentDistance2).c_str());
}

/**
 * @brief Helper logging function for the current water level.
 */
void checkWaterLevel() {
  String waterLevelTopic = String(CAGE_ID) + "/Agua/Nivel";
  String levelStr = classifyAnalogLevel(waterLevelValue);
  mqttClient.publish(waterLevelTopic.c_str(), levelStr.c_str());
}
