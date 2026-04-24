<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.vms.model.Vehicle" %>
<%@ page import="com.vms.model.User" %>
<%@ page import="java.util.List" %>
<%--
    VehicleList JSP - Shows available vehicles in web browser
    Covers: JSP Syntax, JSP Implicit Objects, Object Scope,
            Processing Forms, Database Access with JSP (Unit 7.2)
--%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>VMS - Available Vehicles</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', sans-serif; background: #f5f7fa; }
        .navbar {
            background: #1e3c72; color: white;
            padding: 15px 30px; display: flex;
            justify-content: space-between; align-items: center;
        }
        .navbar h1 { font-size: 20px; }
        .navbar a { color: #adc8ff; text-decoration: none; font-size: 14px; margin-left: 20px; }
        .navbar a:hover { color: white; }
        .container { max-width: 1100px; margin: 30px auto; padding: 0 20px; }
        .page-title { font-size: 24px; color: #1e3c72; margin-bottom: 20px; font-weight: 700; }
        .filter-bar {
            background: white; padding: 15px 20px; border-radius: 10px;
            margin-bottom: 20px; display: flex; gap: 10px; align-items: center;
            box-shadow: 0 2px 8px rgba(0,0,0,0.06);
        }
        .filter-bar select, .filter-bar button {
            padding: 8px 15px; border-radius: 6px; border: 1.5px solid #ddd;
            font-size: 14px; cursor: pointer;
        }
        .filter-bar button { background: #1e3c72; color: white; border: none; font-weight: 600; }
        .vehicle-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 20px; }
        .vehicle-card {
            background: white; border-radius: 12px; padding: 20px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.08); transition: transform 0.2s, box-shadow 0.2s;
        }
        .vehicle-card:hover { transform: translateY(-3px); box-shadow: 0 8px 20px rgba(0,0,0,0.12); }
        .vehicle-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; }
        .vehicle-name { font-size: 17px; font-weight: 700; color: #1e3c72; }
        .vehicle-number { font-size: 12px; color: #888; background: #f0f4ff; padding: 3px 8px; border-radius: 4px; }
        .badge {
            display: inline-block; padding: 3px 10px; border-radius: 20px;
            font-size: 12px; font-weight: 600;
        }
        .badge-available { background: #d4f5e2; color: #1a7a45; }
        .badge-type { background: #e8f0fe; color: #1565c0; }
        .vehicle-details { margin: 12px 0; }
        .vehicle-detail { display: flex; justify-content: space-between; font-size: 14px; padding: 5px 0; border-bottom: 1px solid #f5f5f5; }
        .vehicle-detail:last-child { border: none; }
        .detail-label { color: #888; }
        .detail-value { font-weight: 600; color: #333; }
        .price { font-size: 20px; font-weight: 800; color: #1e3c72; margin: 12px 0 15px; }
        .price span { font-size: 13px; color: #888; font-weight: 400; }
        .btn-book {
            display: block; width: 100%; padding: 12px; text-align: center;
            background: #1e3c72; color: white; text-decoration: none;
            border-radius: 8px; font-weight: 700; font-size: 14px; transition: background 0.2s;
        }
        .btn-book:hover { background: #2a5298; }
        .no-vehicles { text-align: center; color: #888; padding: 60px 20px; font-size: 16px; }
        .alert { background: #fde8e8; color: #c0392b; padding: 12px; border-radius: 8px; margin-bottom: 20px; }
    </style>
</head>
<body>

<%-- JSP Scriptlet: Get user from session (Application Scope demo) --%>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<div class="navbar">
    <h1>🚗 Vehicle Management System</h1>
    <div>
        <span>👤 <%= currentUser.getFullName() %></span>
        <a href="<%= request.getContextPath() %>/passenger/booking-history">📜 My Bookings</a>
        <a href="<%= request.getContextPath() %>/logout">Logout</a>
    </div>
</div>

<div class="container">
    <h2 class="page-title">🔍 Available Vehicles</h2>

    <%-- Display error if any (request scope) --%>
    <% if (request.getAttribute("error") != null) { %>
        <div class="alert"><%= request.getAttribute("error") %></div>
    <% } %>

    <%-- Filter form (Processing Forms - Unit 7.2) --%>
    <div class="filter-bar">
        <label style="font-weight:600;color:#444;">Filter by Type:</label>
        <form method="GET" style="display:flex;gap:10px;">
            <select name="type">
                <option value="All">All Types</option>
                <option value="Car" <%= "Car".equals(request.getParameter("type")) ? "selected" : "" %>>Car</option>
                <option value="Bus" <%= "Bus".equals(request.getParameter("type")) ? "selected" : "" %>>Bus</option>
                <option value="Van" <%= "Van".equals(request.getParameter("type")) ? "selected" : "" %>>Van</option>
                <option value="Truck" <%= "Truck".equals(request.getParameter("type")) ? "selected" : "" %>>Truck</option>
                <option value="Motorcycle" <%= "Motorcycle".equals(request.getParameter("type")) ? "selected" : "" %>>Motorcycle</option>
            </select>
            <button type="submit">🔍 Search</button>
        </form>
    </div>

    <%-- Vehicle Grid (Database Access with JSP) --%>
    <%
        List<Vehicle> vehicles = (List<Vehicle>) request.getAttribute("vehicles");
    %>
    <% if (vehicles == null || vehicles.isEmpty()) { %>
        <div class="no-vehicles">
            <div style="font-size:50px;margin-bottom:15px;">🚗</div>
            <p>No vehicles available at the moment.</p>
        </div>
    <% } else { %>
        <div class="vehicle-grid">
        <% for (Vehicle v : vehicles) { %>
            <div class="vehicle-card">
                <div class="vehicle-header">
                    <div>
                        <div class="vehicle-name"><%= v.getBrand() %> <%= v.getModel() %></div>
                        <div class="vehicle-number"><%= v.getVehicleNumber() %></div>
                    </div>
                    <span class="badge badge-type"><%= v.getType() %></span>
                </div>

                <div class="vehicle-details">
                    <div class="vehicle-detail">
                        <span class="detail-label">Year</span>
                        <span class="detail-value"><%= v.getYear() %></span>
                    </div>
                    <div class="vehicle-detail">
                        <span class="detail-label">Capacity</span>
                        <span class="detail-value"><%= v.getCapacity() %> seats</span>
                    </div>
                    <div class="vehicle-detail">
                        <span class="detail-label">Status</span>
                        <span class="badge badge-available"><%= v.getStatus() %></span>
                    </div>
                    <% if (v.getDescription() != null && !v.getDescription().isEmpty()) { %>
                    <div class="vehicle-detail">
                        <span class="detail-label" colspan="2" style="color:#666;font-style:italic;font-size:12px;">
                            <%= v.getDescription() %>
                        </span>
                    </div>
                    <% } %>
                </div>

                <div class="price">
                    Rs. <%= String.format("%.0f", v.getPricePerKm()) %> <span>/ km</span>
                </div>

                <a href="<%= request.getContextPath() %>/passenger/booking?vehicleId=<%= v.getId() %>&price=<%= v.getPricePerKm() %>"
                   class="btn-book">📅 Book This Vehicle</a>
            </div>
        <% } %>
        </div>
        <%-- JSP Expression: Show count --%>
        <p style="color:#888;margin-top:15px;font-size:13px;">
            Showing <%= vehicles.size() %> available vehicle<%= vehicles.size() != 1 ? "s" : "" %>
        </p>
    <% } %>
</div>

</body>
</html>
