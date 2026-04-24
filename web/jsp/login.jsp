<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- 
    Login JSP - Web login page
    Covers: JSP Syntax - Directives, Scriptlets, Expressions, Implicit Objects (Unit 7.2)
--%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>VMS - Login</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: 'Segoe UI', sans-serif;
            background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .card {
            background: white;
            border-radius: 16px;
            padding: 40px;
            width: 420px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
        }
        .logo { text-align: center; margin-bottom: 30px; }
        .logo h1 { color: #1e3c72; font-size: 24px; margin-top: 10px; }
        .logo p { color: #888; font-size: 14px; }
        .form-group { margin-bottom: 18px; }
        label { display: block; margin-bottom: 6px; color: #444; font-weight: 600; font-size: 14px; }
        input[type="email"], input[type="password"] {
            width: 100%;
            padding: 12px 15px;
            border: 1.5px solid #ddd;
            border-radius: 8px;
            font-size: 14px;
            transition: border-color 0.2s;
        }
        input:focus { outline: none; border-color: #2a5298; }
        .btn {
            width: 100%;
            padding: 13px;
            border: none;
            border-radius: 8px;
            font-size: 15px;
            font-weight: 700;
            cursor: pointer;
            transition: background 0.2s;
        }
        .btn-primary { background: #1e3c72; color: white; }
        .btn-primary:hover { background: #2a5298; }
        .alert {
            background: #fde8e8;
            color: #c0392b;
            padding: 12px 15px;
            border-radius: 8px;
            margin-bottom: 18px;
            font-size: 14px;
            border-left: 4px solid #c0392b;
        }
        .signup-link { text-align: center; margin-top: 18px; font-size: 14px; color: #666; }
        .signup-link a { color: #2a5298; text-decoration: none; font-weight: 600; }
        .divider { border: none; border-top: 1px solid #eee; margin: 20px 0; }
    </style>
</head>
<body>

<div class="card">
    <div class="logo">
        <div style="font-size:48px;">🚗</div>
        <h1>Vehicle Management System</h1>
        <p>Sign in to your account</p>
    </div>

    <%-- JSP Scriptlet: Display error message if any --%>
    <% if (request.getAttribute("error") != null) { %>
        <div class="alert"><%= request.getAttribute("error") %></div>
    <% } %>

    <%-- JSP Expression: Show welcome back if cookie exists --%>
    <%
        Cookie[] cookies = request.getCookies();
        boolean hasLastLogin = false;
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("lastLogin".equals(c.getName())) { hasLastLogin = true; break; }
            }
        }
    %>
    <% if (hasLastLogin) { %>
        <div style="text-align:center;color:#27ae60;font-size:13px;margin-bottom:15px;">
            👋 Welcome back!
        </div>
    <% } %>

    <form action="<%= request.getContextPath() %>/login" method="POST">
        <div class="form-group">
            <label for="email">Email Address</label>
            <input type="email" id="email" name="email"
                   placeholder="admin@vms.com" required
                   value="<%= request.getParameter("email") != null ? request.getParameter("email") : "" %>">
        </div>

        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password"
                   placeholder="Enter your password" required>
        </div>

        <button type="submit" class="btn btn-primary">Login →</button>
    </form>

    <hr class="divider">
    <div class="signup-link">
        Don't have an account? <a href="<%= request.getContextPath() %>/register">Create Account</a>
    </div>

    <%-- JSP Comment: Page info using implicit objects --%>
    <div style="text-align:center;margin-top:20px;color:#bbb;font-size:11px;">
        Session ID: <%= session.getId().substring(0, 8) %>... |
        Server: <%= application.getServerInfo() %>
    </div>
</div>

</body>
</html>
