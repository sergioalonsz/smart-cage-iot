package com.smartcage.api;

import com.google.gson.Gson;
import com.smartcage.core.Measurement;
import com.smartcage.core.CageService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Endpoint to retrieve all measurements for a specific sensor.
 */
@WebServlet(name = "GetMeasurementsFromSensor", value = "/api/sensors/measurements")
public class SensorMeasurementsController extends HttpServlet {
    private final CageService cageService = new CageService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        
        int sensorId = Integer.parseInt(request.getParameter("sensorId"));
        List<Measurement> measurements = cageService.getMeasurementsFromSensor(sensorId);
        String json = new Gson().toJson(measurements);

        try (PrintWriter out = response.getWriter()) {
            out.println(json);
        }
    }
}
