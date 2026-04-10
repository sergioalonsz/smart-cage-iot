package com.smartcage.api;

import com.smartcage.core.AppLogger;
import com.smartcage.mqtt.MqttSubscriber;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Executes startup logic when the Tomcat context initializes.
 * Initiates MQTT subscriptions.
 */
@WebListener
public class AppInitializer implements ServletContextListener {

    private MqttSubscriber subscriber;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("Tomcat Context Initialized! Loading SmartCage Subscriptions...");
        AppLogger.logMqtt.info("Application starting. Initializing MQTT Subscriptions...");

        try {
            // Instantiate MqttSubscriber and subscribe to everything under known cages
            subscriber = new MqttSubscriber();
            subscriber.subscribeTopic("jaula1/#");
            subscriber.subscribeTopic("jaula2/#");
            
            AppLogger.logMqtt.info("MQTT Subscription startup successful.");
        } catch (Exception e) {
            AppLogger.logMqtt.error("Failed to initialize MQTT context: {}", e.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Tomcat Context Destroyed! Shutting down...");
        AppLogger.logMqtt.info("Context destroyed. Unsubscribing / shutting down.");
        // Add disconnect logic here if needed
    }
}
