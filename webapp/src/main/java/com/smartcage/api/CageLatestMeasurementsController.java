package com.smartcage.api;

import com.google.gson.Gson;
import com.smartcage.core.Measurement;
import com.smartcage.core.Sensor;
import com.smartcage.core.CageService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Endpoint to retrieve the latest measurement from each sensor in a cage.
 */
@WebServlet(name = "GetLastMeasurementsFromCage", value = "/api/cages/measurements/latest")
public class CageLatestMeasurementsController extends HttpServlet {
    private final CageService cageService = new CageService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        
        int cageId = Integer.parseInt(request.getParameter("cageId"));
        List<Sensor> sensors = cageService.getSensors(cageId);
        List<Measurement> latestMeasurements = new ArrayList<>();

        for (Sensor s : sensors) {
            Measurement m = cageService.getLastMeasurementFromSensor(s.getId());
            if (m != null) {
                latestMeasurements.add(m);
            }
        }

        String json = new Gson().toJson(latestMeasurements);
        try (PrintWriter out = response.getWriter()) {
            out.println(json);
        }
    }
}
