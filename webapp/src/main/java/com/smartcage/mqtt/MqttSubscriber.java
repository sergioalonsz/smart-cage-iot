package com.smartcage.mqtt;

import com.smartcage.core.AppLogger;
import com.smartcage.core.CageService;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.ArrayList;
import java.util.List;

/**
 * Connects to the MQTT Broker, subscribes to SmartCage topics,
 * and routes incoming messages to the DB via CageService.
 */
public class MqttSubscriber implements MqttCallback {

    private MqttClient client;
    private final List<String> subscribedTopics = new ArrayList<>();
    private final CageService cageService;

    public MqttSubscriber() {
        this.cageService = new CageService();
        try {
            client = new MqttClient(MqttBroker.getBrokerUrl(), MqttBroker.getClientIdSub(), new MemoryPersistence());
            
            MqttConnectOptions connOpts = new MqttConnectOptions();
            connOpts.setUserName(MqttBroker.getUsername());
            connOpts.setPassword(MqttBroker.getPassword().toCharArray());
            connOpts.setCleanSession(true);
            connOpts.setAutomaticReconnect(true);

            AppLogger.logMqtt.debug("Subscriber connecting to broker...");
            client.setCallback(this);
            client.connect(connOpts);
            AppLogger.logMqtt.info("Subscriber Connected to MQTT.");

        } catch (MqttException me) {
            AppLogger.logMqtt.error("MQTT Connection Error: {}", me.getMessage());
        }
    }

    /**
     * Subscribe to a topic filter.
     */
    public void subscribeTopic(String topic) {
        subscribedTopics.add(topic);
        try {
            client.subscribe(topic, MqttBroker.getQos());
            AppLogger.logMqtt.info("Subscribed to topic: {}", topic);
        } catch (MqttException e) {
            AppLogger.logMqtt.error("Error subscribing to {}: {}", topic, e.getMessage());
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        AppLogger.logMqtt.error("MQTT Connection lost. Auto-reconnecting...", cause);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        String payload = new String(message.getPayload());
        AppLogger.logMqtt.info("Received MQTT | Topic: {} | Payload: {}", topic, payload);

        // Typical arduino topic: jaula1/sensor/nivelAgua or jaula1/Alimentacion/Nivel
        String[] parts = topic.split("/");
        if (parts.length < 2) {
            AppLogger.logMqtt.warn("Invalid topic structure: {}", topic);
            return;
        }

        String cageStr = parts[0]; 
        int cageId = Integer.parseInt(cageStr.replace("jaula", ""));

        // Route payload to specific sensor IDs
        int sensorId = -1;

        if (topic.endsWith("/sensor/nivelAgua") || topic.endsWith("/Agua/Nivel")) {
            sensorId = 1; // Water level
        } else if (topic.endsWith("/sensor/presionComedero") || topic.endsWith("/Alimentacion/Come") || topic.endsWith("/sensor/presion2")) {
            sensorId = 2; // Food pressure checking
        } else if (topic.endsWith("/sensor/presionBebedero") || topic.endsWith("/Agua/Bebe") || topic.endsWith("/sensor/presion1")) {
            sensorId = 3; // Drink pressure checking
        } else if (topic.endsWith("/Ejercicio") || topic.endsWith("/Ejercicio/Contador") || topic.endsWith("/sensor/ir")) {
            sensorId = 4; // IR Exercise Wheel
        } else if (topic.endsWith("/sensor/nivelComedero") || topic.endsWith("/Alimentacion/Nivel") || topic.endsWith("/sensor/distancia2")) {
            sensorId = 5; // Food Level (Dist 2)
        } else if (topic.endsWith("/sensor/movimiento") || topic.endsWith("/Movimiento") || topic.endsWith("/sensor/distancia1")) {
            sensorId = 6; // Movement Distance (Dist 1)
        } else {
            AppLogger.logMqtt.warn("Unmapped topic suffix. Ignoring: {}", topic);
            return;
        }

        if (sensorId != -1) {
            cageService.recordMeasurement(sensorId, cageId, payload);
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // Unused in subscriber
    }
}
