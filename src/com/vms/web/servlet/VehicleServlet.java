package com.vms.web.servlet;

import com.vms.admin.AdminDAO;
import com.vms.model.User;
import com.vms.model.Vehicle;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.sql.SQLException;
import java.util.List;

/**
 * VehicleServlet - Handles vehicle listing and management via web
 * Covers: Writing Servlet Programs, Database Access with Servlets (Unit 7.1)
 */
@WebServlet("/passenger/vehicles")
public class VehicleServlet extends HttpServlet {

    private AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Check session (authentication filter alternative)
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            // Get filter parameter
            String typeFilter = req.getParameter("type");
            List<Vehicle> vehicles;

            if (typeFilter != null && !typeFilter.isBlank() && !typeFilter.equals("All")) {
                vehicles = adminDAO.getAvailableVehicles();
            } else {
                vehicles = adminDAO.getAvailableVehicles();
            }

            req.setAttribute("vehicles", vehicles);
            req.setAttribute("selectedType", typeFilter);
            req.getRequestDispatcher("/jsp/vehicleList.jsp").forward(req, resp);

        } catch (SQLException e) {
            req.setAttribute("error", "Failed to load vehicles: " + e.getMessage());
            req.getRequestDispatcher("/jsp/vehicleList.jsp").forward(req, resp);
        }
    }
}
