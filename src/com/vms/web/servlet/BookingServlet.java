package com.vms.web.servlet;

import com.vms.model.Booking;
import com.vms.model.User;
import com.vms.passenger.PassengerDAO;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.sql.*;
import java.util.List;

/**
 * BookingServlet - Handles booking form submission via web
 * Covers: Processing Forms, Database Access with Servlets,
 *         Handling Cookies and Session (Unit 7.1)
 */
@WebServlet("/passenger/booking")
public class BookingServlet extends HttpServlet {

    private PassengerDAO passengerDAO = new PassengerDAO();

    /**
     * GET - Show booking form for a specific vehicle
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String vehicleIdStr = req.getParameter("vehicleId");
        if (vehicleIdStr == null) {
            resp.sendRedirect("vehicles");
            return;
        }

        req.setAttribute("vehicleId", vehicleIdStr);
        req.getRequestDispatcher("/jsp/booking.jsp").forward(req, resp);
    }

    /**
     * POST - Process booking submission
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        try {
            int vehicleId = Integer.parseInt(req.getParameter("vehicleId"));
            String pickup = req.getParameter("pickup");
            String dropoff = req.getParameter("dropoff");
            String date = req.getParameter("date");
            String time = req.getParameter("time");
            double distance = Double.parseDouble(req.getParameter("distance"));
            double pricePerKm = Double.parseDouble(req.getParameter("pricePerKm"));
            double totalFare = distance * pricePerKm;
            String notes = req.getParameter("notes");

            // Validation
            if (pickup == null || pickup.isBlank() || dropoff == null || dropoff.isBlank()) {
                req.setAttribute("error", "Pickup and dropoff locations are required.");
                req.setAttribute("vehicleId", vehicleId);
                req.getRequestDispatcher("/jsp/booking.jsp").forward(req, resp);
                return;
            }

            Booking booking = new Booking();
            booking.setPassengerId(user.getId());
            booking.setVehicleId(vehicleId);
            booking.setPickupLocation(pickup);
            booking.setDropoffLocation(dropoff);
            booking.setBookingDate(Date.valueOf(date));
            booking.setBookingTime(Time.valueOf(time + ":00"));
            booking.setEstimatedDistance(distance);
            booking.setTotalFare(totalFare);
            booking.setNotes(notes);

            int bookingId = passengerDAO.createBooking(booking);

            // Store confirmation in session for display
            session.setAttribute("lastBookingId", bookingId);
            session.setAttribute("lastBookingFare", totalFare);

            resp.sendRedirect(req.getContextPath() + "/passenger/booking-success?id=" + bookingId);

        } catch (NumberFormatException e) {
            req.setAttribute("error", "Invalid input. Please check your entries.");
            req.getRequestDispatcher("/jsp/booking.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("error", "Booking failed: " + e.getMessage());
            req.getRequestDispatcher("/jsp/booking.jsp").forward(req, resp);
        }
    }
}
