package com.smartcage.api;

import com.google.gson.Gson;
import com.smartcage.core.Cage;
import com.smartcage.core.CageService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Endpoint to retrieve all cages.
 */
@WebServlet(name = "GetCages", value = "/api/cages")
public class CageListController extends HttpServlet {
    private final CageService cageService = new CageService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        
        List<Cage> cages = cageService.getCages();
        String json = new Gson().toJson(cages);

        try (PrintWriter out = response.getWriter()) {
            out.println(json);
        }
    }
}
