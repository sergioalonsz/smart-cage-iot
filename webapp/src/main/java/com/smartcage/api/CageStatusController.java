package com.smartcage.api;

import com.google.gson.Gson;
import com.smartcage.core.Actuator;
import com.smartcage.core.Activation;
import com.smartcage.core.CageService;
import com.smartcage.core.Measurement;
import com.smartcage.core.Sensor;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller to calculate and return the complex pet status logic
 * (Hungry, Thirsty, Active, Inactive).
 */
@WebServlet(name = "GetStatusFromCage", value = "/api/cages/status")
public class CageStatusController extends HttpServlet {

    private static final long THREE_HOURS_MILLIS = 3 * 3600 * 1000L;
    private final CageService cageService = new CageService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");

        Map<String, Object> statusMap = new HashMap<>();
        boolean hungry = false;
        boolean thirsty = false;
        boolean active = false;
        boolean inactive = false;
        List<String> combinedStates = new ArrayList<>();

        try {
            int cageId = Integer.parseInt(request.getParameter("cageId"));
            
            // Pre-fetch all sensors mapping
            List<Sensor> sensors = cageService.getSensors(cageId);
            Map<Integer, List<Measurement>> sensorData = new HashMap<>();
            
            for (Sensor s : sensors) {
                List<Measurement> meas = cageService.getMeasurementsFromSensor(s.getId());
                sensorData.put(s.getId(), meas);
            }

            // Pre-fetch specific latest motor activations
            List<Actuator> actuators = cageService.getActuators(cageId);
            Timestamp lastMotorActivation = null;
            for (Actuator a : actuators) {
                if (a.getId() == 1) { // 1 is Motor
                    List<Activation> acts = cageService.getActivationsFromActuator(a.getId());
                    if (!acts.isEmpty()) {
                        lastMotorActivation = acts.get(0).getRecordedAt();
                    }
                    break;
                }
            }

            long currentMillis = System.currentTimeMillis();

            // ===================================
            // 1) HUNGRY LOGIC 
            // ===================================
            // Pet is hungry if >3 hours since motor activated 
            // OR >3 hours since latest 'High' or 'Medium' reading on food pressure (Sensor 2)
            boolean motorStale = true;
            if (lastMotorActivation != null) {
                if ((currentMillis - lastMotorActivation.getTime()) <= THREE_HOURS_MILLIS) {
                    motorStale = false;
                }
            }

            boolean foodStale = true;
            List<Measurement> sensor2Meas = sensorData.getOrDefault(2, new ArrayList<>());
            for (Measurement m : sensor2Meas) {
                String val = m.getValue() != null ? m.getValue().toLowerCase() : "";
                if (val.contains("high") || val.contains("medium") || val.contains("eating") || val.contains("comiendo")) {
                    if ((currentMillis - m.getRecordedAt().getTime()) <= THREE_HOURS_MILLIS) {
                        foodStale = false;
                    }
                    break;
                }
            }

            if (motorStale || foodStale) {
                hungry = true;
                combinedStates.add("Hungry");
            }

            // ===================================
            // 2) THIRSTY LOGIC
            // ===================================
            // Pet is thirsty if >3 hours since latest 'High'/'Medium' reading on drink pressure (Sensor 3)
            boolean drinkStale = true;
            List<Measurement> sensor3Meas = sensorData.getOrDefault(3, new ArrayList<>());
            for (Measurement m : sensor3Meas) {
                String val = m.getValue() != null ? m.getValue().toLowerCase() : "";
                if (val.contains("high") || val.contains("medium") || val.contains("drinking") || val.contains("bebiendo")) {
                    if ((currentMillis - m.getRecordedAt().getTime()) <= THREE_HOURS_MILLIS) {
                        drinkStale = false;
                    }
                    break;
                }
            }

            if (drinkStale) {
                thirsty = true;
                combinedStates.add("Thirsty");
            }

            // ===================================
            // 3) ACTIVE / INACTIVE LOGIC
            // ===================================
            // Check IR Sensor (Sensor 4) or Distance Movement (Sensor 6)
            List<Measurement> s4 = sensorData.getOrDefault(4, new ArrayList<>());
            List<Measurement> s6 = sensorData.getOrDefault(6, new ArrayList<>());
            
            String lastS4 = s4.isEmpty() ? "" : s4.get(0).getValue().toLowerCase();
            String lastS6 = s6.isEmpty() ? "" : s6.get(0).getValue().toLowerCase();
            
            if (lastS4.contains("detected") || lastS4.contains("ejercicio") || lastS4.contains("exercising") ||
                lastS6.contains("movement detected") || lastS6.contains("movimiento")) {
                
                // Also ensure it is relatively recent (e.g., last 1 minute)
                boolean recentS4 = !s4.isEmpty() && (currentMillis - s4.get(0).getRecordedAt().getTime() < 60000);
                boolean recentS6 = !s6.isEmpty() && (currentMillis - s6.get(0).getRecordedAt().getTime() < 60000);
                
                if (recentS4 || recentS6) {
                    active = true;
                } else {
                    inactive = true;
                }
            } else {
                inactive = true;
            }

            if (active) combinedStates.add("Active");
            if (inactive) combinedStates.add("Inactive");

            // Final Assignment
            statusMap.put("hambriento", hungry);
            statusMap.put("sediento", thirsty);
            statusMap.put("activo", active);
            statusMap.put("inactivo", inactive);
            statusMap.put("estados", combinedStates);

        } catch (Exception e) {
            e.printStackTrace();
            statusMap.put("hambriento", false);
            statusMap.put("sediento", false);
            statusMap.put("activo", false);
            statusMap.put("inactivo", true);
            statusMap.put("estados", Collections.singletonList("Error/Inactive"));
        }

        try (PrintWriter out = response.getWriter()) {
            out.println(new Gson().toJson(statusMap));
        }
    }
}
