package com.smartcage.api;

import com.google.gson.Gson;
import com.smartcage.core.Activation;
import com.smartcage.core.CageService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Endpoint to retrieve all activations for a specific actuator.
 */
@WebServlet(name = "GetActivationsFromActuator", value = "/api/actuators/activations")
public class ActuatorActivationsController extends HttpServlet {
    private final CageService cageService = new CageService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        
        int actuatorId = Integer.parseInt(request.getParameter("actuatorId"));
        List<Activation> activations = cageService.getActivationsFromActuator(actuatorId);
        String json = new Gson().toJson(activations);

        try (PrintWriter out = response.getWriter()) {
            out.println(json);
        }
    }
}
