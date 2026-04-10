# Smart Cage IoT System

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-11%2B-ED8B00?style=flat&logo=java&logoColor=white)](https://java.com/)
[![Arduino](https://img.shields.io/badge/Arduino-ESP32-00979D?style=flat&logo=arduino&logoColor=white)](https://arduino.cc/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat&logo=mysql&logoColor=white)](https://mysql.com/)
[![MQTT](https://img.shields.io/badge/MQTT-Broker-660066?style=flat&logo=mqtt&logoColor=white)](https://mqtt.org/)

An advanced, production-grade Internet of Things (IoT) ecosystem designed to continuously monitor, analyze, and manage the health and well-being of small pets within a controlled enclosure. Smart Cage seamlessly bridges physical ESP32 microcontrollers with a reliable Java Jakarta EE service architecture to track nutrition, hydration, and activity levels in real time.

---

## 📖 Description

The **Smart Cage IoT System** automates the traditionally manual process of caring for small pets. The system utilizes multiple hardware sensors connected over Wi-Fi through an MQTT broker to publish critical status telemetry. This data is digested by a Java backend, persisted in a MySQL relational database, and served to an elegant, responsive web dashboard for real-time visualization and control. 

This project was built focusing on **Clean Architecture, DRY principles, and Solid design**, demonstrating professional full-stack IoT capabilities extending from hardware C++ to backend Java and frontend UI development.

---

## 🛠 Tech Stack

- **Hardware & Firmware:** ESP32, C++ (Arduino Framework), Ultrasonics, IR Sensors, Pressure Sensors
- **Messaging:** Eclipse Paho MQTT client
- **Backend Service:** Java Jakarta EE 11 (Tomcat 10), Maven, Log4j2
- **Database:** MySQL relational DB with HikariCP / Tomcat JDBC connection pooling
- **Frontend Dashboard:** HTML5, CSS3, JavaScript, jQuery, Bootstrap 5, AJAX

## 📂 Project Architecture

```text
.
├── README.md                   # Formal English technical documentation
├── docs/                       # Project Documentation deliverables
│   ├── PECL1.pdf               # Initial proposal and conceptual architecture
│   ├── PECL2.pdf               # Sensor characterizations and schematics
│   └── PECL3-PECL4.pdf         # Backend architecture and UI specs
├── arduino/                    # Arduino ESP32 IoT Code
│   └── SmartCage.ino           # Core edge-node intelligence and communications
├── database/                   # Database structure and seed scripts
│   └── init_db.sql             # Canonical MySQL schema mapped to Java models
└── webapp/                     # Java Jakarta EE Web Application
    ├── pom.xml                 # Maven dependency mappings
    └── src/
        └── main/
            ├── java/
            │   └── com/smartcage/
            │       ├── api/          # Servlets orchestrating REST-like endpoints
            │       ├── core/         # Core business logic models mapped to DB
            │       ├── database/     # JDBC pooling and persistence mechanism
            │       ├── mqtt/         # Asynchronous MQTT subscription handling
            │       └── tests/        # Script for seeding synthetic telemetry
            └── webapp/
                └── index.jsp         # English translated UI Dashboard
```

---

## ✨ Key Features

1. **Intelligent Hardware Sensing:** Reads analog and digital telemetry representing water levels, food presence, and animal movement accurately.
2. **Resilient MQTT Communication:** Fault-tolerant ESP32 WiFi & Publisher implementations natively supporting auto-reconnection and Quality of Service considerations.
3. **Automated & Manual Actuation:** Automates pet feeding through algorithms assessing pet hunger, whilst maintaining an override manual control from the web dashboard.
4. **Intuitive Web Monitor:** An easy-to-use control panel displaying synthetic indicators for animal health (Hungry, Thirsty, Active, Happy) alongside interactive bar graphs.
5. **Detailed Activity Logs:** Persists comprehensive historical logs detailing exact timestamp metrics for every sensor variation and triggered actuator.

---

## 🚀 Setup & Installation

### 1. Database Initialization
1. Ensure MySQL Server is running locally.
2. Execute the `database/init_db.sql` syntax script to create the `smart_cage` schema and populate the necessary reference tables.

### 2. ESP32 Hardware Setup
1. Open up the `arduino/SmartCage.ino` using the Arduino IDE.
2. Specify your local Wi-Fi router Credentials (`ssid`, `password`) and the `mqttServer` IP address.
3. Flash to your ESP32 board.

### 3. Backend Deployment
1. Import `webapp` as a Maven project into your IDE (e.g. IntelliJ or Eclipse).
2. Configure your Tomcat server context descriptor (`context.xml` or similar) to expose the JNDI DataSource `jdbc/ConexionMySQL` hooking up to your local MySQL.
3. Verify your Tomcat matches MQTT IP settings within `com.smartcage.mqtt.MqttBroker`.
4. Deploy the `.war` via `mvn clean install` / `mvn package` and run on Tomcat. Application is served typically over `http://localhost:8080/smart-cage-webapp`.

---

## 🗺 Roadmap

- [ ] **Data Visualization:** Integration of Grafana / Prometheus for deep historical metric plots.
- [ ] **Mobile Push Notifications:** Alert animal owners directly via FCM or APNS when food and water completely deplete.
- [ ] **Machine Learning Insights:** Detect abnormal lethargy by analyzing animal movement patterns over month-long trends.

---

## 👥 Authorship

Developed specifically by:
- **Sergio Alonso**
- **Domingo Jarillo**
- **Marcos Sanz** 
- **Ruben Barroso**

*Originally formulated as a University Project, thoroughly refactored into a Production Ecosystem.*
