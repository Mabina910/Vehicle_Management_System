package com.vms.web.servlet;

import com.vms.auth.AuthDAO;
import com.vms.model.User;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.sql.SQLException;

/**
 * LoginServlet - Handles web-based login via Servlet + JSP
 * Covers: Life cycle of servlets, Handling HTTP GET/POST,
 *         Session Handling (Unit 7.1)
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private AuthDAO authDAO = new AuthDAO();

    /**
     * GET - Show login page
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // If already logged in, redirect to appropriate dashboard
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            redirectByRole(resp, user.getRole());
            return;
        }

        req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
    }

    /**
     * POST - Process login form submission
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        // Input validation
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "Email and password are required.");
            req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
            return;
        }

        try {
            User user = authDAO.login(email.trim(), password);

            if (user == null) {
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
                return;
            }

            if (!"Active".equals(user.getStatus())) {
                req.setAttribute("error", "Your account is " + user.getStatus() + ". Contact admin.");
                req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
                return;
            }

            // Create session
            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getFullName());
            session.setAttribute("userRole", user.getRole());
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            // Log activity via cookie
            Cookie lastLoginCookie = new Cookie("lastLogin", String.valueOf(System.currentTimeMillis()));
            lastLoginCookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
            resp.addCookie(lastLoginCookie);

            redirectByRole(resp, user.getRole());

        } catch (SQLException e) {
            req.setAttribute("error", "Database error. Please try again.");
            req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
        }
    }

    private void redirectByRole(HttpServletResponse resp, String role) throws IOException {
        switch (role) {
            case "Admin":     resp.sendRedirect("admin/dashboard"); break;
            case "Driver":    resp.sendRedirect("driver/panel"); break;
            case "Passenger": resp.sendRedirect("passenger/vehicles"); break;
            default:          resp.sendRedirect("login"); break;
        }
    }
}
