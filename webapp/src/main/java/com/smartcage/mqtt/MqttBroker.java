package com.smartcage.mqtt;

/**
 * Configuration and credentials for the MQTT Broker.
 */
public class MqttBroker {

    // Broker Configuration
    private static final String BROKER_URL = "tcp://YOUR_MQTT_BROKER_IP:1883";
    private static final String USERNAME = "YOUR_MQTT_USER";
    private static final String PASSWORD = "YOUR_MQTT_PASSWORD";
    private static final int QOS = 0;

    // Unique Client IDs
    private static final String CLIENT_ID_PUB = "SmartCagePublisherApp";
    private static final String CLIENT_ID_SUB = "SmartCageSubscriberApp";

    public static String getBrokerUrl() {
        return BROKER_URL;
    }

    public static String getUsername() {
        return USERNAME;
    }

    public static String getPassword() {
        return PASSWORD;
    }

    public static String getClientIdPub() {
        return CLIENT_ID_PUB;
    }

    public static String getClientIdSub() {
        return CLIENT_ID_SUB;
    }

    public static int getQos() {
        return QOS;
    }
}
