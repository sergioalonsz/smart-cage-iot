package com.smartcage.mqtt;

import com.smartcage.core.AppLogger;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/**
 * Utility class to publish messages to the MQTT Broker.
 */
public class MqttPublisher {

    /**
     * Connects to the broker, publishes a message on a given topic, and disconnects.
     */
    public void publishMessage(String topic, String content) {
        try {
            AppLogger.logMqtt.debug("Connecting to publisher broker: {}", MqttBroker.getBrokerUrl());
            MqttClient client = new MqttClient(MqttBroker.getBrokerUrl(), MqttBroker.getClientIdPub(), new MemoryPersistence());
            MqttConnectOptions connOpts = new MqttConnectOptions();
            connOpts.setUserName(MqttBroker.getUsername());
            connOpts.setPassword(MqttBroker.getPassword().toCharArray());
            connOpts.setCleanSession(true);

            client.connect(connOpts);
            AppLogger.logMqtt.debug("Publisher Connected.");

            MqttMessage message = new MqttMessage(content.getBytes());
            message.setQos(MqttBroker.getQos());

            client.publish(topic, message);
            AppLogger.logMqtt.info("Message published to topic [{}]: {}", topic, content);

            client.disconnect();
            AppLogger.logMqtt.debug("Publisher Disconnected.");

        } catch (MqttException me) {
            AppLogger.logMqtt.error("MQTT Publish Exception: msg={}, reason_code={}", me.getMessage(), me.getReasonCode());
            me.printStackTrace();
        }
    }
}
