package com.smartcage.api;

import com.google.gson.Gson;
import com.smartcage.core.Sensor;
import com.smartcage.core.CageService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Endpoint to retrieve all sensors for a specific cage.
 */
@WebServlet(name = "GetSensorsFromCage", value = "/api/cages/sensors")
public class CageSensorsController extends HttpServlet {
    private final CageService cageService = new CageService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        
        int cageId = Integer.parseInt(request.getParameter("cageId"));
        List<Sensor> sensors = cageService.getSensors(cageId);
        String json = new Gson().toJson(sensors);

        try (PrintWriter out = response.getWriter()) {
            out.println(json);
        }
    }
}
