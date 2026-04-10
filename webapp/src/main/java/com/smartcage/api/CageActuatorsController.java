package com.smartcage.api;

import com.google.gson.Gson;
import com.smartcage.core.Actuator;
import com.smartcage.core.CageService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Endpoint to retrieve all actuators for a specific cage.
 */
@WebServlet(name = "GetActuatorsFromCage", value = "/api/cages/actuators")
public class CageActuatorsController extends HttpServlet {
    private final CageService cageService = new CageService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        
        int cageId = Integer.parseInt(request.getParameter("cageId"));
        List<Actuator> actuators = cageService.getActuators(cageId);
        String json = new Gson().toJson(actuators);

        try (PrintWriter out = response.getWriter()) {
            out.println(json);
        }
    }
}
