package com.smartcage.api;

import com.smartcage.core.CageService;
import com.smartcage.mqtt.MqttPublisher;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Controller to trigger an actuator manually and record it in the database.
 */
@WebServlet(name = "SetActivation", value = "/api/actuators/trigger")
public class ActuatorTriggerController extends HttpServlet {
    private final CageService cageService = new CageService();
    private final MqttPublisher mqttPublisher = new MqttPublisher();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");

        try {
            int actuatorId = Integer.parseInt(request.getParameter("actuatorId"));
            int cageId = Integer.parseInt(request.getParameter("cageId"));
            int actuatorType = Integer.parseInt(request.getParameter("actuatorType"));
            
            // 1 for Motor, 2 for Light/LED
            String actionValue = request.getParameter("accion");
            
            // Validate incoming action payload is essentially ON "1" or OFF "0"
            // If it's empty, default to "1"
            if (actionValue == null || actionValue.isEmpty()) {
                actionValue = "1"; 
            }

            // Map actuator type to topic string
            String topicType = (actuatorType == 1) ? "motor" : "luz";
            String topic = "jaula" + cageId + "/" + topicType;

            // Trigger MQTT publish
            mqttPublisher.publishMessage(topic, actionValue);

            // Record DB Activation
            cageService.recordActivation(actuatorId, cageId);

            response.getWriter().println("{\"status\":\"success\", \"message\":\"Actuator triggered successfully.\"}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
