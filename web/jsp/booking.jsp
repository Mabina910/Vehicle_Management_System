<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.vms.model.User" %>
<%--
    Booking JSP - Book a vehicle
    Covers: Processing Forms, JSP Expressions, Declarations, Implicit Objects (Unit 7.2)
--%>

<%-- JSP Declaration: Utility method --%>
<%!
    String formatCurrency(double amount) {
        return String.format("Rs. %.2f", amount);
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>VMS - Book Vehicle</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', sans-serif; background: #f5f7fa; }
        .navbar { background: #1e3c72; color: white; padding: 15px 30px; display: flex; justify-content: space-between; align-items: center; }
        .navbar h1 { font-size: 20px; }
        .navbar a { color: #adc8ff; text-decoration: none; font-size: 14px; }
        .container { max-width: 600px; margin: 40px auto; padding: 0 20px; }
        .card { background: white; border-radius: 12px; padding: 30px; box-shadow: 0 4px 15px rgba(0,0,0,0.08); }
        .card-title { font-size: 22px; font-weight: 700; color: #1e3c72; margin-bottom: 25px; }
        .form-group { margin-bottom: 18px; }
        label { display: block; font-weight: 600; color: #444; font-size: 14px; margin-bottom: 6px; }
        input[type="text"], input[type="date"], input[type="time"], input[type="number"], textarea {
            width: 100%; padding: 11px 14px; border: 1.5px solid #ddd;
            border-radius: 8px; font-size: 14px; font-family: inherit; transition: border-color 0.2s;
        }
        input:focus, textarea:focus { outline: none; border-color: #1e3c72; }
        .fare-display {
            background: linear-gradient(135deg, #e8f5e9, #f1f8e9);
            border: 2px solid #4caf50; border-radius: 10px; padding: 15px;
            text-align: center; margin: 20px 0;
        }
        .fare-display .fare-label { font-size: 13px; color: #666; margin-bottom: 5px; }
        .fare-display .fare-amount { font-size: 32px; font-weight: 800; color: #1a7a45; }
        .btn-submit {
            width: 100%; padding: 14px; background: #1e3c72; color: white;
            border: none; border-radius: 8px; font-size: 16px; font-weight: 700;
            cursor: pointer; transition: background 0.2s;
        }
        .btn-submit:hover { background: #2a5298; }
        .alert { background: #fde8e8; color: #c0392b; padding: 12px; border-radius: 8px; margin-bottom: 15px; font-size: 14px; }
        .back-link { display: block; text-align: center; margin-top: 15px; color: #888; font-size: 14px; text-decoration: none; }
        .back-link:hover { color: #1e3c72; }
        .info-badge { background: #e8f0fe; color: #1565c0; padding: 3px 10px; border-radius: 5px; font-size: 13px; }
    </style>
</head>
<body>

<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }

    String vehicleId = request.getParameter("vehicleId");
    String priceStr = request.getParameter("price");
    double pricePerKm = priceStr != null ? Double.parseDouble(priceStr) : 20.0;
%>

<div class="navbar">
    <h1>🚗 Vehicle Management System</h1>
    <a href="<%= request.getContextPath() %>/passenger/vehicles">← Back to Vehicles</a>
</div>

<div class="container">
    <div class="card">
        <h2 class="card-title">📅 Book a Vehicle</h2>

        <%-- JSP Expression: Greet user --%>
        <p style="color:#666;margin-bottom:20px;font-size:14px;">
            Booking for: <strong><%= currentUser.getFullName() %></strong> |
            Price: <span class="info-badge">Rs. <%= String.format("%.0f", pricePerKm) %>/km</span>
        </p>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alert"><%= request.getAttribute("error") %></div>
        <% } %>

        <form action="<%= request.getContextPath() %>/passenger/booking" method="POST">
            <input type="hidden" name="vehicleId" value="<%= vehicleId %>">
            <input type="hidden" name="pricePerKm" value="<%= pricePerKm %>">

            <div class="form-group">
                <label>Pickup Location *</label>
                <input type="text" name="pickup" placeholder="e.g., New Road, Kathmandu" required>
            </div>

            <div class="form-group">
                <label>Dropoff Location *</label>
                <input type="text" name="dropoff" placeholder="e.g., Lakeside, Pokhara" required>
            </div>

            <div style="display:grid;grid-template-columns:1fr 1fr;gap:15px;">
                <div class="form-group">
                    <label>Booking Date *</label>
                    <input type="date" name="date" required
                           min="<%= java.time.LocalDate.now() %>">
                </div>
                <div class="form-group">
                    <label>Pickup Time *</label>
                    <input type="time" name="time" required>
                </div>
            </div>

            <div class="form-group">
                <label>Estimated Distance (km) *</label>
                <input type="number" name="distance" id="distanceInput"
                       placeholder="e.g., 50" min="1" max="5000" step="0.1" required
                       oninput="updateFare(this.value)">
            </div>

            <div class="fare-display">
                <div class="fare-label">Estimated Total Fare</div>
                <div class="fare-amount" id="fareDisplay">
                    <%-- JSP Declaration method call --%>
                    <%= formatCurrency(0) %>
                </div>
                <div style="font-size:12px;color:#666;margin-top:5px;">
                    Based on Rs. <%= String.format("%.0f", pricePerKm) %>/km
                </div>
            </div>

            <div class="form-group">
                <label>Notes (optional)</label>
                <textarea name="notes" rows="3" placeholder="Any special requests or notes..."></textarea>
            </div>

            <button type="submit" class="btn-submit">✅ Confirm Booking</button>
        </form>

        <a href="<%= request.getContextPath() %>/passenger/vehicles" class="back-link">← Cancel and go back</a>
    </div>
</div>

<script>
    const pricePerKm = <%= pricePerKm %>;
    function updateFare(distance) {
        const fare = distance * pricePerKm;
        document.getElementById('fareDisplay').textContent =
            'Rs. ' + fare.toFixed(2);
    }
</script>

</body>
</html>
